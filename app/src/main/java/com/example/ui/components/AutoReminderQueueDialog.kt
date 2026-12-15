package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.localization.HipStrings
import com.example.data.model.AutoReminderChannel
import com.example.data.model.Invoice
import com.example.ui.theme.AmberPro
import com.example.ui.theme.AmberProContainer
import com.example.ui.theme.AmountMediumStyle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.OnAmberProContainer
import com.example.ui.theme.OnErrorContainerLight
import com.example.ui.theme.RoyalBluePrimary
import com.example.util.IndianCurrencyFormatter
import com.example.util.InvoiceShareUtils

import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import com.example.data.model.WhatsAppAppPreference
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.RoyalBlueContainer

@Composable
fun AutoReminderQueueDialog(
    strings: HipStrings,
    dueInvoices: List<Invoice>,
    reminderIntervalDays: Int,
    preferredChannel: AutoReminderChannel,
    ownerMobile: String,
    selectedWhatsAppApp: WhatsAppAppPreference,
    onSelectWhatsAppApp: (WhatsAppAppPreference) -> Unit,
    onSendWhatsApp: (Invoice) -> Unit,
    onSendSms: (Invoice) -> Unit,
    onSendOwnerWhatsApp: () -> Unit,
    onSendOwnerSms: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderHairline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auto_reminder_queue_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberProContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = OnAmberProContainer,
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.autoReminderPopupTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(strings.autoReminderPopupSubtitle, reminderIntervalDays),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(color = BorderHairline)

                // Quick Shop WhatsApp Account selector (ensures reminders go from the shop number's WhatsApp / WA Business)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auto_reminder_wa_picker_row")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = buildString {
                                append(strings.waSendingFromLabel)
                                if (ownerMobile.isNotBlank()) {
                                    append(" • $ownerMobile")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = OnEmeraldContainer,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val options = listOf(
                                Triple(WhatsAppAppPreference.WHATSAPP, strings.waAppStandard, "queue_wa_standard"),
                                Triple(WhatsAppAppPreference.WHATSAPP_BUSINESS, strings.waAppBusiness, "queue_wa_business"),
                                Triple(WhatsAppAppPreference.ASK, strings.waAppAskEachTime, "queue_wa_ask")
                            )
                            options.forEach { (pref, label, tag) ->
                                val isSelected = selectedWhatsAppApp == pref
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (isSelected) EmeraldAction else Color.White,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) EmeraldAction else BorderHairline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { onSelectWhatsAppApp(pref) }
                                        .testTag(tag)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(dueInvoices, key = { it.id.ifBlank { it.billNumber } }) { invoice ->
                        val daysPending = InvoiceShareUtils.daysSinceDateKey(invoice.dateKey)
                        val isPreferredWhatsApp = preferredChannel == AutoReminderChannel.WHATSAPP
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, AmberPro.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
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
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append(invoice.billNumber)
                                                if (invoice.customerPhone.isNotBlank()) {
                                                    append(" • ${invoice.customerPhone}")
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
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
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = ErrorContainerLight
                                        ) {
                                            Text(
                                                text = String.format(strings.reminderDueBadge, daysPending),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnErrorContainerLight,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            if (isPreferredWhatsApp) {
                                                onSendWhatsApp(invoice)
                                            } else {
                                                onSendSms(invoice)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isPreferredWhatsApp) EmeraldAction else RoyalBluePrimary
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .testTag("auto_send_primary_${invoice.billNumber}")
                                    ) {
                                        Icon(
                                            imageVector = if (isPreferredWhatsApp) Icons.Filled.Share else Icons.Filled.Sms,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "${strings.sendAutoReminderNowBtn} (${if (isPreferredWhatsApp) strings.channelWhatsappQr else strings.channelTextSms})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Alternate channel quick button (SMS if preferred is WhatsApp, or vice versa)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, BorderHairline)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (isPreferredWhatsApp) {
                                                    onSendSms(invoice)
                                                } else {
                                                    onSendWhatsApp(invoice)
                                                }
                                            },
                                            modifier = Modifier
                                                .size(42.dp)
                                                .testTag("auto_send_alt_${invoice.billNumber}")
                                        ) {
                                            Icon(
                                                imageVector = if (isPreferredWhatsApp) Icons.Filled.Sms else Icons.Filled.Share,
                                                contentDescription = if (isPreferredWhatsApp) strings.sendSmsReminderBtn else strings.sendWhatsappReminderBtn,
                                                tint = if (isPreferredWhatsApp) RoyalBluePrimary else EmeraldAction,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Shop Owner Copy Card (WhatsApp & Text/SMS summary to Shop Owner's mobile)
                val isPreferredWhatsApp = preferredChannel == AutoReminderChannel.WHATSAPP
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoyalBlueContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, RoyalBluePrimary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_reminder_copy_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storefront,
                                contentDescription = null,
                                tint = RoyalBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.ownerReminderCardTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RoyalBluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = String.format(
                                        strings.ownerReminderCardSubtitle,
                                        ownerMobile.ifBlank { strings.mobileLabel }
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (isPreferredWhatsApp) {
                                        onSendOwnerWhatsApp()
                                    } else {
                                        onSendOwnerSms()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPreferredWhatsApp) EmeraldAction else RoyalBluePrimary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("auto_send_owner_primary_btn")
                            ) {
                                Icon(
                                    imageVector = if (isPreferredWhatsApp) Icons.Filled.Share else Icons.Filled.Sms,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${strings.sendOwnerSummaryBtn} (${if (isPreferredWhatsApp) strings.channelWhatsappQr else strings.channelTextSms})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, BorderHairline)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (isPreferredWhatsApp) {
                                            onSendOwnerSms()
                                        } else {
                                            onSendOwnerWhatsApp()
                                        }
                                    },
                                    modifier = Modifier
                                        .size(42.dp)
                                        .testTag("auto_send_owner_alt_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isPreferredWhatsApp) Icons.Filled.Sms else Icons.Filled.Share,
                                        contentDescription = if (isPreferredWhatsApp) strings.sendSmsReminderBtn else strings.sendWhatsappReminderBtn,
                                        tint = if (isPreferredWhatsApp) RoyalBluePrimary else EmeraldAction,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    text = String.format(strings.autoReminderCycleNote, reminderIntervalDays),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("auto_reminder_dismiss_btn")
                    ) {
                        Text(
                            text = strings.remindLaterBtn,
                            color = RoyalBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
