package com.example.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.localization.HipStrings
import com.example.data.model.BillType
import com.example.data.model.Invoice
import com.example.data.model.PdfFormat
import com.example.data.model.UserProfile
import com.example.data.model.WhatsAppAppPreference
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object UpiQrUtils {

    fun buildDynamicUpiUri(
        upiId: String,
        shopName: String,
        amount: Double,
        billNumber: String
    ): String {
        val cleanUpi = upiId.trim()
        if (cleanUpi.isBlank() || !cleanUpi.contains("@")) return ""
        // Keep pn & tn free of spaces/%20 so WhatsApp and every OEM UPI parser keeps the link unbroken
        val safeShop = shopName.trim()
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .ifBlank { "Shop" }
            .take(28)
        val safeBill = billNumber.trim()
            .replace(Regex("[^a-zA-Z0-9_-]"), "")
            .ifBlank { "BILL" }
            .take(24)
        val amountStr = IndianCurrencyFormatter.formatInrExactDecimals(amount)
        return "upi://pay?pa=$cleanUpi&pn=$safeShop&am=$amountStr&cu=INR&tn=Bill-$safeBill"
    }

    fun buildProUpiUri(
        upiId: String,
        appName: String = "HIP",
        amount: Double = 99.0
    ): String {
        val cleanUpi = upiId.trim()
        if (cleanUpi.isBlank() || !cleanUpi.contains("@")) return ""
        val safeAppName = appName.trim().ifBlank { "HIP" }
        val encodedName = URLEncoder.encode(safeAppName, "UTF-8").replace("+", "%20")
        val encodedNote = URLEncoder.encode("$safeAppName Pro Plan", "UTF-8").replace("+", "%20")
        val amountStr = IndianCurrencyFormatter.formatInrExactDecimals(amount)
        return "upi://pay?pa=$cleanUpi&pn=$encodedName&am=$amountStr&cu=INR&tn=$encodedNote"
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        if (content.isBlank()) return null
        return try {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val pixels = IntArray(sizePx * sizePx)
            val darkColor = Color.parseColor("#0F172A")
            val lightColor = Color.WHITE
            for (y in 0 until sizePx) {
                val offset = y * sizePx
                for (x in 0 until sizePx) {
                    pixels[offset + x] = if (matrix[x, y]) darkColor else lightColor
                }
            }
            Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Builds an Intent that directly opens an installed UPI app (PhonePe, GPay, Paytm, BHIM, etc.)
     * to pay the exact amount to the configured UPI ID. Intended to be launched via
     * ActivityResultContracts.StartActivityForResult() so UPI apps do not reject NEW_TASK flags.
     */
    fun buildUpiPaymentIntent(
        context: Context,
        upiUri: String,
        chooserTitle: String = "Pay via UPI App"
    ): Intent? {
        if (upiUri.isBlank()) return null
        val baseIntent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri)).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
        }
        val pm = context.packageManager
        val resolved = pm.queryIntentActivities(baseIntent, PackageManager.MATCH_DEFAULT_ONLY)
        return when {
            resolved.size == 1 -> {
                val info = resolved[0].activityInfo
                Intent(baseIntent).setClassName(info.packageName, info.name)
            }
            resolved.size > 1 -> Intent.createChooser(baseIntent, chooserTitle)
            baseIntent.resolveActivity(pm) != null -> Intent.createChooser(baseIntent, chooserTitle)
            else -> null
        }
    }

    /**
     * Parses the standard NPCI UPI intent response returned by Indian UPI apps.
     */
    fun isUpiPaymentSuccess(data: Intent?): Boolean {
        if (data == null) return false
        val directStatus = data.getStringExtra("Status").orEmpty()
        if (directStatus.equals("SUCCESS", ignoreCase = true)) return true
        val response = data.getStringExtra("response").orEmpty()
        if (response.isBlank()) return false
        val params = response.split("&").associate { pair ->
            val parts = pair.split("=", limit = 2)
            parts[0].lowercase(Locale.US) to parts.getOrElse(1) { "" }
        }
        val status = params["status"].orEmpty()
        return status.equals("success", ignoreCase = true) ||
            status.equals("submitted", ignoreCase = true)
    }

    fun launchUpiPaymentIntent(
        context: Context,
        upiUri: String,
        chooserTitle: String = "Pay via UPI App"
    ): Boolean {
        val intent = buildUpiPaymentIntent(context, upiUri, chooserTitle) ?: return false
        return try {
            if (context !is android.app.Activity) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}

object InvoiceShareUtils {

    const val PKG_WHATSAPP = "com.whatsapp"
    const val PKG_WHATSAPP_BUSINESS = "com.whatsapp.w4b"

    data class InstalledWhatsAppApps(
        val hasWhatsApp: Boolean,
        val hasWhatsAppBusiness: Boolean
    ) {
        val hasBoth: Boolean get() = hasWhatsApp && hasWhatsAppBusiness
        val hasAny: Boolean get() = hasWhatsApp || hasWhatsAppBusiness
    }

    fun detectInstalledWhatsAppApps(context: Context): InstalledWhatsAppApps {
        val pm = context.packageManager
        fun isInstalled(pkg: String): Boolean = try {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(pkg, 0)
            true
        } catch (_: Exception) {
            false
        }
        return InstalledWhatsAppApps(
            hasWhatsApp = isInstalled(PKG_WHATSAPP),
            hasWhatsAppBusiness = isInstalled(PKG_WHATSAPP_BUSINESS)
        )
    }

    private fun grantUriPermissionForWhatsAppApps(context: Context, uri: Uri) {
        listOf(PKG_WHATSAPP, PKG_WHATSAPP_BUSINESS).forEach { pkg ->
            runCatching {
                context.grantUriPermission(pkg, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    /**
     * Launches a WhatsApp Intent targeting the exact WhatsApp app linked to the shop's mobile
     * number (WhatsApp vs WhatsApp Business). When preference is ASK and both apps are installed,
     * displays a clean WhatsApp-only chooser labeled with the shop number so the user never sends
     * from the wrong personal number.
     */
    private fun launchTargetedWhatsAppIntent(
        context: Context,
        baseIntent: Intent,
        profile: UserProfile?,
        chooserLabel: String
    ): Boolean {
        val installed = detectInstalledWhatsAppApps(context)
        val pref = profile?.effectiveWhatsAppApp ?: WhatsAppAppPreference.ASK
        val shopMobile = profile?.mobile?.trim().orEmpty()
        val titledChooser = if (shopMobile.isNotBlank()) {
            "$chooserLabel ($shopMobile)"
        } else {
            chooserLabel
        }

        fun tryStartForPackage(pkg: String): Boolean = try {
            context.startActivity(Intent(baseIntent).setPackage(pkg))
            true
        } catch (_: Exception) {
            false
        }

        when (pref) {
            WhatsAppAppPreference.WHATSAPP -> {
                if (tryStartForPackage(PKG_WHATSAPP)) return true
                if (installed.hasWhatsAppBusiness && tryStartForPackage(PKG_WHATSAPP_BUSINESS)) return true
            }
            WhatsAppAppPreference.WHATSAPP_BUSINESS -> {
                if (tryStartForPackage(PKG_WHATSAPP_BUSINESS)) return true
                if (installed.hasWhatsApp && tryStartForPackage(PKG_WHATSAPP)) return true
            }
            WhatsAppAppPreference.ASK -> {
                when {
                    installed.hasBoth -> {
                        // Focused chooser showing ONLY WhatsApp Business & WhatsApp (plus Dual App clones)
                        try {
                            val primaryBiz = Intent(baseIntent).setPackage(PKG_WHATSAPP_BUSINESS)
                            val secondaryWa = Intent(baseIntent).setPackage(PKG_WHATSAPP)
                            val chooser = Intent.createChooser(primaryBiz, titledChooser).apply {
                                putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(secondaryWa))
                            }
                            context.startActivity(chooser)
                            return true
                        } catch (_: Exception) {
                            // Fall through to standard chooser
                        }
                    }
                    installed.hasWhatsAppBusiness -> {
                        if (tryStartForPackage(PKG_WHATSAPP_BUSINESS)) return true
                    }
                    installed.hasWhatsApp -> {
                        if (tryStartForPackage(PKG_WHATSAPP)) return true
                    }
                }
            }
        }

        // If package visibility didn't report installed state, still try preferred order before system chooser
        if (pref == WhatsAppAppPreference.WHATSAPP_BUSINESS) {
            if (tryStartForPackage(PKG_WHATSAPP_BUSINESS)) return true
            if (tryStartForPackage(PKG_WHATSAPP)) return true
        } else if (pref == WhatsAppAppPreference.WHATSAPP) {
            if (tryStartForPackage(PKG_WHATSAPP)) return true
            if (tryStartForPackage(PKG_WHATSAPP_BUSINESS)) return true
        }

        return try {
            context.startActivity(Intent.createChooser(baseIntent, titledChooser))
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun launchDirectWhatsAppTextToPhone(
        context: Context,
        cleanWaDigits: String,
        message: String,
        profile: UserProfile?,
        chooserLabel: String
    ): Boolean {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val viewIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://api.whatsapp.com/send?phone=$cleanWaDigits&text=$encoded")
        )
        val installed = detectInstalledWhatsAppApps(context)
        val pref = profile?.effectiveWhatsAppApp ?: WhatsAppAppPreference.ASK
        val shopMobile = profile?.mobile?.trim().orEmpty()
        val titledChooser = if (shopMobile.isNotBlank()) {
            "$chooserLabel ($shopMobile)"
        } else {
            chooserLabel
        }

        fun tryViewForPackage(pkg: String): Boolean = try {
            context.startActivity(Intent(viewIntent).setPackage(pkg))
            true
        } catch (_: Exception) {
            false
        }

        when (pref) {
            WhatsAppAppPreference.WHATSAPP -> {
                if (tryViewForPackage(PKG_WHATSAPP)) return true
                if (installed.hasWhatsAppBusiness && tryViewForPackage(PKG_WHATSAPP_BUSINESS)) return true
            }
            WhatsAppAppPreference.WHATSAPP_BUSINESS -> {
                if (tryViewForPackage(PKG_WHATSAPP_BUSINESS)) return true
                if (installed.hasWhatsApp && tryViewForPackage(PKG_WHATSAPP)) return true
            }
            WhatsAppAppPreference.ASK -> {
                when {
                    installed.hasBoth -> {
                        try {
                            val primaryBiz = Intent(viewIntent).setPackage(PKG_WHATSAPP_BUSINESS)
                            val secondaryWa = Intent(viewIntent).setPackage(PKG_WHATSAPP)
                            val chooser = Intent.createChooser(primaryBiz, titledChooser).apply {
                                putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(secondaryWa))
                            }
                            context.startActivity(chooser)
                            return true
                        } catch (_: Exception) {
                            // Fall through
                        }
                    }
                    installed.hasWhatsAppBusiness -> {
                        if (tryViewForPackage(PKG_WHATSAPP_BUSINESS)) return true
                    }
                    installed.hasWhatsApp -> {
                        if (tryViewForPackage(PKG_WHATSAPP)) return true
                    }
                }
            }
        }

        // Fallback to ACTION_SEND with jid so package targeting works even on older WhatsApp builds
        val sendFallback = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            putExtra("jid", "${cleanWaDigits}@s.whatsapp.net")
        }
        return launchTargetedWhatsAppIntent(context, sendFallback, profile, chooserLabel)
    }

    fun resolveShopName(invoice: Invoice, profile: UserProfile?): String {
        return profile?.shopName?.trim()?.takeIf { it.isNotBlank() }
            ?: invoice.shopName.trim().takeIf {
                it.isNotBlank() && !it.equals("HIP Shop", ignoreCase = true)
            }
            ?: profile?.ownerName?.trim()?.takeIf { it.isNotBlank() }
            ?: "My Shop"
    }

    private fun sanitizeFilePrefix(value: String, fallback: String): String {
        val cleaned = value.trim()
            .replace(Regex("[^\\p{L}\\p{N}_-]+"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .take(32)
        return cleaned.ifBlank { fallback }
    }

    fun buildWhatsAppMessage(
        invoice: Invoice,
        profile: UserProfile?,
        strings: HipStrings
    ): String {
        val shopName = resolveShopName(invoice, profile)
        val header = if (BillType.fromCode(invoice.billType) == BillType.TAX_INVOICE) {
            strings.taxInvoiceHeader
        } else {
            strings.estimateHeader
        }
        val sb = StringBuilder()
        sb.append("*$shopName*\n")
        if (!profile?.mobile.isNullOrBlank()) {
            sb.append("Ph: ${profile?.mobile}\n")
        }
        sb.append("━━━━━━━━━━━━━━━\n")
        sb.append("*$header*\n")
        sb.append("${strings.waBillNo}: ${invoice.billNumber}\n")
        sb.append("${strings.dateLabel}: ${invoice.dateKey}\n")
        sb.append("${strings.waCustomer}: ${invoice.customerName}\n")
        if (invoice.customerPhone.isNotBlank()) {
            sb.append("Ph: ${invoice.customerPhone}\n")
        }
        sb.append("━━━━━━━━━━━━━━━\n")
        sb.append("*${strings.waItems}:*\n")
        invoice.items.forEachIndexed { index, item ->
            val qtyStr = if (item.quantity % 1.0 == 0.0) item.quantity.toLong().toString() else item.quantity.toString()
            sb.append(
                "${index + 1}. ${item.name} ($qtyStr ${item.unit} × ${IndianCurrencyFormatter.formatInr(item.rate)}) = *${IndianCurrencyFormatter.formatInr(item.amount)}*\n"
            )
        }
        sb.append("━━━━━━━━━━━━━━━\n")
        sb.append("${strings.subtotalLabel}: ${IndianCurrencyFormatter.formatInr(invoice.subtotal)}\n")
        if (invoice.discountAmount > 0.0) {
            sb.append("${strings.discountLabel}: -${IndianCurrencyFormatter.formatInr(invoice.discountAmount)}\n")
        }
        if (invoice.gstPercent > 0) {
            sb.append("GST (${invoice.gstPercent}%): ${IndianCurrencyFormatter.formatInr(invoice.gstAmount)}\n")
        }
        sb.append("*${strings.waTotalPayable}: ${IndianCurrencyFormatter.formatInr(invoice.grandTotal)}*\n")
        val effectiveUpiId = invoice.shopUpiId.trim().takeIf { it.contains("@") }
            ?: profile?.upiId?.trim().takeIf { it?.contains("@") == true }.orEmpty()
        val isPaid = invoice.isPaid
        if (isPaid) {
            sb.append("\n✅ *${strings.statusPaid}*\n")
        } else {
            if (invoice.hasPartialPayment) {
                sb.append("${strings.paidAmountLabel}: ${IndianCurrencyFormatter.formatInr(invoice.effectivePaidAmount)}\n")
                sb.append("*${strings.remainingBalanceLabel}: ${IndianCurrencyFormatter.formatInr(invoice.effectiveRemainingAmount)}*\n")
            }
            if (effectiveUpiId.isNotBlank() || invoice.upiUri.isNotBlank()) {
                sb.append("\n*${strings.waPayWithUpi}:*\n")
                sb.append("${strings.waScanQrHint}\n")
            }
        }
        sb.append("\n_${strings.waFooter} • ${shopName}_")
        return sb.toString()
    }

    /**
     * Opens WhatsApp directly (com.whatsapp -> com.whatsapp.w4b) with ONLY the exact-amount UPI QR Code
     * image attached + clean itemized bill summary caption (no raw UPI link text).
     */
    fun shareInvoiceOnWhatsApp(
        context: Context,
        invoice: Invoice,
        profile: UserProfile?,
        strings: HipStrings
    ) {
        val text = buildWhatsAppMessage(invoice, profile, strings)
        val shopName = resolveShopName(invoice, profile)
        val effectiveUpiId = invoice.shopUpiId.trim().takeIf { it.contains("@") }
            ?: profile?.upiId?.trim().takeIf { it?.contains("@") == true }.orEmpty()
        val isPaid = invoice.isPaid
        val qrAmount = if (isPaid) 0.0 else invoice.effectiveRemainingAmount
        val freshUpiUri = if (effectiveUpiId.contains("@") && !isPaid && qrAmount > 0.0) {
            UpiQrUtils.buildDynamicUpiUri(
                upiId = effectiveUpiId,
                shopName = shopName,
                amount = qrAmount,
                billNumber = invoice.billNumber
            )
        } else if (effectiveUpiId.contains("@") && isPaid) {
            UpiQrUtils.buildDynamicUpiUri(
                upiId = effectiveUpiId,
                shopName = shopName,
                amount = invoice.grandTotal,
                billNumber = invoice.billNumber
            )
        } else {
            invoice.upiUri
        }

        val qrFile = if (freshUpiUri.isNotBlank()) {
            runCatching {
                generateWhatsAppQrCardPng(
                    context = context,
                    invoice = invoice,
                    shopName = shopName,
                    upiUri = freshUpiUri,
                    isPaid = isPaid,
                    strings = strings
                )
            }.getOrNull()
        } else {
            null
        }

        if (qrFile == null || !qrFile.exists()) {
            val cleanWaDigits = normalizeIndianWhatsAppDigits(invoice.customerPhone)
            if (cleanWaDigits.isNotBlank()) {
                launchDirectWhatsAppTextToPhone(
                    context = context,
                    cleanWaDigits = cleanWaDigits,
                    message = text,
                    profile = profile,
                    chooserLabel = strings.shareWhatsappBtn
                )
            } else {
                shareOnWhatsApp(context, text, profile, strings.shareWhatsappBtn)
            }
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            qrFile
        )
        grantUriPermissionForWhatsAppApps(context, uri)
        val imageIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            clipData = ClipData.newRawUri("$shopName Payment QR", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val cleanWaDigits = normalizeIndianWhatsAppDigits(invoice.customerPhone)
        if (cleanWaDigits.isNotBlank()) {
            imageIntent.putExtra("jid", "${cleanWaDigits}@s.whatsapp.net")
        }

        launchTargetedWhatsAppIntent(
            context = context,
            baseIntent = imageIntent,
            profile = profile,
            chooserLabel = strings.shareWhatsappBtn
        )
    }

    fun daysSinceDateKey(dateKey: String): Int {
        if (dateKey.isBlank()) return 0
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val billDate = sdf.parse(dateKey.trim()) ?: return 0
            val todayDate = sdf.parse(todayIso()) ?: Date()
            val diffMs = todayDate.time - billDate.time
            (diffMs / 86_400_000L).toInt().coerceAtLeast(0)
        } catch (_: Exception) {
            0
        }
    }

    fun daysSinceReminderAnchor(invoice: Invoice): Int {
        val anchor = invoice.lastReminderDateKey.trim().ifBlank { invoice.dateKey.trim() }
        return daysSinceDateKey(anchor)
    }

    fun isReminderDue(invoice: Invoice, reminderIntervalDays: Int): Boolean {
        val isPaid = com.example.data.model.PaymentStatus.fromCode(invoice.paymentStatus) ==
            com.example.data.model.PaymentStatus.PAID
        if (isPaid) return false
        val interval = reminderIntervalDays.coerceIn(1, 3650)
        return daysSinceReminderAnchor(invoice) >= interval
    }

    fun wasRemindedToday(invoice: Invoice): Boolean =
        invoice.lastReminderDateKey.trim() == todayIso()

    private fun normalizeIndianWhatsAppDigits(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.length == 12 && digits.startsWith("91") -> digits
            digits.length in 11..15 -> digits
            else -> ""
        }
    }

    fun buildPendingReminderMessage(
        invoice: Invoice,
        profile: UserProfile?,
        strings: HipStrings,
        includeQrHint: Boolean
    ): String {
        val shopName = resolveShopName(invoice, profile)
        val pendingAmt = if (invoice.isPaid) 0.0 else invoice.effectiveRemainingAmount
        val amountFormatted = IndianCurrencyFormatter.formatInr(pendingAmt)
        val dateText = invoice.dateKey.ifBlank { todayIso() }
        val sb = StringBuilder()
        sb.append("*$shopName* — ${strings.reminderHeader}\n")
        if (!profile?.mobile.isNullOrBlank()) {
            sb.append("Ph: ${profile?.mobile}\n")
        }
        sb.append("━━━━━━━━━━━━━━━\n")
        sb.append(String.format(strings.reminderGreeting, invoice.customerName.ifBlank { "Customer" }))
        sb.append("\n\n")
        sb.append(
            String.format(
                strings.reminderBodyLine,
                amountFormatted,
                invoice.billNumber,
                dateText,
                shopName
            )
        )
        if (invoice.hasPartialPayment) {
            sb.append("\n(${strings.grandTotalLabel}: ${IndianCurrencyFormatter.formatInr(invoice.grandTotal)} • ${strings.paidAmountLabel}: ${IndianCurrencyFormatter.formatInr(invoice.effectivePaidAmount)})")
        }
        sb.append("\n")
        if (includeQrHint) {
            sb.append("\n${strings.reminderScanQrLine}\n")
        }
        sb.append("\n_${strings.waFooter} • ${shopName}_")
        return sb.toString()
    }

    /**
     * Sends a Pending Payment Reminder on WhatsApp with the exact-amount UPI QR Code PNG attached
     * (no raw UPI link text). Pre-targets the customer's phone when available.
     */
    fun sendPendingReminderViaWhatsApp(
        context: Context,
        invoice: Invoice,
        profile: UserProfile?,
        strings: HipStrings
    ) {
        val shopName = resolveShopName(invoice, profile)
        val effectiveUpiId = invoice.shopUpiId.trim().takeIf { it.contains("@") }
            ?: profile?.upiId?.trim().takeIf { it?.contains("@") == true }.orEmpty()
        val reminderAmount = invoice.effectiveRemainingAmount.coerceAtLeast(0.0)
        val freshUpiUri = if (effectiveUpiId.contains("@") && reminderAmount > 0.0) {
            UpiQrUtils.buildDynamicUpiUri(
                upiId = effectiveUpiId,
                shopName = shopName,
                amount = reminderAmount,
                billNumber = invoice.billNumber
            )
        } else {
            invoice.upiUri
        }
        val qrFile = if (freshUpiUri.isNotBlank()) {
            runCatching {
                generateWhatsAppQrCardPng(
                    context = context,
                    invoice = invoice,
                    shopName = shopName,
                    upiUri = freshUpiUri,
                    isPaid = false,
                    strings = strings
                )
            }.getOrNull()
        } else {
            null
        }

        val reminderText = buildPendingReminderMessage(
            invoice = invoice,
            profile = profile,
            strings = strings,
            includeQrHint = qrFile != null && qrFile.exists()
        )
        val cleanWaDigits = normalizeIndianWhatsAppDigits(invoice.customerPhone)

        if (qrFile == null || !qrFile.exists()) {
            if (cleanWaDigits.isNotBlank()) {
                launchDirectWhatsAppTextToPhone(
                    context = context,
                    cleanWaDigits = cleanWaDigits,
                    message = reminderText,
                    profile = profile,
                    chooserLabel = strings.sendWhatsappReminderBtn
                )
                return
            }
            shareOnWhatsApp(context, reminderText, profile, strings.sendWhatsappReminderBtn)
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            qrFile
        )
        grantUriPermissionForWhatsAppApps(context, uri)
        val imageIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, reminderText)
            if (cleanWaDigits.isNotBlank()) {
                putExtra("jid", "${cleanWaDigits}@s.whatsapp.net")
            }
            clipData = ClipData.newRawUri("$shopName Payment Reminder QR", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        launchTargetedWhatsAppIntent(
            context = context,
            baseIntent = imageIntent,
            profile = profile,
            chooserLabel = strings.sendWhatsappReminderBtn
        )
    }

    /**
     * Opens the device's default SMS / Text Messaging app pre-filled with the customer's phone
     * number (if present) and a polite pending payment reminder message from the shop.
     */
    fun sendPendingReminderViaSms(
        context: Context,
        invoice: Invoice,
        profile: UserProfile?,
        strings: HipStrings
    ): Boolean {
        val message = buildPendingReminderMessage(
            invoice = invoice,
            profile = profile,
            strings = strings,
            includeQrHint = false
        ).replace("*", "").replace("_", "")
        val cleanPhone = invoice.customerPhone.filter { it.isDigit() || it == '+' }
        val smsUri = Uri.parse("smsto:$cleanPhone")
        val smsIntent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
            putExtra("sms_body", message)
        }
        return try {
            context.startActivity(smsIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun buildOwnerDueSummaryMessage(
        dueInvoices: List<Invoice>,
        profile: UserProfile?,
        strings: HipStrings
    ): String {
        val shopName = profile?.shopName?.trim()?.takeIf { it.isNotBlank() }
            ?: profile?.ownerName?.trim()?.takeIf { it.isNotBlank() }
            ?: "My Shop"
        val totalDue = dueInvoices.sumOf { it.effectiveRemainingAmount }
        val sb = StringBuilder()
        sb.append("*$shopName* — ${strings.ownerSummaryHeader}\n")
        sb.append("━━━━━━━━━━━━━━━\n")
        dueInvoices.forEachIndexed { idx, inv ->
            val days = daysSinceDateKey(inv.dateKey)
            val amt = IndianCurrencyFormatter.formatInr(inv.effectiveRemainingAmount)
            val phonePart = if (inv.customerPhone.isNotBlank()) " (${inv.customerPhone})" else ""
            sb.append("${idx + 1}. *${inv.customerName}*$phonePart — *$amt*\n")
            sb.append("   ${inv.billNumber} • ${inv.dateKey} (${days}d)\n")
        }
        sb.append("━━━━━━━━━━━━━━━\n")
        sb.append("*${String.format(strings.ownerSummaryTotalLine, IndianCurrencyFormatter.formatInr(totalDue), dueInvoices.size)}*")
        return sb.toString()
    }

    /**
     * Sends a complete pending-payment due summary directly to the Shop Owner's own WhatsApp
     * (using profile.mobile when available, or opens WhatsApp picker).
     */
    fun sendOwnerDueSummaryViaWhatsApp(
        context: Context,
        dueInvoices: List<Invoice>,
        profile: UserProfile?,
        strings: HipStrings
    ) {
        if (dueInvoices.isEmpty()) return
        val message = buildOwnerDueSummaryMessage(dueInvoices, profile, strings)
        val ownerDigits = normalizeIndianWhatsAppDigits(profile?.mobile.orEmpty())
        if (ownerDigits.isNotBlank()) {
            launchDirectWhatsAppTextToPhone(
                context = context,
                cleanWaDigits = ownerDigits,
                message = message,
                profile = profile,
                chooserLabel = strings.sendOwnerSummaryBtn
            )
            return
        }
        shareOnWhatsApp(context, message, profile, strings.sendOwnerSummaryBtn)
    }

    /**
     * Opens the default SMS app pre-filled with the Shop Owner's mobile number (if set)
     * and the complete pending-payment summary.
     */
    fun sendOwnerDueSummaryViaSms(
        context: Context,
        dueInvoices: List<Invoice>,
        profile: UserProfile?,
        strings: HipStrings
    ): Boolean {
        if (dueInvoices.isEmpty()) return false
        val message = buildOwnerDueSummaryMessage(dueInvoices, profile, strings)
            .replace("*", "")
            .replace("_", "")
        val ownerPhone = profile?.mobile.orEmpty().filter { it.isDigit() || it == '+' }
        val smsUri = Uri.parse("smsto:$ownerPhone")
        val smsIntent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
            putExtra("sms_body", message)
        }
        return try {
            context.startActivity(smsIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun buildCustomerStatementMessage(
        customerName: String,
        invoices: List<Invoice>,
        profile: UserProfile?,
        strings: HipStrings
    ): String {
        val shopName = profile?.shopName?.trim()?.takeIf { it.isNotBlank() }
            ?: profile?.ownerName?.trim()?.takeIf { it.isNotBlank() }
            ?: "My Shop"
        val totalBilled = invoices.sumOf { it.grandTotal }
        val totalPaid = invoices.sumOf { it.effectivePaidAmount }
        val totalPending = invoices.sumOf { it.effectiveRemainingAmount }
        val pendingBills = invoices.filter { !it.isPaid && it.effectiveRemainingAmount > 0.01 }

        val sb = StringBuilder()
        sb.append("*$shopName* — ${strings.statementHeader}\n")
        if (!profile?.mobile.isNullOrBlank()) {
            sb.append("Ph: ${profile?.mobile}\n")
        }
        sb.append("━━━━━━━━━━━━━━━\n")
        sb.append("${strings.waCustomer}: *$customerName*\n")
        sb.append("${strings.totalBillsLabel}: ${invoices.size}\n")
        sb.append("${strings.statementTotalBilled}: ${IndianCurrencyFormatter.formatInr(totalBilled)}\n")
        sb.append("${strings.paidAmountLabel}: ${IndianCurrencyFormatter.formatInr(totalPaid)}\n")
        sb.append("*${strings.remainingBalanceLabel}: ${IndianCurrencyFormatter.formatInr(totalPending)}*\n")

        if (pendingBills.isNotEmpty()) {
            sb.append("━━━━━━━━━━━━━━━\n")
            sb.append("*${strings.unpaidBillsLabel}:*\n")
            pendingBills.take(15).forEachIndexed { idx, inv ->
                val rem = IndianCurrencyFormatter.formatInr(inv.effectiveRemainingAmount)
                val paidNote = if (inv.hasPartialPayment) {
                    " (${strings.paidAmountLabel}: ${IndianCurrencyFormatter.formatInr(inv.effectivePaidAmount)})"
                } else ""
                sb.append("${idx + 1}. ${inv.billNumber} (${inv.dateKey}) — *$rem*$paidNote\n")
            }
        }
        val upiId = profile?.upiId?.trim().orEmpty()
        if (totalPending > 0.01 && upiId.contains("@")) {
            sb.append("\nUPI ID: $upiId\n")
        }
        sb.append("\n_${strings.waFooter} • ${shopName}_")
        return sb.toString()
    }

    fun sendCustomerStatementViaWhatsApp(
        context: Context,
        customerName: String,
        customerPhone: String,
        invoices: List<Invoice>,
        profile: UserProfile?,
        strings: HipStrings
    ) {
        val message = buildCustomerStatementMessage(customerName, invoices, profile, strings)
        val cleanDigits = normalizeIndianWhatsAppDigits(customerPhone)
        if (cleanDigits.isNotBlank()) {
            launchDirectWhatsAppTextToPhone(
                context = context,
                cleanWaDigits = cleanDigits,
                message = message,
                profile = profile,
                chooserLabel = strings.sendFullStatementBtn
            )
            return
        }
        shareOnWhatsApp(context, message, profile, strings.sendFullStatementBtn)
    }

    fun sendCustomerStatementViaSms(
        context: Context,
        customerName: String,
        customerPhone: String,
        invoices: List<Invoice>,
        profile: UserProfile?,
        strings: HipStrings
    ): Boolean {
        val message = buildCustomerStatementMessage(customerName, invoices, profile, strings)
            .replace("*", "")
            .replace("_", "")
        val cleanPhone = customerPhone.filter { it.isDigit() || it == '+' }
        val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$cleanPhone")).apply {
            putExtra("sms_body", message)
        }
        return try {
            context.startActivity(smsIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun generateWhatsAppQrCardPng(
        context: Context,
        invoice: Invoice,
        shopName: String,
        upiUri: String,
        isPaid: Boolean,
        strings: HipStrings
    ): File? {
        val qrBitmap = UpiQrUtils.generateQrBitmap(upiUri, 640) ?: return null
        val width = 1080
        val height = 1280
        val cardBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(cardBitmap)

        val royalBlue = Color.parseColor("#1E3A8A")
        val emerald = Color.parseColor("#059669")
        val emeraldSoft = Color.parseColor("#ECFDF5")
        val ink = Color.parseColor("#0F172A")
        val muted = Color.parseColor("#475569")
        val border = Color.parseColor("#CBD5E1")

        canvas.drawColor(Color.WHITE)

        // Royal Blue Top Shop Header
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = royalBlue }
        canvas.drawRect(0f, 0f, width.toFloat(), 216f, headerPaint)

        val cx = width / 2f
        val shopPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 50f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(shopName.take(28), cx, 102f, shopPaint)
        canvas.drawText("${invoice.billNumber}  •  ${invoice.dateKey}", cx, 158f, subHeaderPaint)

        // Exact Amount Banner
        val bannerRect = RectF(72f, 250f, width - 72f, 412f)
        val bannerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = emeraldSoft }
        val bannerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(bannerRect, 26f, 26f, bannerBg)
        canvas.drawRoundRect(bannerRect, 26f, 26f, bannerStroke)

        val customerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            textSize = 62f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val displayAmount = if (!isPaid && invoice.hasPartialPayment) {
            invoice.effectiveRemainingAmount
        } else {
            invoice.grandTotal
        }
        val subtitleLabel = if (!isPaid && invoice.hasPartialPayment) {
            "${strings.remainingBalanceLabel}: ${invoice.customerName.take(22)}"
        } else {
            "${strings.billedToLabel}: ${invoice.customerName.take(26)}"
        }
        canvas.drawText(subtitleLabel, cx, 308f, customerPaint)
        canvas.drawText(IndianCurrencyFormatter.formatInr(displayAmount), cx, 386f, totalPaint)

        // Large High-Contrast Exact-Amount QR Code
        val qrFrame = RectF(190f, 452f, 890f, 1152f)
        val frameStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isPaid) emerald else border
            style = Paint.Style.STROKE
            strokeWidth = if (isPaid) 5f else 3f
        }
        canvas.drawRoundRect(qrFrame, 32f, 32f, frameStroke)

        val qrDest = Rect(220, 482, 860, 1122)
        canvas.drawBitmap(qrBitmap, null, qrDest, null)
        qrBitmap.recycle()

        if (isPaid) {
            drawPaidStampOverQr(canvas, qrDest, strings.statusPaid)
        }

        // Bottom Scan Hint
        val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val footerText = if (isPaid) {
            "${strings.statusPaid}  •  ${shopName.take(24)}"
        } else {
            "Scan & Pay to ${shopName.take(26)}"
        }
        canvas.drawText(footerText, cx, 1218f, hintPaint)

        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeShop = sanitizeFilePrefix(shopName, "Shop")
        val safeBillNo = invoice.billNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(dir, "${safeShop}_${safeBillNo}_qr.png")
        FileOutputStream(file).use { out ->
            cardBitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        cardBitmap.recycle()
        return file
    }

    fun shareOnWhatsApp(
        context: Context,
        text: String,
        profile: UserProfile? = null,
        chooserLabel: String = "Share on WhatsApp"
    ) {
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        if (launchTargetedWhatsAppIntent(context, textIntent, profile, chooserLabel)) {
            return
        }

        // Direct WhatsApp universal link fallback (handles OEM package-visibility quirks)
        try {
            val encodedText = URLEncoder.encode(text, "UTF-8")
            val waUrlIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://api.whatsapp.com/send?text=$encodedText")
            )
            context.startActivity(waUrlIntent)
            return
        } catch (_: Exception) {
            // Final fallback to system share sheet if WhatsApp is not installed at all
        }

        val fallback = Intent.createChooser(textIntent, chooserLabel)
        context.startActivity(fallback)
    }

    fun generateAndSharePdf(
        context: Context,
        invoice: Invoice,
        profile: UserProfile?,
        format: PdfFormat,
        strings: HipStrings
    ): Result<File> {
        return try {
            val shopName = resolveShopName(invoice, profile)
            val file = generateInvoicePdfFile(context, invoice, profile, format, strings)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$shopName - ${invoice.billNumber}")
                putExtra(Intent.EXTRA_TEXT, "$shopName • ${invoice.billNumber} (${invoice.customerName})")
                clipData = ClipData.newRawUri("$shopName ${invoice.billNumber}", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, strings.downloadPdfBtn))
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateInvoicePdfFile(
        context: Context,
        invoice: Invoice,
        profile: UserProfile?,
        format: PdfFormat,
        strings: HipStrings
    ): File {
        val pdfDocument = PdfDocument()
        try {
            if (format == PdfFormat.A4) {
                drawA4Page(pdfDocument, invoice, profile, strings)
            } else {
                drawThermal80mmPage(pdfDocument, invoice, profile, strings)
            }

            val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
            val shopName = resolveShopName(invoice, profile)
            val safeShop = sanitizeFilePrefix(shopName, "Shop")
            val safeBillNo = invoice.billNumber.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val suffix = if (format == PdfFormat.A4) "A4" else "80mm"
            val file = File(dir, "${safeShop}_${safeBillNo}_$suffix.pdf")
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            return file
        } finally {
            pdfDocument.close()
        }
    }

    private fun drawA4Page(
        pdfDocument: PdfDocument,
        invoice: Invoice,
        profile: UserProfile?,
        strings: HipStrings
    ) {
        val pageWidth = 595
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val royalBlue = Color.parseColor("#1E3A8A")
        val emerald = Color.parseColor("#059669")
        val ink = Color.parseColor("#0F172A")
        val muted = Color.parseColor("#475569")
        val border = Color.parseColor("#CBD5E1")

        val headerBg = Paint().apply { color = royalBlue }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 112f, headerBg)

        val shopTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val whiteSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 11f
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        val shopName = resolveShopName(invoice, profile)
        val docHeader = if (BillType.fromCode(invoice.billType) == BillType.TAX_INVOICE) {
            strings.taxInvoiceHeader
        } else {
            strings.estimateHeader
        }

        canvas.drawText(shopName, 36f, 44f, shopTitlePaint)
        canvas.drawText(docHeader, pageWidth - 36f, 42f, badgePaint)

        var subY = 64f
        if (!profile?.address.isNullOrBlank()) {
            canvas.drawText(profile?.address.orEmpty().take(75), 36f, subY, whiteSubPaint)
            subY += 16f
        }
        val contactLine = buildString {
            if (!profile?.mobile.isNullOrBlank()) append("Ph: ${profile?.mobile}   ")
            if (!profile?.gstNumber.isNullOrBlank()) append("GSTIN: ${profile?.gstNumber}")
        }
        if (contactLine.isNotBlank()) {
            canvas.drawText(contactLine, 36f, subY, whiteSubPaint)
        }

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 11f
        }
        val rightBodyPaint = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
        val rightBoldPaint = Paint(valuePaint).apply { textAlign = Paint.Align.RIGHT }

        // Customer & Invoice meta box
        var y = 140f
        canvas.drawText(strings.billedToLabel.uppercase(), 36f, y, labelPaint)
        canvas.drawText(strings.billNoLabel.uppercase(), 360f, y, labelPaint)
        canvas.drawText(strings.dateLabel.uppercase(), 480f, y, labelPaint)
        y += 18f
        canvas.drawText(invoice.customerName, 36f, y, valuePaint)
        canvas.drawText(invoice.billNumber, 360f, y, valuePaint)
        canvas.drawText(invoice.dateKey.ifBlank { todayIso() }, 480f, y, bodyPaint)
        if (invoice.customerPhone.isNotBlank()) {
            y += 14f
            canvas.drawText("Ph: ${invoice.customerPhone}", 36f, y, bodyPaint)
        }

        y += 24f
        val linePaint = Paint().apply {
            color = border
            strokeWidth = 1f
        }
        val tableHeaderBg = Paint().apply { color = Color.parseColor("#F1F5F9") }
        canvas.drawRect(36f, y, pageWidth - 36f, y + 26f, tableHeaderBg)
        canvas.drawText("#", 44f, y + 17f, labelPaint)
        canvas.drawText(strings.itemNameLabel, 72f, y + 17f, labelPaint)
        canvas.drawText(strings.qtyLabel, 340f, y + 17f, labelPaint)
        canvas.drawText(strings.rateLabel, 430f, y + 17f, labelPaint)
        canvas.drawText(strings.amountLabel, pageWidth - 44f, y + 17f, Paint(labelPaint).apply { textAlign = Paint.Align.RIGHT })

        y += 42f
        invoice.items.take(22).forEachIndexed { idx, item ->
            canvas.drawText("${idx + 1}", 44f, y, bodyPaint)
            canvas.drawText(item.name.take(36), 72f, y, bodyPaint)
            val qtyStr = if (item.quantity % 1.0 == 0.0) item.quantity.toLong().toString() else item.quantity.toString()
            canvas.drawText("$qtyStr ${item.unit}", 340f, y, bodyPaint)
            canvas.drawText(IndianCurrencyFormatter.formatInr(item.rate), 430f, y, bodyPaint)
            canvas.drawText(IndianCurrencyFormatter.formatInr(item.amount), pageWidth - 44f, y, rightBodyPaint)
            y += 10f
            canvas.drawLine(36f, y, pageWidth - 36f, y, linePaint)
            y += 18f
        }

        // Totals block on right + Amount in words on left
        y += 10f
        val summaryStartY = y
        val wordsTitle = strings.amountInWordsLabel
        canvas.drawText(wordsTitle, 36f, summaryStartY, labelPaint)
        val wordsPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ink
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }
        val wordsText = IndianNumberToWords.toRupeesWords(invoice.grandTotal)
        drawWrappedText(canvas, wordsText, 36f, summaryStartY + 8f, 270, wordsPaint)

        var sumY = summaryStartY
        canvas.drawText(strings.subtotalLabel, 360f, sumY, bodyPaint)
        canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.subtotal), pageWidth - 44f, sumY, rightBodyPaint)
        sumY += 18f
        if (invoice.discountAmount > 0.0) {
            canvas.drawText(strings.discountLabel, 360f, sumY, bodyPaint)
            canvas.drawText("-${IndianCurrencyFormatter.formatInr(invoice.discountAmount)}", pageWidth - 44f, sumY, rightBodyPaint)
            sumY += 18f
        }
        if (invoice.gstPercent > 0) {
            canvas.drawText("GST (${invoice.gstPercent}%)", 360f, sumY, bodyPaint)
            canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.gstAmount), pageWidth - 44f, sumY, rightBodyPaint)
            sumY += 18f
        }
        sumY += 6f
        val totalBoxPaint = Paint().apply { color = Color.parseColor("#ECFDF5") }
        canvas.drawRect(350f, sumY - 16f, pageWidth - 36f, sumY + 14f, totalBoxPaint)
        val totalTitlePaint = Paint(valuePaint).apply { color = emerald; textSize = 13f }
        val totalValPaint = Paint(rightBoldPaint).apply { color = emerald; textSize = 14f }
        canvas.drawText(strings.grandTotalLabel, 360f, sumY + 4f, totalTitlePaint)
        canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.grandTotal), pageWidth - 44f, sumY + 4f, totalValPaint)

        val isPaid = invoice.isPaid
        if (!isPaid && invoice.effectivePaidAmount > 0.0) {
            sumY += 24f
            canvas.drawText(strings.paidAmountLabel, 360f, sumY, bodyPaint)
            canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.effectivePaidAmount), pageWidth - 44f, sumY, rightBodyPaint)
            sumY += 18f
            val remPaint = Paint(valuePaint).apply { color = Color.parseColor("#B45309"); textSize = 12f }
            val remRightPaint = Paint(rightBoldPaint).apply { color = Color.parseColor("#B45309"); textSize = 12.5f }
            canvas.drawText(strings.remainingBalanceLabel, 360f, sumY, remPaint)
            canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.effectiveRemainingAmount), pageWidth - 44f, sumY, remRightPaint)
        }

        // UPI QR Code block (strictly uses Remaining Balance for pending bills)
        val qrY = maxOf(sumY + 42f, summaryStartY + 80f)
        val effectiveUpiId = invoice.shopUpiId.trim().takeIf { it.contains("@") }
            ?: profile?.upiId?.trim().takeIf { it?.contains("@") == true }.orEmpty()
        val qrAmount = if (isPaid) invoice.grandTotal else invoice.effectiveRemainingAmount
        val effectiveUpiUri = if (effectiveUpiId.contains("@") && qrAmount > 0.0) {
            UpiQrUtils.buildDynamicUpiUri(effectiveUpiId, shopName, qrAmount, invoice.billNumber)
        } else {
            invoice.upiUri
        }
        if (effectiveUpiUri.isNotBlank() && qrY + 140f < pageHeight - 30f) {
            val qrBitmap = UpiQrUtils.generateQrBitmap(effectiveUpiUri, 260)
            if (qrBitmap != null) {
                val dest = Rect(36, qrY.toInt(), 156, (qrY + 120).toInt())
                canvas.drawBitmap(qrBitmap, null, dest, null)
                qrBitmap.recycle()
                if (isPaid) {
                    drawPaidStampOverQr(canvas, dest, strings.statusPaid)
                }
                canvas.drawText(
                    if (isPaid) strings.statusPaid else strings.scanToPayTitle,
                    174f,
                    qrY + 26f,
                    valuePaint
                )
                canvas.drawText("UPI ID: $effectiveUpiId", 174f, qrY + 46f, bodyPaint)
                val qrAmtLabel = if (!isPaid && invoice.hasPartialPayment) strings.remainingBalanceLabel else strings.grandTotalLabel
                canvas.drawText(
                    "$qrAmtLabel: ${IndianCurrencyFormatter.formatInr(qrAmount)}",
                    174f,
                    qrY + 66f,
                    totalTitlePaint
                )
            }
        }

        // Footer (Shop Name only, no app branding)
        canvas.drawText(
            "$shopName • ${strings.waFooter}",
            36f,
            pageHeight - 28f,
            labelPaint
        )

        pdfDocument.finishPage(page)
    }

    private fun drawThermal80mmPage(
        pdfDocument: PdfDocument,
        invoice: Invoice,
        profile: UserProfile?,
        strings: HipStrings
    ) {
        val pageWidth = 226 // ~80mm at 72dpi
        val shopName = resolveShopName(invoice, profile)
        val effectiveUpiId = invoice.shopUpiId.trim().takeIf { it.contains("@") }
            ?: profile?.upiId?.trim().takeIf { it?.contains("@") == true }.orEmpty()
        val isPaidThermal = invoice.isPaid
        val thermalQrAmount = if (isPaidThermal) invoice.grandTotal else invoice.effectiveRemainingAmount
        val effectiveUpiUri = if (effectiveUpiId.contains("@") && thermalQrAmount > 0.0) {
            UpiQrUtils.buildDynamicUpiUri(effectiveUpiId, shopName, thermalQrAmount, invoice.billNumber)
        } else {
            invoice.upiUri
        }
        val partialExtra = if (!isPaidThermal && invoice.effectivePaidAmount > 0.0) 28 else 0
        val qrHeight = if (effectiveUpiUri.isNotBlank()) 136 else 0
        val estimatedHeight = 264 + (invoice.items.size * 28) + qrHeight + partialExtra
        val pageHeight = estimatedHeight.coerceIn(360, 1440)

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val centerBold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val centerSmall = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 8f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.CENTER
        }
        val leftText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 8.5f
            typeface = Typeface.MONOSPACE
        }
        val leftBold = Paint(leftText).apply {
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val rightBold = Paint(leftBold).apply { textAlign = Paint.Align.RIGHT }
        val rightText = Paint(leftText).apply { textAlign = Paint.Align.RIGHT }
        val dashPaint = Paint().apply {
            color = Color.GRAY
            strokeWidth = 0.8f
        }

        var y = 20f
        val cx = pageWidth / 2f
        canvas.drawText(shopName.take(26), cx, y, centerBold)
        y += 12f
        if (!profile?.mobile.isNullOrBlank()) {
            canvas.drawText("Ph: ${profile?.mobile}", cx, y, centerSmall)
            y += 10f
        }
        if (!profile?.gstNumber.isNullOrBlank()) {
            canvas.drawText("GST: ${profile?.gstNumber}", cx, y, centerSmall)
            y += 10f
        }
        val docHeader = if (BillType.fromCode(invoice.billType) == BillType.TAX_INVOICE) {
            strings.taxInvoiceHeader
        } else {
            strings.estimateHeader
        }
        canvas.drawText(docHeader.take(30), cx, y, centerBold)
        y += 8f
        canvas.drawLine(10f, y, pageWidth - 10f, y, dashPaint)
        y += 12f

        canvas.drawText("${strings.billNoLabel}: ${invoice.billNumber}", 10f, y, leftText)
        y += 11f
        canvas.drawText("${strings.dateLabel}: ${invoice.dateKey}", 10f, y, leftText)
        y += 11f
        canvas.drawText("${strings.billedToLabel}: ${invoice.customerName.take(24)}", 10f, y, leftBold)
        if (invoice.customerPhone.isNotBlank()) {
            y += 10f
            canvas.drawText("Ph: ${invoice.customerPhone.take(20)}", 10f, y, leftText)
        }
        y += 8f
        canvas.drawLine(10f, y, pageWidth - 10f, y, dashPaint)
        y += 12f

        invoice.items.forEach { item ->
            canvas.drawText(item.name.take(28), 10f, y, leftBold)
            y += 11f
            val qtyStr = if (item.quantity % 1.0 == 0.0) item.quantity.toLong().toString() else item.quantity.toString()
            canvas.drawText("  $qtyStr ${item.unit} x ${IndianCurrencyFormatter.formatInr(item.rate)}", 10f, y, leftText)
            canvas.drawText(IndianCurrencyFormatter.formatInr(item.amount), pageWidth - 10f, y, rightText)
            y += 13f
        }

        canvas.drawLine(10f, y, pageWidth - 10f, y, dashPaint)
        y += 13f
        canvas.drawText(strings.subtotalLabel, 10f, y, leftText)
        canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.subtotal), pageWidth - 10f, y, rightText)
        y += 12f
        if (invoice.discountAmount > 0.0) {
            canvas.drawText(strings.discountLabel, 10f, y, leftText)
            canvas.drawText("-${IndianCurrencyFormatter.formatInr(invoice.discountAmount)}", pageWidth - 10f, y, rightText)
            y += 12f
        }
        if (invoice.gstPercent > 0) {
            canvas.drawText("GST ${invoice.gstPercent}%", 10f, y, leftText)
            canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.gstAmount), pageWidth - 10f, y, rightText)
            y += 12f
        }
        y += 2f
        canvas.drawText(strings.grandTotalLabel, 10f, y, leftBold)
        canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.grandTotal), pageWidth - 10f, y, rightBold)
        y += 12f

        val isPaid = invoice.isPaid
        if (!isPaid && invoice.effectivePaidAmount > 0.0) {
            canvas.drawText(strings.paidAmountLabel, 10f, y, leftText)
            canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.effectivePaidAmount), pageWidth - 10f, y, rightText)
            y += 11f
            canvas.drawText(strings.remainingBalanceLabel, 10f, y, leftBold)
            canvas.drawText(IndianCurrencyFormatter.formatInr(invoice.effectiveRemainingAmount), pageWidth - 10f, y, rightBold)
            y += 12f
        }
        if (effectiveUpiUri.isNotBlank()) {
            val qrBitmap = UpiQrUtils.generateQrBitmap(effectiveUpiUri, 200)
            if (qrBitmap != null) {
                val qrSize = 96
                val left = (pageWidth - qrSize) / 2
                val dest = Rect(left, y.toInt(), left + qrSize, y.toInt() + qrSize)
                canvas.drawBitmap(qrBitmap, null, dest, null)
                qrBitmap.recycle()
                if (isPaid) {
                    drawPaidStampOverQr(canvas, dest, strings.statusPaid)
                }
                y += qrSize + 12f
                val qrCaption = if (isPaid) {
                    "${strings.statusPaid} ($effectiveUpiId)"
                } else {
                    "Scan & Pay ($effectiveUpiId)"
                }
                canvas.drawText(qrCaption, cx, y, centerSmall)
                y += 12f
            }
        }

        canvas.drawText(shopName.take(28), cx, y + 6f, centerSmall)
        canvas.drawText(strings.waFooter.take(30), cx, y + 17f, centerSmall)
        pdfDocument.finishPage(page)
    }

    private fun drawPaidStampOverQr(canvas: Canvas, qrRect: Rect, paidText: String) {
        val scrimPaint = Paint().apply {
            color = Color.argb(180, 255, 255, 255)
        }
        canvas.drawRect(qrRect, scrimPaint)

        val cx = qrRect.exactCenterX()
        val cy = qrRect.exactCenterY()
        val halfW = qrRect.width() * 0.44f
        val halfH = qrRect.height() * 0.16f
        val stampRect = RectF(cx - halfW, cy - halfH, cx + halfW, cy + halfH)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#ECFDF5")
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#059669")
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#065F46")
            textSize = qrRect.width() * 0.16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        canvas.save()
        canvas.rotate(-14f, cx, cy)
        canvas.drawRoundRect(stampRect, 6f, 6f, fillPaint)
        canvas.drawRoundRect(stampRect, 6f, 6f, borderPaint)
        val textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(paidText, cx, textY, textPaint)
        canvas.restore()
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        paint: TextPaint
    ) {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
