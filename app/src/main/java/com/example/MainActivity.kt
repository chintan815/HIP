package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.InvoiceAiParser
import com.example.data.firebase.HipFirestoreRepository
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.signOutFromHip
import com.example.data.localization.HipLocalization
import com.example.data.model.AppLanguage
import com.example.data.payment.RazorpayCheckoutEvent
import com.example.data.payment.RazorpaySubscriptionManager
import com.example.ui.components.HipProUpgradeModal
import com.example.ui.components.HipTopBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BusinessProfileScreen
import com.example.ui.screens.CreateBillScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.InvoicePreviewScreen
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.HipTheme
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.viewmodel.CloudDataState
import com.example.ui.viewmodel.HipTab
import com.example.ui.viewmodel.HipViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            HipTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CanvasBackground
                ) {
                    HipAppRoot()
                }
            }
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        RazorpaySubscriptionManager.handlePaymentSuccess(razorpayPaymentId, paymentData)
    }

    override fun onPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        RazorpaySubscriptionManager.handlePaymentError(code, response, paymentData)
    }
}

@Composable
private fun HipAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var preAuthLanguage by remember { mutableStateOf(AppLanguage.EN) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        AuthScreen(
            activeLanguage = preAuthLanguage,
            onLanguageSelected = { preAuthLanguage = it },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = currentUser!!.uid
        val userDisplayName = currentUser?.displayName
        val userEmail = currentUser?.email
        key(uid) {
            AuthenticatedHipShell(
                currentUserId = uid,
                userDisplayName = userDisplayName,
                userEmail = userEmail,
                initialLanguage = preAuthLanguage
            )
        }
    }
}

@Composable
private fun AuthenticatedHipShell(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    initialLanguage: AppLanguage
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: HipViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                HipViewModel(
                    repository = HipFirestoreRepository(context.applicationContext),
                    aiParser = InvoiceAiParser(),
                    initialLanguage = initialLanguage
                )
            }
        }
    )

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val activeLanguage by viewModel.language.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val invoicesState by viewModel.invoicesState.collectAsStateWithLifecycle()
    val filteredInvoices by viewModel.filteredInvoices.collectAsStateWithLifecycle()
    val salesSummary by viewModel.salesSummary.collectAsStateWithLifecycle()
    val todayQuotaUsed by viewModel.todayQuotaUsed.collectAsStateWithLifecycle()
    val billDraft by viewModel.billDraft.collectAsStateWithLifecycle()
    val draftResetVersion by viewModel.draftResetVersion.collectAsStateWithLifecycle()
    val orderInputText by viewModel.orderInputText.collectAsStateWithLifecycle()
    val aiParseState by viewModel.aiParseState.collectAsStateWithLifecycle()
    val isSavingBill by viewModel.isSavingBill.collectAsStateWithLifecycle()
    val isSavingProfile by viewModel.isSavingProfile.collectAsStateWithLifecycle()
    val previewInvoice by viewModel.previewInvoice.collectAsStateWithLifecycle()
    val pdfFormat by viewModel.pdfFormat.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val proModalState by viewModel.proModalState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val strings = remember(activeLanguage) { HipLocalization.forLanguage(activeLanguage) }
    val profile = (profileState as? CloudDataState.Success)?.data
    val proEnabled = profile?.proEnabled == true

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        if (!snackbarMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMessage!!)
            viewModel.consumeSnackbar()
        }
    }

    LaunchedEffect(viewModel) {
        RazorpaySubscriptionManager.events.collect { event ->
            when (event) {
                is RazorpayCheckoutEvent.Success -> {
                    viewModel.onRazorpaySubscriptionSuccess(
                        plan = event.plan,
                        paymentId = event.paymentId
                    )
                }
                is RazorpayCheckoutEvent.Failure -> {
                    viewModel.onRazorpaySubscriptionError(
                        isCancelled = event.isCancelled,
                        message = event.message
                    )
                }
            }
        }
    }

    if (proModalState.visible) {
        HipProUpgradeModal(
            strings = strings,
            userId = currentUserId,
            userDisplayName = userDisplayName,
            userEmail = userEmail,
            userMobile = profile?.mobile,
            shopName = profile?.shopName,
            proEnabled = proEnabled,
            proPlanId = profile?.proPlanId.orEmpty(),
            proPaymentId = profile?.proPaymentId.orEmpty(),
            proValidUntilKey = profile?.proValidUntilKey.orEmpty(),
            todayBillCount = todayQuotaUsed,
            limitTriggered = proModalState.limitTriggered,
            onShowMessage = { msg ->
                viewModel.showMessage(msg)
            },
            onDismiss = { viewModel.dismissProModal() }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = CanvasBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                HipTopBar(
                    strings = strings,
                    activeLanguage = activeLanguage,
                    proEnabled = proEnabled,
                    onLanguageSelected = { viewModel.setLanguage(it) },
                    onProBadgeClick = { viewModel.openProModal(limitTriggered = false) }
                )
            },
            bottomBar = {
                if (!useNavRail && previewInvoice == null) {
                    NavigationBar(
                        containerColor = Color.White,
                        tonalElevation = 4.dp
                    ) {
                        HipTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            val (label, selectedIcon, unselectedIcon) = tabMeta(tab, strings)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) selectedIcon else unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RoyalBluePrimary,
                                    selectedTextColor = RoyalBluePrimary,
                                    indicatorColor = RoyalBlueContainer
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && previewInvoice == null) {
                    NavigationRail(
                        containerColor = Color.White,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        HipTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            val (label, selectedIcon, unselectedIcon) = tabMeta(tab, strings)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) selectedIcon else unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RoyalBluePrimary,
                                    selectedTextColor = RoyalBluePrimary,
                                    indicatorColor = RoyalBlueContainer
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    val activePreview = previewInvoice
                    if (activePreview != null) {
                        InvoicePreviewScreen(
                            invoice = activePreview,
                            profile = profile,
                            strings = strings,
                            pdfFormat = pdfFormat,
                            onSelectPdfFormat = { viewModel.setPdfFormat(it) },
                            onTogglePaid = { viewModel.togglePaymentStatus(activePreview) },
                            onShowMessage = { viewModel.showMessage(it) },
                            onBack = { viewModel.closeInvoicePreview(startFreshBill = false) },
                            onCreateNewBill = { viewModel.closeInvoicePreview(startFreshBill = true) }
                        )
                    } else {
                        when (activeTab) {
                            HipTab.CREATE_BILL -> CreateBillScreen(
                                strings = strings,
                                activeLanguage = activeLanguage,
                                profile = profile,
                                draft = billDraft,
                                draftResetVersion = draftResetVersion,
                                orderInputText = orderInputText,
                                aiParseState = aiParseState,
                                isSavingBill = isSavingBill,
                                todayBillCount = todayQuotaUsed,
                                onOpenProfileSetup = { viewModel.selectTab(HipTab.PROFILE) },
                                onOpenProModal = { viewModel.openProModal(limitTriggered = false) },
                                onOrderInputChanged = { viewModel.updateOrderInputText(it) },
                                onParseWithAi = { viewModel.parseOrderWithAi(it) },
                                onParseAudioWithAi = { viewModel.parseOrderAudio(it) },
                                onCustomerNameChanged = { viewModel.updateCustomerName(it) },
                                onBillTypeChanged = { viewModel.updateBillType(it) },
                                onGstChanged = { viewModel.updateGstPercent(it) },
                                onDiscountChanged = { viewModel.updateDiscountText(it) },
                                onAddItem = { viewModel.addDraftItem() },
                                onRemoveItem = { viewModel.removeDraftItem(it) },
                                onUpdateItem = { key, name, qty, unit, rate ->
                                    viewModel.updateDraftItem(key, name, qty, unit, rate)
                                },
                                onClearDraft = { viewModel.clearDraft() },
                                onGenerateBill = { viewModel.generateAndSaveInvoice() }
                            )

                            HipTab.HISTORY -> HistoryScreen(
                                strings = strings,
                                profile = profile,
                                invoicesState = invoicesState,
                                filteredInvoices = filteredInvoices,
                                salesSummary = salesSummary,
                                searchQuery = searchQuery,
                                onSearchQueryChanged = { viewModel.updateSearchQuery(it) },
                                onInvoiceClick = { viewModel.openInvoicePreview(it) },
                                onDeleteInvoice = { viewModel.deleteInvoice(it) }
                            )

                            HipTab.PROFILE -> BusinessProfileScreen(
                                strings = strings,
                                profile = profile,
                                userEmail = userEmail,
                                todayBillCount = todayQuotaUsed,
                                isSaving = isSavingProfile,
                                onSaveProfile = { shop, owner, mob, addr, gst, upi, type ->
                                    viewModel.saveBusinessProfile(shop, owner, mob, addr, gst, upi, type)
                                },
                                onOpenProModal = { viewModel.openProModal(limitTriggered = false) },
                                onSignOut = {
                                    signOutFromHip(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabMeta(tab: HipTab, strings: com.example.data.localization.HipStrings) = when (tab) {
    HipTab.CREATE_BILL -> Triple(strings.navCreateBill, Icons.Filled.Mic, Icons.Outlined.Mic)
    HipTab.HISTORY -> Triple(strings.navHistory, Icons.Filled.History, Icons.Outlined.History)
    HipTab.PROFILE -> Triple(strings.navProfile, Icons.Filled.Storefront, Icons.Outlined.Storefront)
}
