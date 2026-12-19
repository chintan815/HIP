package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.DraftLineItem
import com.example.data.model.ShopProduct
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
import com.google.firebase.appcheck.FirebaseAppCheck
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "InvoiceAiParser"
private const val PRIMARY_TIMEOUT_MS = 10_000L
private const val FALLBACK_TIMEOUT_MS = 25_000L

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
    val customerPhone: String,
    val items: List<DraftLineItem>,
    val gstPercent: Int?,
    val discountAmount: Double?
)

class InvoiceAiParser {

    // Ultra-compact structured schema: skips verbose transcript generation to minimize output tokens & hit 1-5s latency
    private val invoiceSchema = Schema.obj(
        properties = mapOf(
            "customerName" to Schema.string(description = "Customer name or empty"),
            "customerPhone" to Schema.string(description = "10-digit phone digits or empty"),
            "gstPercent" to Schema.integer(description = "0, 5, 12, or 18"),
            "discountAmount" to Schema.double(description = "Flat INR discount or 0"),
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Clean item/service name"),
                        "quantity" to Schema.double(description = "Qty, default 1"),
                        "unit" to Schema.string(description = "pcs/meter/kg/gram/liter/box/set/dozen/hours/service"),
                        "rate" to Schema.double(description = "Unit rate INR")
                    )
                ),
                description = "Bill items and charges"
            )
        ),
        optionalProperties = listOf("customerPhone", "gstPercent", "discountAmount")
    )

    private val systemPrompt = content {
        text(
            """
            Ultra-fast Indian shop bill extractor (English/Gujarati/Hindi). Output strict JSON only.
            SCRIPT: Match spoken/written script strictly (Gujarati->ગુજરાતી, Hindi->हिंदी, English->English). Never Romanize Gujarati/Hindi.
            AUTO-CORRECT: When ON, fix misheard Indian shop item names cleanly and strip filler words ("rupaiye", "na bhave", "ke bhav se").
            CATALOG: When Catalog is provided and the user does NOT speak a rate for a matching product, auto-fill its saved rate and unit (matching across English/Hindi/Gujarati pronunciations). If the user DOES speak a rate explicitly, ALWAYS use the spoken rate. If no rate is spoken and no catalog item matches, output rate=0.
            FIELDS: customerName (else ""), customerPhone (10-digit mobile only, never confuse with rate/qty, else ""), gstPercent (0/5/12/18), discountAmount (INR, else 0), items (every product/labour/delivery charge; flat charges qty=1, unit="service").
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel, maxTokens: Int) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = invoiceSchema
        maxOutputTokens = maxTokens
        temperature = 0.0f
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    // Ultra-fast multimodal primary model (1-5s audio-to-JSON extraction)
    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL, maxTokens = 2048),
            systemInstruction = systemPrompt
        )
    }

    // High-accuracy fallback on transient timeout / 429 / 503
    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW, maxTokens = 4096),
            systemInstruction = systemPrompt
        )
    }

    /**
     * Pre-initializes the lazy Gemini model and pre-fetches a cached App Check token
     * so the very first Stop-and-Fill audio request executes with zero cold-start wait.
     */
    fun warmUp() {
        runCatching { primaryModel }
        runCatching { FirebaseAppCheck.getInstance().getAppCheckToken(false) }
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

    private fun buildCompactCatalogHint(catalogProducts: List<ShopProduct>): String {
        if (catalogProducts.isEmpty()) return ""
        val entries = catalogProducts
            .asSequence()
            .filter { it.name.isNotBlank() && it.rate > 0.0 }
            .take(80)
            .joinToString("; ") { prod ->
                "${prod.name.trim()}=${formatCompactDecimal(prod.rate)}/${prod.unit.ifBlank { "pcs" }}"
            }
        return if (entries.isBlank()) "" else "\nCatalog:$entries"
    }

    suspend fun parseOrderText(
        orderText: String,
        activeLanguage: AppLanguage,
        autoCorrectEnabled: Boolean = true,
        catalogProducts: List<ShopProduct> = emptyList()
    ): ParsedBillResult = withContext(Dispatchers.IO) {
        val trimmed = orderText.trim()
        require(trimmed.isNotEmpty()) { "Order text cannot be empty" }

        val ac = if (autoCorrectEnabled) "AC:ON" else "AC:OFF"
        val catalogHint = buildCompactCatalogHint(catalogProducts)
        val prompt = content {
            text("Lang:${activeLanguage.nativeLabel}|$ac$catalogHint\n$trimmed")
        }
        executeAndParse(prompt, fallbackTranscript = trimmed)
    }

    suspend fun parseOrderAudio(
        audioBytes: ByteArray,
        activeLanguage: AppLanguage,
        autoCorrectEnabled: Boolean = true,
        catalogProducts: List<ShopProduct> = emptyList()
    ): ParsedBillResult = withContext(Dispatchers.IO) {
        require(audioBytes.isNotEmpty()) { "Recorded audio is empty" }
        val ac = if (autoCorrectEnabled) "AC:ON" else "AC:OFF"
        val catalogHint = buildCompactCatalogHint(catalogProducts)
        val prompt = content {
            inlineData(bytes = audioBytes, mimeType = "audio/mp4")
            text("Lang:${activeLanguage.nativeLabel}|$ac$catalogHint\nExtract bill JSON in spoken script.")
        }
        executeAndParse(prompt, fallbackTranscript = "")
    }

    /**
     * Extracts customer details, line items, quantities, units, and rates from a photo of a
     * handwritten slip (parchee) or a WhatsApp order screenshot using Gemini Vision OCR.
     * Uses `gemini-4-hydrogen` (`ThinkingLevel.LOW`) first for high handwriting accuracy,
     * falling back to `gemini-3.5-flash-lite` on transient errors/timeouts.
     */
    suspend fun parseOrderImage(
        bitmap: Bitmap,
        activeLanguage: AppLanguage,
        autoCorrectEnabled: Boolean = true,
        catalogProducts: List<ShopProduct> = emptyList()
    ): ParsedBillResult = withContext(Dispatchers.IO) {
        val ac = if (autoCorrectEnabled) "AC:ON" else "AC:OFF"
        val catalogHint = buildCompactCatalogHint(catalogProducts)
        val prompt = content {
            image(bitmap)
            text(
                "Lang:${activeLanguage.nativeLabel}|$ac$catalogHint\n" +
                    "OCR this handwritten parchee or order screenshot into strict bill JSON. " +
                    "Read every row carefully (item name, quantity, unit, rate). If a row lists total amount instead of unit rate, compute rate = total/qty. " +
                    "If rate is missing, match Catalog item rate; else rate=0. Match script (Gujarati/Hindi/English)."
            )
        }
        val jsonString = runOcrWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        parseJsonResponse(jsonString, fallbackTranscript = "")
    }

    private suspend fun <T> runOcrWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "OCR primary model (gemini-4-hydrogen) timed out; falling back to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "OCR primary model hit transient error; falling back to flash-lite", e)
        }
        return withTimeout(20_000L) { block(primaryModel) }
    }

    private suspend fun executeAndParse(prompt: Content, fallbackTranscript: String): ParsedBillResult {
        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        return parseJsonResponse(jsonString, fallbackTranscript)
    }

    private fun parseJsonResponse(jsonString: String, fallbackTranscript: String): ParsedBillResult {

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try speaking or typing again.")
        }

        val json = JSONObject(jsonString)
        val customerName = json.optString("customerName", "").trim()
        val rawPhone = json.optString("customerPhone", "")
            .filter { it.isDigit() || it == '+' }
            .trim()
            .take(15)
        val customerPhone = if (rawPhone.count { it.isDigit() } >= 10) rawPhone else ""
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
                val unit = normalizeUnit(obj.optString("unit", "pcs"))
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

        val summaryTranscript = fallbackTranscript.ifBlank {
            parsedItems.joinToString(", ") { item ->
                "${item.name} ${item.quantityText} ${item.unit}" +
                    if (item.rateText.isNotBlank()) " @₹${item.rateText}" else ""
            }
        }

        return ParsedBillResult(
            transcript = summaryTranscript,
            customerName = customerName,
            customerPhone = customerPhone,
            items = parsedItems,
            gstPercent = if (snappedGst > 0) snappedGst else null,
            discountAmount = discount
        )
    }

    private fun normalizeUnit(raw: String): String {
        val cleaned = raw.trim().lowercase(java.util.Locale.US)
        return when (cleaned) {
            "pc", "pcs", "piece", "pieces", "pis", "pice", "nag" -> "pcs"
            "m", "mtr", "mtrs", "meter", "meters", "metre", "metres", "mitar" -> "meter"
            "kg", "kgs", "kilo", "kilos", "kilogram" -> "kg"
            "g", "gm", "gms", "gram", "grams" -> "gram"
            "l", "ltr", "ltrs", "liter", "liters", "litre", "litres" -> "liter"
            "box", "boxes", "peti", "dabba" -> "box"
            "set", "sets", "jodi" -> "set"
            "doz", "dozen", "darjan", "dajan" -> "dozen"
            "hr", "hrs", "hour", "hours", "ghanta" -> "hours"
            "service", "charge", "labour", "labor", "delivery", "fitting" -> "service"
            else -> cleaned.ifBlank { "pcs" }.take(16)
        }
    }

    private fun formatCompactDecimal(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }
}
