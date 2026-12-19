package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.localization.HipStrings
import com.example.data.model.AppLanguage
import com.example.data.model.AutoReminderChannel
import com.example.data.model.BillType
import com.example.data.model.UserProfile
import com.example.data.model.WhatsAppAppPreference
import com.example.ui.components.LegalAndSupportSectionCard
import com.example.ui.components.LegalPolicyModal
import com.example.ui.components.LegalPolicyPage
import com.example.util.InvoiceShareUtils
import com.example.util.PaymentReminderScheduler
import com.example.ui.theme.AmberPro
import com.example.ui.theme.AmberProContainer
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnAmberProContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.viewmodel.HipFreemiumConfig

@Composable
fun BusinessProfileScreen(
    strings: HipStrings,
    activeLanguage: AppLanguage,
    profile: UserProfile?,
    userEmail: String?,
    monthlyBillCount: Int,
    savedProductCount: Int,
    isSaving: Boolean,
    onSaveProfile: (
        shopName: String,
        ownerName: String,
        mobile: String,
        address: String,
        gstNumber: String,
        upiId: String,
        defaultBillType: BillType,
        reminderIntervalDays: Int,
        autoReminderEnabled: Boolean,
        autoReminderChannel: AutoReminderChannel,
        whatsappApp: WhatsAppAppPreference
    ) -> Unit,
    onOpenProductsPage: () -> Unit,
    onShowMessage: (String) -> Unit,
    onOpenProModal: () -> Unit,
    onOpenProUpgradeForFeature: (String) -> Unit = { onOpenProModal() },
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val installedWhatsApp = remember(context) {
        InvoiceShareUtils.detectInstalledWhatsAppApps(context)
    }
    var shopName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var gstNumber by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }
    var defaultBillType by remember { mutableStateOf(BillType.ESTIMATE) }
    var reminderIntervalDays by remember { mutableStateOf(7) }
    var customReminderText by remember { mutableStateOf("7") }
    var autoReminderEnabled by remember { mutableStateOf(true) }
    var autoReminderChannel by remember { mutableStateOf(AutoReminderChannel.WHATSAPP) }
    var whatsappApp by remember { mutableStateOf(WhatsAppAppPreference.ASK) }
    var initializedFromCloud by remember { mutableStateOf(false) }
    var activeLegalPage by remember { mutableStateOf<LegalPolicyPage?>(null) }

    if (activeLegalPage != null) {
        LegalPolicyModal(
            initialPage = activeLegalPage!!,
            strings = strings,
            activeLanguage = activeLanguage,
            onDismiss = { activeLegalPage = null }
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            onShowMessage(strings.notificationPermissionDeniedMsg)
        }
    }

    LaunchedEffect(profile) {
        if (profile != null && !initializedFromCloud) {
            shopName = profile.shopName
            ownerName = profile.ownerName
            mobile = profile.mobile
            address = profile.address
            gstNumber = profile.gstNumber
            upiId = profile.upiId
            defaultBillType = if (profile.hasGstNumber) {
                BillType.fromCode(profile.defaultBillType)
            } else {
                BillType.ESTIMATE
            }
            reminderIntervalDays = profile.effectiveReminderDays
            customReminderText = profile.effectiveReminderDays.toString()
            autoReminderEnabled = profile.autoReminderEnabled
            autoReminderChannel = profile.effectiveAutoReminderChannel
            whatsappApp = profile.effectiveWhatsAppApp
            initializedFromCloud = true
        }
    }

    val hasGstInput = gstNumber.trim().isNotBlank()
    val effectiveReminderDays = customReminderText.toIntOrNull()?.coerceIn(1, 3650) ?: reminderIntervalDays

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
            // Plan Status Card (Free vs Basic Active vs PRO Active)
            val proEnabled = profile?.proEnabled == true
            val isStarterPlan = profile?.isStarterPlan == true
            val canUsePro = profile?.canUseProFeatures != false
            val statusBg = when {
                isStarterPlan -> RoyalBlueContainer
                proEnabled -> EmeraldContainer
                else -> AmberProContainer
            }
            val statusBorder = when {
                isStarterPlan -> RoyalBluePrimary.copy(alpha = 0.4f)
                proEnabled -> EmeraldAction.copy(alpha = 0.4f)
                else -> AmberPro.copy(alpha = 0.4f)
            }
            val statusFg = when {
                isStarterPlan -> RoyalBluePrimary
                proEnabled -> OnEmeraldContainer
                else -> OnAmberProContainer
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = statusBg),
                border = BorderStroke(1.dp, statusBorder),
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
                        tint = statusFg,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                isStarterPlan -> strings.starterActiveBadge
                                proEnabled -> strings.proActiveBadge
                                else -> strings.proModalTitle
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = statusFg,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                isStarterPlan -> strings.planStarterDesc
                                proEnabled -> strings.proFeature1
                                else -> String.format(
                                    strings.freeQuotaBanner,
                                    monthlyBillCount.coerceAtMost(HipFreemiumConfig.FREE_MONTHLY_INVOICE_LIMIT)
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = statusFg
                        )
                    }
                }
            }

            // Shop Product Catalog & Auto-Rate Fill Entry Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, RoyalBluePrimary.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenProductsPage)
                    .testTag("open_shop_products_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RoyalBlueContainer,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Inventory2,
                                contentDescription = strings.shopProductsCardTitle,
                                tint = RoyalBluePrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.shopProductsCardTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalBluePrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = EmeraldContainer
                            ) {
                                Text(
                                    text = String.format(strings.shopProductsCountBadge, savedProductCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = strings.shopProductsCardSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = RoyalBluePrimary,
                        modifier = Modifier.size(24.dp)
                    )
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

                    // Shop WhatsApp App Selector (WhatsApp vs WhatsApp Business vs Ask Each Time)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_whatsapp_app_section")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.shopWhatsappAppTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = OnEmeraldContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (mobile.trim().isNotBlank()) {
                                    String.format(strings.shopWhatsappAppSubtitle, mobile.trim())
                                } else {
                                    strings.shopWhatsappAppSubtitleNoNum
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ProfileModeChip(
                                    label = strings.waAppStandard,
                                    selected = whatsappApp == WhatsAppAppPreference.WHATSAPP,
                                    locked = false,
                                    onClick = { whatsappApp = WhatsAppAppPreference.WHATSAPP },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_wa_app_whatsapp")
                                )
                                ProfileModeChip(
                                    label = strings.waAppBusiness,
                                    selected = whatsappApp == WhatsAppAppPreference.WHATSAPP_BUSINESS,
                                    locked = false,
                                    onClick = { whatsappApp = WhatsAppAppPreference.WHATSAPP_BUSINESS },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_wa_app_business")
                                )
                                ProfileModeChip(
                                    label = strings.waAppAskEachTime,
                                    selected = whatsappApp == WhatsAppAppPreference.ASK,
                                    locked = false,
                                    onClick = { whatsappApp = WhatsAppAppPreference.ASK },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_wa_app_ask")
                                )
                            }
                            val detectedText = when {
                                installedWhatsApp.hasBoth -> strings.waDetectedBoth
                                installedWhatsApp.hasWhatsAppBusiness -> strings.waDetectedOnlyBusiness
                                installedWhatsApp.hasWhatsApp -> strings.waDetectedOnlyStandard
                                else -> strings.waDetectedNone
                            }
                            Text(
                                text = detectedText,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnEmeraldContainer,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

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
                        onValueChange = { next ->
                            gstNumber = next.uppercase().take(25)
                            if (gstNumber.trim().isBlank() && defaultBillType == BillType.TAX_INVOICE) {
                                defaultBillType = BillType.ESTIMATE
                            }
                        },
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

                    // Default Bill Type Toggle (GST mode enabled only when GST Number is present)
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
                            selected = !hasGstInput || defaultBillType == BillType.ESTIMATE,
                            locked = false,
                            onClick = { defaultBillType = BillType.ESTIMATE },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_mode_estimate")
                        )
                        ProfileModeChip(
                            label = strings.taxInvoiceGst,
                            selected = hasGstInput && defaultBillType == BillType.TAX_INVOICE,
                            locked = !hasGstInput,
                            onClick = {
                                if (hasGstInput) {
                                    defaultBillType = BillType.TAX_INVOICE
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_mode_tax")
                        )
                    }

                    if (!hasGstInput) {
                        Text(
                            text = strings.gstLockedHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Pending Payment Reminder Schedule Customization Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderHairline),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_reminder_settings_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = AmberPro,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.reminderSectionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = RoyalBluePrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.reminderSectionSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Auto-Reminder ON/OFF Toggle (Locked under Pro for Starter ₹49 users; unlocked for Free 10-bill trial & Pro)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (canUsePro && autoReminderEnabled) EmeraldContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(
                            1.dp,
                            if (canUsePro && autoReminderEnabled) EmeraldAction.copy(alpha = 0.4f) else BorderHairline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .let { mod ->
                                if (!canUsePro) {
                                    mod.clickable {
                                        onOpenProUpgradeForFeature(
                                            String.format(strings.proFeatureLockedUpgrade, strings.autoReminderToggleTitle)
                                        )
                                    }
                                } else mod
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = strings.autoReminderToggleTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (canUsePro && autoReminderEnabled) OnEmeraldContainer else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (!canUsePro) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = AmberProContainer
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
                                Text(
                                    text = strings.autoReminderToggleSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Switch(
                                checked = canUsePro && autoReminderEnabled,
                                onCheckedChange = { checked ->
                                    if (!canUsePro) {
                                        onOpenProUpgradeForFeature(
                                            String.format(strings.proFeatureLockedUpgrade, strings.autoReminderToggleTitle)
                                        )
                                        return@Switch
                                    }
                                    autoReminderEnabled = checked
                                    if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !PaymentReminderScheduler.hasNotificationPermission(context)
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldAction
                                ),
                                modifier = Modifier.testTag("profile_auto_reminder_switch")
                            )
                        }
                    }

                    // Preferred Auto-Reminder Channel (WhatsApp QR vs Text / SMS)
                    Text(
                        text = strings.autoReminderChannelLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileModeChip(
                            label = strings.channelWhatsappQr,
                            selected = autoReminderChannel == AutoReminderChannel.WHATSAPP,
                            locked = false,
                            onClick = { autoReminderChannel = AutoReminderChannel.WHATSAPP },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reminder_channel_whatsapp")
                        )
                        ProfileModeChip(
                            label = strings.channelTextSms,
                            selected = autoReminderChannel == AutoReminderChannel.SMS,
                            locked = false,
                            onClick = { autoReminderChannel = AutoReminderChannel.SMS },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reminder_channel_sms")
                        )
                    }

                    // Preset Row 1: 1 Week, 15 Days, 1 Month
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val row1 = listOf(
                            7 to strings.reminderPreset1Week,
                            15 to strings.reminderPreset15Days,
                            30 to strings.reminderPreset1Month
                        )
                        row1.forEach { (days, label) ->
                            ProfileModeChip(
                                label = label,
                                selected = effectiveReminderDays == days,
                                locked = false,
                                onClick = {
                                    reminderIntervalDays = days
                                    customReminderText = days.toString()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reminder_preset_$days")
                            )
                        }
                    }

                    // Preset Row 2: 3 Months, 6 Months
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val row2 = listOf(
                            90 to strings.reminderPreset3Months,
                            180 to strings.reminderPreset6Months
                        )
                        row2.forEach { (days, label) ->
                            ProfileModeChip(
                                label = label,
                                selected = effectiveReminderDays == days,
                                locked = false,
                                onClick = {
                                    reminderIntervalDays = days
                                    customReminderText = days.toString()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reminder_preset_$days")
                            )
                        }
                    }

                    // Custom Days numeric input (1 to 3650 days)
                    OutlinedTextField(
                        value = customReminderText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(4)
                            customReminderText = digits
                            digits.toIntOrNull()?.let { parsed ->
                                if (parsed in 1..3650) {
                                    reminderIntervalDays = parsed
                                }
                            }
                        },
                        label = { Text(strings.reminderCustomDaysLabel) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = RoyalBluePrimary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_reminder_custom_days_input")
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberProContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = String.format(strings.reminderSummaryCaption, effectiveReminderDays),
                            style = MaterialTheme.typography.bodySmall,
                            color = OnAmberProContainer,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }

                    Button(
                        onClick = {
                            onSaveProfile(
                                shopName,
                                ownerName,
                                mobile,
                                address,
                                gstNumber,
                                upiId,
                                if (hasGstInput) defaultBillType else BillType.ESTIMATE,
                                effectiveReminderDays,
                                autoReminderEnabled,
                                autoReminderChannel,
                                whatsappApp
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

            // Support, Pricing & Policies Card (Pricing, Contact Us, Privacy, Terms, Refund Policy)
            LegalAndSupportSectionCard(
                strings = strings,
                onOpenPage = { page -> activeLegalPage = page }
            )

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
    locked: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when {
            locked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            selected -> RoyalBluePrimary
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(1.dp, if (selected && !locked) RoyalBluePrimary else BorderHairline),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .then(if (locked) Modifier else Modifier.clickable(onClick = onClick))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (locked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = when {
                    locked -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    selected -> Color.White
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
