package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.InvoiceAiParser
import com.example.data.firebase.HipFirestoreRepository
import com.example.data.localization.HipLocalization
import com.example.data.model.AppLanguage
import com.example.data.model.BillDraft
import com.example.data.model.BillType
import com.example.data.model.DraftLineItem
import com.example.data.model.Invoice
import com.example.data.model.PaymentStatus
import com.example.data.model.PdfFormat
import com.example.data.model.UserProfile
import com.example.data.payment.SubscriptionPlan
import com.example.util.UpiQrUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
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
    const val FREE_DAILY_INVOICE_LIMIT = 5
    const val PRO_MONTHLY_PRICE_INR = 199.0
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
    val limitTriggered: Boolean = false
)

data class SalesSummary(
    val todaySales: Double = 0.0,
    val todayCount: Int = 0,
    val monthSales: Double = 0.0,
    val monthCount: Int = 0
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

    private var appliedInitialProfileDefaults = false

    val profileState: StateFlow<CloudDataState<UserProfile?>> = repository.observeUserProfile()
        .map<UserProfile?, CloudDataState<UserProfile?>> { profile ->
            if (profile != null && !appliedInitialProfileDefaults) {
                appliedInitialProfileDefaults = true
                _language.value = AppLanguage.fromCode(profile.preferredLanguage)
                val defaultType = BillType.fromCode(profile.defaultBillType)
                _billDraft.value = _billDraft.value.copy(
                    billType = defaultType,
                    gstPercent = if (defaultType == BillType.TAX_INVOICE && _billDraft.value.gstPercent == 0) 5 else _billDraft.value.gstPercent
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

    val salesSummary: StateFlow<SalesSummary> = invoicesState
        .map { state ->
            val invoices = (state as? CloudDataState.Success)?.data.orEmpty()
            val todayKey = currentDateKey()
            val monthKey = currentMonthKey()
            val todayBills = invoices.filter { it.dateKey == todayKey }
            val monthBills = invoices.filter { it.monthKey == monthKey }
            SalesSummary(
                todaySales = todayBills.sumOf { it.grandTotal },
                todayCount = todayBills.size,
                monthSales = monthBills.sumOf { it.grandTotal },
                monthCount = monthBills.size
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SalesSummary()
        )

    /**
     * Persistent daily free-plan usage count.
     * Deleting bills from History does NOT reduce this count so the 5 free bills/day limit cannot be bypassed.
     */
    val todayQuotaUsed: StateFlow<Int> = combine(profileState, salesSummary) { pState, summary ->
        val profile = (pState as? CloudDataState.Success)?.data
        val todayKey = currentDateKey()
        val persistedToday = if (profile?.dailyBillDateKey == todayKey) {
            profile.dailyBillsCreated.toInt().coerceAtLeast(0)
        } else {
            0
        }
        maxOf(persistedToday, summary.todayCount)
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
                inv.billNumber.lowercase().contains(q) ||
                inv.items.any { it.name.lowercase().contains(q) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists(_language.value)
        }
    }

    fun selectTab(tab: HipTab) {
        _activeTab.value = tab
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

    fun parseOrderWithAi(rawText: String = _orderInputText.value) {
        val text = rawText.trim()
        if (text.isBlank()) return
        _orderInputText.value = text
        viewModelScope.launch {
            _aiParseState.value = AiParseState.Parsing
            try {
                val parsed = aiParser.parseOrderText(text, _language.value)
                applyParsedBillResult(parsed, fallbackNotes = text)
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
        viewModelScope.launch {
            _aiParseState.value = AiParseState.Parsing
            try {
                val parsed = aiParser.parseOrderAudio(audioBytes, _language.value)
                if (parsed.transcript.isNotBlank()) {
                    _orderInputText.value = parsed.transcript
                }
                applyParsedBillResult(parsed, fallbackNotes = parsed.transcript)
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

    private fun applyParsedBillResult(
        parsed: com.example.data.ai.ParsedBillResult,
        fallbackNotes: String
    ) {
        val current = _billDraft.value
        val existingFilledItems = current.items.filter { it.name.isNotBlank() || it.amount > 0.0 }
        val isAppending = existingFilledItems.isNotEmpty()

        val mergedItems = if (isAppending) {
            (existingFilledItems + parsed.items).take(50)
        } else {
            parsed.items
        }

        val mergedCustomerName = if (isAppending) {
            current.customerName.ifBlank { parsed.customerName }
        } else {
            parsed.customerName.ifBlank { current.customerName }
        }

        val newGst = parsed.gstPercent ?: current.gstPercent
        val newBillType = if (newGst > 0) BillType.TAX_INVOICE else current.billType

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

    fun updateBillType(billType: BillType) {
        val current = _billDraft.value
        val updatedGst = when {
            billType == BillType.ESTIMATE -> 0
            billType == BillType.TAX_INVOICE && current.gstPercent == 0 -> 5
            else -> current.gstPercent
        }
        _billDraft.value = current.copy(billType = billType, gstPercent = updatedGst)
    }

    fun updateGstPercent(gst: Int) {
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
        val defaultType = BillType.fromCode(profile?.defaultBillType)
        _billDraft.value = BillDraft(
            billType = defaultType,
            gstPercent = if (defaultType == BillType.TAX_INVOICE) 5 else 0
        )
        _orderInputText.value = ""
        _aiParseState.value = AiParseState.Idle
        _draftResetVersion.value = _draftResetVersion.value + 1
    }

    fun canCreateInvoiceToday(): Boolean {
        val profile = (profileState.value as? CloudDataState.Success)?.data
        if (profile?.proEnabled == true) return true
        return todayQuotaUsed.value < HipFreemiumConfig.FREE_DAILY_INVOICE_LIMIT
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

        // Modular Freemium Quota Gate (5 free invoices per day unless HIP Pro is enabled)
        if (!canCreateInvoiceToday()) {
            _proModalState.value = ProModalState(visible = true, limitTriggered = true)
            return
        }

        val profile = (profileState.value as? CloudDataState.Success)?.data
        val nextSeq = (profile?.lastInvoiceSeq ?: 0L) + 1L
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val billNumber = "INV-$year-${nextSeq.toString().padStart(4, '0')}"
        val shopName = profile?.shopName?.takeIf { it.isNotBlank() }
            ?: profile?.ownerName?.takeIf { it.isNotBlank() }
            ?: "My Shop"
        val shopUpiId = profile?.upiId?.trim().orEmpty()
        val grandTotal = draft.grandTotal
        val upiUri = UpiQrUtils.buildDynamicUpiUri(
            upiId = shopUpiId,
            shopName = shopName,
            amount = grandTotal,
            billNumber = billNumber
        )

        val invoice = Invoice(
            billNumber = billNumber,
            billType = draft.billType.code,
            customerName = draft.customerName.trim().ifBlank { "Cash Customer" },
            shopName = shopName,
            shopUpiId = shopUpiId,
            items = validItems,
            subtotal = draft.subtotal,
            gstPercent = draft.effectiveGstPercent,
            gstAmount = draft.gstAmount,
            discountAmount = draft.discountAmount,
            grandTotal = grandTotal,
            upiUri = upiUri,
            dateKey = currentDateKey(),
            monthKey = currentMonthKey(),
            paymentStatus = PaymentStatus.PENDING.code,
            notes = draft.notes
        )

        val nextDailyBillsCreated = (todayQuotaUsed.value + 1).toLong()

        viewModelScope.launch {
            _isSavingBill.value = true
            val result = repository.saveInvoice(invoice, nextSeq, nextDailyBillsCreated)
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
        defaultBillType: BillType
    ) {
        val strings = HipLocalization.forLanguage(_language.value)
        if (shopName.isBlank() || upiId.isBlank() || !upiId.contains("@")) {
            _snackbarMessage.value = strings.shopAndUpiRequired
            return
        }
        viewModelScope.launch {
            _isSavingProfile.value = true
            val result = repository.saveUserProfile(
                shopName = shopName,
                ownerName = ownerName,
                mobile = mobile,
                address = address,
                gstNumber = gstNumber,
                upiId = upiId,
                defaultBillType = defaultBillType,
                preferredLanguage = _language.value
            )
            _isSavingProfile.value = false
            result.onSuccess {
                _snackbarMessage.value = strings.profileSavedMsg
                if (_billDraft.value.items.size == 1 && _billDraft.value.items.first().name.isBlank()) {
                    _billDraft.value = _billDraft.value.copy(
                        billType = defaultBillType,
                        gstPercent = if (defaultBillType == BillType.TAX_INVOICE) 5 else 0
                    )
                }
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to save shop profile"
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

    fun togglePaymentStatus(invoice: Invoice) {
        if (invoice.id.isBlank()) return
        val next = if (PaymentStatus.fromCode(invoice.paymentStatus) == PaymentStatus.PAID) {
            PaymentStatus.PENDING
        } else {
            PaymentStatus.PAID
        }
        viewModelScope.launch {
            val result = repository.togglePaymentStatus(invoice.id, next)
            result.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage ?: "Failed to update payment status"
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
        _pdfFormat.value = format
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openProModal(limitTriggered: Boolean = false) {
        _proModalState.value = ProModalState(visible = true, limitTriggered = limitTriggered)
    }

    fun dismissProModal() {
        _proModalState.value = ProModalState(visible = false, limitTriggered = false)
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
                dismissProModal()
                _snackbarMessage.value = "${strings.proPaymentSuccessMsg} ($paymentId)"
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
