package com.example.data.payment

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.razorpay.Checkout
import com.razorpay.PaymentData
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val TAG = "RazorpaySubscription"
private const val PLACEHOLDER_KEY = "YOUR_RAZORPAY_KEY_ID"

enum class SubscriptionPlan(
    val id: String,
    val priceInr: Int,
    val amountPaise: Int,
    val durationDays: Int
) {
    STARTER_MONTHLY(
        id = "hip_starter_monthly",
        priceInr = 49,
        amountPaise = 4900,
        durationDays = 30
    ),
    MONTHLY(
        id = "hip_pro_monthly",
        priceInr = 99,
        amountPaise = 9900,
        durationDays = 30
    ),
    YEARLY(
        id = "hip_pro_yearly",
        priceInr = 999,
        amountPaise = 99900,
        durationDays = 365
    );

    fun computeValidUntilDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, durationDays)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    companion object {
        fun fromId(raw: String?): SubscriptionPlan? =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) }
    }
}

sealed interface RazorpayCheckoutEvent {
    data class Success(
        val paymentId: String,
        val orderId: String?,
        val signature: String?,
        val plan: SubscriptionPlan
    ) : RazorpayCheckoutEvent

    data class Failure(
        val code: Int,
        val isCancelled: Boolean,
        val message: String
    ) : RazorpayCheckoutEvent
}

/**
 * Manages the official Razorpay Android Checkout SDK flow for HIP Pro subscriptions.
 *
 * Security notes:
 * - Only the publishable Key ID (`BuildConfig.RAZORPAY_KEY_ID`) is read at runtime.
 * - Never embed or transmit `RAZORPAY_KEY_SECRET` inside the Android application.
 */
object RazorpaySubscriptionManager {

    private val _events = MutableSharedFlow<RazorpayCheckoutEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<RazorpayCheckoutEvent> = _events.asSharedFlow()

    @Volatile
    private var pendingPlan: SubscriptionPlan = SubscriptionPlan.MONTHLY

    @Volatile
    private var sdkInitialized: Boolean = false

    private fun ensureSdkInitialized(context: Context) {
        if (sdkInitialized) return
        val appContext = context.applicationContext
        runCatching {
            val appInitClass = Class.forName("androidx.startup.AppInitializer")
            val getInstance = appInitClass.getMethod("getInstance", Context::class.java)
            val appInitializer = getInstance.invoke(null, appContext)
            val initComponent = appInitClass.getMethod("initializeComponent", Class::class.java)
            listOf("com.razorpay.CoreInitializer", "com.razorpay.RazorpayInitializer").forEach { name ->
                runCatching {
                    val initClass = Class.forName(name)
                    initComponent.invoke(appInitializer, initClass)
                }
            }
        }
        sdkInitialized = true
    }

    fun isKeyConfigured(): Boolean {
        val key = BuildConfig.RAZORPAY_KEY_ID.trim()
        if (key.isBlank() || key == PLACEHOLDER_KEY) return false
        return key.startsWith("rzp_test_") || key.startsWith("rzp_live_")
    }

    fun isTestMode(): Boolean =
        BuildConfig.RAZORPAY_KEY_ID.trim().startsWith("rzp_test_")

    fun startSubscriptionCheckout(
        activity: Activity,
        plan: SubscriptionPlan,
        userId: String?,
        userEmail: String?,
        userMobile: String?,
        shopName: String?,
        subscriptionId: String? = null
    ): Result<Unit> {
        if (!isKeyConfigured()) {
            return Result.failure(IllegalStateException("RAZORPAY_KEY_NOT_CONFIGURED"))
        }

        val keyId = BuildConfig.RAZORPAY_KEY_ID.trim()
        pendingPlan = plan

        return try {
            ensureSdkInitialized(activity)
            val checkout = Checkout()
            checkout.setKeyID(keyId)

            val description = when (plan) {
                SubscriptionPlan.STARTER_MONTHLY -> "HIP Starter Monthly Plan (₹49/month)"
                SubscriptionPlan.MONTHLY -> "HIP Pro Monthly Subscription (₹99/month)"
                SubscriptionPlan.YEARLY -> "HIP Pro Yearly Subscription (₹999/year)"
            }

            val options = JSONObject().apply {
                put("name", "HIP")
                put("description", description)
                put("currency", "INR")
                put("amount", plan.amountPaise)

                // If a backend-created Razorpay subscription_id (sub_...) is provided, enable recurring mandate mode
                val safeSubId = subscriptionId?.trim().orEmpty()
                if (safeSubId.startsWith("sub_") && safeSubId.length <= 64) {
                    put("subscription_id", safeSubId)
                    put("recurring", "1")
                }

                put(
                    "theme",
                    JSONObject().apply {
                        put("color", "#1E3A8A")
                    }
                )

                val prefill = JSONObject()
                val cleanEmail = userEmail?.trim()?.take(100).orEmpty()
                if (cleanEmail.contains("@")) {
                    prefill.put("email", cleanEmail)
                }
                val cleanDigits = userMobile.orEmpty().filter { it.isDigit() }
                val cleanContact = when {
                    cleanDigits.length >= 10 -> cleanDigits.takeLast(10)
                    else -> ""
                }
                if (cleanContact.length == 10) {
                    prefill.put("contact", cleanContact)
                }
                if (prefill.length() > 0) {
                    put("prefill", prefill)
                }

                put(
                    "notes",
                    JSONObject().apply {
                        put("plan_id", plan.id)
                        put("billing_cycle", plan.name.lowercase(Locale.US))
                        if (!userId.isNullOrBlank()) {
                            put("user_id", userId.trim().take(64))
                        }
                        if (!shopName.isNullOrBlank()) {
                            put("shop_name", shopName.trim().take(80))
                        }
                    }
                )

                put(
                    "retry",
                    JSONObject().apply {
                        put("enabled", true)
                        put("max_count", 3)
                    }
                )
            }

            checkout.open(activity, options)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch Razorpay Checkout", e)
            Result.failure(e)
        }
    }

    fun handlePaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        val resolvedId = paymentData?.paymentId?.trim()?.takeIf { it.isNotBlank() }
            ?: razorpayPaymentId?.trim().orEmpty()
        if (resolvedId.isBlank()) {
            _events.tryEmit(
                RazorpayCheckoutEvent.Failure(
                    code = -1,
                    isCancelled = false,
                    message = "Payment confirmation ID was missing."
                )
            )
            return
        }
        _events.tryEmit(
            RazorpayCheckoutEvent.Success(
                paymentId = resolvedId.take(80),
                orderId = paymentData?.orderId?.trim()?.takeIf { it.isNotBlank() },
                signature = paymentData?.signature?.trim()?.takeIf { it.isNotBlank() },
                plan = pendingPlan
            )
        )
    }

    fun handlePaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        val isCancelled = code == Checkout.PAYMENT_CANCELED
        val friendlyMessage = extractReadableError(response) ?: when (code) {
            Checkout.NETWORK_ERROR -> "Network error during Razorpay checkout. Please check your internet."
            Checkout.INVALID_OPTIONS -> "Invalid Razorpay checkout options. Verify your Key ID."
            Checkout.PAYMENT_CANCELED -> "Payment cancelled."
            Checkout.TLS_ERROR -> "Secure connection error while contacting Razorpay."
            else -> "Payment failed (code $code)."
        }
        Log.w(TAG, "Razorpay checkout did not complete (code=$code, cancelled=$isCancelled)")
        _events.tryEmit(
            RazorpayCheckoutEvent.Failure(
                code = code,
                isCancelled = isCancelled,
                message = friendlyMessage
            )
        )
    }

    private fun extractReadableError(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()
        if (trimmed.startsWith("{")) {
            return runCatching {
                val root = JSONObject(trimmed)
                val errObj = root.optJSONObject("error")
                val desc = errObj?.optString("description")?.takeIf { it.isNotBlank() }
                    ?: errObj?.optString("reason")?.takeIf { it.isNotBlank() }
                    ?: root.optString("description").takeIf { it.isNotBlank() }
                desc?.take(160)
            }.getOrNull()
        }
        return trimmed.take(160)
    }
}
