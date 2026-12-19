package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.localization.HipStrings
import com.example.data.model.AppLanguage
import com.example.data.payment.RazorpaySubscriptionManager
import com.example.data.payment.SubscriptionPlan
import com.example.ui.theme.AmberProContainer
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnAmberProContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.RoyalBluePrimary
import com.example.util.IndianCurrencyFormatter
import com.example.util.UpiQrUtils

@Composable
fun HipTopBar(
    strings: HipStrings,
    activeLanguage: AppLanguage,
    proEnabled: Boolean,
    isStarterPlan: Boolean = false,
    onLanguageSelected: (AppLanguage) -> Unit,
    onProBadgeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = RoyalBluePrimary,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_hip_launcher_src_1796925173009),
                        contentDescription = strings.appName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(6.dp))
                        val badgeBg = when {
                            isStarterPlan -> RoyalBlueContainer
                            proEnabled -> EmeraldAction
                            else -> AmberProContainer
                        }
                        val badgeFg = when {
                            isStarterPlan -> RoyalBluePrimary
                            proEnabled -> Color.White
                            else -> OnAmberProContainer
                        }
                        val badgeText = when {
                            isStarterPlan -> strings.starterActiveBadge
                            proEnabled -> strings.proActiveBadge
                            else -> strings.proBadge
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = badgeBg,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onProBadgeClick)
                                .testTag("hip_pro_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = badgeText,
                                    tint = badgeFg,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeFg,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            LanguageSwitcherPill(
                activeLanguage = activeLanguage,
                onLanguageSelected = onLanguageSelected,
                onDarkBackground = true
            )
        }
    }
}

@Composable
fun LanguageSwitcherPill(
    activeLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onDarkBackground: Boolean = false,
    modifier: Modifier = Modifier
) {
    val containerColor = if (onDarkBackground) {
        RoyalBlueDark.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val borderColor = if (onDarkBackground) {
        Color.White.copy(alpha = 0.22f)
    } else {
        BorderHairline
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.testTag("language_switcher_pill")
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == activeLanguage
                val chipBg = when {
                    selected && onDarkBackground -> Color.White
                    selected && !onDarkBackground -> RoyalBluePrimary
                    else -> Color.Transparent
                }
                val textColor = when {
                    selected && onDarkBackground -> RoyalBluePrimary
                    selected && !onDarkBackground -> Color.White
                    onDarkBackground -> Color.White.copy(alpha = 0.88f)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(chipBg)
                        .clickable { onLanguageSelected(lang) }
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                        .testTag("lang_pill_${lang.code.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lang.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun DynamicUpiQrCard(
    upiUri: String,
    upiId: String,
    grandTotal: Double,
    strings: HipStrings,
    isPaid: Boolean = false,
    modifier: Modifier = Modifier
) {
    val qrBitmap: Bitmap? = remember(upiUri) {
        if (upiUri.isNotBlank()) UpiQrUtils.generateQrBitmap(upiUri, 520) else null
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = EmeraldContainer.copy(alpha = 0.45f)),
        border = BorderStroke(1.5.dp, EmeraldAction.copy(alpha = if (isPaid) 0.75f else 0.4f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isPaid) Icons.Filled.CheckCircle else Icons.Filled.QrCode2,
                    contentDescription = if (isPaid) strings.statusPaid else strings.scanToPayTitle,
                    tint = EmeraldAction,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isPaid) strings.statusPaid else strings.scanToPayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = OnEmeraldContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.scanToPaySubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OnEmeraldContainer.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))

            if (qrBitmap != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    border = BorderStroke(
                        width = if (isPaid) 2.dp else 1.dp,
                        color = if (isPaid) EmeraldAction else BorderHairline
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .size(196.dp)
                            .padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = strings.scanToPayTitle,
                            modifier = Modifier
                                .size(176.dp)
                                .testTag("dynamic_upi_qr_image")
                        )
                        if (isPaid) {
                            Box(
                                modifier = Modifier
                                    .size(176.dp)
                                    .background(Color.White.copy(alpha = 0.68f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EmeraldContainer.copy(alpha = 0.96f),
                                    border = BorderStroke(2.5.dp, EmeraldAction),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier
                                        .rotate(-14f)
                                        .testTag("qr_paid_stamp")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = strings.statusPaid,
                                            tint = EmeraldAction,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = strings.statusPaid,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OnEmeraldContainer,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = IndianCurrencyFormatter.formatInr(grandTotal),
                    style = MaterialTheme.typography.headlineSmall,
                    color = EmeraldAction,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "UPI: $upiId",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnEmeraldContainer
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.upiNotConfiguredHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun HipProUpgradeModal(
    strings: HipStrings,
    activeLanguage: AppLanguage,
    userId: String?,
    userDisplayName: String?,
    userEmail: String?,
    userMobile: String?,
    shopName: String?,
    proEnabled: Boolean,
    proPlanId: String,
    proPaymentId: String,
    proValidUntilKey: String,
    monthlyBillCount: Int,
    limitTriggered: Boolean,
    featureLockMessage: String? = null,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    var selectedPlan by remember {
        mutableStateOf(
            when {
                !featureLockMessage.isNullOrBlank() -> SubscriptionPlan.MONTHLY
                else -> SubscriptionPlan.fromId(proPlanId) ?: SubscriptionPlan.MONTHLY
            }
        )
    }
    var activeLegalPage by remember { mutableStateOf<LegalPolicyPage?>(null) }
    val isRazorpayConfigured = remember { RazorpaySubscriptionManager.isKeyConfigured() }
    val isRazorpayTestMode = remember { RazorpaySubscriptionManager.isTestMode() }

    if (activeLegalPage != null) {
        LegalPolicyModal(
            initialPage = activeLegalPage!!,
            strings = strings,
            activeLanguage = activeLanguage,
            onDismiss = { activeLegalPage = null }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .testTag("hip_pro_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Premium royal blue header band
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(RoyalBluePrimary, RoyalBlueDark)
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(end = 36.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = strings.proBadge,
                                tint = AmberProContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (limitTriggered) strings.freeLimitReachedTitle else strings.proModalTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when {
                                !featureLockMessage.isNullOrBlank() -> featureLockMessage
                                limitTriggered -> strings.freeLimitReachedBody
                                else -> strings.proModalSubtitle
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        if (isRazorpayTestMode) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AmberProContainer
                            ) {
                                Text(
                                    text = strings.razorpayTestModeBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnAmberProContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag("pro_modal_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.closeBtn,
                            tint = Color.White
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quota or Active Subscription Receipt Pill
                    val isStarterActive = proEnabled && proPlanId.equals(SubscriptionPlan.STARTER_MONTHLY.id, ignoreCase = true)
                    val statusBg = when {
                        isStarterActive -> RoyalBlueContainer
                        proEnabled -> EmeraldContainer
                        else -> AmberProContainer.copy(alpha = 0.65f)
                    }
                    val statusFg = when {
                        isStarterActive -> RoyalBluePrimary
                        proEnabled -> OnEmeraldContainer
                        else -> OnAmberProContainer
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = statusBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (proEnabled) {
                                    val activeBadge = if (isStarterActive) {
                                        strings.starterActiveBadge
                                    } else {
                                        strings.proActiveBadge
                                    }
                                    val activePlanLabel = when (SubscriptionPlan.fromId(proPlanId)) {
                                        SubscriptionPlan.STARTER_MONTHLY -> strings.planStarterPrice
                                        SubscriptionPlan.YEARLY -> strings.planYearlyPrice
                                        SubscriptionPlan.MONTHLY -> strings.planMonthlyPrice
                                        null -> strings.proPriceLabel
                                    }
                                    "$activeBadge • $activePlanLabel"
                                } else {
                                    String.format(strings.freeQuotaBanner, monthlyBillCount)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = statusFg,
                                fontWeight = FontWeight.Bold
                            )
                            if (proEnabled && proValidUntilKey.isNotBlank()) {
                                Text(
                                    text = String.format(strings.proValidUntilLabel, proValidUntilKey),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = statusFg
                                )
                            }
                            if (proEnabled && proPaymentId.isNotBlank()) {
                                Text(
                                    text = String.format(strings.proReceiptIdLabel, proPaymentId),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusFg.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    // Free Plan reference row
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.planFreeTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.planFreeDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.planFreePrice,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // 3-Tier Paid Plan Selector Cards
                    SubscriptionPlanTierCard(
                        title = strings.planStarterTitle,
                        price = strings.planStarterPrice,
                        description = strings.planStarterDesc,
                        badge = strings.planStarterBadge,
                        badgeColor = RoyalBlueContainer,
                        badgeTextColor = RoyalBluePrimary,
                        selected = selectedPlan == SubscriptionPlan.STARTER_MONTHLY,
                        onClick = { selectedPlan = SubscriptionPlan.STARTER_MONTHLY },
                        modifier = Modifier.testTag("plan_starter_card")
                    )

                    SubscriptionPlanTierCard(
                        title = strings.planProMonthlyTitle,
                        price = strings.planMonthlyPrice,
                        description = strings.planProMonthlyDesc,
                        badge = strings.planPopularBadge,
                        badgeColor = AmberProContainer,
                        badgeTextColor = OnAmberProContainer,
                        selected = selectedPlan == SubscriptionPlan.MONTHLY,
                        onClick = { selectedPlan = SubscriptionPlan.MONTHLY },
                        modifier = Modifier.testTag("plan_monthly_card")
                    )

                    SubscriptionPlanTierCard(
                        title = strings.planProYearlyTitle,
                        price = strings.planYearlyPrice,
                        description = strings.planProYearlyDesc,
                        badge = strings.planBestValueBadge,
                        badgeColor = EmeraldContainer,
                        badgeTextColor = OnEmeraldContainer,
                        selected = selectedPlan == SubscriptionPlan.YEARLY,
                        onClick = { selectedPlan = SubscriptionPlan.YEARLY },
                        modifier = Modifier.testTag("plan_yearly_card")
                    )

                    // Primary Dynamic Razorpay Checkout Button
                    Button(
                        onClick = {
                            if (!isRazorpayConfigured) {
                                onShowMessage(strings.razorpayKeyMissingMsg)
                            } else if (activity == null) {
                                onShowMessage("Unable to open Razorpay checkout right now.")
                            } else {
                                val launchResult = RazorpaySubscriptionManager.startSubscriptionCheckout(
                                    activity = activity,
                                    plan = selectedPlan,
                                    userId = userId,
                                    userEmail = userEmail,
                                    userMobile = userMobile,
                                    shopName = shopName
                                )
                                launchResult.onFailure { err ->
                                    val msg = if (err.message == "RAZORPAY_KEY_NOT_CONFIGURED") {
                                        strings.razorpayKeyMissingMsg
                                    } else {
                                        String.format(
                                            strings.proPaymentFailedPrefix,
                                            err.localizedMessage ?: "Checkout error"
                                        )
                                    }
                                    onShowMessage(msg)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("pro_pay_razorpay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = String.format(strings.payWithRazorpayBtn, selectedPlan.priceInr),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = strings.razorpaySecuredNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    LegalPolicyFooterLinks(
                        strings = strings,
                        onOpenPage = { activeLegalPage = it }
                    )

                    if (!isRazorpayConfigured) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AmberProContainer.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, AmberProContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.razorpayKeyMissingMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnAmberProContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(strings.closeBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionPlanTierCard(
    title: String,
    price: String,
    description: String,
    badge: String?,
    badgeColor: Color,
    badgeTextColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) RoyalBlueContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) RoyalBluePrimary else BorderHairline
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (selected) RoyalBluePrimary else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (selected) RoyalBluePrimary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!badge.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = badgeColor
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeTextColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = price,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) RoyalBluePrimary else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 24.dp)
            )
        }
    }
}
