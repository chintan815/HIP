package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.localization.HipStrings
import com.example.data.model.BillType
import com.example.data.model.Invoice
import com.example.data.model.PaymentStatus
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberPro
import com.example.ui.theme.AmberProContainer
import com.example.ui.theme.AmountMediumStyle
import com.example.ui.theme.AmountSmallStyle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnAmberProContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnErrorContainerLight
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.components.CustomerKhataCard
import com.example.ui.components.MonthlyReportDialog
import com.example.ui.viewmodel.CloudDataState
import com.example.ui.viewmodel.CustomerKhataEntry
import com.example.ui.viewmodel.SalesSummary
import com.example.util.IndianCurrencyFormatter
import com.example.util.InvoiceShareUtils

@Composable
fun HistoryScreen(
    strings: HipStrings,
    profile: UserProfile?,
    invoicesState: CloudDataState<List<Invoice>>,
    filteredInvoices: List<Invoice>,
    customerKhata: List<CustomerKhataEntry>,
    salesSummary: SalesSummary,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onInvoiceClick: (Invoice) -> Unit,
    onDeleteInvoice: (String) -> Unit,
    onReminderSent: (Invoice) -> Unit,
    onOpenAutoReminderQueue: () -> Unit,
    onOpenProUpgradeForReport: () -> Unit,
    onOpenProUpgradeForFeature: (String) -> Unit = { onOpenProUpgradeForReport() },
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var showDueOnly by remember { mutableStateOf(false) }
    var showCustomerWise by remember { mutableStateOf(false) }
    var showMonthlyReportDialog by remember { mutableStateOf(false) }
    val allInvoices = (invoicesState as? CloudDataState.Success)?.data.orEmpty()
    val hasProAccess = profile?.canUseProFeatures != false
    val effectiveShowCustomerWise = hasProAccess && showCustomerWise
    val reminderIntervalDays = profile?.effectiveReminderDays ?: 7
    val dueInvoices = remember(filteredInvoices, reminderIntervalDays) {
        filteredInvoices.filter { InvoiceShareUtils.isReminderDue(it, reminderIntervalDays) }
    }
    val displayedInvoices = if (showDueOnly) dueInvoices else filteredInvoices

    if (showMonthlyReportDialog) {
        MonthlyReportDialog(
            allInvoices = allInvoices,
            profile = profile,
            strings = strings,
            onDismiss = { showMonthlyReportDialog = false },
            onMessage = onShowMessage
        )
    }

    if (pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text(strings.deleteBillTitle) },
            text = { Text(strings.deleteBillConfirm) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteId?.let(onDeleteInvoice)
                        pendingDeleteId = null
                    },
                    modifier = Modifier.testTag("confirm_delete_bill_button")
                ) {
                    Text(strings.deleteBtn, color = ErrorCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sales Counter KPI Row (Today + This Month)
            item(key = "kpi_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SalesKpiCard(
                        title = strings.todaySalesLabel,
                        amount = IndianCurrencyFormatter.formatInr(salesSummary.todaySales),
                        subtitle = "${salesSummary.todayCount} ${strings.totalBillsSuffix}",
                        bgColor = RoyalBluePrimary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("today_sales_card")
                    )
                    SalesKpiCard(
                        title = strings.monthSalesLabel,
                        amount = IndianCurrencyFormatter.formatInr(salesSummary.monthSales),
                        subtitle = "${salesSummary.monthCount} ${strings.totalBillsSuffix}",
                        bgColor = EmeraldAction,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("month_sales_card")
                    )
                }
            }

            // 3rd KPI Card: Total Pending Udhaar + Optional Estimated Profit
            item(key = "udhaar_profit_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SalesKpiCard(
                        title = strings.totalPendingUdhaarLabel,
                        amount = IndianCurrencyFormatter.formatInr(salesSummary.totalPendingUdhaar),
                        subtitle = String.format(strings.unpaidBillsCountLabel, salesSummary.pendingBillCount),
                        bgColor = AmberPro,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("total_pending_udhaar_card")
                    )
                    if (salesSummary.hasProfitData) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (hasProAccess) EmeraldContainer else AmberProContainer.copy(alpha = 0.7f)
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (hasProAccess) EmeraldAction.copy(alpha = 0.45f) else AmberPro.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .let { mod ->
                                    if (!hasProAccess) {
                                        mod.clickable {
                                            onOpenProUpgradeForFeature(
                                                String.format(strings.proFeatureLockedUpgrade, strings.estimatedProfitLabel)
                                            )
                                        }
                                    } else mod
                                }
                                .testTag("estimated_profit_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (hasProAccess) Icons.Filled.TrendingUp else Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = if (hasProAccess) OnEmeraldContainer else OnAmberProContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.estimatedProfitLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (hasProAccess) OnEmeraldContainer else OnAmberProContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (hasProAccess) {
                                        IndianCurrencyFormatter.formatInr(salesSummary.estimatedProfit)
                                    } else {
                                        strings.proOnlyBadge
                                    },
                                    style = AmountMediumStyle.copy(fontSize = 20.sp),
                                    color = if (hasProAccess) OnEmeraldContainer else OnAmberProContainer,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (hasProAccess) strings.monthSalesLabel else strings.proBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = (if (hasProAccess) OnEmeraldContainer else OnAmberProContainer).copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            // Monthly CA / GST Report Action + Bill Wise / Customer Wise Khata Toggle
            item(key = "khata_toggle_and_report") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (hasProAccess) {
                                showMonthlyReportDialog = true
                            } else {
                                onOpenProUpgradeForReport()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (hasProAccess) RoyalBluePrimary else AmberPro),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("monthly_report_button")
                    ) {
                        Icon(
                            imageVector = if (hasProAccess) Icons.Filled.Description else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (hasProAccess) RoyalBluePrimary else AmberPro,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.monthlyReportBtn,
                            color = if (hasProAccess) RoyalBluePrimary else OnAmberProContainer,
                            fontWeight = FontWeight.Bold
                        )
                        if (!hasProAccess) {
                            Spacer(Modifier.width(8.dp))
                            Surface(
                                color = AmberProContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = strings.proOnlyBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnAmberProContainer,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Top Segmented Switch: Bill Wise | Customer Wise
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                false to strings.historyToggleBillWise,
                                true to strings.historyToggleCustomerWise
                            ).forEach { (isCust, label) ->
                                val locked = isCust && !hasProAccess
                                val selected = effectiveShowCustomerWise == isCust
                                Surface(
                                    color = when {
                                        selected -> RoyalBluePrimary
                                        else -> Color.Transparent
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (locked) {
                                                onOpenProUpgradeForFeature(
                                                    String.format(strings.proFeatureLockedUpgrade, strings.historyToggleCustomerWise)
                                                )
                                            } else {
                                                showCustomerWise = isCust
                                            }
                                        }
                                        .testTag(if (isCust) "toggle_customer_wise" else "toggle_bill_wise")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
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
                                            style = MaterialTheme.typography.labelLarge,
                                            color = when {
                                                selected -> Color.White
                                                locked -> OnAmberProContainer
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Search Bar by customer name or bill number
            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = { Text(strings.searchCustomerPlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = RoyalBluePrimary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input")
                )
            }

            // Pending Payment Reminders Due Alert Banner (driven by shop owner's custom reminder schedule)
            if (dueInvoices.isNotEmpty() || showDueOnly) {
                item(key = "reminders_due_banner") {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = AmberProContainer),
                        border = BorderStroke(1.dp, AmberPro.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_reminders_due_banner")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = OnAmberProContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = String.format(
                                        strings.pendingRemindersDueBanner,
                                        dueInvoices.size,
                                        reminderIntervalDays
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnAmberProContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (dueInvoices.isNotEmpty()) {
                                    Button(
                                        onClick = {
                                            if (hasProAccess) {
                                                onOpenAutoReminderQueue()
                                            } else {
                                                onOpenProUpgradeForFeature(
                                                    String.format(strings.proFeatureLockedUpgrade, strings.autoReminderToggleTitle)
                                                )
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (hasProAccess) RoyalBluePrimary else AmberPro
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .testTag("open_auto_reminder_queue_button")
                                    ) {
                                        if (!hasProAccess) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = if (hasProAccess) strings.openAutoQueueBtn else "${strings.openAutoQueueBtn} • ${strings.proOnlyBadge}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = { showDueOnly = !showDueOnly },
                                    modifier = Modifier.testTag("toggle_due_reminders_filter")
                                ) {
                                    Text(
                                        text = if (showDueOnly) strings.reminderShowAll else strings.reminderDueFilterOnly,
                                        color = RoyalBluePrimary,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (invoicesState) {
                is CloudDataState.Loading -> {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = RoyalBluePrimary)
                        }
                    }
                }

                is CloudDataState.Error -> {
                    item(key = "error") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ErrorContainerLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = invoicesState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnErrorContainerLight,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                is CloudDataState.Success -> {
                    val emptyList = if (effectiveShowCustomerWise) customerKhata.isEmpty() else displayedInvoices.isEmpty()
                    if (emptyList) {
                        item(key = "empty") {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, BorderHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(RoyalBlueContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ReceiptLong,
                                            contentDescription = null,
                                            tint = RoyalBluePrimary,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = strings.emptyHistoryTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = strings.emptyHistorySubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else if (effectiveShowCustomerWise) {
                        items(customerKhata, key = { it.key }) { entry ->
                            CustomerKhataCard(
                                entry = entry,
                                strings = strings,
                                onSendWhatsAppStatement = {
                                    InvoiceShareUtils.sendCustomerStatementViaWhatsApp(
                                        context = context,
                                        customerName = entry.customerName,
                                        customerPhone = entry.customerPhone,
                                        invoices = entry.invoices,
                                        profile = profile,
                                        strings = strings
                                    )
                                },
                                onSendSmsStatement = {
                                    val opened = InvoiceShareUtils.sendCustomerStatementViaSms(
                                        context = context,
                                        customerName = entry.customerName,
                                        customerPhone = entry.customerPhone,
                                        invoices = entry.invoices,
                                        profile = profile,
                                        strings = strings
                                    )
                                    if (!opened) {
                                        onShowMessage(strings.smsAppMissingMsg)
                                    }
                                }
                            )
                        }
                    } else {
                        items(displayedInvoices, key = { it.id.ifBlank { it.billNumber } }) { invoice ->
                            InvoiceHistoryCard(
                                invoice = invoice,
                                reminderIntervalDays = reminderIntervalDays,
                                strings = strings,
                                onClick = { onInvoiceClick(invoice) },
                                onShareWhatsApp = {
                                    InvoiceShareUtils.shareInvoiceOnWhatsApp(context, invoice, profile, strings)
                                },
                                onSendWhatsAppReminder = {
                                    InvoiceShareUtils.sendPendingReminderViaWhatsApp(context, invoice, profile, strings)
                                    onReminderSent(invoice)
                                },
                                onSendSmsReminder = {
                                    val opened = InvoiceShareUtils.sendPendingReminderViaSms(context, invoice, profile, strings)
                                    if (opened) {
                                        onReminderSent(invoice)
                                    } else {
                                        onShowMessage(strings.smsAppMissingMsg)
                                    }
                                },
                                onDeleteClick = { pendingDeleteId = invoice.id }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SalesKpiCard(
    title: String,
    amount: String,
    subtitle: String,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.88f)
            )
            Text(
                text = amount,
                style = AmountMediumStyle.copy(fontSize = 20.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun InvoiceHistoryCard(
    invoice: Invoice,
    reminderIntervalDays: Int,
    strings: HipStrings,
    onClick: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onSendWhatsAppReminder: () -> Unit,
    onSendSmsReminder: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isPaid = PaymentStatus.fromCode(invoice.paymentStatus) == PaymentStatus.PAID
    val isGst = BillType.fromCode(invoice.billType) == BillType.TAX_INVOICE
    val pendingDays = remember(invoice.dateKey) { InvoiceShareUtils.daysSinceDateKey(invoice.dateKey) }
    val reminderDue = !isPaid && InvoiceShareUtils.isReminderDue(invoice, reminderIntervalDays)
    val remindedToday = !isPaid && InvoiceShareUtils.wasRemindedToday(invoice)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = 1.dp,
            color = if (reminderDue) AmberPro.copy(alpha = 0.7f) else BorderHairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("history_invoice_card_${invoice.billNumber}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = invoice.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append("${invoice.billNumber} • ${invoice.dateKey}")
                            if (invoice.customerPhone.isNotBlank()) {
                                append(" • ${invoice.customerPhone}")
                            }
                        },
                        style = AmountSmallStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = IndianCurrencyFormatter.formatInr(invoice.grandTotal),
                        style = AmountMediumStyle,
                        color = RoyalBluePrimary
                    )
                    if (invoice.hasPartialPayment) {
                        Text(
                            text = "${strings.remainingBalanceLabel}: ${IndianCurrencyFormatter.formatInr(invoice.effectiveRemainingAmount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberPro,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isPaid) EmeraldContainer else AmberProContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isPaid) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = OnEmeraldContainer,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                            Text(
                                text = when {
                                    isPaid -> strings.statusPaid
                                    invoice.hasPartialPayment -> strings.statusPartial
                                    else -> strings.statusPending
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPaid) OnEmeraldContainer else OnAmberProContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (isGst) "GST ${invoice.gstPercent}%" else "Estimate",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (reminderDue) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ErrorContainerLight
                        ) {
                            Text(
                                text = String.format(strings.reminderDueBadge, pendingDays),
                                style = MaterialTheme.typography.labelSmall,
                                color = OnErrorContainerLight,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    } else if (remindedToday) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldContainer
                        ) {
                            Text(
                                text = strings.reminderSentTodayBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnEmeraldContainer,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onShareWhatsApp,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = strings.shareWhatsappBtn,
                            tint = EmeraldAction,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = strings.deleteBtn,
                            tint = ErrorCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Quick Pending Payment Reminder buttons directly on unpaid bills
            if (!isPaid) {
                HorizontalDivider(color = BorderHairline.copy(alpha = 0.7f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSendWhatsAppReminder,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("history_wa_reminder_${invoice.billNumber}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = strings.sendWhatsappReminderBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onSendSmsReminder,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, RoyalBluePrimary.copy(alpha = 0.55f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("history_sms_reminder_${invoice.billNumber}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Sms,
                            contentDescription = null,
                            tint = RoyalBluePrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = strings.sendSmsReminderBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalBluePrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
