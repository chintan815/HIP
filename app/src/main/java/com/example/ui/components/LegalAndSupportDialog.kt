package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactSupport
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.localization.HipStrings
import com.example.data.model.AppLanguage
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.RoyalBluePrimary

private const val SUPPORT_EMAIL = "hipofficialforcustomer@gmail.com"
private const val SUPPORT_HOURS = "Mon – Sat, 10:00 AM – 7:00 PM IST"
private const val POLICY_LAST_UPDATED = "December 2026"

enum class LegalPolicyPage {
    PRICING,
    CONTACT_US,
    PRIVACY_POLICY,
    TERMS_AND_CONDITIONS,
    REFUND_POLICY
}

private data class PolicySection(
    val heading: String,
    val body: String
)

private fun LegalPolicyPage.title(strings: HipStrings): String = when (this) {
    LegalPolicyPage.PRICING -> strings.policyPricingTitle
    LegalPolicyPage.CONTACT_US -> strings.policyContactTitle
    LegalPolicyPage.PRIVACY_POLICY -> strings.policyPrivacyTitle
    LegalPolicyPage.TERMS_AND_CONDITIONS -> strings.policyTermsTitle
    LegalPolicyPage.REFUND_POLICY -> strings.policyRefundTitle
}

private fun LegalPolicyPage.icon(): ImageVector = when (this) {
    LegalPolicyPage.PRICING -> Icons.Filled.WorkspacePremium
    LegalPolicyPage.CONTACT_US -> Icons.Filled.ContactSupport
    LegalPolicyPage.PRIVACY_POLICY -> Icons.Filled.Policy
    LegalPolicyPage.TERMS_AND_CONDITIONS -> Icons.Filled.Description
    LegalPolicyPage.REFUND_POLICY -> Icons.Filled.AssignmentReturn
}

@Composable
fun LegalAndSupportSectionCard(
    strings: HipStrings,
    onOpenPage: (LegalPolicyPage) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_legal_support_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = strings.legalSectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = RoyalBluePrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.legalSectionSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(10.dp))

            LegalPolicyPage.entries.forEachIndexed { index, page ->
                if (index > 0) {
                    HorizontalDivider(
                        color = BorderHairline.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { onOpenPage(page) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("legal_row_${page.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RoyalBlueContainer.copy(alpha = 0.7f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = page.icon(),
                                contentDescription = page.title(strings),
                                tint = RoyalBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = page.title(strings),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LegalPolicyFooterLinks(
    strings: HipStrings,
    onOpenPage: (LegalPolicyPage) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LegalPolicyPage.entries.forEach { page ->
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onOpenPage(page) }
                    .testTag("footer_legal_${page.name.lowercase()}")
            ) {
                Text(
                    text = page.title(strings),
                    style = MaterialTheme.typography.labelSmall,
                    color = RoyalBluePrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun LegalPolicyModal(
    initialPage: LegalPolicyPage,
    strings: HipStrings,
    activeLanguage: AppLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedPage by remember(initialPage) { mutableStateOf(initialPage) }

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
                .padding(horizontal = 16.dp, vertical = 22.dp)
                .testTag("legal_policy_modal")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(RoyalBluePrimary, RoyalBlueDark))
                        )
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 36.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = selectedPage.icon(),
                            contentDescription = selectedPage.title(strings),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = selectedPage.title(strings),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${strings.appName} • ${strings.appSubtitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag("legal_modal_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.closeBtn,
                            tint = Color.White
                        )
                    }
                }

                // 5-Tab Switcher Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LegalPolicyPage.entries.forEach { page ->
                        val active = page == selectedPage
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) RoyalBluePrimary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (active) RoyalBluePrimary else BorderHairline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedPage = page }
                                .testTag("legal_tab_${page.name.lowercase()}")
                        ) {
                            Text(
                                text = page.title(strings),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = BorderHairline)

                // Scrollable Content Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedPage) {
                        LegalPolicyPage.PRICING -> PricingPolicyContent(strings, activeLanguage)
                        LegalPolicyPage.CONTACT_US -> ContactUsContent(
                            strings = strings,
                            activeLanguage = activeLanguage,
                            onEmailSupport = {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$SUPPORT_EMAIL")).apply {
                                    putExtra(Intent.EXTRA_SUBJECT, "HIP (Hisab In Pocket) — Support Request")
                                }
                                runCatching { context.startActivity(intent) }
                            }
                        )
                        LegalPolicyPage.PRIVACY_POLICY -> PolicySectionsList(
                            sections = privacyPolicySections(activeLanguage),
                            footerNote = "Last updated: $POLICY_LAST_UPDATED • Support: $SUPPORT_EMAIL"
                        )
                        LegalPolicyPage.TERMS_AND_CONDITIONS -> PolicySectionsList(
                            sections = termsSections(activeLanguage),
                            footerNote = "Last updated: $POLICY_LAST_UPDATED • Support: $SUPPORT_EMAIL"
                        )
                        LegalPolicyPage.REFUND_POLICY -> PolicySectionsList(
                            sections = refundPolicySections(activeLanguage),
                            footerNote = "Last updated: $POLICY_LAST_UPDATED • Support: $SUPPORT_EMAIL"
                        )
                    }
                }

                HorizontalDivider(color = BorderHairline)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("legal_modal_done_button")
                    ) {
                        Text(
                            text = strings.closeBtn,
                            color = RoyalBluePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PricingPolicyContent(
    strings: HipStrings,
    activeLanguage: AppLanguage
) {
    val freeSubtitle = when (activeLanguage) {
        AppLanguage.GU -> "દર મહિને 10 ફ્રી બિલ, શોપ પ્રોડક્ટ કેટલોગ, UPI QR કોડ, A4 / 80mm PDF, WhatsApp શેરિંગ અને ક્લાઉડ બેકઅપ."
        AppLanguage.HI -> "हर महीने 10 फ़्री बिल, शॉप प्रोडक्ट कैटलॉग, UPI QR कोड, A4 / 80mm PDF, WhatsApp शेयरिंग और क्लाउड बैकअप।"
        AppLanguage.EN -> "10 free bills every month, shop product catalog with auto-rate fill, dynamic UPI QR codes, A4 / 80mm PDFs, WhatsApp sharing, and cloud backup."
    }
    val starterSubtitle = when (activeLanguage) {
        AppLanguage.GU -> strings.planStarterDesc
        AppLanguage.HI -> strings.planStarterDesc
        AppLanguage.EN -> strings.planStarterDesc
    }
    val proSubtitle = when (activeLanguage) {
        AppLanguage.GU -> strings.planProMonthlyDesc
        AppLanguage.HI -> strings.planProMonthlyDesc
        AppLanguage.EN -> strings.planProMonthlyDesc
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${strings.planFreeTitle} — ${strings.planFreePrice}",
                style = MaterialTheme.typography.titleSmall,
                color = RoyalBluePrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = freeSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RoyalBlueContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, RoyalBluePrimary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "${strings.planStarterTitle} — ${strings.planStarterPrice}",
                style = MaterialTheme.typography.titleSmall,
                color = RoyalBluePrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = starterSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${strings.proBadge} — ${strings.planMonthlyPrice}  |  ${strings.planYearlyPrice}",
                style = MaterialTheme.typography.titleSmall,
                color = OnEmeraldContainer,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = proSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OnEmeraldContainer
            )
            listOf(strings.proFeature1, strings.proFeature2, strings.proFeature3).forEach { feat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldAction,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = feat,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnEmeraldContainer
                    )
                }
            }
        }
    }

    Text(
        text = strings.razorpaySecuredNote,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun ContactUsContent(
    strings: HipStrings,
    activeLanguage: AppLanguage,
    onEmailSupport: () -> Unit
) {
    val intro = when (activeLanguage) {
        AppLanguage.GU -> "બિલિંગ, સબ્સ્ક્રિપ્શન, Razorpay પેમેન્ટ અથવા રિફંડ સંબંધિત કોઈપણ મદદ માટે નીચેની વિગતો પર અમારો સંપર્ક કરો."
        AppLanguage.HI -> "बिलिंग, सब्सक्रिप्शन, Razorpay पेमेंट या रिफंड से जुड़ी किसी भी सहायता के लिए नीचे दिए विवरण पर हमसे संपर्क करें।"
        AppLanguage.EN -> "For any assistance regarding billing, HIP Pro subscriptions, Razorpay payments, or refund requests, please reach out using the support details below."
    }
    val responseText = when (activeLanguage) {
        AppLanguage.GU -> "સમય: $SUPPORT_HOURS\nજવાબ સમય: 24–48 કામકાજના કલાકોની અંદર"
        AppLanguage.HI -> "समय: $SUPPORT_HOURS\nउत्तर समय: 24–48 कार्य घंटों के भीतर"
        AppLanguage.EN -> "Support Hours: $SUPPORT_HOURS\nTypical Response Time: Within 24–48 business hours"
    }

    Text(
        text = intro,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RoyalBlueContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, RoyalBluePrimary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "HIP (Hisab In Pocket) Support",
                style = MaterialTheme.typography.titleSmall,
                color = RoyalBluePrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Email: $SUPPORT_EMAIL",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = responseText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Operating Region: Gujarat, India",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Button(
        onClick = onEmailSupport,
        colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("contact_email_support_button")
    ) {
        Icon(
            imageVector = Icons.Filled.Email,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = strings.emailSupportBtn,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PolicySectionsList(
    sections: List<PolicySection>,
    footerNote: String
) {
    sections.forEach { section ->
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, BorderHairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = section.heading,
                    style = MaterialTheme.typography.titleSmall,
                    color = RoyalBluePrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = section.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
    Text(
        text = footerNote,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private fun privacyPolicySections(lang: AppLanguage): List<PolicySection> = when (lang) {
    AppLanguage.GU -> listOf(
        PolicySection(
            "1. અમે કઈ માહિતી એકત્રિત કરીએ છીએ",
            "HIP (Hisab In Pocket) તમારા Google એકાઉન્ટનું નામ અને ઈમેલ, દુકાન પ્રોફાઇલ (નામ, સરનામું, મોબાઇલ, GSTIN, UPI ID) અને તમે બનાવેલા બિલની વિગતો ક્લાઉડ બેકઅપ માટે સુરક્ષિત રીતે સંગ્રહિત કરે છે."
        ),
        PolicySection(
            "2. માઇક્રોફોન અને વૉઇસ બિલિંગ",
            "જ્યારે તમે બોલીને બિલ બનાવો છો, ત્યારે ઑડિયો ફક્ત તમારા ઓર્ડરના આઇટમ, જથ્થો અને ભાવ ઓળખવા માટે પ્રોસેસ થાય છે. અમે બેકગ્રાઉન્ડમાં ઑડિયો રેકોર્ડ કરતા નથી."
        ),
        PolicySection(
            "3. પેમેન્ટ સુરક્ષા (Razorpay)",
            "બધા HIP Pro સબ્સ્ક્રિપ્શન પેમેન્ટ Razorpay દ્વારા સુરક્ષિત રીતે પ્રોસેસ થાય છે. અમે તમારા કાર્ડ નંબર, CVV, નેટબેન્કિંગ પાસવર્ડ કે UPI PIN ક્યારેય સંગ્રહિત કરતા નથી."
        ),
        PolicySection(
            "4. ડેટા સુરક્ષા અને ડિલીટ કરવાનો અધિકાર",
            "અમે તમારો ડેટા કોઈ ત્રીજા પક્ષને વેચતા નથી. તમે કોઈપણ સમયે બિલ ડિલીટ કરી શકો છો અથવા $SUPPORT_EMAIL પર ઈમેલ કરીને સંપૂર્ણ એકાઉન્ટ ડિલીટ કરવાની વિનંતી કરી શકો છો."
        )
    )
    AppLanguage.HI -> listOf(
        PolicySection(
            "1. हम कौन-सी जानकारी एकत्र करते हैं",
            "HIP (Hisab In Pocket) क्लाउड बैकअप के लिए आपके Google खाते का नाम व ईमेल, दुकान प्रोफ़ाइल (दुकान का नाम, पता, मोबाइल, GSTIN, UPI ID) और आपके बनाए गए बिलों का विवरण सुरक्षित रूप से सहेजता है।"
        ),
        PolicySection(
            "2. माइक्रोफ़ोन और वॉइस बिलिंग",
            "जब आप बोलकर बिल बनाते हैं, तो ऑडियो केवल आपके ऑर्डर के आइटम, मात्रा और भाव निकालने के लिए प्रोसेस होता है। हम बैकग्राउंड में कोई ऑडियो रिकॉर्ड नहीं करते।"
        ),
        PolicySection(
            "3. पेमेंट सुरक्षा (Razorpay)",
            "सभी HIP Pro सब्सक्रिप्शन भुगतान Razorpay के माध्यम से सुरक्षित रूप से प्रोसेस होते हैं। हम आपके कार्ड नंबर, CVV, नेटबैंकिंग पासवर्ड या UPI PIN कभी स्टोर नहीं करते।"
        ),
        PolicySection(
            "4. डेटा सुरक्षा व डिलीट करने का अधिकार",
            "हम आपका डेटा किसी तीसरे पक्ष को नहीं बेचते। आप कभी भी बिल डिलीट कर सकते हैं या $SUPPORT_EMAIL पर ईमेल भेजकर पूरा खाता हटाने का अनुरोध कर सकते हैं।"
        )
    )
    AppLanguage.EN -> listOf(
        PolicySection(
            "1. Information We Collect",
            "HIP (Hisab In Pocket) stores your Google account email/name, shop profile details (shop name, address, mobile, optional GSTIN, UPI ID), and invoices you create in your private Firebase Firestore cloud account."
        ),
        PolicySection(
            "2. Microphone & Voice Billing",
            "Microphone audio is captured only when you tap the Speak button to parse spoken order items, quantities, and rates into your invoice draft. Audio is never recorded in the background."
        ),
        PolicySection(
            "3. Payment Security (Razorpay)",
            "All HIP Pro subscription payments are processed securely by Razorpay. We never collect or store your credit/debit card numbers, CVV, banking passwords, or UPI PINs."
        ),
        PolicySection(
            "4. Data Privacy & Account Deletion",
            "We never sell or rent your personal or business data. You may delete invoices at any time in the app or request full account and data deletion by emailing $SUPPORT_EMAIL."
        )
    )
}

private fun termsSections(lang: AppLanguage): List<PolicySection> = when (lang) {
    AppLanguage.GU -> listOf(
        PolicySection(
            "1. સેવાનો ઉપયોગ",
            "HIP (Hisab In Pocket) દુકાનદારો અને વેપારીઓ માટે બિલ, એસ્ટિમેટ, PDF અને UPI QR બનાવવાની ડિજિટલ સુવિધા આપે છે. એપનો ઉપયોગ કરીને તમે આ નિયમો સ્વીકારો છો."
        ),
        PolicySection(
            "2. ફ્રી અને પેઇડ પ્લાન",
            "ફ્રી પ્લાનમાં દર મહિને 10 બિલ મળે છે. અમર્યાદિત બિલ માટે તમે Razorpay દ્વારા Starter (₹49/મહિનો), Pro માસિક (₹99/મહિનો) અથવા Pro વાર્ષિક (₹999/વર્ષ) પ્લાન લઈ શકો છો."
        ),
        PolicySection(
            "3. GST અને બિલની ચોકસાઈ",
            "તમારો GSTIN નંબર, કર દર અને બિલની વિગતો સાચી હોવાની જવાબદારી દુકાન માલિકની રહેશે. WhatsApp/SMS રિમાઇન્ડર ગ્રાહકને મોકલતા પહેલા વિગતો ચકાસી લેવી."
        ),
        PolicySection(
            "4. કાયદાકીય ક્ષેત્રાધિકાર",
            "આ નિયમો ભારતના કાયદા અનુસાર લાગુ પડશે. કોઈપણ પ્રશ્ન માટે $SUPPORT_EMAIL પર સંપર્ક કરો."
        )
    )
    AppLanguage.HI -> listOf(
        PolicySection(
            "1. सेवा का उपयोग",
            "HIP (Hisab In Pocket) दुकानदारों और व्यापारियों को बिल, एस्टिमेट, PDF और UPI QR बनाने की डिजिटल सुविधा देता है। ऐप का उपयोग करके आप इन नियमों से सहमत होते हैं।"
        ),
        PolicySection(
            "2. फ़्री और पेड प्लान",
            "फ़्री प्लान में हर महीने 10 बिल मिलते हैं। असीमित बिलों के लिए आप Razorpay द्वारा Starter (₹49/माह), Pro मासिक (₹99/माह) या Pro वार्षिक (₹999/वर्ष) प्लान ले सकते हैं।"
        ),
        PolicySection(
            "3. GST व बिल की सटीकता",
            "आपके GSTIN नंबर, टैक्स दर और बिल विवरण की सटीकता की ज़िम्मेदारी दुकान मालिक की होती है। ग्राहक को WhatsApp/SMS रिमाइंडर भेजने से पहले कृपया विवरण जांच लें।"
        ),
        PolicySection(
            "4. लागू कानून",
            "ये नियम भारत के कानूनों के अंतर्गत लागू होते हैं। किसी भी प्रश्न के लिए $SUPPORT_EMAIL पर संपर्क करें।"
        )
    )
    AppLanguage.EN -> listOf(
        PolicySection(
            "1. Use of Service",
            "HIP (Hisab In Pocket) provides digital billing, estimate/GST invoice generation, PDF export, and dynamic UPI QR tools for shopkeepers and merchants. By using the app, you agree to these terms."
        ),
        PolicySection(
            "2. Free & Paid Subscriptions",
            "Free accounts include up to 10 bills per month. Merchants can upgrade via Razorpay to Starter (₹49/month), Pro Monthly (₹99/month), or Pro Yearly (₹999/year)."
        ),
        PolicySection(
            "3. Merchant Responsibility",
            "You are responsible for verifying the accuracy of your shop details, GSTIN, tax rates, and customer billing information before issuing invoices or payment reminders."
        ),
        PolicySection(
            "4. Governing Law",
            "These terms are governed by the laws of India. For any queries or disputes, please contact $SUPPORT_EMAIL."
        )
    )
}

private fun refundPolicySections(lang: AppLanguage): List<PolicySection> = when (lang) {
    AppLanguage.GU -> listOf(
        PolicySection(
            "1. કેન્સલેશન પોલિસી",
            "HIP Pro સબ્સ્ક્રિપ્શન પ્રીપેડ પ્લાન છે અને ઓટો-ડેબિટ વગર માન્ય તારીખ સુધી ચાલુ રહે છે. તમે કોઈપણ સમયે રિન્યુઅલ ન કરવાનું પસંદ કરી શકો છો."
        ),
        PolicySection(
            "2. રિફંડની પાત્રતા (7 દિવસ)",
            "જો ડબલ પેમેન્ટ કપાઈ ગયું હોય, પેમેન્ટ સફળ થયા પછી પણ HIP Pro ચાલુ ન થયું હોય, અથવા ટેકનિકલ ખામી હોય, તો પેમેન્ટની તારીખથી 7 દિવસની અંદર રિફંડ માટે અરજી કરી શકો છો."
        ),
        PolicySection(
            "3. રિફંડ કેવી રીતે મેળવવું અને સમય",
            "તમારા રજિસ્ટર્ડ ઈમેલ અને Razorpay Payment ID સાથે $SUPPORT_EMAIL પર મેઇલ કરો. મંજૂર થયેલ રિફંડ 5 થી 7 કામકાજના દિવસોમાં તમારા મૂળ પેમેન્ટ માધ્યમમાં (UPI / કાર્ડ / બેંક) જમા થઈ જશે."
        )
    )
    AppLanguage.HI -> listOf(
        PolicySection(
            "1. कैंसलेशन पॉलिसी",
            "HIP Pro सब्सक्रिप्शन प्रीपेड प्लान है जो वैध अवधि तक सक्रिय रहता है। आप किसी भी समय अगला रिन्यूअल न करने का विकल्प चुन सकते हैं।"
        ),
        PolicySection(
            "2. रिफंड की पात्रता (7 दिन)",
            "यदि डुप्लिकेट भुगतान कट गया हो, सफल भुगतान के बाद भी HIP Pro सक्रिय न हुआ हो, या कोई तकनीकी समस्या हो, तो भुगतान की तारीख से 7 दिनों के भीतर रिफंड का अनुरोध किया जा सकता है।"
        ),
        PolicySection(
            "3. रिफंड प्रक्रिया और समय-सीमा",
            "अपने पंजीकृत ईमेल और Razorpay Payment ID के साथ $SUPPORT_EMAIL पर ईमेल करें। स्वीकृत रिफंड 5 से 7 कार्य दिवसों के भीतर आपके मूल भुगतान माध्यम (UPI / कार्ड / बैंक) में वापस कर दिया जाएगा।"
        )
    )
    AppLanguage.EN -> listOf(
        PolicySection(
            "1. Cancellation Policy",
            "HIP Pro subscriptions are prepaid for the selected period (Monthly or Yearly) and remain active until the displayed valid-until date. You may choose not to renew at any time with zero cancellation fee."
        ),
        PolicySection(
            "2. Refund Eligibility (7-Day Window)",
            "Refunds are provided within 7 days of payment in cases of duplicate/accidental charges, failed plan activation after a debited Razorpay transaction, or unresolved technical issues."
        ),
        PolicySection(
            "3. Refund Process & Timeline",
            "Email $SUPPORT_EMAIL with your registered Google email and Razorpay Payment ID. Approved refunds are processed within 5–7 business days back to your original payment method (UPI, card, or bank account)."
        )
    )
}
