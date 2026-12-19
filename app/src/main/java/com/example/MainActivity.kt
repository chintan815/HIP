package com.example

import android.content.Intent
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.AutoReminderChannel
import com.example.data.model.WhatsAppAppPreference
import com.example.data.payment.RazorpayCheckoutEvent
import com.example.data.payment.RazorpaySubscriptionManager
import com.example.ui.components.AutoReminderQueueDialog
import com.example.ui.components.HipProUpgradeModal
import com.example.ui.components.HipTopBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BusinessProfileScreen
import com.example.ui.screens.CreateBillScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.InvoicePreviewScreen
import com.example.ui.screens.ShopProductsScreen
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.HipTheme
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.viewmodel.CloudDataState
import com.example.ui.viewmodel.HipTab
import com.example.ui.viewmodel.HipViewModel
import com.example.util.InvoiceShareUtils
import com.example.util.PaymentReminderScheduler
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {

    private var openAutoRemindersSignal by mutableIntStateOf(0)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        if (intent?.getBooleanExtra(PaymentReminderScheduler.EXTRA_OPEN_AUTO_REMINDERS, false) == true) {
            openAutoRemindersSignal += 1
        }

        enableEdgeToEdge()

        setContent {
            HipTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CanvasBackground
                ) {
                    HipAppRoot(openAutoRemindersSignal = openAutoRemindersSignal)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(PaymentReminderScheduler.EXTRA_OPEN_AUTO_REMINDERS, false)) {
            openAutoRemindersSignal += 1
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
private fun HipAppRoot(openAutoRemindersSignal: Int) {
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
                initialLanguage = preAuthLanguage,
                openAutoRemindersSignal = openAutoRemindersSignal
            )
        }
    }
}

@Composable
private fun AuthenticatedHipShell(
    currentUserId: String,
    userDisplayName: String?,
    userEmail: String?,
    initialLanguage: AppLanguage,
    openAutoRemindersSignal: Int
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
    val customerKhata by viewModel.customerKhata.collectAsStateWithLifecycle()
    val salesSummary by viewModel.salesSummary.collectAsStateWithLifecycle()
    val monthlyQuotaUsed by viewModel.monthlyQuotaUsed.collectAsStateWithLifecycle()
    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val productSearchQuery by viewModel.productSearchQuery.collectAsStateWithLifecycle()
    val isSavingProduct by viewModel.isSavingProduct.collectAsStateWithLifecycle()
    val showProductsPage by viewModel.showProductsPage.collectAsStateWithLifecycle()
    val billDraft by viewModel.billDraft.collectAsStateWithLifecycle()
    val draftResetVersion by viewModel.draftResetVersion.collectAsStateWithLifecycle()
    val orderInputText by viewModel.orderInputText.collectAsStateWithLifecycle()
    val aiParseState by viewModel.aiParseState.collectAsStateWithLifecycle()
    val isOcrParsing by viewModel.isOcrParsing.collectAsStateWithLifecycle()
    val autoCorrectEnabled by viewModel.autoCorrectEnabled.collectAsStateWithLifecycle()
    val isSavingBill by viewModel.isSavingBill.collectAsStateWithLifecycle()
    val isSavingProfile by viewModel.isSavingProfile.collectAsStateWithLifecycle()
    val previewInvoice by viewModel.previewInvoice.collectAsStateWithLifecycle()
    val pdfFormat by viewModel.pdfFormat.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val proModalState by viewModel.proModalState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val dueAutoReminders by viewModel.dueAutoReminders.collectAsStateWithLifecycle()
    val showAutoReminderDialog by viewModel.showAutoReminderDialog.collectAsStateWithLifecycle()

    val strings = remember(activeLanguage) { HipLocalization.forLanguage(activeLanguage) }
    val profile = (profileState as? CloudDataState.Success)?.data
    val proEnabled = profile?.proEnabled == true
    val savedProducts = (productsState as? CloudDataState.Success)?.data.orEmpty()

    // Keep background auto-reminder scheduler synchronized with latest profile & pending invoices
    LaunchedEffect(profile, invoicesState) {
        val invoices = (invoicesState as? CloudDataState.Success)?.data ?: return@LaunchedEffect
        PaymentReminderScheduler.syncAndSchedule(
            context = context,
            profile = profile,
            invoices = invoices
        )
    }

    // Open due-reminder dispatch popup when user taps a scheduled auto-reminder notification
    var handledAutoSignal by remember { mutableIntStateOf(0) }
    LaunchedEffect(openAutoRemindersSignal, dueAutoReminders, invoicesState) {
        if (openAutoRemindersSignal > handledAutoSignal) {
            if (dueAutoReminders.isNotEmpty()) {
                handledAutoSignal = openAutoRemindersSignal
                viewModel.selectTab(HipTab.HISTORY)
                viewModel.openAutoReminderDialog()
            } else if (invoicesState is CloudDataState.Success) {
                handledAutoSignal = openAutoRemindersSignal
                viewModel.selectTab(HipTab.HISTORY)
            }
        }
    }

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

    if (showAutoReminderDialog && dueAutoReminders.isNotEmpty()) {
        AutoReminderQueueDialog(
            strings = strings,
            dueInvoices = dueAutoReminders,
            reminderIntervalDays = profile?.effectiveReminderDays ?: 7,
            preferredChannel = profile?.effectiveAutoReminderChannel ?: AutoReminderChannel.WHATSAPP,
            ownerMobile = profile?.mobile.orEmpty(),
            selectedWhatsAppApp = profile?.effectiveWhatsAppApp ?: WhatsAppAppPreference.ASK,
            onSelectWhatsAppApp = { pref ->
                viewModel.updateShopWhatsAppApp(pref)
            },
            onSendWhatsApp = { dueInvoice ->
                InvoiceShareUtils.sendPendingReminderViaWhatsApp(
                    context = context,
                    invoice = dueInvoice,
                    profile = profile,
                    strings = strings
                )
                viewModel.markReminderSent(dueInvoice)
            },
            onSendSms = { dueInvoice ->
                val opened = InvoiceShareUtils.sendPendingReminderViaSms(
                    context = context,
                    invoice = dueInvoice,
                    profile = profile,
                    strings = strings
                )
                if (opened) {
                    viewModel.markReminderSent(dueInvoice)
                } else {
                    viewModel.showMessage(strings.smsAppMissingMsg)
                }
            },
            onSendOwnerWhatsApp = {
                InvoiceShareUtils.sendOwnerDueSummaryViaWhatsApp(
                    context = context,
                    dueInvoices = dueAutoReminders,
                    profile = profile,
                    strings = strings
                )
            },
            onSendOwnerSms = {
                val opened = InvoiceShareUtils.sendOwnerDueSummaryViaSms(
                    context = context,
                    dueInvoices = dueAutoReminders,
                    profile = profile,
                    strings = strings
                )
                if (!opened) {
                    viewModel.showMessage(strings.smsAppMissingMsg)
                }
            },
            onDismiss = { viewModel.dismissAutoReminderDialog() }
        )
    }

    if (proModalState.visible) {
        HipProUpgradeModal(
            strings = strings,
            activeLanguage = activeLanguage,
            userId = currentUserId,
            userDisplayName = userDisplayName,
            userEmail = userEmail,
            userMobile = profile?.mobile,
            shopName = profile?.shopName,
            proEnabled = proEnabled,
            proPlanId = profile?.proPlanId.orEmpty(),
            proPaymentId = profile?.proPaymentId.orEmpty(),
            proValidUntilKey = profile?.proValidUntilKey.orEmpty(),
            monthlyBillCount = monthlyQuotaUsed,
            limitTriggered = proModalState.limitTriggered,
            featureLockMessage = proModalState.featureLockMessage,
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
                    isStarterPlan = profile?.isStarterPlan == true,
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
                            onMarkPaid = { viewModel.markInvoiceAsPaid(activePreview) },
                            onRecordPayment = { amount, method, dateKey ->
                                viewModel.recordPartialPayment(activePreview, amount, method, dateKey)
                            },
                            onReminderSent = { viewModel.markReminderSent(activePreview) },
                            onOpenProUpgradeForFeature = { msg ->
                                viewModel.openProModal(limitTriggered = false, featureLockMessage = msg)
                            },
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
                                isOcrParsing = isOcrParsing,
                                autoCorrectEnabled = autoCorrectEnabled,
                                isSavingBill = isSavingBill,
                                monthlyBillCount = monthlyQuotaUsed,
                                catalogProducts = savedProducts,
                                onOpenProfileSetup = { viewModel.selectTab(HipTab.PROFILE) },
                                onOpenProModal = { viewModel.openProModal(limitTriggered = false) },
                                onOpenProUpgradeForFeature = { msg ->
                                    viewModel.openProModal(limitTriggered = false, featureLockMessage = msg)
                                },
                                onToggleAutoCorrect = { viewModel.toggleAutoCorrect() },
                                onOrderInputChanged = { viewModel.updateOrderInputText(it) },
                                onParseWithAi = { viewModel.parseOrderWithAi(it) },
                                onParseAudioWithAi = { viewModel.parseOrderAudio(it) },
                                onParseImageWithAi = { viewModel.parseOrderImage(it) },
                                onCustomerNameChanged = { viewModel.updateCustomerName(it) },
                                onCustomerPhoneChanged = { viewModel.updateCustomerPhone(it) },
                                onBillTypeChanged = { viewModel.updateBillType(it) },
                                onGstChanged = { viewModel.updateGstPercent(it) },
                                onDiscountChanged = { viewModel.updateDiscountText(it) },
                                onAddItem = { viewModel.addDraftItem() },
                                onAddCatalogProduct = { prod ->
                                    viewModel.addCatalogProductToDraft(prod)
                                    viewModel.showMessage(String.format(strings.catalogAddedToBillMsg, prod.name))
                                },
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
                                customerKhata = customerKhata,
                                salesSummary = salesSummary,
                                searchQuery = searchQuery,
                                onSearchQueryChanged = { viewModel.updateSearchQuery(it) },
                                onInvoiceClick = { viewModel.openInvoicePreview(it) },
                                onDeleteInvoice = { viewModel.deleteInvoice(it) },
                                onReminderSent = { viewModel.markReminderSent(it) },
                                onOpenAutoReminderQueue = { viewModel.openAutoReminderDialog() },
                                onOpenProUpgradeForReport = {
                                    viewModel.openProModal(
                                        limitTriggered = false,
                                        featureLockMessage = strings.proFeatureLockedReport
                                    )
                                },
                                onOpenProUpgradeForFeature = { msg ->
                                    viewModel.openProModal(limitTriggered = false, featureLockMessage = msg)
                                },
                                onShowMessage = { viewModel.showMessage(it) }
                            )

                            HipTab.PROFILE -> if (showProductsPage) {
                                ShopProductsScreen(
                                    strings = strings,
                                    productsState = productsState,
                                    filteredProducts = filteredProducts,
                                    searchQuery = productSearchQuery,
                                    isSavingProduct = isSavingProduct,
                                    onSearchQueryChanged = { viewModel.updateProductSearchQuery(it) },
                                    onSaveProduct = { id, name, rate, purchasePrice, unit, barcode, img, onSaved ->
                                        viewModel.saveProduct(id, name, rate, purchasePrice, unit, barcode, img, onSaved)
                                    },
                                    onDeleteProduct = { viewModel.deleteProduct(it) },
                                    onShowMessage = { viewModel.showMessage(it) },
                                    onBack = { viewModel.closeProductsPage() }
                                )
                            } else {
                                BusinessProfileScreen(
                                    strings = strings,
                                    activeLanguage = activeLanguage,
                                    profile = profile,
                                    userEmail = userEmail,
                                    monthlyBillCount = monthlyQuotaUsed,
                                    savedProductCount = savedProducts.size,
                                    isSaving = isSavingProfile,
                                    onSaveProfile = { shop, owner, mob, addr, gst, upi, type, reminderDays, autoEnabled, autoChannel, waApp ->
                                        viewModel.saveBusinessProfile(
                                            shopName = shop,
                                            ownerName = owner,
                                            mobile = mob,
                                            address = addr,
                                            gstNumber = gst,
                                            upiId = upi,
                                            defaultBillType = type,
                                            reminderIntervalDays = reminderDays,
                                            autoReminderEnabled = autoEnabled,
                                            autoReminderChannel = autoChannel,
                                            whatsappApp = waApp
                                        )
                                    },
                                    onOpenProductsPage = { viewModel.openProductsPage() },
                                    onShowMessage = { viewModel.showMessage(it) },
                                    onOpenProModal = { viewModel.openProModal(limitTriggered = false) },
                                    onOpenProUpgradeForFeature = { msg ->
                                        viewModel.openProModal(limitTriggered = false, featureLockMessage = msg)
                                    },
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
}

private fun tabMeta(tab: HipTab, strings: com.example.data.localization.HipStrings) = when (tab) {
    HipTab.CREATE_BILL -> Triple(strings.navCreateBill, Icons.Filled.Mic, Icons.Outlined.Mic)
    HipTab.HISTORY -> Triple(strings.navHistory, Icons.Filled.History, Icons.Outlined.History)
    HipTab.PROFILE -> Triple(strings.navProfile, Icons.Filled.Storefront, Icons.Outlined.Storefront)
}
