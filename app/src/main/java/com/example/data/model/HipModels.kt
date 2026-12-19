package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToLong

enum class AppLanguage(
    val code: String,
    val shortLabel: String,
    val nativeLabel: String,
    val speechLocale: String
) {
    EN("EN", "EN", "English", "en-IN"),
    GU("GU", "ગુજ", "ગુજરાતી", "gu-IN"),
    HI("HI", "हिं", "हिंदी", "hi-IN");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: EN
    }
}

enum class BillType(val code: String) {
    ESTIMATE("ESTIMATE"),
    TAX_INVOICE("TAX_INVOICE");

    companion object {
        fun fromCode(raw: String?): BillType =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: ESTIMATE
    }
}

enum class PaymentStatus(val code: String) {
    PENDING("PENDING"),
    PAID("PAID");

    companion object {
        fun fromCode(raw: String?): PaymentStatus =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class PaymentMethod(val code: String) {
    CASH("CASH"),
    UPI("UPI");

    companion object {
        fun fromCode(raw: String?): PaymentMethod =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: CASH
    }
}

@Keep
@IgnoreExtraProperties
data class PaymentEntry(
    val amount: Double = 0.0,
    val method: String = PaymentMethod.CASH.code,
    val dateKey: String = ""
)

enum class PdfFormat {
    A4,
    THERMAL_80MM
}

enum class AutoReminderChannel(val code: String) {
    WHATSAPP("WHATSAPP"),
    SMS("SMS");

    companion object {
        fun fromCode(raw: String?): AutoReminderChannel =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: WHATSAPP
    }
}

enum class WhatsAppAppPreference(
    val code: String,
    val packageName: String?
) {
    ASK("ASK", null),
    WHATSAPP("WHATSAPP", "com.whatsapp"),
    WHATSAPP_BUSINESS("WHATSAPP_BUSINESS", "com.whatsapp.w4b");

    companion object {
        fun fromCode(raw: String?): WhatsAppAppPreference =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: ASK
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val shopName: String = "",
    val ownerName: String = "",
    val mobile: String = "",
    val address: String = "",
    val gstNumber: String = "",
    val upiId: String = "",
    val defaultBillType: String = BillType.ESTIMATE.code,
    val preferredLanguage: String = AppLanguage.EN.code,
    val reminderIntervalDays: Int = 7,
    val autoReminderEnabled: Boolean = true,
    val autoReminderChannel: String = AutoReminderChannel.WHATSAPP.code,
    val whatsappApp: String = WhatsAppAppPreference.ASK.code,
    val proEnabled: Boolean = false,
    val proPlanId: String = "",
    val proPaymentId: String = "",
    val proValidUntilKey: String = "",
    val lastInvoiceSeq: Long = 0L,
    val dailyBillDateKey: String = "",
    val dailyBillsCreated: Long = 0L,
    val monthlyBillMonthKey: String = "",
    val monthlyBillsCreated: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isSetupComplete: Boolean
        get() = shopName.isNotBlank() && upiId.isNotBlank()

    val hasGstNumber: Boolean
        get() = gstNumber.trim().isNotBlank()

    val effectiveReminderDays: Int
        get() = reminderIntervalDays.coerceIn(1, 3650)

    val effectiveAutoReminderChannel: AutoReminderChannel
        get() = AutoReminderChannel.fromCode(autoReminderChannel)

    val effectiveWhatsAppApp: WhatsAppAppPreference
        get() = WhatsAppAppPreference.fromCode(whatsappApp)

    val hasUnlimitedBills: Boolean
        get() = proEnabled

    val isStarterPlan: Boolean
        get() = proEnabled && proPlanId.equals("hip_starter_monthly", ignoreCase = true)

    val hasProFeatures: Boolean
        get() = proEnabled && !isStarterPlan

    // Free plan (10 bills/month) includes all features to try the app.
    // Starter ₹49/month unlocks unlimited Estimate bills, UPI QR, A4 PDF & WhatsApp share only.
    // Pro Monthly ₹99 / Yearly ₹999 unlocks everything.
    val canUseProFeatures: Boolean
        get() = !isStarterPlan
}

@Keep
@IgnoreExtraProperties
data class InvoiceItem(
    val name: String = "",
    val quantity: Double = 1.0,
    val unit: String = "pcs",
    val rate: Double = 0.0,
    val amount: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class ShopProduct(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val rate: Double = 0.0,
    val purchasePrice: Double = 0.0,
    val unit: String = "pcs",
    val barcode: String = "",
    val imageBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Invoice(
    @DocumentId val id: String = "",
    val userId: String = "",
    val billNumber: String = "",
    val billType: String = BillType.ESTIMATE.code,
    val customerName: String = "",
    val customerPhone: String = "",
    val shopName: String = "",
    val shopUpiId: String = "",
    val items: List<InvoiceItem> = emptyList(),
    val subtotal: Double = 0.0,
    val gstPercent: Int = 0,
    val gstAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val grandTotal: Double = 0.0,
    val paidAmount: Double = 0.0,
    val remainingAmount: Double = 0.0,
    val paymentHistory: List<PaymentEntry> = emptyList(),
    val upiUri: String = "",
    val dateKey: String = "",
    val monthKey: String = "",
    val paymentStatus: String = PaymentStatus.PENDING.code,
    val lastReminderDateKey: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isPaid: Boolean
        get() = PaymentStatus.fromCode(paymentStatus) == PaymentStatus.PAID

    val effectivePaidAmount: Double
        get() = if (isPaid) {
            round2(grandTotal.coerceAtLeast(0.0))
        } else {
            val fromHistory = if (paidAmount > 0.0) paidAmount else paymentHistory.sumOf { it.amount }
            round2(fromHistory.coerceIn(0.0, grandTotal.coerceAtLeast(0.0)))
        }

    val effectiveRemainingAmount: Double
        get() = if (isPaid) {
            0.0
        } else {
            round2((grandTotal - effectivePaidAmount).coerceAtLeast(0.0))
        }

    val hasPartialPayment: Boolean
        get() = !isPaid && effectivePaidAmount > 0.01 && effectiveRemainingAmount > 0.01
}

data class DraftLineItem(
    val key: String = UUID.randomUUID().toString(),
    val name: String = "",
    val quantityText: String = "1",
    val unit: String = "pcs",
    val rateText: String = ""
) {
    val quantity: Double
        get() = quantityText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val rate: Double
        get() = rateText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val amount: Double
        get() = round2(quantity * rate)

    fun toInvoiceItem(): InvoiceItem = InvoiceItem(
        name = name.trim().ifBlank { "Item" }.take(80),
        quantity = quantity,
        unit = unit.trim().ifBlank { "pcs" }.take(16),
        rate = rate,
        amount = amount
    )
}

data class BillDraft(
    val customerName: String = "",
    val customerPhone: String = "",
    val billType: BillType = BillType.ESTIMATE,
    val items: List<DraftLineItem> = listOf(DraftLineItem()),
    val gstPercent: Int = 0,
    val discountText: String = "",
    val notes: String = ""
) {
    val subtotal: Double
        get() = round2(items.sumOf { it.amount })

    val discountAmount: Double
        get() = round2((discountText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, subtotal))

    val taxableAmount: Double
        get() = round2(max(0.0, subtotal - discountAmount))

    val effectiveGstPercent: Int
        get() = if (gstPercent in listOf(0, 5, 12, 18)) gstPercent else 0

    val gstAmount: Double
        get() = round2(taxableAmount * effectiveGstPercent / 100.0)

    val grandTotal: Double
        get() = round2(max(0.0, taxableAmount + gstAmount))

    val hasValidItems: Boolean
        get() = items.any { it.name.isNotBlank() && it.amount > 0.0 }
}

fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0

val COMMON_UNITS = listOf("pcs", "meter", "kg", "gram", "liter", "box", "set", "dozen", "hours", "service")
val GST_SLABS = listOf(0, 5, 12, 18)
