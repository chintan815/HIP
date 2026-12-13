package com.example.data.ai

import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.DraftLineItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "InvoiceAiParser"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class ParsedBillResult(
    val transcript: String,
    val customerName: String,
    val items: List<DraftLineItem>,
    val gstPercent: Int?,
    val discountAmount: Double?
)

class InvoiceAiParser {

    private val invoiceSchema = Schema.obj(
        properties = mapOf(
            "transcript" to Schema.string(
                description = "Clean transcription of what the shopkeeper spoke or typed"
            ),
            "customerName" to Schema.string(
                description = "Customer or party name if mentioned, otherwise empty string"
            ),
            "gstPercent" to Schema.integer(
                description = "GST percentage slab if mentioned (0, 5, 12, or 18), otherwise 0"
            ),
            "discountAmount" to Schema.double(
                description = "Flat discount amount in INR if mentioned, otherwise 0.0"
            ),
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Clean item or service/charge name"),
                        "quantity" to Schema.double(description = "Numeric quantity, default 1.0"),
                        "unit" to Schema.string(
                            description = "Short unit: pcs, meter, kg, gram, liter, box, set, dozen, hours, or service"
                        ),
                        "rate" to Schema.double(description = "Unit rate in INR")
                    )
                ),
                description = "All billable items, labour, and extra charges like delivery or fitting"
            )
        ),
        optionalProperties = listOf("transcript", "gstPercent", "discountAmount")
    )

    private val systemPrompt = content {
        text(
            """
            You are an expert Indian billing assistant for HIP (Hisab In Pocket), used by Indian shopkeepers, textile workshops, mechanics, and local traders.
            Parse natural spoken audio or typed orders in English, Gujarati, or Hindi into structured JSON invoice fields.

            CRITICAL LANGUAGE & SCRIPT MATCHING RULE (MUST FOLLOW STRICTLY):
            - Detect the exact language the user actually spoke (or wrote):
              1. If spoken in GUJARATI (ગુજરાતી) -> Write `transcript`, `customerName`, and EVERY item `name` STRICTLY in GUJARATI SCRIPT (ગુજરાતી લિપિ). NEVER transliterate Gujarati speech into English/Roman letters!
                 Example Gujarati audio: "રમેશભાઈના નામે 500 મીટર ગ્રે કાપડ 42 રૂપિયાના ભાવે અને 200 ડિલિવરી ચાર્જ"
                 -> transcript="રમેશભાઈના નામે 500 મીટર ગ્રે કાપડ 42 રૂપિયાના ભાવે અને 200 ડિલિવરી ચાર્જ"
                 -> customerName="રમેશભાઈ", items=[{name:"ગ્રે કાપડ", quantity:500, unit:"meter", rate:42}, {name:"ડિલિવરી ચાર્જ", quantity:1, unit:"service", rate:200}]
              2. If spoken in HINDI (हिंदी) -> Write `transcript`, `customerName`, and EVERY item `name` STRICTLY in HINDI DEVANAGARI SCRIPT (देवनागरी लिपि). NEVER transliterate Hindi speech into English/Roman letters!
                 Example Hindi audio: "रमेश भाई के नाम पर 500 मीटर ग्रे कपड़ा 42 रुपये के भाव से और 200 डिलीवरी चार्ज"
                 -> transcript="रमेश भाई के नाम पर 500 मीटर ग्रे कपड़ा 42 रुपये के भाव से और 200 डिलीवरी चार्ज"
                 -> customerName="रमेश भाई", items=[{name:"ग्रे कपड़ा", quantity:500, unit:"meter", rate:42}, {name:"डिलीवरी चार्ज", quantity:1, unit:"service", rate:200}]
              3. If spoken in ENGLISH -> Write `transcript`, `customerName`, and EVERY item `name` STRICTLY in clean ENGLISH (Title Case for names).
                 Example English audio: "For Ramesh 500 meter grey fabric at 42 rupees and 200 delivery charge"
                 -> transcript="For Ramesh 500 meter grey fabric at 42 rupees and 200 delivery charge"
                 -> customerName="Ramesh", items=[{name:"Grey Fabric", quantity:500, unit:"meter", rate:42}, {name:"Delivery Charge", quantity:1, unit:"service", rate:200}]
            - Always follow the language actually SPOKEN in the audio, even if the app UI language is different.

            Extraction Rules:
            1. Always populate `transcript` in the spoken language's native script.
            2. Extract customerName cleanly in the spoken language's script. If none mentioned, return "".
            3. Extract EVERY item, service, labour charge, fitting charge, or delivery charge as a separate line item in `items`.
            4. Understand spoken Indian numbers and billing terms:
               - "ke bhav se" / "na bhave" / "per piece" / "eka" means unit rate.
               - "total 500" or "flat 200 charge" means quantity=1, rate=amount.
               - Keep JSON numeric fields as standard digits (0-9).
               - Map `unit` to one of: pcs, meter, kg, gram, liter, box, set, dozen, hours, service.
            5. If GST is mentioned (e.g. "5% GST", "18 taka GST"), snap gstPercent to 0, 5, 12, or 18. Otherwise 0.
            6. If discount is mentioned (e.g. "100 rupiya discount", "50 less karo"), set discountAmount to that number. Otherwise 0.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = invoiceSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun parseOrderText(orderText: String, activeLanguage: AppLanguage): ParsedBillResult {
        val trimmed = orderText.trim()
        require(trimmed.isNotEmpty()) { "Order text cannot be empty" }

        val prompt = content {
            text(
                "App UI hint language: ${activeLanguage.nativeLabel}. " +
                    "Preserve the exact script of the order (English in English, Gujarati in ગુજરાતી script, Hindi in हिंदी Devanagari script). " +
                    "Parse this shop order into invoice JSON:\n$trimmed"
            )
        }
        return executeAndParse(prompt, fallbackTranscript = trimmed)
    }

    suspend fun parseOrderAudio(audioBytes: ByteArray, activeLanguage: AppLanguage): ParsedBillResult {
        require(audioBytes.isNotEmpty()) { "Recorded audio is empty" }
        val prompt = content {
            inlineData(bytes = audioBytes, mimeType = "audio/mp4")
            text(
                "App UI hint language: ${activeLanguage.nativeLabel}. " +
                    "Listen carefully to the spoken language in this audio. " +
                    "If the speaker speaks Gujarati, write transcript, customerName, and all item names strictly in Gujarati script (ગુજરાતી). " +
                    "If the speaker speaks Hindi, write transcript, customerName, and all item names strictly in Hindi Devanagari script (हिंदी). " +
                    "If the speaker speaks English, write transcript, customerName, and all item names strictly in English. " +
                    "Never romanize Gujarati or Hindi speech into English letters. Return valid invoice JSON."
            )
        }
        return executeAndParse(prompt, fallbackTranscript = "")
    }

    private suspend fun executeAndParse(prompt: Content, fallbackTranscript: String): ParsedBillResult {
        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try speaking or typing again.")
        }

        val json = JSONObject(jsonString)
        val transcript = json.optString("transcript", "").trim().ifBlank { fallbackTranscript }
        val customerName = json.optString("customerName", "").trim()
        val rawGst = json.optInt("gstPercent", 0)
        val snappedGst = when {
            rawGst >= 15 -> 18
            rawGst >= 9 -> 12
            rawGst >= 3 -> 5
            else -> 0
        }
        val discount = json.optDouble("discountAmount", 0.0).takeIf { !it.isNaN() && it > 0.0 }

        val itemsArray = json.optJSONArray("items")
        val parsedItems = mutableListOf<DraftLineItem>()
        if (itemsArray != null) {
            for (i in 0 until itemsArray.length()) {
                val obj = itemsArray.optJSONObject(i) ?: continue
                val name = obj.optString("name", "").trim()
                if (name.isBlank()) continue
                val qty = obj.optDouble("quantity", 1.0).takeIf { !it.isNaN() && it > 0.0 } ?: 1.0
                val unit = obj.optString("unit", "pcs").trim().ifBlank { "pcs" }
                val rate = obj.optDouble("rate", 0.0).takeIf { !it.isNaN() && it >= 0.0 } ?: 0.0
                parsedItems.add(
                    DraftLineItem(
                        name = name,
                        quantityText = formatCompactDecimal(qty),
                        unit = unit,
                        rateText = if (rate > 0.0) formatCompactDecimal(rate) else ""
                    )
                )
            }
        }

        if (parsedItems.isEmpty()) {
            throw IllegalStateException("Could not detect any bill items. Try speaking item name, quantity, and rate clearly.")
        }

        return ParsedBillResult(
            transcript = transcript,
            customerName = customerName,
            items = parsedItems,
            gstPercent = if (snappedGst > 0) snappedGst else null,
            discountAmount = discount
        )
    }

    private fun formatCompactDecimal(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }
}
