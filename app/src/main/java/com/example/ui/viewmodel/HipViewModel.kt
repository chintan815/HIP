package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.InvoiceAiParser
import com.example.data.firebase.HipFirestoreRepository
import com.example.data.localization.HipLocalization
import com.example.data.model.AppLanguage
import com.example.data.model.AutoReminderChannel
import com.example.data.model.BillDraft
import com.example.data.model.BillType
import com.example.data.model.DraftLineItem
import com.example.data.model.Invoice
import com.example.data.model.PaymentEntry
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PdfFormat
import com.example.data.model.ShopProduct
import com.example.data.model.UserProfile
import com.example.data.model.WhatsAppAppPreference
import com.example.data.model.round2
import com.example.data.payment.SubscriptionPlan
import com.example.util.InvoiceShareUtils
import com.example.util.UpiQrUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val TAG = "HipViewModel"

object HipFreemiumConfig {
    const val FREE_MONTHLY_INVOICE_LIMIT = 10
    const val PRO_MONTHLY_PRICE_INR = 99.0
    const val PRO_APP_PAYEE_NAME = "HIP"

    fun buildProUpgradeUpiUri(
        receiverUpiId: String
    ): String = UpiQrUtils.buildProUpiUri(
        upiId = receiverUpiId.trim(),
        appName = PRO_APP_PAYEE_NAME,
        amount = PRO_MONTHLY_PRICE_INR
    )
}

sealed interface AiParseState {
    data object Idle : AiParseState
    data object Parsing : AiParseState
    data class Error(val message: String) : AiParseState
}

sealed interface CloudDataState<out T> {
    data object Loading : CloudDataState<Nothing>
    data class Success<T>(val data: T) : CloudDataState<T>
    data class Error(val message: String) : CloudDataState<Nothing>
}

enum class HipTab {
    CREATE_BILL,
    HISTORY,
    PROFILE
}

data class ProModalState(
    val visible: Boolean = false,
    val limitTriggered: Boolean = false,
    val featureLockMessage: String? = null
)

data class SalesSummary(
    val todaySales: Double = 0.0,
    val todayCount: Int = 0,
    val monthSales: Double = 0.0,
    val monthCount: Int = 0,
    val totalPendingUdhaar: Double = 0.0,
    val pendingBillCount: Int = 0,
    val estimatedProfit: Double = 0.0,
    val hasProfitData: Boolean = false
)

data class CustomerKhataEntry(
    val key: String,
    val customerName: String,
    val customerPhone: String,
    val totalBilled: Double,
    val totalPaid: Double,
    val totalPendingUdhaar: Double,
    val unpaidBillCount: Int,
    val totalBillCount: Int,
    val invoices: List<Invoice>
)

class HipViewModel(
    private val repository: HipFirestoreRepository,
    private val aiParser: InvoiceAiParser,
    initialLanguage: AppLanguage = AppLanguage.EN
) : ViewModel() {

    private val _activeTab = MutableStateFlow(HipTab.CREATE_BILL)
    val activeTab: StateFlow<HipTab> = _activeTab.asStateFlow()

    private val _language = MutableStateFlow(initialLanguage)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _billDraft = MutableStateFlow(BillDraft())
    val billDraft: StateFlow<BillDraft> = _billDraft.asStateFlow()

    private val _orderInputText = MutableStateFlow("")
    val orderInputText: StateFlow<String> = _orderInputText.asStateFlow()

    private val _draftResetVersion = MutableStateFlow(0)
    val draftResetVersion: StateFlow<Int> = _draftResetVersion.asStateFlow()

    private val _aiParseState = MutableStateFlow<AiParseState>(AiParseState.Idle)
    val aiParseState: StateFlow<AiParseState> = _aiParseState.asStateFlow()

    private val _isOcrParsing = MutableStateFlow(false)
    val isOcrParsing: StateFlow<Boolean> = _isOcrParsing.asStateFlow()

    private val _isSavingBill = MutableStateFlow(false)
    val isSavingBill: StateFlow<Boolean> = _isSavingBill.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private val _previewInvoice = MutableStateFlow<Invoice?>(null)
    val previewInvoice: StateFlow<Invoice?> = _previewInvoice.asStateFlow()

    private val _pdfFormat = MutableStateFlow(PdfFormat.A4)
    val pdfFormat: StateFlow<PdfFormat> = _pdfFormat.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _proModalState = MutableStateFlow(ProModalState())
    val proModalState: StateFlow<ProModalState> = _proModalState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _autoCorrectEnabled = MutableStateFlow(true)
    val autoCorrectEnabled: StateFlow<Boolean> = _autoCorrectEnabled.asStateFlow()

    private val _showAutoReminderDialog = MutableStateFlow(false)
    val showAutoReminderDialog: StateFlow<Boolean> = _showAutoReminderDialog.asStateFlow()

    private val _showProductsPage = MutableStateFlow(false)
    val showProductsPage: StateFlow<Boolean> = _showProductsPage.asStateFlow()

    private val _productSearchQuery = MutableStateFlow("")
    val productSearchQuery: StateFlow<String> = _productSearchQuery.asStateFlow()

    private val _isSavingProduct = MutableStateFlow(false)
    val isSavingProduct: StateFlow<Boolean> = _isSavingProduct.asStateFlow()

    private var hasAutoPromptedThisSession = false
    private var appliedInitialProfileDefaults = false

    val profileState: StateFlow<CloudDataState<UserProfile?>> = repository.observeUserProfile()
        .map<UserProfile?, CloudDataState<UserProfile?>> { profile ->
            if (profile != null && !appliedInitialProfileDefaults) {
                appliedInitialProfileDefaults = true
                _language.value = AppLanguage.fromCode(profile.preferredLanguage)
                val defaultType = if (profile.hasGstNumber) {
                    BillType.fromCode(profile.defaultBillType)
                } else {
                    BillType.ESTIMATE
                }
                _billDraft.value = _billDraft.value.copy(
                    billType = defaultType,
                    gstPercent = if (defaultType == BillType.TAX_INVOICE && _billDraft.value.gstPercent == 0) 5 else 0
                )
            }
            CloudDataState.Success(profile)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(CloudDataState.Error(rootError.message ?: "Failed to load shop profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudDataState.Loading
        )

    val invoicesState: StateFlow<CloudDataState<List<Invoice>>> = repository.observeInvoices()
        .map<List<Invoice>, CloudDataState<List<Invoice>>> { list ->
            // Keep preview invoice synced if status changes in Firestore
            val currentPreview = _previewInvoice.value
            if (currentPreview != null && currentPreview.id.isNotBlank()) {
                list.firstOrNull { it.id == currentPreview.id }?.let { updated ->
                    _previewInvoice.value = updated
                }
            }
            CloudDataState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(CloudDataState.Error(rootError.message ?: "Failed to load bill history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudDataState.Loading
        )

    val productsState: StateFlow<CloudDataState<List<ShopProduct>>> = repository.observeProducts()
        .map<List<ShopProduct>, CloudDataState<List<ShopProduct>>> { list ->
            CloudDataState.Success(list)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(CloudDataState.Error(rootError.message ?: "Failed to load shop products"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudDataState.Loading
        )

    val salesSummary: StateFlow<SalesSummary> = combine(invoicesState, productsState) { iState, pState ->
        val invoices = (iState as? CloudDataState.Success)?.data.orEmpty()
        val products = (pState as? CloudDataState.Success)?.data.orEmpty()
        val todayKey = currentDateKey()
        val monthKey = currentMonthKey()
        val todayBills = invoices.filter { it.dateKey == todayKey }
        val monthBills = invoices.filter { it.monthKey == monthKey }
        val pendingBills = invoices.filter { !it.isPaid && it.effectiveRemainingAmount > 0.01 }
        val productsWithCost = products.filter { it.purchasePrice > 0.0 }
        var estProfit = 0.0
        var matchedAnyCost = false
        if (productsWithCost.isNotEmpty()) {
            monthBills.forEach { inv ->
                inv.items.forEach { item ->
                    val matched = findBestCatalogMatch(item.name, productsWithCost)
                    if (matched != null && matched.purchasePrice > 0.0) {
                        matchedAnyCost = true
                        estProfit += (item.rate - matched.purchasePrice) * item.quantity
                    }
                }
            }
        }
        SalesSummary(
            todaySales = round2(todayBills.sumOf { it.grandTotal }),
            todayCount = todayBills.size,
            monthSales = round2(monthBills.sumOf { it.grandTotal }),
            monthCount = monthBills.size,
            totalPendingUdhaar = round2(pendingBills.sumOf { it.effectiveRemainingAmount }),
            pendingBillCount = pendingBills.size,
            estimatedProfit = round2(estProfit),
            hasProfitData = productsWithCost.isNotEmpty() && matchedAnyCost
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SalesSummary()
    )

    val filteredProducts: StateFlow<List<ShopProduct>> = combine(productsState, _productSearchQuery) { state, query ->
        val list = (state as? CloudDataState.Success)?.data.orEmpty()
        val q = query.trim().lowercase()
        if (q.isBlank()) list
        else list.filter { prod ->
            prod.name.lowercase().contains(q) ||
                prod.unit.lowercase().contains(q) ||
                prod.barcode.lowercase().contains(q) ||
                formatRateCompact(prod.rate).contains(q)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    /**
     * Persistent monthly free-plan usage count.
     * Deleting bills from History does NOT reduce this count so the 10 free bills/month limit cannot be bypassed.
     */
    val monthlyQuotaUsed: StateFlow<Int> = combine(profileState, salesSummary) { pState, summary ->
        val profile = (pState as? CloudDataState.Success)?.data
        val monthKey = currentMonthKey()
        val persistedMonthly = if (profile?.monthlyBillMonthKey == monthKey) {
            profile.monthlyBillsCreated.toInt().coerceAtLeast(0)
        } else {
            0
        }
        maxOf(persistedMonthly, summary.monthCount)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = 0
    )

    val filteredInvoices: StateFlow<List<Invoice>> = combine(invoicesState, _searchQuery) { state, query ->
        val list = (state as? CloudDataState.Success)?.data.orEmpty()
        val q = query.trim().lowercase()
        if (q.isBlank()) list
        else list.filter { inv ->
            inv.customerName.lowercase().contains(q) ||
                inv.customerPhone.lowercase().contains(q) ||
                inv.billNumber.lowercase().contains(q) ||
                inv.items.any { it.name.lowercase().contains(q) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val customerKhata: StateFlow<List<CustomerKhataEntry>> = filteredInvoices
        .map { list ->
            list.groupBy { inv ->
                val digits = inv.customerPhone.filter { it.isDigit() }.takeLast(10)
                if (digits.length >= 10) "ph:$digits"
                else "nm:${normalizeProductKey(inv.customerName).ifBlank { "walkin" }}"
            }.map { (key, group) ->
                val displayName = group.firstOrNull { it.customerName.isNotBlank() }?.customerName ?: "Walk-in Customer"
                val displayPhone = group.firstOrNull { it.customerPhone.isNotBlank() }?.customerPhone.orEmpty()
                val totalBilled = round2(group.sumOf { it.grandTotal })
                val totalPaid = round2(group.sumOf { it.effectivePaidAmount })
                val totalPending = round2(group.sumOf { it.effectiveRemainingAmount })
                val unpaidCount = group.count { !it.isPaid && it.effectiveRemainingAmount > 0.01 }
                CustomerKhataEntry(
                    key = key,
                    customerName = displayName,
                    customerPhone = displayPhone,
                    totalBilled = totalBilled,
                    totalPaid = totalPaid,
                    totalPendingUdhaar = totalPending,
                    unpaidBillCount = unpaidCount,
                    totalBillCount = group.size,
                    invoices = group
                )
            }.sortedWith(
                compareByDescending<CustomerKhataEntry> { it.totalPendingUdhaar }
                    .thenBy { it.customerName.lowercase() }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val dueAutoReminders: StateFlow<List<Invoice>> = combine(profileState, invoicesState) { pState, iState ->
        val profile = (pState as? CloudDataState.Success)?.data
        val invoices = (iState as? CloudDataState.Success)?.data.orEmpty()
        val intervalDays = profile?.effectiveReminderDays ?: 7
        val due = invoices.filter { InvoiceShareUtils.isReminderDue(it, intervalDays) }
        if (profile?.autoReminderEnabled == true && profile.canUseProFeatures && due.isNotEmpty() && !hasAutoPromptedThisSession) {
            hasAutoPromptedThisSession = true
            _showAutoReminderDialog.value = true
        }
        if (due.isEmpty() && _showAutoReminderDialog.value) {
            _showAutoReminderDialog.value = false
        }
        due
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    private var activeParseJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists(_language.value)
        }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { aiParser.warmUp() }
        }
    }

    fun openAutoReminderDialog() {
        if (dueAutoReminders.value.isNotEmpty()) {
            _showAutoReminderDialog.value = true
        }
    }

    fun dismissAutoReminderDialog() {
        _showAutoReminderDialog.value = false
    }

    fun markReminderSent(invoice: Invoice) {
        if (invoice.id.isBlank()) return
        if (PaymentStatus.fromCode(invoice.paymentStatus) == PaymentStatus.PAID) return
        val today = currentDateKey()
        viewModelScope.launch {
            val result = repository.markReminderSent(invoice.id, today)
            result.onSuccess {
                if (_previewInvoice.value?.id == invoice.id) {
                    _previewInvoice.value = _previewInvoice.value?.copy(lastReminderDateKey = today)
                }
            }
        }
    }

    fun selectTab(tab: HipTab) {
        _activeTab.value = tab
        if (tab != HipTab.PROFILE) {
            _showProductsPage.value = false
        }
    }

    fun openProductsPage() {
        _activeTab.value = HipTab.PROFILE
        _showProductsPage.value = true
    }

    fun closeProductsPage() {
        _showProductsPage.value = false
        _productSearchQuery.value = ""
    }

    fun updateProductSearchQuery(query: String) {
        _productSearchQuery.value = query
    }

    fun saveProduct(
        productId: String?,
        name: String,
        rateText: String,
        purchasePriceText: String,
        unit: String,
        barcode: String,
        imageBase64: String,
        onSaved: () -> Unit = {}
    ) {
        val strings = HipLocalization.forLanguage(_language.value)
        val cleanName = name.trim()
        val parsedRate = rateText.trim().toDoubleOrNull() ?: 0.0
        val parsedPurchasePrice = purchasePriceText.trim().toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        if (cleanName.isBlank() || parsedRate <= 0.0) {
            _snackbarMessage.value = strings.productValidationError
            return
        }
        viewModelScope.launch {
            _isSavingProduct.value = true
            val result = repository.saveProduct(
                productId = productId,
                name = cleanName,
                rate = parsedRate,
                purchasePrice = parsedPurchasePrice,
                unit = unit,
                barcode = barcode,
                imageBase64 = imageBase64
            )
            _isSavingProduct.value = false
            result.onSuccess {
                _snackbarMessage.value = strings.productSavedMsg
                onSaved()
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to save product"
            }
        }
    }

    fun deleteProduct(productId: String) {
        if (productId.isBlank()) return
        val strings = HipLocalization.forLanguage(_language.value)
        viewModelScope.launch {
            repository.deleteProduct(productId)
                .onSuccess {
                    _snackbarMessage.value = strings.productDeletedMsg
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: "Failed to delete product"
                }
        }
    }

    fun addCatalogProductToDraft(product: ShopProduct) {
        val current = _billDraft.value
        val existingFilled = current.items.filter { it.name.isNotBlank() || it.amount > 0.0 }
        if (existingFilled.size >= 50) return
        val newItem = DraftLineItem(
            name = product.name.trim(),
            quantityText = "1",
            unit = product.unit.ifBlank { "pcs" },
            rateText = formatRateCompact(product.rate)
        )
        _billDraft.value = current.copy(items = existingFilled + newItem)
    }

    fun setLanguage(newLanguage: AppLanguage) {
        _language.value = newLanguage
        viewModelScope.launch {
            repository.updatePreferredLanguage(newLanguage)
        }
    }

    fun updateOrderInputText(text: String) {
        _orderInputText.value = text
        if (_aiParseState.value is AiParseState.Error) {
            _aiParseState.value = AiParseState.Idle
        }
    }

    fun toggleAutoCorrect() {
        _autoCorrectEnabled.value = !_autoCorrectEnabled.value
    }

    fun parseOrderWithAi(rawText: String = _orderInputText.value) {
        val text = rawText.trim()
        if (text.isBlank()) return
        _orderInputText.value = text
        val catalog = (productsState.value as? CloudDataState.Success)?.data.orEmpty()
        activeParseJob?.cancel()
        activeParseJob = viewModelScope.launch {
            _aiParseState.value = AiParseState.Parsing
            try {
                val parsed = aiParser.parseOrderText(
                    orderText = text,
                    activeLanguage = _language.value,
                    autoCorrectEnabled = _autoCorrectEnabled.value,
                    catalogProducts = catalog
                )
                applyParsedBillResult(parsed, fallbackNotes = text, catalog = catalog)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI order parsing timed out after fallback", e)
                _aiParseState.value = AiParseState.Error("AI took too long to respond. Please tap Make Bill again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI order parsing failed", e)
                _aiParseState.value = AiParseState.Error(
                    e.localizedMessage ?: "Failed to parse order with AI. Please try again."
                )
            }
        }
    }

    fun parseOrderAudio(audioBytes: ByteArray) {
        if (audioBytes.isEmpty()) return
        val catalog = (productsState.value as? CloudDataState.Success)?.data.orEmpty()
        activeParseJob?.cancel()
        activeParseJob = viewModelScope.launch {
            _aiParseState.value = AiParseState.Parsing
            try {
                val parsed = aiParser.parseOrderAudio(
                    audioBytes = audioBytes,
                    activeLanguage = _language.value,
                    autoCorrectEnabled = _autoCorrectEnabled.value,
                    catalogProducts = catalog
                )
                if (parsed.transcript.isNotBlank()) {
                    _orderInputText.value = parsed.transcript
                }
                applyParsedBillResult(parsed, fallbackNotes = parsed.transcript, catalog = catalog)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI voice audio parsing timed out after fallback", e)
                _aiParseState.value = AiParseState.Error("Voice parsing timed out. Please tap Speak again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI voice audio parsing failed", e)
                _aiParseState.value = AiParseState.Error(
                    e.localizedMessage ?: "Could not understand voice audio. Please speak clearly or type below."
                )
            }
        }
    }

    fun parseOrderImage(bitmap: Bitmap) {
        val strings = HipLocalization.forLanguage(_language.value)
        val catalog = (productsState.value as? CloudDataState.Success)?.data.orEmpty()
        activeParseJob?.cancel()
        activeParseJob = viewModelScope.launch {
            _isOcrParsing.value = true
            _aiParseState.value = AiParseState.Parsing
            try {
                val parsed = aiParser.parseOrderImage(
                    bitmap = bitmap,
                    activeLanguage = _language.value,
                    autoCorrectEnabled = _autoCorrectEnabled.value,
                    catalogProducts = catalog
                )
                if (parsed.transcript.isNotBlank()) {
                    _orderInputText.value = parsed.transcript
                }
                applyParsedBillResult(parsed, fallbackNotes = parsed.transcript, catalog = catalog)
                _snackbarMessage.value = String.format(strings.ocrSuccessMsg, parsed.items.size)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI OCR parsing timed out", e)
                _aiParseState.value = AiParseState.Error(strings.ocrFailedMsg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI OCR parsing failed", e)
                _aiParseState.value = AiParseState.Error(strings.ocrFailedMsg)
            } finally {
                _isOcrParsing.value = false
                if (!bitmap.isRecycled) {
                    runCatching { bitmap.recycle() }
                }
            }
        }
    }

    private fun canCreateGstBill(): Boolean {
        val profile = (profileState.value as? CloudDataState.Success)?.data
        return profile?.hasGstNumber == true
    }

    private fun enrichItemsWithSavedCatalog(
        items: List<DraftLineItem>,
        catalog: List<ShopProduct>
    ): List<DraftLineItem> {
        if (catalog.isEmpty()) return items
        return items.map { item ->
            // Always respect a rate explicitly spoken/entered by the user
            if (item.rate > 0.0) return@map item
            val matched = findBestCatalogMatch(item.name, catalog) ?: return@map item
            item.copy(
                rateText = formatRateCompact(matched.rate),
                unit = if (item.unit == "pcs" && matched.unit.isNotBlank()) matched.unit else item.unit
            )
        }
    }

    private fun findBestCatalogMatch(spokenName: String, catalog: List<ShopProduct>): ShopProduct? {
        val normSpoken = normalizeProductKey(spokenName)
        if (normSpoken.isBlank()) return null

        // 1. Exact normalized match
        catalog.firstOrNull { normalizeProductKey(it.name) == normSpoken }?.let { return it }

        // 2. Direct containment match (e.g., "grey kapda" <-> "grey cotton kapda")
        catalog.firstOrNull { prod ->
            val normProd = normalizeProductKey(prod.name)
            normProd.length >= 3 && (normProd.contains(normSpoken) || normSpoken.contains(normProd))
        }?.let { return it }

        // 3. Token overlap match
        val spokenTokens = normSpoken.split(" ").filter { it.length >= 2 }.toSet()
        if (spokenTokens.isEmpty()) return null
        return catalog.maxByOrNull { prod ->
            val prodTokens = normalizeProductKey(prod.name).split(" ").filter { it.length >= 2 }.toSet()
            val common = spokenTokens.intersect(prodTokens).size
            if (common == 0) 0.0 else (2.0 * common) / (spokenTokens.size + prodTokens.size)
        }?.takeIf { prod ->
            val prodTokens = normalizeProductKey(prod.name).split(" ").filter { it.length >= 2 }.toSet()
            val common = spokenTokens.intersect(prodTokens).size
            common > 0 && (2.0 * common) / (spokenTokens.size + prodTokens.size) >= 0.5
        }
    }

    private fun normalizeProductKey(raw: String): String =
        raw.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun formatRateCompact(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    private fun applyParsedBillResult(
        parsed: com.example.data.ai.ParsedBillResult,
        fallbackNotes: String,
        catalog: List<ShopProduct> = emptyList()
    ) {
        val current = _billDraft.value
        val existingFilledItems = current.items.filter { it.name.isNotBlank() || it.amount > 0.0 }
        val isAppending = existingFilledItems.isNotEmpty()
        val enrichedParsedItems = enrichItemsWithSavedCatalog(parsed.items, catalog)

        val mergedItems = if (isAppending) {
            (existingFilledItems + enrichedParsedItems).take(50)
        } else {
            enrichedParsedItems
        }

        val mergedCustomerName = if (isAppending) {
            current.customerName.ifBlank { parsed.customerName }
        } else {
            parsed.customerName.ifBlank { current.customerName }
        }

        val mergedCustomerPhone = if (isAppending) {
            current.customerPhone.ifBlank { parsed.customerPhone }
        } else {
            parsed.customerPhone.ifBlank { current.customerPhone }
        }

        val allowGst = canCreateGstBill()
        val newGst = if (allowGst) (parsed.gstPercent ?: current.gstPercent) else 0
        val newBillType = if (allowGst && newGst > 0) {
            BillType.TAX_INVOICE
        } else if (allowGst) {
            current.billType
        } else {
            BillType.ESTIMATE
        }

        val updatedDiscountText = if (parsed.discountAmount != null && parsed.discountAmount > 0.0) {
            val totalDiscount = if (isAppending) {
                current.discountAmount + parsed.discountAmount
            } else {
                parsed.discountAmount
            }
            if (totalDiscount % 1.0 == 0.0) {
                totalDiscount.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", totalDiscount).trimEnd('0').trimEnd('.')
            }
        } else {
            current.discountText
        }

        val mergedNotes = if (isAppending && current.notes.isNotBlank() && fallbackNotes.isNotBlank()) {
            "${current.notes} + $fallbackNotes".take(280)
        } else {
            fallbackNotes.ifBlank { current.notes }.take(280)
        }

        _billDraft.value = current.copy(
            customerName = mergedCustomerName,
            customerPhone = mergedCustomerPhone,
            billType = newBillType,
            items = mergedItems,
            gstPercent = newGst,
            discountText = updatedDiscountText,
            notes = mergedNotes
        )
        _aiParseState.value = AiParseState.Idle

        if (isAppending && parsed.items.isNotEmpty()) {
            val strings = HipLocalization.forLanguage(_language.value)
            _snackbarMessage.value = String.format(strings.itemsAddedMsg, parsed.items.size)
        }
    }

    fun updateCustomerName(name: String) {
        _billDraft.value = _billDraft.value.copy(customerName = name.take(120))
    }

    fun updateCustomerPhone(phone: String) {
        val cleaned = phone.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }.take(20)
        _billDraft.value = _billDraft.value.copy(customerPhone = cleaned)
    }

    fun updateBillType(billType: BillType) {
        val profile = (profileState.value as? CloudDataState.Success)?.data
        val strings = HipLocalization.forLanguage(_language.value)
        if (billType == BillType.TAX_INVOICE && profile?.canUseProFeatures == false) {
            openProModal(
                limitTriggered = false,
                featureLockMessage = String.format(strings.proFeatureLockedUpgrade, strings.taxInvoiceGst)
            )
            _billDraft.value = _billDraft.value.copy(billType = BillType.ESTIMATE, gstPercent = 0)
            return
        }
        if (billType == BillType.TAX_INVOICE && !canCreateGstBill()) {
            _snackbarMessage.value = strings.gstRequiresProfileNumberMsg
            _billDraft.value = _billDraft.value.copy(billType = BillType.ESTIMATE, gstPercent = 0)
            return
        }
        val current = _billDraft.value
        val updatedGst = when {
            billType == BillType.ESTIMATE -> 0
            billType == BillType.TAX_INVOICE && current.gstPercent == 0 -> 5
            else -> current.gstPercent
        }
        _billDraft.value = current.copy(billType = billType, gstPercent = updatedGst)
    }

    fun updateGstPercent(gst: Int) {
        val profile = (profileState.value as? CloudDataState.Success)?.data
        val strings = HipLocalization.forLanguage(_language.value)
        if (gst > 0 && profile?.canUseProFeatures == false) {
            openProModal(
                limitTriggered = false,
                featureLockMessage = String.format(strings.proFeatureLockedUpgrade, strings.taxInvoiceGst)
            )
            _billDraft.value = _billDraft.value.copy(billType = BillType.ESTIMATE, gstPercent = 0)
            return
        }
        if (gst > 0 && !canCreateGstBill()) {
            _snackbarMessage.value = strings.gstRequiresProfileNumberMsg
            _billDraft.value = _billDraft.value.copy(billType = BillType.ESTIMATE, gstPercent = 0)
            return
        }
        val safeGst = if (gst in listOf(0, 5, 12, 18)) gst else 0
        val current = _billDraft.value
        _billDraft.value = current.copy(
            gstPercent = safeGst,
            billType = if (safeGst > 0) BillType.TAX_INVOICE else current.billType
        )
    }

    fun updateDiscountText(discount: String) {
        val filtered = discount.filter { it.isDigit() || it == '.' }
        _billDraft.value = _billDraft.value.copy(discountText = filtered.take(12))
    }

    fun addDraftItem() {
        val current = _billDraft.value
        if (current.items.size >= 50) return
        _billDraft.value = current.copy(items = current.items + DraftLineItem())
    }

    fun removeDraftItem(itemKey: String) {
        val current = _billDraft.value
        val remaining = current.items.filterNot { it.key == itemKey }
        _billDraft.value = current.copy(items = remaining.ifEmpty { listOf(DraftLineItem()) })
    }

    fun updateDraftItem(
        itemKey: String,
        name: String? = null,
        quantityText: String? = null,
        unit: String? = null,
        rateText: String? = null
    ) {
        val current = _billDraft.value
        val updated = current.items.map { item ->
            if (item.key != itemKey) item
            else item.copy(
                name = name?.take(80) ?: item.name,
                quantityText = quantityText?.filter { it.isDigit() || it == '.' }?.take(10) ?: item.quantityText,
                unit = unit?.take(16) ?: item.unit,
                rateText = rateText?.filter { it.isDigit() || it == '.' }?.take(12) ?: item.rateText
            )
        }
        _billDraft.value = current.copy(items = updated)
    }

    fun clearDraft() {
        val profile = (profileState.value as? CloudDataState.Success)?.data
        val defaultType = if (profile?.hasGstNumber == true) {
            BillType.fromCode(profile.defaultBillType)
        } else {
            BillType.ESTIMATE
        }
        _billDraft.value = BillDraft(
            billType = defaultType,
            gstPercent = if (defaultType == BillType.TAX_INVOICE) 5 else 0
        )
        _orderInputText.value = ""
        _aiParseState.value = AiParseState.Idle
        _draftResetVersion.value = _draftResetVersion.value + 1
    }

    fun canCreateInvoiceThisMonth(): Boolean {
        val profile = (profileState.value as? CloudDataState.Success)?.data
        if (profile?.proEnabled == true) return true
        return monthlyQuotaUsed.value < HipFreemiumConfig.FREE_MONTHLY_INVOICE_LIMIT
    }

    fun generateAndSaveInvoice() {
        val strings = HipLocalization.forLanguage(_language.value)
        val draft = _billDraft.value
        val validItems = draft.items
            .filter { it.name.isNotBlank() && it.amount > 0.0 }
            .map { it.toInvoiceItem() }

        if (validItems.isEmpty()) {
            _snackbarMessage.value = strings.enterCustomerAndItemError
            return
        }

        // Modular Freemium Quota Gate (10 free invoices per month unless HIP Pro is enabled)
        if (!canCreateInvoiceThisMonth()) {
            _proModalState.value = ProModalState(visible = true, limitTriggered = true)
            return
        }

        val profile = (profileState.value as? CloudDataState.Success)?.data
        val hasGst = profile?.hasGstNumber == true
        val effectiveDraft = if (hasGst) {
            draft
        } else {
            draft.copy(billType = BillType.ESTIMATE, gstPercent = 0)
        }
        val nextSeq = (profile?.lastInvoiceSeq ?: 0L) + 1L
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val billNumber = "INV-$year-${nextSeq.toString().padStart(4, '0')}"
        val shopName = profile?.shopName?.takeIf { it.isNotBlank() }
            ?: profile?.ownerName?.takeIf { it.isNotBlank() }
            ?: "My Shop"
        val shopUpiId = profile?.upiId?.trim().orEmpty()
        val grandTotal = effectiveDraft.grandTotal
        val upiUri = UpiQrUtils.buildDynamicUpiUri(
            upiId = shopUpiId,
            shopName = shopName,
            amount = grandTotal,
            billNumber = billNumber
        )

        val invoice = Invoice(
            billNumber = billNumber,
            billType = effectiveDraft.billType.code,
            customerName = effectiveDraft.customerName.trim().ifBlank { "Cash Customer" },
            customerPhone = effectiveDraft.customerPhone.trim().take(20),
            shopName = shopName,
            shopUpiId = shopUpiId,
            items = validItems,
            subtotal = effectiveDraft.subtotal,
            gstPercent = effectiveDraft.effectiveGstPercent,
            gstAmount = effectiveDraft.gstAmount,
            discountAmount = effectiveDraft.discountAmount,
            grandTotal = grandTotal,
            paidAmount = 0.0,
            remainingAmount = grandTotal,
            paymentHistory = emptyList(),
            upiUri = upiUri,
            dateKey = currentDateKey(),
            monthKey = currentMonthKey(),
            paymentStatus = PaymentStatus.PENDING.code,
            notes = effectiveDraft.notes
        )

        val nextMonthlyBillsCreated = (monthlyQuotaUsed.value + 1).toLong()

        viewModelScope.launch {
            _isSavingBill.value = true
            val result = repository.saveInvoice(invoice, nextSeq, nextMonthlyBillsCreated)
            _isSavingBill.value = false
            result.onSuccess { saved ->
                // Auto-refresh & clean home page draft immediately once final bill is generated
                clearDraft()
                _previewInvoice.value = saved
                _snackbarMessage.value = strings.billSavedMsg
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to save bill"
            }
        }
    }

    fun saveBusinessProfile(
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
    ) {
        val strings = HipLocalization.forLanguage(_language.value)
        if (shopName.isBlank() || upiId.isBlank() || !upiId.contains("@")) {
            _snackbarMessage.value = strings.shopAndUpiRequired
            return
        }
        val cleanGst = gstNumber.trim().uppercase()
        val safeBillType = if (cleanGst.isBlank()) BillType.ESTIMATE else defaultBillType
        val safeReminderDays = reminderIntervalDays.coerceIn(1, 3650)

        viewModelScope.launch {
            _isSavingProfile.value = true
            val result = repository.saveUserProfile(
                shopName = shopName,
                ownerName = ownerName,
                mobile = mobile,
                address = address,
                gstNumber = cleanGst,
                upiId = upiId,
                defaultBillType = safeBillType,
                preferredLanguage = _language.value,
                reminderIntervalDays = safeReminderDays,
                autoReminderEnabled = autoReminderEnabled,
                autoReminderChannel = autoReminderChannel,
                whatsappApp = whatsappApp
            )
            _isSavingProfile.value = false
            result.onSuccess {
                _snackbarMessage.value = strings.profileSavedMsg
                if (cleanGst.isBlank()) {
                    _billDraft.value = _billDraft.value.copy(
                        billType = BillType.ESTIMATE,
                        gstPercent = 0
                    )
                } else if (_billDraft.value.items.size == 1 && _billDraft.value.items.first().name.isBlank()) {
                    _billDraft.value = _billDraft.value.copy(
                        billType = safeBillType,
                        gstPercent = if (safeBillType == BillType.TAX_INVOICE) 5 else 0
                    )
                }
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to save shop profile"
            }
        }
    }

    fun updateShopWhatsAppApp(preference: WhatsAppAppPreference) {
        viewModelScope.launch {
            repository.updateShopWhatsAppApp(preference).onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to update WhatsApp preference"
            }
        }
    }

    fun openInvoicePreview(invoice: Invoice) {
        _previewInvoice.value = invoice
    }

    fun closeInvoicePreview(startFreshBill: Boolean = false) {
        _previewInvoice.value = null
        if (startFreshBill) {
            clearDraft()
            _activeTab.value = HipTab.CREATE_BILL
        }
    }

    /**
     * Irreversible transition: once a bill is marked PAID, it can NEVER revert back to PENDING.
     */
    fun markInvoiceAsPaid(invoice: Invoice) {
        if (invoice.id.isBlank()) return
        val strings = HipLocalization.forLanguage(_language.value)
        if (invoice.isPaid) {
            _snackbarMessage.value = strings.alreadyPaidLockedMsg
            return
        }
        viewModelScope.launch {
            val result = repository.markInvoicePaid(
                invoiceId = invoice.id,
                grandTotal = invoice.grandTotal,
                finalDateKey = currentDateKey()
            )
            result.onSuccess {
                if (_previewInvoice.value?.id == invoice.id) {
                    _previewInvoice.value = _previewInvoice.value?.copy(
                        paymentStatus = PaymentStatus.PAID.code,
                        paidAmount = round2(invoice.grandTotal),
                        remainingAmount = 0.0
                    )
                }
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to update payment status"
            }
        }
    }

    /**
     * Records a partial or full payment (Jama-Udhaar), updates Paid/Remaining balance,
     * recalculates the dynamic UPI QR URI strictly for the Remaining Balance, and appends
     * an entry to the invoice's payment history log.
     */
    fun recordPartialPayment(
        invoice: Invoice,
        amount: Double,
        method: PaymentMethod,
        dateKey: String,
        onSuccess: () -> Unit = {}
    ) {
        if (invoice.id.isBlank()) return
        val strings = HipLocalization.forLanguage(_language.value)
        if (invoice.isPaid) {
            _snackbarMessage.value = strings.alreadyPaidLockedMsg
            return
        }
        val currentRemaining = invoice.effectiveRemainingAmount
        val cleanAmount = round2(amount)
        if (cleanAmount <= 0.0 || cleanAmount > currentRemaining + 0.01) {
            _snackbarMessage.value = strings.invalidPaymentAmountMsg
            return
        }

        val cappedAmount = minOf(cleanAmount, currentRemaining)
        val newPaid = round2((invoice.effectivePaidAmount + cappedAmount).coerceAtMost(invoice.grandTotal))
        val newRemaining = round2((invoice.grandTotal - newPaid).coerceAtLeast(0.0))
        val isNowPaid = newRemaining <= 0.01
        val finalRemaining = if (isNowPaid) 0.0 else newRemaining
        val finalPaid = if (isNowPaid) round2(invoice.grandTotal) else newPaid
        val newStatus = if (isNowPaid) PaymentStatus.PAID else PaymentStatus.PENDING

        val safeDate = if (Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(dateKey.trim())) {
            dateKey.trim()
        } else {
            currentDateKey()
        }
        val newEntry = PaymentEntry(
            amount = cappedAmount,
            method = method.code,
            dateKey = safeDate
        )
        val updatedHistory = (invoice.paymentHistory + newEntry).takeLast(50)

        val profile = (profileState.value as? CloudDataState.Success)?.data
        val upiId = invoice.shopUpiId.trim().takeIf { it.contains("@") }
            ?: profile?.upiId?.trim().takeIf { it?.contains("@") == true }.orEmpty()
        val shopName = InvoiceShareUtils.resolveShopName(invoice, profile)
        val newUpiUri = if (!isNowPaid && upiId.contains("@") && finalRemaining > 0.0) {
            UpiQrUtils.buildDynamicUpiUri(
                upiId = upiId,
                shopName = shopName,
                amount = finalRemaining,
                billNumber = invoice.billNumber
            )
        } else if (isNowPaid) {
            UpiQrUtils.buildDynamicUpiUri(
                upiId = upiId,
                shopName = shopName,
                amount = invoice.grandTotal,
                billNumber = invoice.billNumber
            )
        } else {
            invoice.upiUri
        }

        viewModelScope.launch {
            val result = repository.recordPartialPayment(
                invoiceId = invoice.id,
                newPaidAmount = finalPaid,
                newRemainingAmount = finalRemaining,
                newStatus = newStatus,
                newUpiUri = newUpiUri,
                updatedHistory = updatedHistory
            )
            result.onSuccess {
                if (_previewInvoice.value?.id == invoice.id) {
                    _previewInvoice.value = _previewInvoice.value?.copy(
                        paidAmount = finalPaid,
                        remainingAmount = finalRemaining,
                        paymentStatus = newStatus.code,
                        upiUri = newUpiUri,
                        paymentHistory = updatedHistory
                    )
                }
                _snackbarMessage.value = strings.paymentRecordedMsg
                onSuccess()
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to record payment"
            }
        }
    }

    fun deleteInvoice(invoiceId: String) {
        val strings = HipLocalization.forLanguage(_language.value)
        viewModelScope.launch {
            val result = repository.deleteInvoice(invoiceId)
            result.onSuccess {
                if (_previewInvoice.value?.id == invoiceId) {
                    _previewInvoice.value = null
                }
                _snackbarMessage.value = strings.billDeletedMsg
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to delete bill"
            }
        }
    }

    fun setPdfFormat(format: PdfFormat) {
        val profile = (profileState.value as? CloudDataState.Success)?.data
        if (format == PdfFormat.THERMAL_80MM && profile?.canUseProFeatures == false) {
            val strings = HipLocalization.forLanguage(_language.value)
            _pdfFormat.value = PdfFormat.A4
            openProModal(
                limitTriggered = false,
                featureLockMessage = String.format(strings.proFeatureLockedUpgrade, strings.pdfFormatThermal)
            )
            return
        }
        _pdfFormat.value = format
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openProModal(limitTriggered: Boolean = false, featureLockMessage: String? = null) {
        _proModalState.value = ProModalState(
            visible = true,
            limitTriggered = limitTriggered,
            featureLockMessage = featureLockMessage
        )
    }

    fun dismissProModal() {
        _proModalState.value = ProModalState(
            visible = false,
            limitTriggered = false,
            featureLockMessage = null
        )
    }

    fun onRazorpaySubscriptionSuccess(plan: SubscriptionPlan, paymentId: String) {
        val strings = HipLocalization.forLanguage(_language.value)
        val validUntilKey = plan.computeValidUntilDateKey()
        viewModelScope.launch {
            val result = repository.activateRazorpaySubscription(
                planId = plan.id,
                paymentId = paymentId,
                validUntilKey = validUntilKey
            )
            result.onSuccess {
                if (plan == SubscriptionPlan.STARTER_MONTHLY) {
                    _pdfFormat.value = PdfFormat.A4
                    _billDraft.value = _billDraft.value.copy(billType = BillType.ESTIMATE, gstPercent = 0)
                }
                dismissProModal()
                val activeMsg = if (plan == SubscriptionPlan.STARTER_MONTHLY) {
                    "${strings.starterActiveBadge} ($paymentId)"
                } else {
                    "${strings.proPaymentSuccessMsg} ($paymentId)"
                }
                _snackbarMessage.value = activeMsg
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to activate subscription"
            }
        }
    }

    fun onRazorpaySubscriptionError(isCancelled: Boolean, message: String) {
        val strings = HipLocalization.forLanguage(_language.value)
        _snackbarMessage.value = if (isCancelled) {
            strings.proPaymentCancelledMsg
        } else {
            String.format(strings.proPaymentFailedPrefix, message)
        }
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    private fun currentDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun currentMonthKey(): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
}
