package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.localization.HipStrings
import com.example.data.model.BillType
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberPro
import com.example.ui.theme.AmberProContainer
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnAmberProContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.viewmodel.HipFreemiumConfig

@Composable
fun BusinessProfileScreen(
    strings: HipStrings,
    profile: UserProfile?,
    userEmail: String?,
    todayBillCount: Int,
    isSaving: Boolean,
    onSaveProfile: (
        shopName: String,
        ownerName: String,
        mobile: String,
        address: String,
        gstNumber: String,
        upiId: String,
        defaultBillType: BillType
    ) -> Unit,
    onOpenProModal: () -> Unit,
    onSignOut: () -> Unit
) {
    var shopName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var gstNumber by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }
    var defaultBillType by remember { mutableStateOf(BillType.ESTIMATE) }
    var initializedFromCloud by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        if (profile != null && !initializedFromCloud) {
            shopName = profile.shopName
            ownerName = profile.ownerName
            mobile = profile.mobile
            address = profile.address
            gstNumber = profile.gstNumber
            upiId = profile.upiId
            defaultBillType = BillType.fromCode(profile.defaultBillType)
            initializedFromCloud = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Pro Status Card
            val proEnabled = profile?.proEnabled == true
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (proEnabled) EmeraldContainer else AmberProContainer
                ),
                border = BorderStroke(
                    1.dp,
                    if (proEnabled) EmeraldAction.copy(alpha = 0.4f) else AmberPro.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenProModal)
                    .testTag("profile_pro_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = strings.proBadge,
                        tint = if (proEnabled) OnEmeraldContainer else OnAmberProContainer,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (proEnabled) strings.proActiveBadge else strings.proModalTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (proEnabled) OnEmeraldContainer else OnAmberProContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (proEnabled) {
                                strings.proFeature1
                            } else {
                                String.format(
                                    strings.freeQuotaBanner,
                                    todayBillCount.coerceAtMost(HipFreemiumConfig.FREE_DAILY_INVOICE_LIMIT)
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (proEnabled) OnEmeraldContainer else OnAmberProContainer
                        )
                    }
                }
            }

            // Business Profile Setup Form Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderHairline),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.profileTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalBluePrimary
                    )
                    Text(
                        text = strings.profileSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = shopName,
                        onValueChange = { shopName = it.take(100) },
                        label = { Text(strings.shopNameLabel) },
                        placeholder = { Text(strings.shopNamePlaceholder) },
                        leadingIcon = { Icon(Icons.Filled.Storefront, null, tint = RoyalBluePrimary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_shop_name_input")
                    )

                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it.take(100) },
                        label = { Text(strings.ownerNameLabel) },
                        placeholder = { Text(strings.ownerNamePlaceholder) },
                        leadingIcon = { Icon(Icons.Filled.Person, null, tint = RoyalBluePrimary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_owner_name_input")
                    )

                    OutlinedTextField(
                        value = mobile,
                        onValueChange = { mobile = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }.take(20) },
                        label = { Text(strings.mobileLabel) },
                        placeholder = { Text(strings.mobilePlaceholder) },
                        leadingIcon = { Icon(Icons.Filled.Phone, null, tint = RoyalBluePrimary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_mobile_input")
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it.take(300) },
                        label = { Text(strings.addressLabel) },
                        placeholder = { Text(strings.addressPlaceholder) },
                        leadingIcon = { Icon(Icons.Filled.LocationOn, null, tint = RoyalBluePrimary) },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_address_input")
                    )

                    OutlinedTextField(
                        value = gstNumber,
                        onValueChange = { gstNumber = it.uppercase().take(25) },
                        label = { Text(strings.gstNumberLabel) },
                        placeholder = { Text(strings.gstNumberPlaceholder) },
                        leadingIcon = { Icon(Icons.Filled.Receipt, null, tint = RoyalBluePrimary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_gst_input")
                    )

                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it.trim().take(100) },
                        label = { Text(strings.upiIdLabel) },
                        placeholder = { Text(strings.upiIdPlaceholder) },
                        leadingIcon = { Icon(Icons.Filled.AccountBalanceWallet, null, tint = EmeraldAction) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_upi_input")
                    )

                    // Default Bill Type Toggle
                    Text(
                        text = strings.defaultBillModeLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileModeChip(
                            label = strings.estimateKaccha,
                            selected = defaultBillType == BillType.ESTIMATE,
                            onClick = { defaultBillType = BillType.ESTIMATE },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_mode_estimate")
                        )
                        ProfileModeChip(
                            label = strings.taxInvoiceGst,
                            selected = defaultBillType == BillType.TAX_INVOICE,
                            onClick = { defaultBillType = BillType.TAX_INVOICE },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_mode_tax")
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            onSaveProfile(
                                shopName,
                                ownerName,
                                mobile,
                                address,
                                gstNumber,
                                upiId,
                                defaultBillType
                            )
                        },
                        enabled = !isSaving,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("save_profile_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Icon(Icons.Filled.Save, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.saveProfileBtn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Account & Sign Out Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userEmail ?: "Google Account",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Cloud Sync Enabled",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldAction
                        )
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = strings.signOut,
                            tint = ErrorCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.signOut, color = ErrorCrimson, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) RoyalBluePrimary else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (selected) RoyalBluePrimary else BorderHairline),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
