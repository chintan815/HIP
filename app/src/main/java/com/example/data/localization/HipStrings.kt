package com.example.data.localization

import com.example.data.model.AppLanguage

interface HipStrings {
    val appName: String
    val appSubtitle: String
    val tagline: String
    val proBadge: String
    val proActiveBadge: String
    val navCreateBill: String
    val navHistory: String
    val navProfile: String

    // Auth Screen
    val authTitle: String
    val authSubtitle: String
    val authBulletVoice: String
    val authBulletUpi: String
    val authBulletCloud: String
    val signInWithGoogle: String
    val signingIn: String
    val signOut: String

    // Profile Setup (Step 1)
    val profileTitle: String
    val profileSubtitle: String
    val setupBannerTitle: String
    val setupBannerBody: String
    val setupNowCta: String
    val shopNameLabel: String
    val shopNamePlaceholder: String
    val ownerNameLabel: String
    val ownerNamePlaceholder: String
    val mobileLabel: String
    val mobilePlaceholder: String
    val addressLabel: String
    val addressPlaceholder: String
    val gstNumberLabel: String
    val gstNumberPlaceholder: String
    val upiIdLabel: String
    val upiIdPlaceholder: String
    val defaultBillModeLabel: String
    val estimateKaccha: String
    val taxInvoiceGst: String
    val saveProfileBtn: String
    val profileSavedMsg: String
    val shopAndUpiRequired: String

    // Voice-to-Bill (Step 2)
    val tapToSpeak: String
    val listeningNow: String
    val tapToStop: String
    val aiParsingMessage: String
    val voiceHintExample: String
    val fallbackTextHeader: String
    val fallbackTextPlaceholder: String
    val parseOrderBtn: String
    val trySampleBtn: String
    val sampleVoiceOrder: String
    val micPermissionDeniedMsg: String
    val speechUnavailableMsg: String
    val clearDraftBtn: String

    // Quick-Edit Table
    val customerNameLabel: String
    val customerNamePlaceholder: String
    val itemsSectionTitle: String
    val addItemBtn: String
    val itemNameLabel: String
    val itemNamePlaceholder: String
    val qtyLabel: String
    val unitLabel: String
    val rateLabel: String
    val amountLabel: String
    val subtotalLabel: String
    val discountLabel: String
    val gstSlabLabel: String
    val gstAmountLabel: String
    val grandTotalLabel: String
    val generateBillBtn: String
    val savingBill: String
    val enterCustomerAndItemError: String
    val setupUpiWarning: String

    // Invoice Preview (Step 3)
    val invoicePreviewTitle: String
    val estimateHeader: String
    val taxInvoiceHeader: String
    val billNoLabel: String
    val dateLabel: String
    val billedToLabel: String
    val gstinLabel: String
    val amountInWordsLabel: String
    val scanToPayTitle: String
    val scanToPaySubtitle: String
    val upiNotConfiguredHint: String
    val markPaidBtn: String
    val markPendingBtn: String
    val statusPaid: String
    val statusPending: String
    val pdfFormatA4: String
    val pdfFormatThermal: String
    val downloadPdfBtn: String
    val shareWhatsappBtn: String
    val newBillBtn: String
    val backBtn: String
    val pdfReadyMsg: String
    val billSavedMsg: String

    // History & Sales
    val historyTitle: String
    val todaySalesLabel: String
    val monthSalesLabel: String
    val totalBillsSuffix: String
    val searchCustomerPlaceholder: String
    val emptyHistoryTitle: String
    val emptyHistorySubtitle: String
    val deleteBillTitle: String
    val deleteBillConfirm: String
    val deleteBtn: String
    val cancelBtn: String
    val billDeletedMsg: String

    // HIP Pro Freemium Modal
    val proModalTitle: String
    val proModalSubtitle: String
    val freeQuotaBanner: String
    val freeLimitReachedTitle: String
    val freeLimitReachedBody: String
    val proPriceLabel: String
    val proFeature1: String
    val proFeature2: String
    val proFeature3: String
    val payViaUpiBtn: String
    val payViaRazorpayNote: String
    val upiAppMissingMsg: String
    val closeBtn: String
    val recordingTooShortMsg: String
    val proAccountHeader: String
    val proReceiverUpiLabel: String
    val proReceiverUpiInvalidMsg: String
    val proDirectPayHint: String
    val proPaymentSuccessMsg: String
    val proPaymentCancelledMsg: String
    val voiceAddMoreBadge: String
    val speakAddItemBtn: String
    val stopAndAddBtn: String
    val itemsAddedMsg: String
    val planMonthlyTitle: String
    val planMonthlyPrice: String
    val planYearlyTitle: String
    val planYearlyPrice: String
    val planBestValueBadge: String
    val payWithRazorpayBtn: String
    val razorpaySecuredNote: String
    val razorpayKeyMissingMsg: String
    val razorpayTestModeBadge: String
    val proValidUntilLabel: String
    val proReceiptIdLabel: String
    val proPaymentFailedPrefix: String

    // WhatsApp Share Template
    val waBillFrom: String
    val waBillNo: String
    val waCustomer: String
    val waItems: String
    val waTotalPayable: String
    val waPayWithUpi: String
    val waScanQrHint: String
    val waFooter: String

    // Voice Auto-Correct, Customer Phone, GST Gating, Paid Lock & Payment Reminders
    val autoCorrectOnLabel: String
    val autoCorrectOffLabel: String
    val customerPhoneLabel: String
    val customerPhonePlaceholder: String
    val gstRequiresProfileNumberMsg: String
    val gstLockedHint: String
    val paidLockedLabel: String
    val confirmMarkPaidTitle: String
    val confirmMarkPaidBody: String
    val alreadyPaidLockedMsg: String
    val reminderSectionTitle: String
    val reminderSectionSubtitle: String
    val reminderPreset1Week: String
    val reminderPreset15Days: String
    val reminderPreset1Month: String
    val reminderPreset3Months: String
    val reminderPreset6Months: String
    val reminderCustomDaysLabel: String
    val reminderSummaryCaption: String
    val pendingReminderTitle: String
    val reminderDueBadge: String
    val reminderPendingDaysLabel: String
    val sendWhatsappReminderBtn: String
    val sendSmsReminderBtn: String
    val smsAppMissingMsg: String
    val pendingRemindersDueBanner: String
    val reminderDueFilterOnly: String
    val reminderShowAll: String
    val reminderHeader: String
    val reminderGreeting: String
    val reminderBodyLine: String
    val reminderScanQrLine: String
    val autoReminderToggleTitle: String
    val autoReminderToggleSubtitle: String
    val autoReminderChannelLabel: String
    val channelWhatsappQr: String
    val channelTextSms: String
    val testAutoReminderBtn: String
    val autoReminderTestSentMsg: String
    val notificationPermissionDeniedMsg: String
    val autoReminderPopupTitle: String
    val autoReminderPopupSubtitle: String
    val sendAutoReminderNowBtn: String
    val remindLaterBtn: String
    val reminderSentTodayBadge: String
    val autoReminderCycleNote: String
    val openAutoQueueBtn: String
    val ownerReminderCardTitle: String
    val ownerReminderCardSubtitle: String
    val sendOwnerSummaryBtn: String
    val ownerSummaryHeader: String
    val ownerSummaryTotalLine: String
    val legalSectionTitle: String
    val legalSectionSubtitle: String
    val policyPricingTitle: String
    val policyContactTitle: String
    val policyPrivacyTitle: String
    val policyTermsTitle: String
    val policyRefundTitle: String
    val emailSupportBtn: String
    val shopWhatsappAppTitle: String
    val shopWhatsappAppSubtitle: String
    val shopWhatsappAppSubtitleNoNum: String
    val waAppStandard: String
    val waAppBusiness: String
    val waAppAskEachTime: String
    val waSendingFromLabel: String
    val waDetectedBoth: String
    val waDetectedOnlyStandard: String
    val waDetectedOnlyBusiness: String
    val waDetectedNone: String

    // Shop Product Catalog & Auto-Rate Fill
    val shopProductsCardTitle: String
    val shopProductsCardSubtitle: String
    val shopProductsCountBadge: String
    val shopProductsPageTitle: String
    val shopProductsAutoRateTip: String
    val searchProductsPlaceholder: String
    val addProductBtn: String
    val editProductTitle: String
    val addProductTitle: String
    val productNameLabel: String
    val productNamePlaceholder: String
    val productRateLabel: String
    val productRatePlaceholder: String
    val productUnitLabel: String
    val productPhotoLabel: String
    val pickProductPhotoBtn: String
    val changeProductPhotoBtn: String
    val removePhotoBtn: String
    val saveProductBtn: String
    val productSavedMsg: String
    val productDeletedMsg: String
    val productValidationError: String
    val emptyProductsTitle: String
    val emptyProductsSubtitle: String
    val noProductsMatchSearch: String
    val deleteProductTitle: String
    val deleteProductConfirm: String
    val catalogPickBtn: String
    val catalogPickerTitle: String
    val catalogAddedToBillMsg: String

    // 3-Tier Upgrade Modal
    val planFreeTitle: String
    val planFreePrice: String
    val planFreeDesc: String
    val planStarterTitle: String
    val planStarterPrice: String
    val planStarterDesc: String
    val planProMonthlyTitle: String
    val planProMonthlyDesc: String
    val planProYearlyTitle: String
    val planProYearlyDesc: String
    val planStarterBadge: String
    val planPopularBadge: String
    val proFeatureLockedReport: String
    val proFeatureLockedUpgrade: String
    val starterActiveBadge: String

    // Partial Payment (Jama-Udhaar)
    val recordPaymentBtn: String
    val recordPaymentTitle: String
    val receivedAmountLabel: String
    val paymentModeLabel: String
    val paymentModeCash: String
    val paymentModeUpi: String
    val paymentDateLabel: String
    val savePaymentBtn: String
    val paidAmountLabel: String
    val remainingBalanceLabel: String
    val paymentHistoryTitle: String
    val paymentRecordedMsg: String
    val invalidPaymentAmountMsg: String
    val statusPartial: String
    val payFullBalanceBtn: String
    val qrBalanceSubtitle: String

    // Customer-Wise Khata
    val historyToggleBillWise: String
    val historyToggleCustomerWise: String
    val unpaidBillsCountLabel: String
    val totalPendingUdhaarLabel: String
    val sendFullStatementBtn: String
    val statementHeader: String
    val statementTotalBilled: String
    val totalBillsLabel: String
    val unpaidBillsLabel: String
    val allClearedBadge: String

    // Profit Tracker & Purchase Price
    val purchasePriceLabel: String
    val purchasePricePlaceholder: String
    val estimatedProfitLabel: String
    val profitMarginBadge: String
    val costPriceShort: String

    // Scan Parchee OCR
    val scanParcheeBtn: String
    val scanParcheeTitle: String
    val scanParcheeSubtitle: String
    val scanTakePhotoBtn: String
    val scanUploadPhotoBtn: String
    val cameraPermissionDeniedMsg: String
    val aiScanningParcheeMsg: String
    val ocrFailedMsg: String
    val ocrSuccessMsg: String

    // Monthly CA / GST Report
    val monthlyReportBtn: String
    val monthlyReportTitle: String
    val monthlyReportSubtitle: String
    val exportCsvBtn: String
    val exportPdfBtn: String
    val gstBreakupTitle: String
    val taxableAmtShort: String
    val noBillsInMonthMsg: String
    val reportReadyMsg: String
    val proOnlyBadge: String
    val totalBillsMetricLabel: String

    // Barcode Scanner for Shop Products (Basic/Starter, Free & Pro)
    val scanBarcodeBtn: String
    val scanBarcodeTitle: String
    val scanBarcodeHint: String
    val productBarcodeLabel: String
    val productBarcodePlaceholder: String
    val barcodeScannedMsg: String
    val barcodeProductExistsMsg: String
    val barcodeFlashToggle: String
    val barcodeCameraUnavailableMsg: String
    val barcodeEnterManuallyBtn: String
    val barcodeCameraPermissionMsg: String
}

object HipLocalization {
    fun forLanguage(language: AppLanguage): HipStrings = when (language) {
        AppLanguage.EN -> EnglishHipStrings
        AppLanguage.GU -> GujaratiHipStrings
        AppLanguage.HI -> HindiHipStrings
    }
}

private object EnglishHipStrings : HipStrings {
    override val appName: String get() = "HIP"
    override val appSubtitle: String get() = "Hisab In Pocket"
    override val tagline: String get() = "Bol Kar Bill Banayein"
    override val proBadge: String get() = "HIP Pro"
    override val proActiveBadge: String get() = "PRO Active"
    override val navCreateBill: String get() = "Create Bill"
    override val navHistory: String get() = "History"
    override val navProfile: String get() = "Shop Profile"

    override val authTitle: String get() = "Voice-to-Invoice & Instant UPI"
    override val authSubtitle: String get() = "Speak in English, ગુજરાતી or हिंदी to create branded bills with exact-amount UPI QR codes in seconds."
    override val authBulletVoice: String get() = "Speak naturally — AI fills items, qty, rate & GST"
    override val authBulletUpi: String get() = "Instant dynamic UPI QR code pre-filled with total"
    override val authBulletCloud: String get() = "Safe cloud backup of shop profile & bill history"
    override val signInWithGoogle: String get() = "Sign in with Google"
    override val signingIn: String get() = "Signing in…"
    override val signOut: String get() = "Sign Out"

    override val profileTitle: String get() = "Business Profile"
    override val profileSubtitle: String get() = "Saved once and printed automatically on every invoice and UPI QR code."
    override val setupBannerTitle: String get() = "Complete Shop Profile"
    override val setupBannerBody: String get() = "Add your Shop Name & UPI ID once to unlock live dynamic payment QR codes."
    override val setupNowCta: String get() = "Set Up Now"
    override val shopNameLabel: String get() = "Business / Shop Name *"
    override val shopNamePlaceholder: String get() = "e.g. Patel Textile House"
    override val ownerNameLabel: String get() = "Owner Name"
    override val ownerNamePlaceholder: String get() = "e.g. Ramesh Patel"
    override val mobileLabel: String get() = "Mobile Number"
    override val mobilePlaceholder: String get() = "e.g. 9876543210"
    override val addressLabel: String get() = "Shop Address"
    override val addressPlaceholder: String get() = "e.g. Ring Road, Surat, Gujarat"
    override val gstNumberLabel: String get() = "GST Number (Optional)"
    override val gstNumberPlaceholder: String get() = "e.g. 24ABCDE1234F1Z5"
    override val upiIdLabel: String get() = "UPI ID for QR Code *"
    override val upiIdPlaceholder: String get() = "e.g. shopname@okicici"
    override val defaultBillModeLabel: String get() = "Default Bill Mode"
    override val estimateKaccha: String get() = "Estimate / Kaccha Bill"
    override val taxInvoiceGst: String get() = "Tax Invoice (GST)"
    override val saveProfileBtn: String get() = "Save Shop Profile"
    override val profileSavedMsg: String get() = "Business profile saved to cloud"
    override val shopAndUpiRequired: String get() = "Please enter Shop Name and a valid UPI ID (e.g. name@upi)."

    override val tapToSpeak: String get() = "Tap to Speak"
    override val listeningNow: String get() = "Listening… Speak your bill"
    override val tapToStop: String get() = "Tap to Stop & Parse"
    override val aiParsingMessage: String get() = "AI is preparing your bill…"
    override val voiceHintExample: String get() = "Try: \"Ramesh bhai ke naam par 500 meter grey kapda 42 rupaye ke bhav se, aur 200 delivery charge\""
    override val fallbackTextHeader: String get() = "Or Type / Paste WhatsApp Order"
    override val fallbackTextPlaceholder: String get() = "Type or paste order in English, Gujarati, Hindi, Hinglish…"
    override val parseOrderBtn: String get() = "Make Bill with AI"
    override val trySampleBtn: String get() = "Try Sample"
    override val sampleVoiceOrder: String get() = "Ramesh bhai ke naam par 500 meter grey kapda 42 rupaye ke bhav se, aur 200 rupaye delivery charge add karo"
    override val micPermissionDeniedMsg: String get() = "Microphone permission denied. You can type or paste the order below."
    override val speechUnavailableMsg: String get() = "Voice recognition unavailable on this device. Please type or paste the order below."
    override val clearDraftBtn: String get() = "Clear"

    override val customerNameLabel: String get() = "Customer / Party Name"
    override val customerNamePlaceholder: String get() = "e.g. Ramesh Bhai"
    override val itemsSectionTitle: String get() = "Bill Items (Tap any value to edit)"
    override val addItemBtn: String get() = "+ Add Item"
    override val itemNameLabel: String get() = "Item Name"
    override val itemNamePlaceholder: String get() = "Item / Work description"
    override val qtyLabel: String get() = "Qty"
    override val unitLabel: String get() = "Unit"
    override val rateLabel: String get() = "Rate (₹)"
    override val amountLabel: String get() = "Total"
    override val subtotalLabel: String get() = "Subtotal"
    override val discountLabel: String get() = "Discount (₹)"
    override val gstSlabLabel: String get() = "GST %"
    override val gstAmountLabel: String get() = "GST Amount"
    override val grandTotalLabel: String get() = "Grand Total"
    override val generateBillBtn: String get() = "Generate Bill & UPI QR"
    override val savingBill: String get() = "Saving Bill…"
    override val enterCustomerAndItemError: String get() = "Add at least one item with a rate greater than ₹0."
    override val setupUpiWarning: String get() = "Tip: Add your UPI ID in Shop Profile to show a scannable payment QR."

    override val invoicePreviewTitle: String get() = "Invoice Preview"
    override val estimateHeader: String get() = "ESTIMATE / KACCHA BILL"
    override val taxInvoiceHeader: String get() = "TAX INVOICE (GST)"
    override val billNoLabel: String get() = "Bill No"
    override val dateLabel: String get() = "Date"
    override val billedToLabel: String get() = "Billed To"
    override val gstinLabel: String get() = "GSTIN"
    override val amountInWordsLabel: String get() = "Amount in Words"
    override val scanToPayTitle: String get() = "Scan & Pay via Any UPI App"
    override val scanToPaySubtitle: String get() = "Exact Grand Total pre-filled automatically"
    override val upiNotConfiguredHint: String get() = "Add your UPI ID in Shop Profile to display a live payment QR code."
    override val markPaidBtn: String get() = "Mark Paid"
    override val markPendingBtn: String get() = "Mark Pending"
    override val statusPaid: String get() = "PAID"
    override val statusPending: String get() = "PENDING"
    override val pdfFormatA4: String get() = "A4 Invoice"
    override val pdfFormatThermal: String get() = "80mm Thermal"
    override val downloadPdfBtn: String get() = "Download / Share PDF"
    override val shareWhatsappBtn: String get() = "Share on WhatsApp"
    override val newBillBtn: String get() = "Create New Bill"
    override val backBtn: String get() = "Back"
    override val pdfReadyMsg: String get() = "PDF invoice generated"
    override val billSavedMsg: String get() = "Bill saved to cloud history"

    override val historyTitle: String get() = "Bill History & Sales"
    override val todaySalesLabel: String get() = "Today's Sales"
    override val monthSalesLabel: String get() = "This Month"
    override val totalBillsSuffix: String get() = "bills"
    override val searchCustomerPlaceholder: String get() = "Search by customer name or bill no…"
    override val emptyHistoryTitle: String get() = "No Bills Yet"
    override val emptyHistorySubtitle: String get() = "Speak or type your first bill to see sales totals and history here."
    override val deleteBillTitle: String get() = "Delete Bill?"
    override val deleteBillConfirm: String get() = "Remove this bill permanently from your cloud history?"
    override val deleteBtn: String get() = "Delete"
    override val cancelBtn: String get() = "Cancel"
    override val billDeletedMsg: String get() = "Bill deleted"

    override val proModalTitle: String get() = "Upgrade to HIP Pro"
    override val proModalSubtitle: String get() = "Unlimited voice invoices, GST billing & instant UPI QR for busy shops."
    override val freeQuotaBanner: String get() = "Free Plan: %d / 10 bills used this month"
    override val freeLimitReachedTitle: String get() = "Monthly Free Limit Reached (10/10)"
    override val freeLimitReachedBody: String get() = "You have created 10 free bills this month. Upgrade to HIP Pro for unlimited monthly invoices."
    override val proPriceLabel: String get() = "₹99 / month • Unlimited Bills"
    override val proFeature1: String get() = "Unlimited voice-to-bill invoices every month"
    override val proFeature2: String get() = "Dual A4 & 80mm thermal PDF receipts with UPI QR"
    override val proFeature3: String get() = "Priority cloud sync & multi-language WhatsApp bills"
    override val payViaUpiBtn: String get() = "Pay ₹99 via UPI App"
    override val payViaRazorpayNote: String get() = "Supports PhonePe, GPay, Paytm & Razorpay UPI Checkout"
    override val upiAppMissingMsg: String get() = "No UPI payment app (PhonePe, GPay, Paytm) found on this phone."
    override val closeBtn: String get() = "Close"
    override val recordingTooShortMsg: String get() = "Speak for at least 1 second, then tap Stop to make your bill."
    override val proAccountHeader: String get() = "Upgrading Account"
    override val proReceiverUpiLabel: String get() = "Receiver UPI ID (Direct Payment)"
    override val proReceiverUpiInvalidMsg: String get() = "Please set your UPI ID in Shop Profile first to enable direct UPI payment."
    override val proDirectPayHint: String get() = "Opens your UPI app directly to send ₹99 to this UPI ID"
    override val proPaymentSuccessMsg: String get() = "Payment successful! HIP Pro is now active."
    override val proPaymentCancelledMsg: String get() = "UPI payment was not completed."
    override val voiceAddMoreBadge: String get() = "Add More Mode • Speaking adds to current bill"
    override val speakAddItemBtn: String get() = "+ Speak Item"
    override val stopAndAddBtn: String get() = "Stop & Add"
    override val itemsAddedMsg: String get() = "+%d item(s) added to bill"
    override val planMonthlyTitle: String get() = "Monthly Plan"
    override val planMonthlyPrice: String get() = "₹99 / mo"
    override val planYearlyTitle: String get() = "Yearly Plan"
    override val planYearlyPrice: String get() = "₹999 / yr"
    override val planBestValueBadge: String get() = "SAVE ₹189"
    override val payWithRazorpayBtn: String get() = "Pay ₹%d via Razorpay"
    override val razorpaySecuredNote: String get() = "Secured by Razorpay • UPI, Cards, Netbanking & Wallets"
    override val razorpayKeyMissingMsg: String get() = "Razorpay Key ID is not configured yet. Add RAZORPAY_KEY_ID in AI Studio Secrets."
    override val razorpayTestModeBadge: String get() = "Razorpay Test Mode"
    override val proValidUntilLabel: String get() = "Valid until %s"
    override val proReceiptIdLabel: String get() = "Payment ID: %s"
    override val proPaymentFailedPrefix: String get() = "Razorpay payment failed: %s"

    override val waBillFrom: String get() = "Bill from"
    override val waBillNo: String get() = "Bill No"
    override val waCustomer: String get() = "Customer"
    override val waItems: String get() = "Items"
    override val waTotalPayable: String get() = "Grand Total"
    override val waPayWithUpi: String get() = "Pay via UPI"
    override val waScanQrHint: String get() = "Scan the QR code above in GPay / PhonePe / Paytm to pay the exact amount."
    override val waFooter: String get() = "Thank you for your business!"

    override val autoCorrectOnLabel: String get() = "Auto-Correct: ON"
    override val autoCorrectOffLabel: String get() = "Auto-Correct: OFF"
    override val customerPhoneLabel: String get() = "Customer Mobile / WhatsApp (Optional)"
    override val customerPhonePlaceholder: String get() = "e.g. 9876543210"
    override val gstRequiresProfileNumberMsg: String get() = "Add your shop GST Number in Shop Profile first to create GST bills."
    override val gstLockedHint: String get() = "GST bills are enabled only when your GST Number is saved in Shop Profile."
    override val paidLockedLabel: String get() = "PAID (Locked)"
    override val confirmMarkPaidTitle: String get() = "Mark Bill as Paid?"
    override val confirmMarkPaidBody: String get() = "Once marked PAID, this bill is permanently locked and cannot be changed back to Pending."
    override val alreadyPaidLockedMsg: String get() = "This bill is already Paid and permanently locked."
    override val reminderSectionTitle: String get() = "Pending Payment Reminder Schedule"
    override val reminderSectionSubtitle: String get() = "Customize after how many days unpaid bills should show a payment reminder alert."
    override val reminderPreset1Week: String get() = "1 Week"
    override val reminderPreset15Days: String get() = "15 Days"
    override val reminderPreset1Month: String get() = "1 Month"
    override val reminderPreset3Months: String get() = "3 Months"
    override val reminderPreset6Months: String get() = "6 Months"
    override val reminderCustomDaysLabel: String get() = "Custom Days (1–3650)"
    override val reminderSummaryCaption: String get() = "Unpaid bills older than %d day(s) will be highlighted for reminders."
    override val pendingReminderTitle: String get() = "Pending Payment Reminder"
    override val reminderDueBadge: String get() = "Reminder Due • %dd"
    override val reminderPendingDaysLabel: String get() = "Pending for %d day(s)"
    override val sendWhatsappReminderBtn: String get() = "WhatsApp Reminder"
    override val sendSmsReminderBtn: String get() = "Text / SMS Reminder"
    override val smsAppMissingMsg: String get() = "No SMS messaging app found on this phone."
    override val pendingRemindersDueBanner: String get() = "%d pending payment reminder(s) due (%dd+)"
    override val reminderDueFilterOnly: String get() = "Due Only"
    override val reminderShowAll: String get() = "Show All"
    override val reminderHeader: String get() = "Payment Reminder"
    override val reminderGreeting: String get() = "Namaste %s,"
    override val reminderBodyLine: String get() = "Friendly reminder: Payment of %1\$s for Bill %2\$s (dated %3\$s) at %4\$s is still pending. Kindly clear it at your earliest convenience."
    override val reminderScanQrLine: String get() = "Please scan the QR code above in GPay / PhonePe / Paytm to pay the exact amount."
    override val autoReminderToggleTitle: String get() = "Auto-Reminder Alerts"
    override val autoReminderToggleSubtitle: String get() = "Automatically alerts the Shop Owner and prepares WhatsApp or SMS reminders for both Client & Shop Owner."
    override val autoReminderChannelLabel: String get() = "Auto-Reminder Channel"
    override val channelWhatsappQr: String get() = "WhatsApp (QR)"
    override val channelTextSms: String get() = "Text / SMS"
    override val testAutoReminderBtn: String get() = "Test Auto-Reminder Alert"
    override val autoReminderTestSentMsg: String get() = "Test auto-reminder notification sent!"
    override val notificationPermissionDeniedMsg: String get() = "Allow notifications so Auto-Reminder alerts can notify you automatically."
    override val autoReminderPopupTitle: String get() = "Auto-Reminders Ready"
    override val autoReminderPopupSubtitle: String get() = "These pending clients have reached your %d-day schedule. Send to Client & Shop Owner:"
    override val sendAutoReminderNowBtn: String get() = "Send Client"
    override val remindLaterBtn: String get() = "Later"
    override val reminderSentTodayBadge: String get() = "Reminded today"
    override val autoReminderCycleNote: String get() = "Repeats automatically every %d day(s) until Paid."
    override val openAutoQueueBtn: String get() = "Auto Send"
    override val ownerReminderCardTitle: String get() = "Shop Owner Copy"
    override val ownerReminderCardSubtitle: String get() = "Send complete due list to Shop Owner (%s)"
    override val sendOwnerSummaryBtn: String get() = "Send Owner"
    override val ownerSummaryHeader: String get() = "Pending Payments Summary (Owner Copy)"
    override val ownerSummaryTotalLine: String get() = "Total Pending: %1\$s (%2\$d bills)"
    override val legalSectionTitle: String get() = "Support, Pricing & Policies"
    override val legalSectionSubtitle: String get() = "Plans, Contact Support, Privacy Policy, Terms & Refund Policy"
    override val policyPricingTitle: String get() = "Plans & Pricing"
    override val policyContactTitle: String get() = "Contact Us"
    override val policyPrivacyTitle: String get() = "Privacy Policy"
    override val policyTermsTitle: String get() = "Terms & Conditions"
    override val policyRefundTitle: String get() = "Refund & Cancellation Policy"
    override val emailSupportBtn: String get() = "Email Support"
    override val shopWhatsappAppTitle: String get() = "Shop WhatsApp Account"
    override val shopWhatsappAppSubtitle: String get() = "Pick which WhatsApp app has your shop number (%s) so client reminders go from that exact number."
    override val shopWhatsappAppSubtitleNoNum: String get() = "Pick which WhatsApp app has your shop number so client reminders go from that exact number."
    override val waAppStandard: String get() = "WhatsApp"
    override val waAppBusiness: String get() = "WA Business"
    override val waAppAskEachTime: String get() = "Ask Each Time"
    override val waSendingFromLabel: String get() = "Sending From"
    override val waDetectedBoth: String get() = "Installed: WhatsApp & WhatsApp Business"
    override val waDetectedOnlyStandard: String get() = "Installed: WhatsApp"
    override val waDetectedOnlyBusiness: String get() = "Installed: WhatsApp Business"
    override val waDetectedNone: String get() = "No WhatsApp app detected on this device yet"

    override val shopProductsCardTitle: String get() = "Shop Products & Rates"
    override val shopProductsCardSubtitle: String get() = "Save product names, photos & rates once — voice bills auto-fill rates without speaking prices!"
    override val shopProductsCountBadge: String get() = "%d saved"
    override val shopProductsPageTitle: String get() = "Shop Products & Rates"
    override val shopProductsAutoRateTip: String get() = "Voice Auto-Rate ON: Speak just the item & qty — saved rates fill automatically. Speak any price to override."
    override val searchProductsPlaceholder: String get() = "Search product name, unit or rate…"
    override val addProductBtn: String get() = "+ Add Product"
    override val editProductTitle: String get() = "Edit Product"
    override val addProductTitle: String get() = "Add Shop Product"
    override val productNameLabel: String get() = "Product Name *"
    override val productNamePlaceholder: String get() = "e.g. Grey Cotton Kapda"
    override val productRateLabel: String get() = "Default Rate (₹) *"
    override val productRatePlaceholder: String get() = "e.g. 42"
    override val productUnitLabel: String get() = "Default Unit"
    override val productPhotoLabel: String get() = "Product Photo (Optional)"
    override val pickProductPhotoBtn: String get() = "Add Photo"
    override val changeProductPhotoBtn: String get() = "Change Photo"
    override val removePhotoBtn: String get() = "Remove"
    override val saveProductBtn: String get() = "Save Product"
    override val productSavedMsg: String get() = "Product saved to shop catalog"
    override val productDeletedMsg: String get() = "Product deleted"
    override val productValidationError: String get() = "Please enter a product name and a rate greater than ₹0."
    override val emptyProductsTitle: String get() = "No Shop Products Saved Yet"
    override val emptyProductsSubtitle: String get() = "Add your shop items with rates & photos once. Next time you speak a bill, HIP auto-fills the rate automatically!"
    override val noProductsMatchSearch: String get() = "No products match your search."
    override val deleteProductTitle: String get() = "Delete Product?"
    override val deleteProductConfirm: String get() = "Remove this product from your shop catalog?"
    override val catalogPickBtn: String get() = "Catalog"
    override val catalogPickerTitle: String get() = "Pick from Shop Products"
    override val catalogAddedToBillMsg: String get() = "Added %s to bill"

    override val planFreeTitle: String get() = "Free Plan"
    override val planFreePrice: String get() = "₹0"
    override val planFreeDesc: String get() = "10 bills/month, Voice-to-bill, WhatsApp paste, Estimate bill, UPI QR"
    override val planStarterTitle: String get() = "Starter Plan"
    override val planStarterPrice: String get() = "₹49 / mo"
    override val planStarterDesc: String get() = "Unlimited Voice Bills & Estimates, Dynamic UPI QR, A4 PDF & WhatsApp Share"
    override val planProMonthlyTitle: String get() = "Pro Monthly Plan"
    override val planProMonthlyDesc: String get() = "Everything in Starter + GST Tax Invoice, 80mm Thermal Print, Auto Payment Reminders, Partial Payment, Customer Khata, Camera Parchee OCR, Profit Tracker & Monthly CA Report"
    override val planProYearlyTitle: String get() = "Pro Yearly Plan"
    override val planProYearlyDesc: String get() = "All Pro features for 1 full year + Cloud Backup"
    override val planStarterBadge: String get() = "NEW"
    override val planPopularBadge: String get() = "POPULAR"
    override val proFeatureLockedReport: String get() = "Monthly CA / GST Report is included in Pro Monthly (₹99) & Pro Yearly (₹999)."
    override val proFeatureLockedUpgrade: String get() = "Upgrade to Pro Monthly (₹99) or Pro Yearly (₹999) to unlock %s. Included free on the 10-bill trial!"
    override val starterActiveBadge: String get() = "Basic Active"

    override val recordPaymentBtn: String get() = "Record Payment"
    override val recordPaymentTitle: String get() = "Record Payment (Jama)"
    override val receivedAmountLabel: String get() = "Received Amount (₹)"
    override val paymentModeLabel: String get() = "Payment Mode"
    override val paymentModeCash: String get() = "Cash"
    override val paymentModeUpi: String get() = "UPI"
    override val paymentDateLabel: String get() = "Payment Date"
    override val savePaymentBtn: String get() = "Save Payment"
    override val paidAmountLabel: String get() = "Paid Amount"
    override val remainingBalanceLabel: String get() = "Remaining Balance"
    override val paymentHistoryTitle: String get() = "Payment History Log"
    override val paymentRecordedMsg: String get() = "Payment recorded & balance updated"
    override val invalidPaymentAmountMsg: String get() = "Enter an amount between ₹1 and the remaining balance."
    override val statusPartial: String get() = "PARTIAL"
    override val payFullBalanceBtn: String get() = "Full Balance"
    override val qrBalanceSubtitle: String get() = "QR amount synced to Remaining Balance"

    override val historyToggleBillWise: String get() = "Bill Wise"
    override val historyToggleCustomerWise: String get() = "Customer Wise"
    override val unpaidBillsCountLabel: String get() = "%d unpaid bill(s)"
    override val totalPendingUdhaarLabel: String get() = "Total Pending Udhaar"
    override val sendFullStatementBtn: String get() = "Send Full Statement"
    override val statementHeader: String get() = "Account Statement"
    override val statementTotalBilled: String get() = "Total Billed"
    override val totalBillsLabel: String get() = "Total Bills"
    override val unpaidBillsLabel: String get() = "Pending Bills"
    override val allClearedBadge: String get() = "All Cleared"

    override val purchasePriceLabel: String get() = "Purchase Price (₹) — Optional"
    override val purchasePricePlaceholder: String get() = "e.g. 30 (for Profit Tracker)"
    override val estimatedProfitLabel: String get() = "Estimated Profit"
    override val profitMarginBadge: String get() = "Profit ₹%s"
    override val costPriceShort: String get() = "Cost ₹%s"

    override val scanParcheeBtn: String get() = "Scan Parchee"
    override val scanParcheeTitle: String get() = "Scan Parchee / Order Photo"
    override val scanParcheeSubtitle: String get() = "Take a photo of a handwritten slip or upload a WhatsApp order image. AI fills items, qty & rates automatically."
    override val scanTakePhotoBtn: String get() = "Take Photo"
    override val scanUploadPhotoBtn: String get() = "Upload Photo"
    override val cameraPermissionDeniedMsg: String get() = "Camera permission denied. You can still upload a photo from gallery."
    override val aiScanningParcheeMsg: String get() = "AI is reading the parchee photo…"
    override val ocrFailedMsg: String get() = "Could not read items from this photo. Try a clearer, well-lit image."
    override val ocrSuccessMsg: String get() = "Extracted %d item(s) from photo"

    override val monthlyReportBtn: String get() = "Monthly Report"
    override val monthlyReportTitle: String get() = "Monthly CA / GST Report"
    override val monthlyReportSubtitle: String get() = "Download or share a clean CSV / PDF summary for your CA."
    override val exportCsvBtn: String get() = "Export CSV"
    override val exportPdfBtn: String get() = "Export PDF"
    override val gstBreakupTitle: String get() = "GST Slab Breakup"
    override val taxableAmtShort: String get() = "Taxable"
    override val noBillsInMonthMsg: String get() = "No bills found for this month."
    override val reportReadyMsg: String get() = "Monthly report ready to share"
    override val proOnlyBadge: String get() = "PRO"
    override val totalBillsMetricLabel: String get() = "Bills"

    override val scanBarcodeBtn: String get() = "Scan Barcode"
    override val scanBarcodeTitle: String get() = "Scan Product Barcode"
    override val scanBarcodeHint: String get() = "Point camera at the readymade barcode on the product"
    override val productBarcodeLabel: String get() = "Barcode — Optional"
    override val productBarcodePlaceholder: String get() = "e.g. 8901234567890"
    override val barcodeScannedMsg: String get() = "Barcode scanned: %s"
    override val barcodeProductExistsMsg: String get() = "Product already saved for this barcode. Opening to edit."
    override val barcodeFlashToggle: String get() = "Flash"
    override val barcodeCameraUnavailableMsg: String get() = "Camera is unavailable on this device. You can type the barcode manually."
    override val barcodeEnterManuallyBtn: String get() = "Enter Manually"
    override val barcodeCameraPermissionMsg: String get() = "Camera permission is required to scan barcodes."
}

private object GujaratiHipStrings : HipStrings {
    override val appName: String get() = "HIP"
    override val appSubtitle: String get() = "હિસાબ ઇન પોકેટ"
    override val tagline: String get() = "બોલીને બિલ બનાવો"
    override val proBadge: String get() = "HIP Pro"
    override val proActiveBadge: String get() = "PRO ચાલુ"
    override val navCreateBill: String get() = "બિલ બનાવો"
    override val navHistory: String get() = "હિસ્ટ્રી"
    override val navProfile: String get() = "દુકાન પ્રોફાઇલ"

    override val authTitle: String get() = "બોલીને બિલ અને તરત UPI QR"
    override val authSubtitle: String get() = "ગુજરાતી, હિન્દી કે અંગ્રેજીમાં બોલો અને સેકન્ડોમાં બિલ તેમજ UPI QR કોડ બનાવો."
    override val authBulletVoice: String get() = "કુદરતી રીતે બોલો — AI વસ્તુ, જથ્થો, ભાવ અને GST ભરશે"
    override val authBulletUpi: String get() = "કુલ રકમ સાથે તરત ડાયનેમિક UPI QR કોડ"
    override val authBulletCloud: String get() = "દુકાન પ્રોફાઇલ અને બિલ હિસ્ટ્રીનો સુરક્ષિત ક્લાઉડ બેકઅપ"
    override val signInWithGoogle: String get() = "Google થી સાઇન ઇન કરો"
    override val signingIn: String get() = "સાઇન ઇન થઈ રહ્યું છે…"
    override val signOut: String get() = "સાઇન આઉટ"

    override val profileTitle: String get() = "દુકાન / બિઝનેસ પ્રોફાઇલ"
    override val profileSubtitle: String get() = "એકવાર સેવ કરો — દરેક બિલ અને UPI QR કોડ પર આપમેળે છપાશે."
    override val setupBannerTitle: String get() = "દુકાન પ્રોફાઇલ પૂર્ણ કરો"
    override val setupBannerBody: String get() = "લાઇવ UPI QR કોડ માટે દુકાનનું નામ અને UPI ID ઉમેરો."
    override val setupNowCta: String get() = "હવે સેટ કરો"
    override val shopNameLabel: String get() = "દુકાન / બિઝનેસનું નામ *"
    override val shopNamePlaceholder: String get() = "દા.ત. પટેલ ટેક્સટાઇલ હાઉસ"
    override val ownerNameLabel: String get() = "માલિકનું નામ"
    override val ownerNamePlaceholder: String get() = "દા.ત. રમેશ પટેલ"
    override val mobileLabel: String get() = "મોબાઇલ નંબર"
    override val mobilePlaceholder: String get() = "દા.ત. 9876543210"
    override val addressLabel: String get() = "દુકાનનું સરનામું"
    override val addressPlaceholder: String get() = "દા.ત. રિંગ રોડ, સુરત, ગુજરાત"
    override val gstNumberLabel: String get() = "GST નંબર (વૈકલ્પિક)"
    override val gstNumberPlaceholder: String get() = "દા.ત. 24ABCDE1234F1Z5"
    override val upiIdLabel: String get() = "QR કોડ માટે UPI ID *"
    override val upiIdPlaceholder: String get() = "દા.ત. shopname@okicici"
    override val defaultBillModeLabel: String get() = "ડિફોલ્ટ બિલ પ્રકાર"
    override val estimateKaccha: String get() = "એસ્ટિમેટ / કાચું બિલ"
    override val taxInvoiceGst: String get() = "ટેક્સ ઇન્વોઇસ (GST)"
    override val saveProfileBtn: String get() = "પ્રોફાઇલ સેવ કરો"
    override val profileSavedMsg: String get() = "દુકાન પ્રોફાઇલ ક્લાઉડમાં સેવ થઈ ગઈ"
    override val shopAndUpiRequired: String get() = "કૃપા કરીને દુકાનનું નામ અને માન્ય UPI ID દાખલ કરો."

    override val tapToSpeak: String get() = "બોલવા માટે દબાવો"
    override val listeningNow: String get() = "સાંભળી રહ્યા છીએ… બિલ બોલો"
    override val tapToStop: String get() = "રોકવા અને બિલ બનાવવા દબાવો"
    override val aiParsingMessage: String get() = "AI તમારું બિલ તૈયાર કરી રહ્યું છે…"
    override val voiceHintExample: String get() = "ઉદા.: \"રમેશભાઈના નામે 500 મીટર ગ્રે કાપડ 42 રૂપિયાના ભાવે અને 200 ડિલિવરી ચાર્જ\""
    override val fallbackTextHeader: String get() = "અથવા WhatsApp ઓર્ડર લખો / પેસ્ટ કરો"
    override val fallbackTextPlaceholder: String get() = "ગુજરાતી, હિન્દી કે અંગ્રેજીમાં ઓર્ડર લખો અથવા પેસ્ટ કરો…"
    override val parseOrderBtn: String get() = "AI થી બિલ બનાવો"
    override val trySampleBtn: String get() = "નમૂનો અજમાવો"
    override val sampleVoiceOrder: String get() = "રમેશભાઈના નામે 500 મીટર ગ્રે કાપડ 42 રૂપિયાના ભાવે અને 200 રૂપિયા ડિલિવરી ચાર્જ ઉમેરો"
    override val micPermissionDeniedMsg: String get() = "માઇક્રોફોનની પરવાનગી નથી. તમે નીચે ઓર્ડર લખી કે પેસ્ટ કરી શકો છો."
    override val speechUnavailableMsg: String get() = "આ ઉપકરણ પર વૉઇસ ઓળખ ઉપલબ્ધ નથી. કૃપા કરીને નીચે ઓર્ડર લખો."
    override val clearDraftBtn: String get() = "સાફ કરો"

    override val customerNameLabel: String get() = "ગ્રાહક / પાર્ટીનું નામ"
    override val customerNamePlaceholder: String get() = "દા.ત. રમેશભાઈ"
    override val itemsSectionTitle: String get() = "બિલની વિગતો (બદલવા માટે ટેપ કરો)"
    override val addItemBtn: String get() = "+ વસ્તુ ઉમેરો"
    override val itemNameLabel: String get() = "વસ્તુનું નામ"
    override val itemNamePlaceholder: String get() = "વસ્તુ અથવા કામની વિગત"
    override val qtyLabel: String get() = "જથ્થો"
    override val unitLabel: String get() = "એકમ"
    override val rateLabel: String get() = "ભાવ (₹)"
    override val amountLabel: String get() = "રકમ"
    override val subtotalLabel: String get() = "પેટા કુલ"
    override val discountLabel: String get() = "ડિસ્કાઉન્ટ (₹)"
    override val gstSlabLabel: String get() = "GST %"
    override val gstAmountLabel: String get() = "GST રકમ"
    override val grandTotalLabel: String get() = "કુલ રકમ"
    override val generateBillBtn: String get() = "બિલ અને UPI QR બનાવો"
    override val savingBill: String get() = "બિલ સેવ થઈ રહ્યું છે…"
    override val enterCustomerAndItemError: String get() = "કૃપા કરીને ઓછામાં ઓછી એક વસ્તુ અને ₹0 થી વધુ ભાવ દાખલ કરો."
    override val setupUpiWarning: String get() = "ટિપ: QR કોડ બતાવવા માટે દુકાન પ્રોફાઇલમાં UPI ID ઉમેરો."

    override val invoicePreviewTitle: String get() = "બિલ પ્રિવ્યુ"
    override val estimateHeader: String get() = "એસ્ટિમેટ / કાચું બિલ"
    override val taxInvoiceHeader: String get() = "ટેક્સ ઇન્વોઇસ (GST)"
    override val billNoLabel: String get() = "બિલ નં."
    override val dateLabel: String get() = "તારીખ"
    override val billedToLabel: String get() = "ગ્રાહક"
    override val gstinLabel: String get() = "GSTIN"
    override val amountInWordsLabel: String get() = "શબ્દોમાં રકમ"
    override val scanToPayTitle: String get() = "કોઈપણ UPI એપથી સ્કેન કરીને ચૂકવો"
    override val scanToPaySubtitle: String get() = "કુલ રકમ આપમેળે ભરાયેલી આવશે"
    override val upiNotConfiguredHint: String get() = "લાઇવ પેમેન્ટ QR કોડ માટે દુકાન પ્રોફાઇલમાં UPI ID ઉમેરો."
    override val markPaidBtn: String get() = "ચૂકવેલ માર્ક કરો"
    override val markPendingBtn: String get() = "બાકી માર્ક કરો"
    override val statusPaid: String get() = "ચૂકવેલ"
    override val statusPending: String get() = "બાકી"
    override val pdfFormatA4: String get() = "A4 બિલ"
    override val pdfFormatThermal: String get() = "80mm થર્મલ"
    override val downloadPdfBtn: String get() = "PDF ડાઉનલોડ / શેર"
    override val shareWhatsappBtn: String get() = "WhatsApp પર મોકલો"
    override val newBillBtn: String get() = "નવું બિલ બનાવો"
    override val backBtn: String get() = "પાછા"
    override val pdfReadyMsg: String get() = "PDF બિલ તૈયાર છે"
    override val billSavedMsg: String get() = "બિલ ક્લાઉડ હિસ્ટ્રીમાં સેવ થયું"

    override val historyTitle: String get() = "બિલ હિસ્ટ્રી અને વેચાણ"
    override val todaySalesLabel: String get() = "આજનું વેચાણ"
    override val monthSalesLabel: String get() = "આ મહિનાનું વેચાણ"
    override val totalBillsSuffix: String get() = "બિલ"
    override val searchCustomerPlaceholder: String get() = "ગ્રાહકનું નામ અથવા બિલ નં. શોધો…"
    override val emptyHistoryTitle: String get() = "હજુ કોઈ બિલ નથી"
    override val emptyHistorySubtitle: String get() = "અહીં વેચાણ અને હિસ્ટ્રી જોવા માટે તમારું પહેલું બિલ બનાવો."
    override val deleteBillTitle: String get() = "બિલ કાઢી નાખવું?"
    override val deleteBillConfirm: String get() = "શું તમે આ બિલને ક્લાઉડ હિસ્ટ્રીમાંથી કાયમ માટે કાઢી નાખવા માંગો છો?"
    override val deleteBtn: String get() = "કાઢી નાખો"
    override val cancelBtn: String get() = "રદ કરો"
    override val billDeletedMsg: String get() = "બિલ કાઢી નાખ્યું"

    override val proModalTitle: String get() = "HIP Pro માં અપગ્રેડ કરો"
    override val proModalSubtitle: String get() = "વ્યસ્ત દુકાનો માટે અમર્યાદિત વૉઇસ બિલ, GST અને તરત UPI QR."
    override val freeQuotaBanner: String get() = "ફ્રી પ્લાન: આ મહિને %d / 10 બિલ વપરાયા"
    override val freeLimitReachedTitle: String get() = "માસિક ફ્રી મર્યાદા પૂર્ણ (10/10)"
    override val freeLimitReachedBody: String get() = "તમે આ મહિને 10 ફ્રી બિલ બનાવી લીધા છે. અમર્યાદિત બિલ માટે HIP Pro લો."
    override val proPriceLabel: String get() = "₹99 / મહિનો • અમર્યાદિત બિલ"
    override val proFeature1: String get() = "દર મહિને અમર્યાદિત વૉઇસ-ટુ-બિલ ઇન્વોઇસ"
    override val proFeature2: String get() = "UPI QR સાથે A4 અને 80mm થર્મલ PDF રસીદ"
    override val proFeature3: String get() = "ક્લાઉડ બેકઅપ અને ત્રિભાષી WhatsApp બિલ"
    override val payViaUpiBtn: String get() = "UPI એપથી ₹99 ચૂકવો"
    override val payViaRazorpayNote: String get() = "PhonePe, GPay, Paytm અને Razorpay UPI સપોર્ટેડ"
    override val upiAppMissingMsg: String get() = "આ ફોનમાં કોઈ UPI એપ (PhonePe, GPay, Paytm) મળી નથી."
    override val closeBtn: String get() = "બંધ કરો"
    override val recordingTooShortMsg: String get() = "કૃપા કરીને ઓછામાં ઓછી 1 સેકન્ડ બોલો, પછી બિલ બનાવવા રોકો દબાવો."
    override val proAccountHeader: String get() = "અપગ્રેડ એકાઉન્ટ"
    override val proReceiverUpiLabel: String get() = "રિસીવર UPI ID (સીધું પેમેન્ટ)"
    override val proReceiverUpiInvalidMsg: String get() = "સીધા UPI પેમેન્ટ માટે પહેલા દુકાન પ્રોફાઇલમાં તમારું UPI ID સેવ કરો."
    override val proDirectPayHint: String get() = "આ UPI ID પર સીધા ₹99 ચૂકવવા માટે UPI એપ ખુલશે"
    override val proPaymentSuccessMsg: String get() = "પેમેન્ટ સફળ! HIP Pro હવે ચાલુ થઈ ગયું છે."
    override val proPaymentCancelledMsg: String get() = "UPI પેમેન્ટ પૂર્ણ થયું નથી."
    override val voiceAddMoreBadge: String get() = "વધુ ઉમેરો મોડ • બોલવાથી આ બિલમાં ઉમેરાશે"
    override val speakAddItemBtn: String get() = "+ બોલીને ઉમેરો"
    override val stopAndAddBtn: String get() = "રોકો અને ઉમેરો"
    override val itemsAddedMsg: String get() = "+%d વસ્તુ બિલમાં ઉમેરાઈ"
    override val planMonthlyTitle: String get() = "માસિક પ્લાન"
    override val planMonthlyPrice: String get() = "₹99 / મહિનો"
    override val planYearlyTitle: String get() = "વાર્ષિક પ્લાન"
    override val planYearlyPrice: String get() = "₹999 / વર્ષ"
    override val planBestValueBadge: String get() = "₹189 બચાવો"
    override val payWithRazorpayBtn: String get() = "Razorpay થી ₹%d ચૂકવો"
    override val razorpaySecuredNote: String get() = "Razorpay દ્વારા સુરક્ષિત • UPI, કાર્ડ, નેટબેન્કિંગ અને વૉલેટ"
    override val razorpayKeyMissingMsg: String get() = "Razorpay Key ID હજુ સેટ કરેલ નથી. AI Studio Secrets માં RAZORPAY_KEY_ID ઉમેરો."
    override val razorpayTestModeBadge: String get() = "Razorpay ટેસ્ટ મોડ"
    override val proValidUntilLabel: String get() = "%s સુધી માન્ય"
    override val proReceiptIdLabel: String get() = "પેમેન્ટ ID: %s"
    override val proPaymentFailedPrefix: String get() = "Razorpay પેમેન્ટ નિષ્ફળ: %s"

    override val waBillFrom: String get() = "બિલ મોકલનાર"
    override val waBillNo: String get() = "બિલ નં."
    override val waCustomer: String get() = "ગ્રાહક"
    override val waItems: String get() = "વિગત"
    override val waTotalPayable: String get() = "કુલ ચૂકવવાપાત્ર રકમ"
    override val waPayWithUpi: String get() = "UPI થી ચૂકવો"
    override val waScanQrHint: String get() = "ચોક્કસ રકમ ચૂકવવા માટે ઉપરનો QR કોડ GPay / PhonePe / Paytm માં સ્કેન કરો."
    override val waFooter: String get() = "આભાર! ફરી પધારશો."

    override val autoCorrectOnLabel: String get() = "ઓટો-કરેક્ટ: ચાલુ"
    override val autoCorrectOffLabel: String get() = "ઓટો-કરેક્ટ: બંધ"
    override val customerPhoneLabel: String get() = "ગ્રાહકનો મોબાઇલ / WhatsApp (વૈકલ્પિક)"
    override val customerPhonePlaceholder: String get() = "દા.ત. 9876543210"
    override val gstRequiresProfileNumberMsg: String get() = "GST બિલ બનાવવા માટે પહેલા દુકાન પ્રોફાઇલમાં તમારો GST નંબર ઉમેરો."
    override val gstLockedHint: String get() = "દુકાન પ્રોફાઇલમાં GST નંબર સેવ હોય તો જ GST બિલ બનશે."
    override val paidLockedLabel: String get() = "ચૂકવેલ (લોક)"
    override val confirmMarkPaidTitle: String get() = "બિલ ચૂકવેલ માર્ક કરવું?"
    override val confirmMarkPaidBody: String get() = "એકવાર ચૂકવેલ (PAID) માર્ક થઈ ગયા પછી આ બિલ કાયમ માટે લોક થઈ જશે અને ફરીથી બાકી (Pending) નહીં થઈ શકે."
    override val alreadyPaidLockedMsg: String get() = "આ બિલ પહેલાથી ચૂકવેલ છે અને ફરીથી બાકી નહીં થઈ શકે."
    override val reminderSectionTitle: String get() = "બાકી પેમેન્ટ રિમાઇન્ડર સેટિંગ્સ"
    override val reminderSectionSubtitle: String get() = "તમારા હિસાબે નક્કી કરો કે કેટલા દિવસ પછી બાકી બિલ માટે રિમાઇન્ડર બતાવવું."
    override val reminderPreset1Week: String get() = "1 અઠવાડિયું"
    override val reminderPreset15Days: String get() = "15 દિવસ"
    override val reminderPreset1Month: String get() = "1 મહિનો"
    override val reminderPreset3Months: String get() = "3 મહિના"
    override val reminderPreset6Months: String get() = "6 મહિના"
    override val reminderCustomDaysLabel: String get() = "કસ્ટમ દિવસ (1–3650)"
    override val reminderSummaryCaption: String get() = "%d દિવસથી વધુ સમયથી બાકી બિલ પર રિમાઇન્ડર એલર્ટ દેખાશે."
    override val pendingReminderTitle: String get() = "બાકી પેમેન્ટ રિમાઇન્ડર"
    override val reminderDueBadge: String get() = "રિમાઇન્ડર બાકી • %d દિ."
    override val reminderPendingDaysLabel: String get() = "%d દિવસથી બાકી"
    override val sendWhatsappReminderBtn: String get() = "WhatsApp રિમાઇન્ડર"
    override val sendSmsReminderBtn: String get() = "ટેક્સ્ટ / SMS રિમાઇન્ડર"
    override val smsAppMissingMsg: String get() = "આ ફોનમાં કોઈ SMS મેસેજિંગ એપ મળી નથી."
    override val pendingRemindersDueBanner: String get() = "%d બાકી પેમેન્ટ રિમાઇન્ડર મોકલવાના છે (%d+ દિવસ)"
    override val reminderDueFilterOnly: String get() = "ફક્ત રિમાઇન્ડર બાકી"
    override val reminderShowAll: String get() = "બધા બિલ"
    override val reminderHeader: String get() = "પેમેન્ટ રિમાઇન્ડર"
    override val reminderGreeting: String get() = "નમસ્તે %s,"
    override val reminderBodyLine: String get() = "નમ્ર વિનંતી: %4\$s ના બિલ નં. %2\$s (તારીખ %3\$s) ની %1\$s રકમ હજુ બાકી છે. કૃપા કરીને વહેલી તકે ચૂકવવા વિનંતી."
    override val reminderScanQrLine: String get() = "ચોક્કસ રકમ ચૂકવવા માટે ઉપરનો QR કોડ GPay / PhonePe / Paytm માં સ્કેન કરો."
    override val autoReminderToggleTitle: String get() = "ઓટો-રિમાઇન્ડર એલર્ટ ચાલુ રાખો"
    override val autoReminderToggleSubtitle: String get() = "નક્કી દિવસ પૂરા થતાં દુકાન માલિકને આપમેળે એલર્ટ આવશે અને ગ્રાહક તથા માલિક બંને માટે WhatsApp / SMS રિમાઇન્ડર તૈયાર થશે."
    override val autoReminderChannelLabel: String get() = "ઓટો-રિમાઇન્ડર માધ્યમ"
    override val channelWhatsappQr: String get() = "WhatsApp (QR)"
    override val channelTextSms: String get() = "ટેક્સ્ટ / SMS"
    override val testAutoReminderBtn: String get() = "ઓટો-રિમાઇન્ડર ટેસ્ટ કરો"
    override val autoReminderTestSentMsg: String get() = "ટેસ્ટ ઓટો-રિમાઇન્ડર નોટિફિકેશન મોકલાયું!"
    override val notificationPermissionDeniedMsg: String get() = "ઓટો-રિમાઇન્ડર એલર્ટ માટે કૃપા કરીને નોટિફિકેશન પરવાનગી આપો."
    override val autoReminderPopupTitle: String get() = "ઓટો-રિમાઇન્ડર તૈયાર છે"
    override val autoReminderPopupSubtitle: String get() = "આ બાકી ગ્રાહકોના %d દિવસ પૂરા થયા છે. ગ્રાહક અને દુકાન માલિક બંનેને મોકલો:"
    override val sendAutoReminderNowBtn: String get() = "ગ્રાહકને મોકલો"
    override val remindLaterBtn: String get() = "પછી"
    override val reminderSentTodayBadge: String get() = "આજે મોકલ્યું"
    override val autoReminderCycleNote: String get() = "બિલ ચૂકવેલ ન થાય ત્યાં સુધી દર %d દિવસે આપમેળે યાદ અપાવશે."
    override val openAutoQueueBtn: String get() = "ઓટો મોકલો"
    override val ownerReminderCardTitle: String get() = "દુકાન માલિક કોપી"
    override val ownerReminderCardSubtitle: String get() = "બધા બાકી બિલની યાદી દુકાન માલિક (%s) ને મોકલો"
    override val sendOwnerSummaryBtn: String get() = "માલિકને મોકલો"
    override val ownerSummaryHeader: String get() = "બાકી પેમેન્ટ રિપોર્ટ (માલિક કોપી)"
    override val ownerSummaryTotalLine: String get() = "કુલ બાકી રકમ: %1\$s (%2\$d બિલ)"
    override val legalSectionTitle: String get() = "સપોર્ટ, પ્લાન અને પોલિસી"
    override val legalSectionSubtitle: String get() = "પ્રાઇસિંગ, સંપર્ક, પ્રાઇવસી પોલિસી, નિયમો અને રિફંડ પોલિસી"
    override val policyPricingTitle: String get() = "પ્લાન અને પ્રાઇસિંગ"
    override val policyContactTitle: String get() = "અમારો સંપર્ક કરો"
    override val policyPrivacyTitle: String get() = "પ્રાઇવસી પોલિસી"
    override val policyTermsTitle: String get() = "નિયમો અને શરતો"
    override val policyRefundTitle: String get() = "રિફંડ અને કેન્સલેશન પોલિસી"
    override val emailSupportBtn: String get() = "સપોર્ટને ઈમેલ કરો"
    override val shopWhatsappAppTitle: String get() = "દુકાનનું WhatsApp એકાઉન્ટ"
    override val shopWhatsappAppSubtitle: String get() = "તમારો દુકાન નંબર (%s) જે WhatsApp માં ચાલે છે તે પસંદ કરો — ગ્રાહકને રિમાઇન્ડર તે જ નંબરથી જશે."
    override val shopWhatsappAppSubtitleNoNum: String get() = "તમારો દુકાન નંબર જે WhatsApp માં ચાલે છે તે પસંદ કરો — ગ્રાહકને રિમાઇન્ડર તે જ નંબરથી જશે."
    override val waAppStandard: String get() = "WhatsApp"
    override val waAppBusiness: String get() = "WA Business"
    override val waAppAskEachTime: String get() = "દર વખતે પૂછો"
    override val waSendingFromLabel: String get() = "આ WhatsApp થી જશે"
    override val waDetectedBoth: String get() = "ફોનમાં છે: WhatsApp અને WhatsApp Business"
    override val waDetectedOnlyStandard: String get() = "ફોનમાં છે: WhatsApp"
    override val waDetectedOnlyBusiness: String get() = "ફોનમાં છે: WhatsApp Business"
    override val waDetectedNone: String get() = "આ ફોનમાં WhatsApp એપ મળી નથી"

    override val shopProductsCardTitle: String get() = "દુકાનની પ્રોડક્ટ અને ભાવ"
    override val shopProductsCardSubtitle: String get() = "એકવાર નામ, ફોટો અને ભાવ સેવ કરો — વૉઇસ બિલ બનાવતી વખતે ભાવ આપમેળે ભરાઈ જશે!"
    override val shopProductsCountBadge: String get() = "%d સેવ"
    override val shopProductsPageTitle: String get() = "દુકાનની પ્રોડક્ટ અને ભાવ"
    override val shopProductsAutoRateTip: String get() = "વૉઇસ ઓટો-ભાવ ચાલુ: ફક્ત વસ્તુ અને જથ્થો બોલો — સેવ કરેલ ભાવ આપમેળે ભરાશે. અલગ ભાવ બોલશો તો તે લાગશે."
    override val searchProductsPlaceholder: String get() = "પ્રોડક્ટનું નામ, એકમ કે ભાવ શોધો…"
    override val addProductBtn: String get() = "+ પ્રોડક્ટ ઉમેરો"
    override val editProductTitle: String get() = "પ્રોડક્ટ એડિટ કરો"
    override val addProductTitle: String get() = "નવી પ્રોડક્ટ ઉમેરો"
    override val productNameLabel: String get() = "પ્રોડક્ટનું નામ *"
    override val productNamePlaceholder: String get() = "દા.ત. ગ્રે કોટન કાપડ"
    override val productRateLabel: String get() = "ડિફોલ્ટ ભાવ (₹) *"
    override val productRatePlaceholder: String get() = "દા.ત. 42"
    override val productUnitLabel: String get() = "એકમ (Unit)"
    override val productPhotoLabel: String get() = "પ્રોડક્ટનો ફોટો (વૈકલ્પિક)"
    override val pickProductPhotoBtn: String get() = "ફોટો ઉમેરો"
    override val changeProductPhotoBtn: String get() = "ફોટો બદલો"
    override val removePhotoBtn: String get() = "દૂર કરો"
    override val saveProductBtn: String get() = "પ્રોડક્ટ સેવ કરો"
    override val productSavedMsg: String get() = "પ્રોડક્ટ દુકાન કેટલોગમાં સેવ થઈ ગઈ"
    override val productDeletedMsg: String get() = "પ્રોડક્ટ કાઢી નાખી"
    override val productValidationError: String get() = "કૃપા કરીને પ્રોડક્ટનું નામ અને ₹0 થી વધુ ભાવ દાખલ કરો."
    override val emptyProductsTitle: String get() = "હજુ કોઈ પ્રોડક્ટ સેવ નથી"
    override val emptyProductsSubtitle: String get() = "તમારી દુકાનની બધી વસ્તુઓના નામ, ફોટો અને ભાવ અહીં સેવ કરો — વૉઇસ બિલમાં ભાવ બોલવો નહીં પડે!"
    override val noProductsMatchSearch: String get() = "તમારી શોધ પ્રમાણે કોઈ પ્રોડક્ટ મળી નથી."
    override val deleteProductTitle: String get() = "પ્રોડક્ટ કાઢી નાખવી?"
    override val deleteProductConfirm: String get() = "શું તમે આ પ્રોડક્ટને દુકાન કેટલોગમાંથી કાઢી નાખવા માંગો છો?"
    override val catalogPickBtn: String get() = "કેટલોગ"
    override val catalogPickerTitle: String get() = "દુકાન પ્રોડક્ટમાંથી પસંદ કરો"
    override val catalogAddedToBillMsg: String get() = "%s બિલમાં ઉમેરાયું"

    override val planFreeTitle: String get() = "ફ્રી પ્લાન"
    override val planFreePrice: String get() = "₹0"
    override val planFreeDesc: String get() = "10 બિલ/મહિનો, વૉઇસ-ટુ-બિલ, WhatsApp પેસ્ટ, એસ્ટિમેટ બિલ, UPI QR"
    override val planStarterTitle: String get() = "સ્ટાર્ટર પ્લાન"
    override val planStarterPrice: String get() = "₹49 / મહિનો"
    override val planStarterDesc: String get() = "અનલિમિટેડ વૉઇસ બિલ અને એસ્ટિમેટ, ડાયનેમિક UPI QR, A4 PDF અને WhatsApp શેર"
    override val planProMonthlyTitle: String get() = "પ્રો માસિક પ્લાન"
    override val planProMonthlyDesc: String get() = "સ્ટાર્ટરના બધા ફીચર્સ + GST ટેક્સ ઇનવોઇસ, 80mm થર્મલ પ્રિન્ટ, ઓટો રિમાઇન્ડર, પાર્શિયલ પેમેન્ટ, ગ્રાહક ખાતા, કેમેરા પરચી OCR, નફો ટ્રેકર અને માસિક CA રિપોર્ટ"
    override val planProYearlyTitle: String get() = "પ્રો વાર્ષિક પ્લાન"
    override val planProYearlyDesc: String get() = "1 આખા વર્ષ માટે બધા Pro ફીચર્સ + ક્લાઉડ બેકઅપ"
    override val planStarterBadge: String get() = "નવું"
    override val planPopularBadge: String get() = "લોકપ્રિય"
    override val proFeatureLockedReport: String get() = "માસિક CA / GST રિપોર્ટ Pro માસિક (₹99) અને Pro વાર્ષિક (₹999) માં ઉપલબ્ધ છે."
    override val proFeatureLockedUpgrade: String get() = "%s અનલૉક કરવા માટે Pro માસિક (₹99) અથવા Pro વાર્ષિક (₹999) માં અપગ્રેડ કરો."
    override val starterActiveBadge: String get() = "Basic ચાલુ"

    override val recordPaymentBtn: String get() = "પેમેન્ટ જમા કરો"
    override val recordPaymentTitle: String get() = "પેમેન્ટ જમા કરો (જમા-ઉધાર)"
    override val receivedAmountLabel: String get() = "મળેલી રકમ (₹)"
    override val paymentModeLabel: String get() = "પેમેન્ટ રીત"
    override val paymentModeCash: String get() = "રોકડ (Cash)"
    override val paymentModeUpi: String get() = "UPI"
    override val paymentDateLabel: String get() = "પેમેન્ટ તારીખ"
    override val savePaymentBtn: String get() = "પેમેન્ટ સેવ કરો"
    override val paidAmountLabel: String get() = "જમા રકમ"
    override val remainingBalanceLabel: String get() = "બાકી રકમ"
    override val paymentHistoryTitle: String get() = "પેમેન્ટ હિસ્ટ્રી"
    override val paymentRecordedMsg: String get() = "પેમેન્ટ જમા થયું અને બાકી રકમ અપડેટ થઈ"
    override val invalidPaymentAmountMsg: String get() = "કૃપા કરીને ₹1 થી બાકી રકમ સુધીની સાચી રકમ દાખલ કરો."
    override val statusPartial: String get() = "અડધું જમા"
    override val payFullBalanceBtn: String get() = "પૂરી બાકી રકમ"
    override val qrBalanceSubtitle: String get() = "QR રકમ બાકી રકમ પ્રમાણે આપમેળે અપડેટ થઈ છે"

    override val historyToggleBillWise: String get() = "બિલ વાઇઝ"
    override val historyToggleCustomerWise: String get() = "ગ્રાહક વાઇઝ"
    override val unpaidBillsCountLabel: String get() = "%d બાકી બિલ"
    override val totalPendingUdhaarLabel: String get() = "કુલ બાકી ઉઘરાણી"
    override val sendFullStatementBtn: String get() = "આખું સ્ટેટમેન્ટ મોકલો"
    override val statementHeader: String get() = "ખાતા સ્ટેટમેન્ટ"
    override val statementTotalBilled: String get() = "કુલ બિલ રકમ"
    override val totalBillsLabel: String get() = "કુલ બિલ"
    override val unpaidBillsLabel: String get() = "બાકી બિલ"
    override val allClearedBadge: String get() = "બધું જમા"

    override val purchasePriceLabel: String get() = "ખરીદ ભાવ (₹) — વૈકલ્પિક"
    override val purchasePricePlaceholder: String get() = "દા.ત. 30 (નફો ગણવા માટે)"
    override val estimatedProfitLabel: String get() = "અંદાજિત નફો"
    override val profitMarginBadge: String get() = "નફો ₹%s"
    override val costPriceShort: String get() = "ખરીદ ₹%s"

    override val scanParcheeBtn: String get() = "ફોટોથી બિલ"
    override val scanParcheeTitle: String get() = "પરચી / ઓર્ડર ફોટો સ્કેન કરો"
    override val scanParcheeSubtitle: String get() = "હાથે લખેલી પરચીનો ફોટો પાડો અથવા WhatsApp ઓર્ડર ઇમેજ અપલોડ કરો — AI આપમેળે બિલ ભરી દેશે."
    override val scanTakePhotoBtn: String get() = "ફોટો પાડો"
    override val scanUploadPhotoBtn: String get() = "ફોટો અપલોડ કરો"
    override val cameraPermissionDeniedMsg: String get() = "કેમેરાની પરવાનગી મળી નથી. તમે ગેલેરીમાંથી ફોટો અપલોડ કરી શકો છો."
    override val aiScanningParcheeMsg: String get() = "AI પરચીનો ફોટો વાંચી રહ્યું છે…"
    override val ocrFailedMsg: String get() = "ફોટામાંથી વસ્તુઓ વંચાઈ નથી. કૃપા કરીને સાફ અને અજવાળાવાળો ફોટો વાપરો."
    override val ocrSuccessMsg: String get() = "ફોટામાંથી %d વસ્તુઓ ઉમેરાઈ"

    override val monthlyReportBtn: String get() = "માસિક રિપોર્ટ"
    override val monthlyReportTitle: String get() = "માસિક CA / GST રિપોર્ટ"
    override val monthlyReportSubtitle: String get() = "તમારા CA માટે CSV અથવા PDF રિપોર્ટ ડાઉનલોડ / શેર કરો."
    override val exportCsvBtn: String get() = "CSV ડાઉનલોડ"
    override val exportPdfBtn: String get() = "PDF ડાઉનલોડ"
    override val gstBreakupTitle: String get() = "GST સ્લેબ વિગત"
    override val taxableAmtShort: String get() = "ટેક્સેબલ"
    override val noBillsInMonthMsg: String get() = "આ મહિનામાં કોઈ બિલ મળ્યું નથી."
    override val reportReadyMsg: String get() = "માસિક રિપોર્ટ શેર કરવા માટે તૈયાર છે"
    override val proOnlyBadge: String get() = "PRO"
    override val totalBillsMetricLabel: String get() = "બિલ"

    override val scanBarcodeBtn: String get() = "બારકોડ સ્કેન"
    override val scanBarcodeTitle: String get() = "પ્રોડક્ટ બારકોડ સ્કેન કરો"
    override val scanBarcodeHint: String get() = "પ્રોડક્ટ પરના રેડીમેડ બારકોડ સામે કેમેરા રાખો"
    override val productBarcodeLabel: String get() = "બારકોડ — વૈકલ્પિક"
    override val productBarcodePlaceholder: String get() = "દા.ત. 8901234567890"
    override val barcodeScannedMsg: String get() = "બારકોડ સ્કેન થયો: %s"
    override val barcodeProductExistsMsg: String get() = "આ બારકોડની પ્રોડક્ટ પહેલેથી સેવ છે. એડિટ કરવા ખુલી રહી છે."
    override val barcodeFlashToggle: String get() = "ફ્લેશ"
    override val barcodeCameraUnavailableMsg: String get() = "આ ડિવાઇસમાં કેમેરા ઉપલબ્ધ નથી. તમે બારકોડ જાતે લખી શકો છો."
    override val barcodeEnterManuallyBtn: String get() = "જાતે લખો"
    override val barcodeCameraPermissionMsg: String get() = "બારકોડ સ્કેન કરવા માટે કેમેરાની પરવાનગી જરૂરી છે."
}

private object HindiHipStrings : HipStrings {
    override val appName: String get() = "HIP"
    override val appSubtitle: String get() = "हिसाब इन पॉकेट"
    override val tagline: String get() = "बोल कर बिल बनाएं"
    override val proBadge: String get() = "HIP Pro"
    override val proActiveBadge: String get() = "PRO सक्रिय"
    override val navCreateBill: String get() = "बिल बनाएं"
    override val navHistory: String get() = "हिस्ट्री"
    override val navProfile: String get() = "दुकान प्रोफ़ाइल"

    override val authTitle: String get() = "बोल कर बिल और तुरंत UPI QR"
    override val authSubtitle: String get() = "हिंदी, गुजराती या अंग्रेज़ी में बोलें और सेकंडों में ब्रांडेड बिल व UPI QR कोड बनाएं।"
    override val authBulletVoice: String get() = "स्वाभाविक रूप से बोलें — AI आइटम, मात्रा, भाव व GST भरेगा"
    override val authBulletUpi: String get() = "कुल राशि के साथ तुरंत डायनेमिक UPI QR कोड"
    override val authBulletCloud: String get() = "दुकान प्रोफ़ाइल और बिल हिस्ट्री का सुरक्षित क्लाउड बैकअप"
    override val signInWithGoogle: String get() = "Google से साइन इन करें"
    override val signingIn: String get() = "साइन इन हो रहा है…"
    override val signOut: String get() = "साइन आउट"

    override val profileTitle: String get() = "दुकान / बिज़नेस प्रोफ़ाइल"
    override val profileSubtitle: String get() = "एक बार सेव करें — हर बिल और UPI QR कोड पर अपने आप छपेगा।"
    override val setupBannerTitle: String get() = "दुकान प्रोफ़ाइल पूरी करें"
    override val setupBannerBody: String get() = "लाइव UPI QR कोड के लिए दुकान का नाम और UPI ID जोड़ें।"
    override val setupNowCta: String get() = "अभी सेट करें"
    override val shopNameLabel: String get() = "दुकान / बिज़नेस का नाम *"
    override val shopNamePlaceholder: String get() = "जैसे पटेल टेक्सटाइल हाउस"
    override val ownerNameLabel: String get() = "मालिक का नाम"
    override val ownerNamePlaceholder: String get() = "जैसे रमेश पटेल"
    override val mobileLabel: String get() = "मोबाइल नंबर"
    override val mobilePlaceholder: String get() = "जैसे 9876543210"
    override val addressLabel: String get() = "दुकान का पता"
    override val addressPlaceholder: String get() = "जैसे रिंग रोड, सूरत, गुजरात"
    override val gstNumberLabel: String get() = "GST नंबर (वैकल्पिक)"
    override val gstNumberPlaceholder: String get() = "जैसे 24ABCDE1234F1Z5"
    override val upiIdLabel: String get() = "QR कोड के लिए UPI ID *"
    override val upiIdPlaceholder: String get() = "जैसे shopname@okicici"
    override val defaultBillModeLabel: String get() = "डिफ़ॉल्ट बिल प्रकार"
    override val estimateKaccha: String get() = "एस्टिमेट / कच्चा बिल"
    override val taxInvoiceGst: String get() = "टैक्स इनवॉइस (GST)"
    override val saveProfileBtn: String get() = "प्रोफ़ाइल सेव करें"
    override val profileSavedMsg: String get() = "दुकान प्रोफ़ाइल क्लाउड में सेव हो गई"
    override val shopAndUpiRequired: String get() = "कृपया दुकान का नाम और सही UPI ID दर्ज करें।"

    override val tapToSpeak: String get() = "बोलने के लिए दबाएं"
    override val listeningNow: String get() = "सुन रहे हैं… अपना बिल बोलें"
    override val tapToStop: String get() = "रोकें और बिल बनाएं"
    override val aiParsingMessage: String get() = "AI आपका बिल तैयार कर रहा है…"
    override val voiceHintExample: String get() = "उदा.: \"रमेश भाई के नाम पर 500 मीटर ग्रे कपड़ा 42 रुपये के भाव से, और 200 डिलीवरी चार्ज\""
    override val fallbackTextHeader: String get() = "या WhatsApp ऑर्डर लिखें / पेस्ट करें"
    override val fallbackTextPlaceholder: String get() = "हिंदी, गुजराती या अंग्रेज़ी में ऑर्डर लिखें या पेस्ट करें…"
    override val parseOrderBtn: String get() = "AI से बिल बनाएं"
    override val trySampleBtn: String get() = "सैंपल देखें"
    override val sampleVoiceOrder: String get() = "रमेश भाई के नाम पर 500 मीटर ग्रे कपड़ा 42 रुपये के भाव से और 200 रुपये डिलीवरी चार्ज जोड़ो"
    override val micPermissionDeniedMsg: String get() = "माइक्रोफ़ोन की अनुमति नहीं मिली। आप नीचे ऑर्डर लिख या पेस्ट कर सकते हैं।"
    override val speechUnavailableMsg: String get() = "इस डिवाइस पर वॉइस पहचान उपलब्ध नहीं है। कृपया नीचे ऑर्डर लिखें।"
    override val clearDraftBtn: String get() = "साफ़ करें"

    override val customerNameLabel: String get() = "ग्राहक / पार्टी का नाम"
    override val customerNamePlaceholder: String get() = "जैसे रमेश भाई"
    override val itemsSectionTitle: String get() = "बिल के आइटम (बदलने के लिए टैप करें)"
    override val addItemBtn: String get() = "+ आइटम जोड़ें"
    override val itemNameLabel: String get() = "आइटम का नाम"
    override val itemNamePlaceholder: String get() = "आइटम या काम का विवरण"
    override val qtyLabel: String get() = "मात्रा"
    override val unitLabel: String get() = "इकाई"
    override val rateLabel: String get() = "भाव (₹)"
    override val amountLabel: String get() = "राशि"
    override val subtotalLabel: String get() = "उप-योग"
    override val discountLabel: String get() = "छूट (₹)"
    override val gstSlabLabel: String get() = "GST %"
    override val gstAmountLabel: String get() = "GST राशि"
    override val grandTotalLabel: String get() = "कुल राशि"
    override val generateBillBtn: String get() = "बिल और UPI QR बनाएं"
    override val savingBill: String get() = "बिल सेव हो रहा है…"
    override val enterCustomerAndItemError: String get() = "कृपया कम से कम एक आइटम और ₹0 से अधिक भाव दर्ज करें।"
    override val setupUpiWarning: String get() = "टिप: QR कोड दिखाने के लिए दुकान प्रोफ़ाइल में UPI ID जोड़ें।"

    override val invoicePreviewTitle: String get() = "बिल प्रीव्यू"
    override val estimateHeader: String get() = "एस्टिमेट / कच्चा बिल"
    override val taxInvoiceHeader: String get() = "टैक्स इनवॉइस (GST)"
    override val billNoLabel: String get() = "बिल नं."
    override val dateLabel: String get() = "तारीख"
    override val billedToLabel: String get() = "ग्राहक"
    override val gstinLabel: String get() = "GSTIN"
    override val amountInWordsLabel: String get() = "शब्दों में राशि"
    override val scanToPayTitle: String get() = "किसी भी UPI ऐप से स्कैन करके भुगतान करें"
    override val scanToPaySubtitle: String get() = "कुल राशि अपने आप भरी रहेगी"
    override val upiNotConfiguredHint: String get() = "लाइव भुगतान QR कोड के लिए दुकान प्रोफ़ाइल में UPI ID जोड़ें।"
    override val markPaidBtn: String get() = "भुगतान हुआ"
    override val markPendingBtn: String get() = "बकाया करें"
    override val statusPaid: String get() = "भुगतान पूर्ण"
    override val statusPending: String get() = "बकाया"
    override val pdfFormatA4: String get() = "A4 बिल"
    override val pdfFormatThermal: String get() = "80mm थर्मल"
    override val downloadPdfBtn: String get() = "PDF डाउनलोड / शेयर"
    override val shareWhatsappBtn: String get() = "WhatsApp पर भेजें"
    override val newBillBtn: String get() = "नया बिल बनाएं"
    override val backBtn: String get() = "वापस"
    override val pdfReadyMsg: String get() = "PDF बिल तैयार हो गया"
    override val billSavedMsg: String get() = "बिल क्लाउड हिस्ट्री में सेव हुआ"

    override val historyTitle: String get() = "बिल हिस्ट्री और बिक्री"
    override val todaySalesLabel: String get() = "आज की बिक्री"
    override val monthSalesLabel: String get() = "इस महीने की बिक्री"
    override val totalBillsSuffix: String get() = "बिल"
    override val searchCustomerPlaceholder: String get() = "ग्राहक के नाम या बिल नं. से खोजें…"
    override val emptyHistoryTitle: String get() = "अभी कोई बिल नहीं है"
    override val emptyHistorySubtitle: String get() = "यहाँ बिक्री और हिस्ट्री देखने के लिए अपना पहला बिल बनाएं।"
    override val deleteBillTitle: String get() = "बिल हटाएं?"
    override val deleteBillConfirm: String get() = "क्या आप इस बिल को क्लाउड हिस्ट्री से स्थायी रूप से हटाना चाहते हैं?"
    override val deleteBtn: String get() = "हटाएं"
    override val cancelBtn: String get() = "रद्द करें"
    override val billDeletedMsg: String get() = "बिल हटा दिया गया"

    override val proModalTitle: String get() = "HIP Pro में अपग्रेड करें"
    override val proModalSubtitle: String get() = "व्यस्त दुकानों के लिए असीमित वॉइस बिल, GST और तुरंत UPI QR।"
    override val freeQuotaBanner: String get() = "फ्री प्लान: इस महीने %d / 10 बिल उपयोग हुए"
    override val freeLimitReachedTitle: String get() = "मासिक फ्री सीमा पूरी (10/10)"
    override val freeLimitReachedBody: String get() = "आपने इस महीने 10 फ्री बिल बना लिए हैं। असीमित बिल के लिए HIP Pro लें।"
    override val proPriceLabel: String get() = "₹99 / माह • असीमित बिल"
    override val proFeature1: String get() = "हर महीने असीमित वॉइस-टू-बिल इनवॉइस"
    override val proFeature2: String get() = "UPI QR के साथ A4 और 80mm थर्मल PDF रसीद"
    override val proFeature3: String get() = "क्लाउड बैकअप और त्रिभाषी WhatsApp बिल"
    override val payViaUpiBtn: String get() = "UPI ऐप से ₹99 भुगतान करें"
    override val payViaRazorpayNote: String get() = "PhonePe, GPay, Paytm और Razorpay UPI समर्थित"
    override val upiAppMissingMsg: String get() = "इस फ़ोन में कोई UPI ऐप (PhonePe, GPay, Paytm) नहीं मिला।"
    override val closeBtn: String get() = "बंद करें"
    override val recordingTooShortMsg: String get() = "कृपया कम से कम 1 सेकंड बोलें, फिर बिल बनाने के लिए रोकें दबाएं।"
    override val proAccountHeader: String get() = "अपग्रेड अकाउंट"
    override val proReceiverUpiLabel: String get() = "रिसीवर UPI ID (सीधा भुगतान)"
    override val proReceiverUpiInvalidMsg: String get() = "सीधे UPI भुगतान के लिए पहले दुकान प्रोफ़ाइल में अपना UPI ID सेव करें।"
    override val proDirectPayHint: String get() = "इस UPI ID पर सीधे ₹99 भेजने के लिए UPI ऐप खुलेगा"
    override val proPaymentSuccessMsg: String get() = "भुगतान सफल! HIP Pro अब चालू हो गया है।"
    override val proPaymentCancelledMsg: String get() = "UPI भुगतान पूरा नहीं हुआ।"
    override val voiceAddMoreBadge: String get() = "और जोड़ें मोड • बोलने से इसी बिल में जुड़ेगा"
    override val speakAddItemBtn: String get() = "+ बोलकर जोड़ें"
    override val stopAndAddBtn: String get() = "रोकें और जोड़ें"
    override val itemsAddedMsg: String get() = "+%d आइटम बिल में जोड़े गए"
    override val planMonthlyTitle: String get() = "मासिक प्लान"
    override val planMonthlyPrice: String get() = "₹99 / माह"
    override val planYearlyTitle: String get() = "वार्षिक प्लान"
    override val planYearlyPrice: String get() = "₹999 / वर्ष"
    override val planBestValueBadge: String get() = "₹189 बचाएं"
    override val payWithRazorpayBtn: String get() = "Razorpay से ₹%d भुगतान करें"
    override val razorpaySecuredNote: String get() = "Razorpay द्वारा सुरक्षित • UPI, कार्ड, नेटबैंकिंग और वॉलेट"
    override val razorpayKeyMissingMsg: String get() = "Razorpay Key ID अभी सेट नहीं है। AI Studio Secrets में RAZORPAY_KEY_ID जोड़ें।"
    override val razorpayTestModeBadge: String get() = "Razorpay टेस्ट मोड"
    override val proValidUntilLabel: String get() = "%s तक मान्य"
    override val proReceiptIdLabel: String get() = "पेमेंट ID: %s"
    override val proPaymentFailedPrefix: String get() = "Razorpay भुगतान विफल: %s"

    override val waBillFrom: String get() = "बिल भेजने वाले"
    override val waBillNo: String get() = "बिल नं."
    override val waCustomer: String get() = "ग्राहक"
    override val waItems: String get() = "विवरण"
    override val waTotalPayable: String get() = "कुल देय राशि"
    override val waPayWithUpi: String get() = "UPI से भुगतान करें"
    override val waScanQrHint: String get() = "सटीक राशि का भुगतान करने के लिए ऊपर दिया QR कोड GPay / PhonePe / Paytm में स्कैन करें।"
    override val waFooter: String get() = "धन्यवाद! फिर पधारें।"

    override val autoCorrectOnLabel: String get() = "ऑटो-करेक्ट: चालू"
    override val autoCorrectOffLabel: String get() = "ऑटो-करेक्ट: बंद"
    override val customerPhoneLabel: String get() = "ग्राहक का मोबाइल / WhatsApp (वैकल्पिक)"
    override val customerPhonePlaceholder: String get() = "जैसे 9876543210"
    override val gstRequiresProfileNumberMsg: String get() = "GST बिल बनाने के लिए पहले दुकान प्रोफ़ाइल में अपना GST नंबर जोड़ें।"
    override val gstLockedHint: String get() = "दुकान प्रोफ़ाइल में GST नंबर सेव होने पर ही GST बिल बनेगा।"
    override val paidLockedLabel: String get() = "भुगतान पूर्ण (लॉक)"
    override val confirmMarkPaidTitle: String get() = "बिल भुगतान पूर्ण करें?"
    override val confirmMarkPaidBody: String get() = "एक बार भुगतान पूर्ण (PAID) होने के बाद यह बिल स्थायी रूप से लॉक हो जाएगा और वापस बकाया (Pending) नहीं हो सकेगा।"
    override val alreadyPaidLockedMsg: String get() = "यह बिल पहले से भुगतान पूर्ण है और वापस बकाया नहीं हो सकता।"
    override val reminderSectionTitle: String get() = "बकाया पेमेंट रिमाइंडर सेटिंग्स"
    override val reminderSectionSubtitle: String get() = "अपने हिसाब से तय करें कि कितने दिन बाद बकाया बिल के लिए रिमाइंडर दिखे।"
    override val reminderPreset1Week: String get() = "1 सप्ताह"
    override val reminderPreset15Days: String get() = "15 दिन"
    override val reminderPreset1Month: String get() = "1 महीना"
    override val reminderPreset3Months: String get() = "3 महीने"
    override val reminderPreset6Months: String get() = "6 महीने"
    override val reminderCustomDaysLabel: String get() = "कस्टम दिन (1–3650)"
    override val reminderSummaryCaption: String get() = "%d दिन से अधिक समय से बकाया बिलों पर रिमाइंडर अलर्ट दिखेगा।"
    override val pendingReminderTitle: String get() = "बकाया पेमेंट रिमाइंडर"
    override val reminderDueBadge: String get() = "रिमाइंडर देय • %d दिन"
    override val reminderPendingDaysLabel: String get() = "%d दिन से बकाया"
    override val sendWhatsappReminderBtn: String get() = "WhatsApp रिमाइंडर"
    override val sendSmsReminderBtn: String get() = "टेक्स्ट / SMS रिमाइंडर"
    override val smsAppMissingMsg: String get() = "इस फ़ोन में कोई SMS मैसेजिंग ऐप नहीं मिला।"
    override val pendingRemindersDueBanner: String get() = "%d बकाया पेमेंट रिमाइंडर भेजने हैं (%d+ दिन)"
    override val reminderDueFilterOnly: String get() = "केवल रिमाइंडर देय"
    override val reminderShowAll: String get() = "सभी बिल"
    override val reminderHeader: String get() = "पेमेंट रिमाइंडर"
    override val reminderGreeting: String get() = "नमस्ते %s,"
    override val reminderBodyLine: String get() = "विनम्र निवेदन: %4\$s के बिल नं. %2\$s (तारीख %3\$s) की %1\$s राशि अभी बकाया है। कृपया शीघ्र भुगतान करें।"
    override val reminderScanQrLine: String get() = "सटीक राशि का भुगतान करने के लिए ऊपर दिया QR कोड GPay / PhonePe / Paytm में स्कैन करें।"
    override val autoReminderToggleTitle: String get() = "ऑटो-रिमाइंडर अलर्ट चालू रखें"
    override val autoReminderToggleSubtitle: String get() = "तय दिन पूरे होते ही दुकान मालिक को अपने आप अलर्ट आएगा और ग्राहक व दुकान मालिक दोनों के लिए WhatsApp / SMS रिमाइंडर तैयार होगा।"
    override val autoReminderChannelLabel: String get() = "ऑटो-रिमाइंडर माध्यम"
    override val channelWhatsappQr: String get() = "WhatsApp (QR)"
    override val channelTextSms: String get() = "टेक्स्ट / SMS"
    override val testAutoReminderBtn: String get() = "ऑटो-रिमाइंडर टेस्ट करें"
    override val autoReminderTestSentMsg: String get() = "टेस्ट ऑटो-रिमाइंडर नोटिफिकेशन भेज दिया गया!"
    override val notificationPermissionDeniedMsg: String get() = "ऑटो-रिमाइंडर अलर्ट के लिए कृपया नोटिफिकेशन अनुमति दें।"
    override val autoReminderPopupTitle: String get() = "ऑटो-रिमाइंडर तैयार हैं"
    override val autoReminderPopupSubtitle: String get() = "इन बकाया ग्राहकों के %d दिन पूरे हो गए हैं। ग्राहक और दुकान मालिक दोनों को भेजें:"
    override val sendAutoReminderNowBtn: String get() = "ग्राहक को भेजें"
    override val remindLaterBtn: String get() = "बाद में"
    override val reminderSentTodayBadge: String get() = "आज भेजा गया"
    override val autoReminderCycleNote: String get() = "बिल भुगतान पूर्ण होने तक हर %d दिन में अपने आप रिमाइंडर आएगा।"
    override val openAutoQueueBtn: String get() = "ऑटो भेजें"
    override val ownerReminderCardTitle: String get() = "दुकान मालिक कॉपी"
    override val ownerReminderCardSubtitle: String get() = "सभी बकाया बिलों की सूची दुकान मालिक (%s) को भेजें"
    override val sendOwnerSummaryBtn: String get() = "मालिक को भेजें"
    override val ownerSummaryHeader: String get() = "बकाया पेमेंट रिपोर्ट (मालिक कॉपी)"
    override val ownerSummaryTotalLine: String get() = "कुल बकाया राशि: %1\$s (%2\$d बिल)"
    override val legalSectionTitle: String get() = "सपोर्ट, प्लान और पॉलिसी"
    override val legalSectionSubtitle: String get() = "प्राइसिंग, संपर्क, प्राइवेसी पॉलिसी, नियम व शर्तें और रिफंड पॉलिसी"
    override val policyPricingTitle: String get() = "प्लान और प्राइसिंग"
    override val policyContactTitle: String get() = "संपर्क करें (Contact Us)"
    override val policyPrivacyTitle: String get() = "प्राइवेसी पॉलिसी"
    override val policyTermsTitle: String get() = "नियम और शर्तें"
    override val policyRefundTitle: String get() = "रिफंड और कैंसलेशन पॉलिसी"
    override val emailSupportBtn: String get() = "सपोर्ट को ईमेल करें"
    override val shopWhatsappAppTitle: String get() = "दुकान का WhatsApp अकाउंट"
    override val shopWhatsappAppSubtitle: String get() = "आपका शॉप नंबर (%s) जिस WhatsApp में है उसे चुनें — ग्राहक को रिमाइंडर उसी नंबर से जाएगा।"
    override val shopWhatsappAppSubtitleNoNum: String get() = "आपका शॉप नंबर जिस WhatsApp में है उसे चुनें — ग्राहक को रिमाइंडर उसी नंबर से जाएगा।"
    override val waAppStandard: String get() = "WhatsApp"
    override val waAppBusiness: String get() = "WA Business"
    override val waAppAskEachTime: String get() = "हर बार पूछें"
    override val waSendingFromLabel: String get() = "इस WhatsApp से जाएगा"
    override val waDetectedBoth: String get() = "फ़ोन में है: WhatsApp और WhatsApp Business"
    override val waDetectedOnlyStandard: String get() = "फ़ोन में है: WhatsApp"
    override val waDetectedOnlyBusiness: String get() = "फ़ोन में है: WhatsApp Business"
    override val waDetectedNone: String get() = "इस फ़ोन में WhatsApp ऐप नहीं मिला"

    override val shopProductsCardTitle: String get() = "दुकान के प्रोडक्ट और भाव"
    override val shopProductsCardSubtitle: String get() = "एक बार नाम, फोटो और भाव सेव करें — वॉइस बिल बनाते समय भाव अपने आप भर जाएगा!"
    override val shopProductsCountBadge: String get() = "%d सेव"
    override val shopProductsPageTitle: String get() = "दुकान के प्रोडक्ट और भाव"
    override val shopProductsAutoRateTip: String get() = "वॉइस ऑटो-भाव चालू: बस आइटम और मात्रा बोलें — सेव भाव अपने आप भरेगा। नया भाव बोलेंगे तो वही लगेगा।"
    override val searchProductsPlaceholder: String get() = "प्रोडक्ट का नाम, इकाई या भाव खोजें…"
    override val addProductBtn: String get() = "+ प्रोडक्ट जोड़ें"
    override val editProductTitle: String get() = "प्रोडक्ट एडिट करें"
    override val addProductTitle: String get() = "नया प्रोडक्ट जोड़ें"
    override val productNameLabel: String get() = "प्रोडक्ट का नाम *"
    override val productNamePlaceholder: String get() = "जैसे ग्रे कॉटन कपड़ा"
    override val productRateLabel: String get() = "डिफ़ॉल्ट भाव (₹) *"
    override val productRatePlaceholder: String get() = "जैसे 42"
    override val productUnitLabel: String get() = "इकाई (Unit)"
    override val productPhotoLabel: String get() = "प्रोडक्ट की फोटो (वैकल्पिक)"
    override val pickProductPhotoBtn: String get() = "फोटो जोड़ें"
    override val changeProductPhotoBtn: String get() = "फोटो बदलें"
    override val removePhotoBtn: String get() = "हटाएं"
    override val saveProductBtn: String get() = "प्रोडक्ट सेव करें"
    override val productSavedMsg: String get() = "प्रोडक्ट दुकान कैटलॉग में सेव हो गया"
    override val productDeletedMsg: String get() = "प्रोडक्ट हटा दिया गया"
    override val productValidationError: String get() = "कृपया प्रोडक्ट का नाम और ₹0 से अधिक भाव दर्ज करें।"
    override val emptyProductsTitle: String get() = "अभी कोई प्रोडक्ट सेव नहीं है"
    override val emptyProductsSubtitle: String get() = "अपनी दुकान के सभी प्रोडक्ट के नाम, फोटो और भाव एक बार सेव करें — वॉइस बिल में भाव बोलना नहीं पड़ेगा!"
    override val noProductsMatchSearch: String get() = "आपकी खोज से कोई प्रोडक्ट नहीं मिला।"
    override val deleteProductTitle: String get() = "प्रोडक्ट हटाएं?"
    override val deleteProductConfirm: String get() = "क्या आप इस प्रोडक्ट को दुकान कैटलॉग से हटाना चाहते हैं?"
    override val catalogPickBtn: String get() = "कैटलॉग"
    override val catalogPickerTitle: String get() = "दुकान के प्रोडक्ट से चुनें"
    override val catalogAddedToBillMsg: String get() = "%s बिल में जोड़ा गया"

    override val planFreeTitle: String get() = "फ़्री प्लान"
    override val planFreePrice: String get() = "₹0"
    override val planFreeDesc: String get() = "10 बिल/माह, वॉइस-टू-बिल, WhatsApp पेस्ट, एस्टिमेट बिल, UPI QR"
    override val planStarterTitle: String get() = "स्टार्टर प्लान"
    override val planStarterPrice: String get() = "₹49 / माह"
    override val planStarterDesc: String get() = "असीमित वॉइस बिल और एस्टिमेट, डायनेमिक UPI QR, A4 PDF और WhatsApp शेयर"
    override val planProMonthlyTitle: String get() = "प्रो मासिक प्लान"
    override val planProMonthlyDesc: String get() = "स्टार्टर के सभी फ़ीचर्स + GST टैक्स इनवॉइस, 80mm थर्मल प्रिंट, ऑटो रिमाइंडर, आंशिक भुगतान, ग्राहक खाता, कैमरा पर्ची OCR, मुनाफ़ा ट्रैकर और मासिक CA रिपोर्ट"
    override val planProYearlyTitle: String get() = "प्रो वार्षिक प्लान"
    override val planProYearlyDesc: String get() = "1 पूरे साल के लिए सभी Pro फ़ीचर्स + क्लाउड बैकअप"
    override val planStarterBadge: String get() = "नया"
    override val planPopularBadge: String get() = "लोकप्रिय"
    override val proFeatureLockedReport: String get() = "मासिक CA / GST रिपोर्ट Pro मासिक (₹99) और Pro वार्षिक (₹999) में उपलब्ध है।"
    override val proFeatureLockedUpgrade: String get() = "%s अनलॉक करने के लिए Pro मासिक (₹99) या Pro वार्षिक (₹999) में अपग्रेड करें।"
    override val starterActiveBadge: String get() = "Basic सक्रिय"

    override val recordPaymentBtn: String get() = "पेमेंट जमा करें"
    override val recordPaymentTitle: String get() = "पेमेंट जमा करें (जमा-उधार)"
    override val receivedAmountLabel: String get() = "मिली राशि (₹)"
    override val paymentModeLabel: String get() = "पेमेंट तरीका"
    override val paymentModeCash: String get() = "नकद (Cash)"
    override val paymentModeUpi: String get() = "UPI"
    override val paymentDateLabel: String get() = "पेमेंट तारीख"
    override val savePaymentBtn: String get() = "पेमेंट सेव करें"
    override val paidAmountLabel: String get() = "जमा राशि"
    override val remainingBalanceLabel: String get() = "बाकी राशि"
    override val paymentHistoryTitle: String get() = "पेमेंट हिस्ट्री"
    override val paymentRecordedMsg: String get() = "पेमेंट दर्ज हो गया और बाकी राशि अपडेट हुई"
    override val invalidPaymentAmountMsg: String get() = "कृपया ₹1 से बाकी राशि तक की सही रकम दर्ज करें।"
    override val statusPartial: String get() = "आंशिक जमा"
    override val payFullBalanceBtn: String get() = "पूरी बाकी राशि"
    override val qrBalanceSubtitle: String get() = "QR राशि बाकी रकम के अनुसार अपडेट है"

    override val historyToggleBillWise: String get() = "बिल वाइज़"
    override val historyToggleCustomerWise: String get() = "ग्राहक वाइज़"
    override val unpaidBillsCountLabel: String get() = "%d बाकी बिल"
    override val totalPendingUdhaarLabel: String get() = "कुल बाकी उधारी"
    override val sendFullStatementBtn: String get() = "पूरा स्टेटमेंट भेजें"
    override val statementHeader: String get() = "खाता स्टेटमेंट"
    override val statementTotalBilled: String get() = "कुल बिल राशि"
    override val totalBillsLabel: String get() = "कुल बिल"
    override val unpaidBillsLabel: String get() = "बाकी बिल"
    override val allClearedBadge: String get() = "सब जमा"

    override val purchasePriceLabel: String get() = "खरीद भाव (₹) — वैकल्पिक"
    override val purchasePricePlaceholder: String get() = "जैसे 30 (मुनाफ़ा जानने के लिए)"
    override val estimatedProfitLabel: String get() = "अनुमानित मुनाफ़ा"
    override val profitMarginBadge: String get() = "लाभ ₹%s"
    override val costPriceShort: String get() = "खरीद ₹%s"

    override val scanParcheeBtn: String get() = "पर्ची स्कैन"
    override val scanParcheeTitle: String get() = "पर्ची / ऑर्डर फ़ोटो स्कैन करें"
    override val scanParcheeSubtitle: String get() = "हाथ से लिखी पर्ची की फ़ोटो लें या WhatsApp ऑर्डर इमेज अपलोड करें — AI अपने आप बिल भर देगा।"
    override val scanTakePhotoBtn: String get() = "फ़ोटो लें"
    override val scanUploadPhotoBtn: String get() = "फ़ोटो अपलोड करें"
    override val cameraPermissionDeniedMsg: String get() = "कैमरा अनुमति नहीं मिली। आप गैलरी से फ़ोटो अपलोड कर सकते हैं।"
    override val aiScanningParcheeMsg: String get() = "AI पर्ची की फ़ोटो पढ़ रहा है…"
    override val ocrFailedMsg: String get() = "फ़ोटो से आइटम नहीं पढ़े जा सके। कृपया साफ़ और रोशनी वाली फ़ोटो लें।"
    override val ocrSuccessMsg: String get() = "फ़ोटो से %d आइटम जोड़े गए"

    override val monthlyReportBtn: String get() = "मासिक रिपोर्ट"
    override val monthlyReportTitle: String get() = "मासिक CA / GST रिपोर्ट"
    override val monthlyReportSubtitle: String get() = "अपने CA के लिए CSV या PDF रिपोर्ट डाउनलोड / शेयर करें।"
    override val exportCsvBtn: String get() = "CSV डाउनलोड"
    override val exportPdfBtn: String get() = "PDF डाउनलोड"
    override val gstBreakupTitle: String get() = "GST स्लैब विवरण"
    override val taxableAmtShort: String get() = "टैक्सेबल"
    override val noBillsInMonthMsg: String get() = "इस महीने कोई बिल नहीं मिला।"
    override val reportReadyMsg: String get() = "मासिक रिपोर्ट शेयर करने के लिए तैयार है"
    override val proOnlyBadge: String get() = "PRO"
    override val totalBillsMetricLabel: String get() = "बिल"

    override val scanBarcodeBtn: String get() = "बारकोड स्कैन"
    override val scanBarcodeTitle: String get() = "प्रोडक्ट बारकोड स्कैन करें"
    override val scanBarcodeHint: String get() = "प्रोडक्ट के रेडीमेड बारकोड के सामने कैमरा रखें"
    override val productBarcodeLabel: String get() = "बारकोड — वैकल्पिक"
    override val productBarcodePlaceholder: String get() = "जैसे 8901234567890"
    override val barcodeScannedMsg: String get() = "बारकोड स्कैन हुआ: %s"
    override val barcodeProductExistsMsg: String get() = "इस बारकोड का प्रोडक्ट पहले से सेव है। एडिट करने के लिए खुल रहा है।"
    override val barcodeFlashToggle: String get() = "फ़्लैश"
    override val barcodeCameraUnavailableMsg: String get() = "इस डिवाइस में कैमरा उपलब्ध नहीं है। आप बारकोड मैन्युअल लिख सकते हैं।"
    override val barcodeEnterManuallyBtn: String get() = "खुद लिखें"
    override val barcodeCameraPermissionMsg: String get() = "बारकोड स्कैन करने के लिए कैमरा अनुमति आवश्यक है।"
}
