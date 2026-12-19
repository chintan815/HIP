package com.example.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.localization.HipLocalization
import com.example.data.model.AppLanguage
import com.example.data.model.AutoReminderChannel
import com.example.data.model.Invoice
import com.example.data.model.PaymentStatus
import com.example.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "PaymentReminderSched"
private const val PREFS_NAME = "hip_auto_reminder_prefs"
private const val KEY_ENABLED = "auto_reminder_enabled"
private const val KEY_INTERVAL_DAYS = "reminder_interval_days"
private const val KEY_CHANNEL = "auto_reminder_channel"
private const val KEY_LANGUAGE = "preferred_language"
private const val KEY_SHOP_NAME = "shop_name"
private const val KEY_PENDING_BILLS = "pending_bills_json"

private const val NOTIFICATION_CHANNEL_ID = "hip_payment_reminders"
private const val NOTIFICATION_ID = 4108
private const val ALARM_REQUEST_CODE = 4109

object PaymentReminderScheduler {

    const val EXTRA_OPEN_AUTO_REMINDERS = "com.example.EXTRA_OPEN_AUTO_REMINDERS"
    const val EXTRA_AUTO_DISPATCH_INVOICE_ID = "com.example.EXTRA_AUTO_DISPATCH_INVOICE_ID"

    fun syncAndSchedule(
        context: Context,
        profile: UserProfile?,
        invoices: List<Invoice>
    ) {
        val appContext = context.applicationContext
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val enabled = (profile?.autoReminderEnabled ?: true) && (profile?.canUseProFeatures != false)
        val intervalDays = profile?.effectiveReminderDays ?: 7
        val channel = profile?.effectiveAutoReminderChannel ?: AutoReminderChannel.WHATSAPP
        val language = AppLanguage.fromCode(profile?.preferredLanguage)
        val shopName = profile?.shopName?.trim().orEmpty()

        val pendingBills = invoices
            .filter { PaymentStatus.fromCode(it.paymentStatus) == PaymentStatus.PENDING }
            .take(100)

        val jsonArray = JSONArray()
        pendingBills.forEach { inv ->
            jsonArray.put(
                JSONObject().apply {
                    put("id", inv.id)
                    put("billNumber", inv.billNumber)
                    put("customerName", inv.customerName)
                    put("customerPhone", inv.customerPhone)
                    put("grandTotal", inv.grandTotal)
                    put("dateKey", inv.dateKey)
                    put("lastReminderDateKey", inv.lastReminderDateKey)
                }
            )
        }

        prefs.edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putInt(KEY_INTERVAL_DAYS, intervalDays)
            .putString(KEY_CHANNEL, channel.code)
            .putString(KEY_LANGUAGE, language.code)
            .putString(KEY_SHOP_NAME, shopName)
            .putString(KEY_PENDING_BILLS, jsonArray.toString())
            .apply()

        if (enabled && pendingBills.isNotEmpty()) {
            schedulePeriodicCheck(appContext)
        } else {
            cancelScheduledCheck(appContext)
        }
    }

    private fun schedulePeriodicCheck(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PaymentReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Battery-friendly repeating check every half day (no restricted exact-alarm permission needed)
        val firstTriggerAt = System.currentTimeMillis() + AlarmManager.INTERVAL_HALF_DAY
        runCatching {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                firstTriggerAt,
                AlarmManager.INTERVAL_HALF_DAY,
                pendingIntent
            )
        }.onFailure { err ->
            Log.w(TAG, "Unable to schedule periodic auto-reminder alarm", err)
        }
    }

    fun cancelScheduledCheck(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PaymentReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        runCatching { alarmManager.cancel(pendingIntent) }
        pendingIntent.cancel()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun checkDueAndNotify(context: Context, forcePreview: Boolean = false): Boolean {
        val appContext = context.applicationContext
        if (!hasNotificationPermission(appContext)) return false

        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(KEY_ENABLED, true)
        if (!enabled && !forcePreview) return false

        val intervalDays = prefs.getInt(KEY_INTERVAL_DAYS, 7).coerceIn(1, 3650)
        val channel = AutoReminderChannel.fromCode(prefs.getString(KEY_CHANNEL, null))
        val language = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null))
        val strings = HipLocalization.forLanguage(language)
        val rawJson = prefs.getString(KEY_PENDING_BILLS, "[]").orEmpty()

        val dueList = mutableListOf<JSONObject>()
        val allPending = mutableListOf<JSONObject>()
        runCatching {
            val array = JSONArray(rawJson)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                allPending.add(obj)
                val anchor = obj.optString("lastReminderDateKey").ifBlank { obj.optString("dateKey") }
                if (InvoiceShareUtils.daysSinceDateKey(anchor) >= intervalDays) {
                    dueList.add(obj)
                }
            }
        }

        val targetList = when {
            dueList.isNotEmpty() -> dueList
            forcePreview && allPending.isNotEmpty() -> listOf(allPending.first())
            else -> emptyList()
        }

        if (targetList.isEmpty() && !forcePreview) return false

        ensureNotificationChannel(appContext, strings.pendingReminderTitle)

        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_AUTO_REMINDERS, true)
            if (targetList.size == 1) {
                putExtra(EXTRA_AUTO_DISPATCH_INVOICE_ID, targetList[0].optString("id"))
            }
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelLabel = if (channel == AutoReminderChannel.WHATSAPP) {
            strings.sendWhatsappReminderBtn
        } else {
            strings.sendSmsReminderBtn
        }

        val title: String
        val body: String
        val shopName = prefs.getString(KEY_SHOP_NAME, "").orEmpty()
        val shopPrefix = if (shopName.isNotBlank()) "$shopName • " else ""
        if (targetList.isEmpty()) {
            title = "${shopPrefix}${strings.autoReminderPopupTitle}"
            body = String.format(strings.reminderSummaryCaption, intervalDays)
        } else if (targetList.size == 1) {
            val item = targetList[0]
            val customer = item.optString("customerName").ifBlank { "Customer" }
            val amount = IndianCurrencyFormatter.formatInr(item.optDouble("grandTotal", 0.0))
            title = "${shopPrefix}${strings.reminderHeader}: $customer ($amount)"
            body = "${item.optString("billNumber")} • $channelLabel"
        } else {
            val totalDue = targetList.sumOf { it.optDouble("grandTotal", 0.0) }
            title = "${shopPrefix}${String.format(strings.pendingRemindersDueBanner, targetList.size, intervalDays)}"
            body = "${IndianCurrencyFormatter.formatInr(totalDue)} • $channelLabel"
        }

        val inboxStyle = NotificationCompat.InboxStyle()
            .setBigContentTitle(title)
            .setSummaryText(body)
        targetList.take(5).forEach { item ->
            val customer = item.optString("customerName").ifBlank { "Customer" }
            val amount = IndianCurrencyFormatter.formatInr(item.optDouble("grandTotal", 0.0))
            inboxStyle.addLine("$customer — $amount (${item.optString("billNumber")})")
        }

        val notification = NotificationCompat.Builder(appContext, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(if (targetList.size > 1) inboxStyle else NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(0, channelLabel, contentPendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    private fun ensureNotificationChannel(context: Context, channelName: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            channelName,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Scheduled payment reminders for pending customer bills"
        }
        manager.createNotificationChannel(channel)
    }
}

class PaymentReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        PaymentReminderScheduler.checkDueAndNotify(context, forcePreview = false)
    }
}
