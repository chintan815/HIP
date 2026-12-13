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
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.viewmodel.CloudDataState
import com.example.ui.viewmodel.SalesSummary
import com.example.util.IndianCurrencyFormatter
import com.example.util.InvoiceShareUtils

@Composable
fun HistoryScreen(
    strings: HipStrings,
    profile: UserProfile?,
    invoicesState: CloudDataState<List<Invoice>>,
    filteredInvoices: List<Invoice>,
    salesSummary: SalesSummary,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onInvoiceClick: (Invoice) -> Unit,
    onDeleteInvoice: (String) -> Unit
) {
    val context = LocalContext.current
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }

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
            // Sales Counter KPI Row
            item(key = "kpi_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                    if (filteredInvoices.isEmpty()) {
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
                    } else {
                        items(filteredInvoices, key = { it.id.ifBlank { it.billNumber } }) { invoice ->
                            InvoiceHistoryCard(
                                invoice = invoice,
                                strings = strings,
                                onClick = { onInvoiceClick(invoice) },
                                onShareWhatsApp = {
                                    val msg = InvoiceShareUtils.buildWhatsAppMessage(invoice, profile, strings)
                                    InvoiceShareUtils.shareOnWhatsApp(context, msg)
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
    strings: HipStrings,
    onClick: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isPaid = PaymentStatus.fromCode(invoice.paymentStatus) == PaymentStatus.PAID
    val isGst = BillType.fromCode(invoice.billType) == BillType.TAX_INVOICE

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderHairline),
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
                        text = "${invoice.billNumber} • ${invoice.dateKey}",
                        style = AmountSmallStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = IndianCurrencyFormatter.formatInr(invoice.grandTotal),
                    style = AmountMediumStyle,
                    color = RoyalBluePrimary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isPaid) EmeraldContainer else AmberProContainer
                    ) {
                        Text(
                            text = if (isPaid) strings.statusPaid else strings.statusPending,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPaid) OnEmeraldContainer else OnAmberProContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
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
        }
    }
}
