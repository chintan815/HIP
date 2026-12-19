package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.localization.HipStrings
import com.example.data.model.BillType
import com.example.data.model.Invoice
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PdfFormat
import com.example.data.model.UserProfile
import com.example.ui.components.DynamicUpiQrCard
import com.example.ui.components.PaymentHistoryLogCard
import com.example.ui.components.RecordPaymentDialog
import com.example.ui.theme.AmberPro
import com.example.ui.theme.AmberProContainer
import com.example.ui.theme.AmountDisplayStyle
import com.example.ui.theme.AmountMediumStyle
import com.example.ui.theme.AmountSmallStyle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.OnAmberProContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnErrorContainerLight
import com.example.ui.theme.RoyalBluePrimary
import com.example.util.IndianCurrencyFormatter
import com.example.util.IndianNumberToWords
import com.example.util.InvoiceShareUtils
import com.example.util.UpiQrUtils

@Composable
fun InvoicePreviewScreen(
    invoice: Invoice,
    profile: UserProfile?,
    strings: HipStrings,
    pdfFormat: PdfFormat,
    onSelectPdfFormat: (PdfFormat) -> Unit,
    onMarkPaid: () -> Unit,
    onRecordPayment: (amount: Double, method: PaymentMethod, dateKey: String) -> Unit,
    onReminderSent: () -> Unit,
    onOpenProUpgradeForFeature: (String) -> Unit = {},
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    onCreateNewBill: () -> Unit
) {
    val context = LocalContext.current
    val canUsePro = profile?.canUseProFeatures != false
    val effectivePdfFormat = if (!canUsePro && pdfFormat == PdfFormat.THERMAL_80MM) {
        PdfFormat.A4
    } else {
        pdfFormat
    }
    val isPaid = invoice.isPaid
    val remainingBalance = invoice.effectiveRemainingAmount
    val paidAmount = invoice.effectivePaidAmount
    val qrPayAmount = if (isPaid) invoice.grandTotal else remainingBalance
    val isTaxInvoice = BillType.fromCode(invoice.billType) == BillType.TAX_INVOICE
    val shopName = InvoiceShareUtils.resolveShopName(invoice, profile)
    val effectiveUpiId = invoice.shopUpiId.trim().takeIf { it.contains("@") }
        ?: profile?.upiId?.trim().takeIf { it?.contains("@") == true }.orEmpty()
    val effectiveUpiUri = if (effectiveUpiId.contains("@") && qrPayAmount > 0.0) {
        UpiQrUtils.buildDynamicUpiUri(
            upiId = effectiveUpiId,
            shopName = shopName,
            amount = qrPayAmount,
            billNumber = invoice.billNumber
        )
    } else {
        invoice.upiUri
    }
    val reminderIntervalDays = profile?.effectiveReminderDays ?: 7
    val pendingDays = remember(invoice.dateKey) { InvoiceShareUtils.daysSinceDateKey(invoice.dateKey) }
    val reminderDue = !isPaid && InvoiceShareUtils.isReminderDue(invoice, reminderIntervalDays)
    val remindedToday = !isPaid && InvoiceShareUtils.wasRemindedToday(invoice)
    var showMarkPaidDialog by remember { mutableStateOf(false) }
    var showRecordPaymentDialog by remember { mutableStateOf(false) }

    if (showRecordPaymentDialog && !isPaid) {
        RecordPaymentDialog(
            invoice = invoice,
            strings = strings,
            onDismiss = { showRecordPaymentDialog = false },
            onSave = { amt, method, dateKey ->
                showRecordPaymentDialog = false
                onRecordPayment(amt, method, dateKey)
            }
        )
    }

    if (showMarkPaidDialog && !isPaid) {
        AlertDialog(
            onDismissRequest = { showMarkPaidDialog = false },
            title = { Text(strings.confirmMarkPaidTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.confirmMarkPaidBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showMarkPaidDialog = false
                        onMarkPaid()
                    },
                    modifier = Modifier.testTag("confirm_mark_paid_button")
                ) {
                    Text(strings.markPaidBtn, color = EmeraldAction, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMarkPaidDialog = false }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    BackHandler(onBack = onBack)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sub-screen navigation row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("preview_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backBtn,
                        tint = RoyalBluePrimary
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.backBtn,
                        color = RoyalBluePrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Payment Status Pill — Once PAID, permanently locked (cannot be reverted to Pending)
                if (isPaid) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldContainer,
                        border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("payment_status_paid_locked_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = strings.paidLockedLabel,
                                tint = OnEmeraldContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.paidLockedLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = OnEmeraldContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AmberProContainer,
                        border = BorderStroke(1.dp, AmberPro.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showMarkPaidDialog = true }
                            .testTag("mark_paid_status_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = strings.markPaidBtn,
                                tint = OnAmberProContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (invoice.hasPartialPayment) {
                                    "${strings.statusPartial} • ${strings.markPaidBtn}"
                                } else {
                                    "${strings.statusPending} • ${strings.markPaidBtn}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = OnAmberProContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Record Payment (Jama-Udhaar) quick CTA when unpaid (Locked under Pro for Starter ₹49; unlocked for Free 10-bill trial & Pro)
            if (!isPaid) {
                Button(
                    onClick = {
                        if (canUsePro) {
                            showRecordPaymentDialog = true
                        } else {
                            onOpenProUpgradeForFeature(
                                String.format(strings.proFeatureLockedUpgrade, strings.recordPaymentBtn)
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canUsePro) EmeraldAction else AmberPro
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("record_payment_button")
                ) {
                    Icon(
                        imageVector = if (canUsePro) Icons.Filled.AccountBalanceWallet else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (canUsePro) {
                            "${strings.recordPaymentBtn} (${strings.remainingBalanceLabel}: ${IndianCurrencyFormatter.formatInr(remainingBalance)})"
                        } else {
                            "${strings.recordPaymentBtn} • ${strings.proOnlyBadge}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Branded Receipt Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderHairline),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("branded_invoice_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Shop Branding Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RoyalBluePrimary)
                            .padding(18.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = shopName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = if (isTaxInvoice) strings.taxInvoiceHeader else strings.estimateHeader,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (!profile?.address.isNullOrBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = profile?.address.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (!profile?.mobile.isNullOrBlank()) {
                                    Text(
                                        text = "Ph: ${profile?.mobile}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                                if (!profile?.gstNumber.isNullOrBlank()) {
                                    Text(
                                        text = "${strings.gstinLabel}: ${profile?.gstNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }

                    // Customer + Bill Meta
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.billedToLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = invoice.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (invoice.customerPhone.isNotBlank()) {
                                    Text(
                                        text = "Ph: ${invoice.customerPhone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${strings.billNoLabel}: ${invoice.billNumber}",
                                    style = AmountSmallStyle,
                                    color = RoyalBluePrimary
                                )
                                Text(
                                    text = "${strings.dateLabel}: ${invoice.dateKey}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(color = BorderHairline)

                        // Itemized Table Header
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = strings.itemNameLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1.8f)
                                )
                                Text(
                                    text = strings.qtyLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.9f)
                                )
                                Text(
                                    text = strings.amountLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Itemized Rows
                        invoice.items.forEachIndexed { idx, item ->
                            val qtyStr = if (item.quantity % 1.0 == 0.0) {
                                item.quantity.toLong().toString()
                            } else {
                                item.quantity.toString()
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.8f)) {
                                    Text(
                                        text = "${idx + 1}. ${item.name}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "@ ${IndianCurrencyFormatter.formatInr(item.rate)} / ${item.unit}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "$qtyStr ${item.unit}",
                                    style = AmountSmallStyle,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.9f)
                                )
                                Text(
                                    text = IndianCurrencyFormatter.formatInr(item.amount),
                                    style = AmountSmallStyle,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (idx < invoice.items.lastIndex) {
                                HorizontalDivider(color = BorderHairline.copy(alpha = 0.6f))
                            }
                        }

                        HorizontalDivider(color = BorderHairline)

                        // Totals Section
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            PreviewTotalRow(
                                label = strings.subtotalLabel,
                                value = IndianCurrencyFormatter.formatInr(invoice.subtotal)
                            )
                            if (invoice.discountAmount > 0.0) {
                                PreviewTotalRow(
                                    label = strings.discountLabel,
                                    value = "-${IndianCurrencyFormatter.formatInr(invoice.discountAmount)}",
                                    valueColor = EmeraldAction
                                )
                            }
                            if (invoice.gstPercent > 0) {
                                PreviewTotalRow(
                                    label = "${strings.gstAmountLabel} (${invoice.gstPercent}%)",
                                    value = IndianCurrencyFormatter.formatInr(invoice.gstAmount)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.grandTotalLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalBluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = IndianCurrencyFormatter.formatInr(invoice.grandTotal),
                                    style = AmountDisplayStyle,
                                    color = EmeraldAction
                                )
                            }
                            if (!isPaid && paidAmount > 0.0) {
                                HorizontalDivider(
                                    color = BorderHairline.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                PreviewTotalRow(
                                    label = strings.paidAmountLabel,
                                    value = IndianCurrencyFormatter.formatInr(paidAmount),
                                    valueColor = EmeraldAction
                                )
                                PreviewTotalRow(
                                    label = strings.remainingBalanceLabel,
                                    value = IndianCurrencyFormatter.formatInr(remainingBalance),
                                    valueColor = AmberPro
                                )
                            }
                        }

                        // Total Amount in Words
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = strings.amountInWordsLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = IndianNumberToWords.toRupeesWords(invoice.grandTotal),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Live Dynamic UPI QR Code strictly matching Remaining Balance when pending
                        DynamicUpiQrCard(
                            upiUri = effectiveUpiUri,
                            upiId = effectiveUpiId,
                            grandTotal = qrPayAmount,
                            strings = if (!isPaid && invoice.hasPartialPayment) {
                                object : HipStrings by strings {
                                    override val scanToPaySubtitle: String = strings.qrBalanceSubtitle
                                }
                            } else {
                                strings
                            },
                            isPaid = isPaid
                        )
                    }
                }
            }

            // Payment History Log (Jama-Udhaar entries)
            if (invoice.paymentHistory.isNotEmpty()) {
                PaymentHistoryLogCard(
                    history = invoice.paymentHistory,
                    strings = strings
                )
            }

            // Pending Payment Reminder Card (WhatsApp QR Reminder + Text/SMS Reminder)
            if (!isPaid) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (reminderDue) ErrorContainerLight.copy(alpha = 0.45f) else AmberProContainer.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (reminderDue) OnErrorContainerLight.copy(alpha = 0.35f) else AmberPro.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pending_payment_reminder_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (reminderDue) OnErrorContainerLight else OnAmberProContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = strings.pendingReminderTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (reminderDue) OnErrorContainerLight else OnAmberProContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (remindedToday) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = EmeraldContainer
                                    ) {
                                        Text(
                                            text = strings.reminderSentTodayBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnEmeraldContainer,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (reminderDue) OnErrorContainerLight else OnAmberProContainer
                                ) {
                                    Text(
                                        text = if (reminderDue) {
                                            String.format(strings.reminderDueBadge, pendingDays)
                                        } else {
                                            String.format(strings.reminderPendingDaysLabel, pendingDays)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    InvoiceShareUtils.sendPendingReminderViaWhatsApp(
                                        context = context,
                                        invoice = invoice,
                                        profile = profile,
                                        strings = strings
                                    )
                                    onReminderSent()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("preview_whatsapp_reminder_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.sendWhatsappReminderBtn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val opened = InvoiceShareUtils.sendPendingReminderViaSms(
                                        context = context,
                                        invoice = invoice,
                                        profile = profile,
                                        strings = strings
                                    )
                                    if (opened) {
                                        onReminderSent()
                                    } else {
                                        onShowMessage(strings.smsAppMissingMsg)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RoyalBluePrimary.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("preview_sms_reminder_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Sms,
                                    contentDescription = null,
                                    tint = RoyalBluePrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.sendSmsReminderBtn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalBluePrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Dual PDF Format Toggle (A4 Invoice vs 80mm Thermal Receipt)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormatSegmentButton(
                            label = strings.pdfFormatA4,
                            selected = effectivePdfFormat == PdfFormat.A4,
                            locked = false,
                            onClick = { onSelectPdfFormat(PdfFormat.A4) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pdf_format_a4_toggle")
                        )
                        FormatSegmentButton(
                            label = if (canUsePro) strings.pdfFormatThermal else "${strings.pdfFormatThermal} • ${strings.proOnlyBadge}",
                            selected = canUsePro && effectivePdfFormat == PdfFormat.THERMAL_80MM,
                            locked = !canUsePro,
                            onClick = {
                                if (canUsePro) {
                                    onSelectPdfFormat(PdfFormat.THERMAL_80MM)
                                } else {
                                    onOpenProUpgradeForFeature(
                                        String.format(strings.proFeatureLockedUpgrade, strings.pdfFormatThermal)
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pdf_format_thermal_toggle")
                        )
                    }

                    // One-Click Action 1: Download / Share PDF (Strictly uses A4 for Starter ₹49)
                    Button(
                        onClick = {
                            val result = InvoiceShareUtils.generateAndSharePdf(
                                context = context,
                                invoice = invoice,
                                profile = profile,
                                format = effectivePdfFormat,
                                strings = strings
                            )
                            result.onSuccess {
                                onShowMessage(strings.pdfReadyMsg)
                            }.onFailure { err ->
                                onShowMessage(err.localizedMessage ?: "Failed to generate PDF")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("download_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${strings.downloadPdfBtn} (${if (effectivePdfFormat == PdfFormat.A4) "A4" else "80mm"})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // One-Click Action 2: Share on WhatsApp (Branded Payment QR Card + Bill Text + UPI Link)
                    Button(
                        onClick = {
                            InvoiceShareUtils.shareInvoiceOnWhatsApp(context, invoice, profile, strings)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("share_whatsapp_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.shareWhatsappBtn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Create New Bill Button
                    OutlinedButton(
                        onClick = onCreateNewBill,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("create_new_bill_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircleOutline,
                            contentDescription = null,
                            tint = RoyalBluePrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.newBillBtn,
                            color = RoyalBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FormatSegmentButton(
    label: String,
    selected: Boolean,
    locked: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when {
            locked -> AmberProContainer.copy(alpha = 0.55f)
            selected -> RoyalBluePrimary
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(
            1.dp,
            when {
                locked -> AmberPro.copy(alpha = 0.55f)
                selected -> RoyalBluePrimary
                else -> BorderHairline
            }
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (locked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = OnAmberProContainer,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = when {
                    locked -> OnAmberProContainer
                    selected -> Color.White
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PreviewTotalRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = AmountMediumStyle,
            color = valueColor
        )
    }
}
