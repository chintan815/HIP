package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.FileProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.localization.HipStrings
import com.example.data.model.AppLanguage
import com.example.data.model.BillDraft
import com.example.data.model.BillType
import com.example.data.model.COMMON_UNITS
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DraftLineItem
import com.example.data.model.GST_SLABS
import com.example.data.model.ShopProduct
import com.example.data.model.UserProfile
import com.example.util.ProductImageUtils
import com.example.ui.theme.AmberPro
import com.example.ui.theme.AmberProContainer
import com.example.ui.theme.AmountDisplayStyle
import com.example.ui.theme.AmountMediumStyle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.ErrorContainerLight
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnAmberProContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnErrorContainerLight
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.viewmodel.AiParseState
import com.example.ui.viewmodel.HipFreemiumConfig
import com.example.util.IndianCurrencyFormatter
import com.example.util.VoiceAudioRecorder

@Composable
fun CreateBillScreen(
    strings: HipStrings,
    activeLanguage: AppLanguage,
    profile: UserProfile?,
    draft: BillDraft,
    draftResetVersion: Int,
    orderInputText: String,
    aiParseState: AiParseState,
    isOcrParsing: Boolean = false,
    autoCorrectEnabled: Boolean,
    isSavingBill: Boolean,
    monthlyBillCount: Int,
    catalogProducts: List<ShopProduct>,
    onOpenProfileSetup: () -> Unit,
    onOpenProModal: () -> Unit,
    onOpenProUpgradeForFeature: (String) -> Unit = { onOpenProModal() },
    onToggleAutoCorrect: () -> Unit,
    onOrderInputChanged: (String) -> Unit,
    onParseWithAi: (String) -> Unit,
    onParseAudioWithAi: (ByteArray) -> Unit,
    onParseImageWithAi: (Bitmap) -> Unit = {},
    onCustomerNameChanged: (String) -> Unit,
    onCustomerPhoneChanged: (String) -> Unit,
    onBillTypeChanged: (BillType) -> Unit,
    onGstChanged: (Int) -> Unit,
    onDiscountChanged: (String) -> Unit,
    onAddItem: () -> Unit,
    onAddCatalogProduct: (ShopProduct) -> Unit,
    onRemoveItem: (String) -> Unit,
    onUpdateItem: (String, String?, String?, String?, String?) -> Unit,
    onClearDraft: () -> Unit,
    onGenerateBill: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var isRecording by remember { mutableStateOf(false) }
    var voiceError by remember { mutableStateOf<String?>(null) }
    var micLevel by remember { mutableFloatStateOf(0f) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var showCatalogPicker by remember { mutableStateOf(false) }
    var showScanParcheeDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val hasExistingItems = remember(draft.items) {
        draft.items.any { it.name.isNotBlank() || it.amount > 0.0 }
    }

    fun handleOcrImageUri(uri: Uri) {
        scope.launch {
            voiceError = null
            val res = ProductImageUtils.decodeBitmapForOcr(context, uri, maxDimPx = 1280)
            res.onSuccess { bitmap ->
                onParseImageWithAi(bitmap)
            }.onFailure {
                voiceError = strings.ocrFailedMsg
            }
        }
    }

    val parcheeGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            handleOcrImageUri(uri)
        }
    }

    val parcheeCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (success && uri != null) {
            handleOcrImageUri(uri)
        }
    }

    fun launchParcheeCamera() {
        runCatching {
            val parcheeDir = File(context.cacheDir, "parchee").apply { mkdirs() }
            val photoFile = File(parcheeDir, "parchee_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            pendingCameraUri = uri
            parcheeCameraLauncher.launch(uri)
        }.onFailure {
            voiceError = strings.ocrFailedMsg
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchParcheeCamera()
        } else {
            voiceError = strings.cameraPermissionDeniedMsg
        }
    }

    if (showScanParcheeDialog) {
        ScanParcheeDialog(
            strings = strings,
            onTakePhoto = {
                showScanParcheeDialog = false
                val hasCam = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCam) {
                    launchParcheeCamera()
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onUploadPhoto = {
                showScanParcheeDialog = false
                parcheeGalleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDismiss = { showScanParcheeDialog = false }
        )
    }

    if (showCatalogPicker && catalogProducts.isNotEmpty()) {
        QuickCatalogPickerDialog(
            strings = strings,
            products = catalogProducts,
            onSelectProduct = { prod ->
                onAddCatalogProduct(prod)
                showCatalogPicker = false
            },
            onDismiss = { showCatalogPicker = false }
        )
    }

    LaunchedEffect(draftResetVersion) {
        voiceError = null
        scrollState.scrollTo(0)
    }

    val audioRecorder = remember(context) { VoiceAudioRecorder(context) }

    DisposableEffect(audioRecorder) {
        onDispose {
            audioRecorder.cancelAndRelease()
        }
    }

    // Live amplitude & elapsed timer loop while recording audio
    LaunchedEffect(isRecording) {
        if (!isRecording) {
            micLevel = 0f
            recordingSeconds = 0
            return@LaunchedEffect
        }
        while (isRecording) {
            micLevel = audioRecorder.readAmplitudeNormalized()
            recordingSeconds = audioRecorder.elapsedSeconds()
            if (recordingSeconds >= 60) {
                isRecording = false
                audioRecorder.stopAndReadBytes().onSuccess { bytes ->
                    onParseAudioWithAi(bytes)
                }.onFailure {
                    voiceError = strings.recordingTooShortMsg
                }
                break
            }
            delay(100L)
        }
    }

    // Optional native Android voice keyboard launcher only if hardware audio recorder fails
    val systemVoiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                voiceError = null
                onOrderInputChanged(spoken)
                onParseWithAi(spoken)
            }
        }
    }

    fun startVoiceRecording() {
        voiceError = null
        val startRes = audioRecorder.startRecording()
        if (startRes.isSuccess) {
            isRecording = true
        } else {
            try {
                systemVoiceLauncher.launch(
                    VoiceAudioRecorder.buildSystemVoiceIntent(activeLanguage, strings.listeningNow)
                )
            } catch (_: Exception) {
                isRecording = false
                voiceError = strings.speechUnavailableMsg
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecording()
        } else {
            voiceError = strings.micPermissionDeniedMsg
        }
    }

    fun toggleMicrophone() {
        if (aiParseState is AiParseState.Parsing) return
        if (isRecording) {
            isRecording = false
            val audioRes = audioRecorder.stopAndReadBytes()
            audioRes.onSuccess { bytes ->
                voiceError = null
                onParseAudioWithAi(bytes)
            }.onFailure { err ->
                voiceError = if (err.message == "TOO_SHORT") {
                    strings.recordingTooShortMsg
                } else {
                    err.localizedMessage ?: strings.speechUnavailableMsg
                }
            }
            return
        }
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            startVoiceRecording()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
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
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // One-time Shop Profile nudge if not configured
            if (profile != null && !profile.isSetupComplete) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AmberProContainer),
                    border = BorderStroke(1.dp, AmberPro.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = OnAmberProContainer,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.setupBannerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = OnAmberProContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.setupBannerBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnAmberProContainer.copy(alpha = 0.9f)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onOpenProfileSetup,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("setup_profile_banner_btn")
                        ) {
                            Text(strings.setupNowCta, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // STEP 2 HERO: Voice-to-Bill Magic Card
            VoiceHeroCard(
                strings = strings,
                isListening = isRecording,
                hasExistingItems = hasExistingItems,
                autoCorrectEnabled = autoCorrectEnabled,
                recordingSeconds = recordingSeconds,
                micLevel = micLevel,
                aiParseState = aiParseState,
                isOcrParsing = isOcrParsing,
                canUseProFeatures = profile?.canUseProFeatures != false,
                voiceError = voiceError,
                orderInputText = orderInputText,
                onMicClick = ::toggleMicrophone,
                onToggleAutoCorrect = onToggleAutoCorrect,
                onOrderInputChanged = onOrderInputChanged,
                onParseClick = { onParseWithAi(orderInputText) },
                onScanParcheeClick = {
                    if (profile?.canUseProFeatures == false) {
                        onOpenProUpgradeForFeature(
                            String.format(strings.proFeatureLockedUpgrade, strings.scanParcheeBtn)
                        )
                    } else if (aiParseState !is AiParseState.Parsing && !isOcrParsing) {
                        showScanParcheeDialog = true
                    }
                },
                onTrySampleClick = {
                    voiceError = null
                    onOrderInputChanged(strings.sampleVoiceOrder)
                    onParseWithAi(strings.sampleVoiceOrder)
                }
            )

            // Quick-Edit Bill Card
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.itemsSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = RoyalBluePrimary
                        )
                        TextButton(
                            onClick = onClearDraft,
                            modifier = Modifier.testTag("clear_draft_button")
                        ) {
                            Text(strings.clearDraftBtn, style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    // Bill Type Toggle: Estimate / Kaccha Bill vs Tax Invoice (GST - requires GSTIN & Pro/Free-trial)
                    val hasGstNumber = profile?.hasGstNumber == true
                    val canUsePro = profile?.canUseProFeatures != false
                    val canUseGst = hasGstNumber && canUsePro
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BillTypeChip(
                            label = strings.estimateKaccha,
                            selected = !canUseGst || draft.billType == BillType.ESTIMATE,
                            locked = false,
                            onClick = { onBillTypeChanged(BillType.ESTIMATE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bill_type_estimate")
                        )
                        BillTypeChip(
                            label = strings.taxInvoiceGst,
                            selected = canUseGst && draft.billType == BillType.TAX_INVOICE,
                            locked = !canUseGst,
                            onClick = {
                                if (!canUsePro) {
                                    onOpenProUpgradeForFeature(
                                        String.format(strings.proFeatureLockedUpgrade, strings.taxInvoiceGst)
                                    )
                                } else {
                                    onBillTypeChanged(BillType.TAX_INVOICE)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bill_type_tax")
                        )
                    }

                    if (!hasGstNumber) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                .clickable(onClick = onOpenProfileSetup)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.gstLockedHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Customer Name Input
                    OutlinedTextField(
                        value = draft.customerName,
                        onValueChange = onCustomerNameChanged,
                        label = { Text(strings.customerNameLabel) },
                        placeholder = { Text(strings.customerNamePlaceholder) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = RoyalBluePrimary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_name_input")
                    )

                    // Customer Mobile / WhatsApp Number Input
                    OutlinedTextField(
                        value = draft.customerPhone,
                        onValueChange = onCustomerPhoneChanged,
                        label = { Text(strings.customerPhoneLabel) },
                        placeholder = { Text(strings.customerPhonePlaceholder) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Phone,
                                contentDescription = null,
                                tint = EmeraldAction
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_phone_input")
                    )

                    // Editable Item Rows
                    draft.items.forEachIndexed { index, item ->
                        DraftItemRowCard(
                            index = index,
                            item = item,
                            canDelete = draft.items.size > 1,
                            strings = strings,
                            onUpdate = { n, q, u, r -> onUpdateItem(item.key, n, q, u, r) },
                            onDelete = { onRemoveItem(item.key) }
                        )
                    }

                    // Simple Add Menu: Speak to add more products OR add manually
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = ::toggleMicrophone,
                            enabled = aiParseState !is AiParseState.Parsing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRecording) ErrorCrimson else EmeraldAction
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .height(48.dp)
                                .testTag("speak_add_more_button")
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = strings.speakAddItemBtn,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isRecording) {
                                    val mins = recordingSeconds / 60
                                    val secs = recordingSeconds % 60
                                    "${strings.stopAndAddBtn} (${String.format(java.util.Locale.US, "%02d:%02d", mins, secs)})"
                                } else {
                                    strings.speakAddItemBtn
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onAddItem,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RoyalBluePrimary.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .height(48.dp)
                                .testTag("add_item_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = RoyalBluePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.addItemBtn,
                                color = RoyalBluePrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    if (catalogProducts.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showCatalogPicker = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.5f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("pick_from_catalog_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Inventory2,
                                contentDescription = null,
                                tint = EmeraldAction,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${strings.catalogPickerTitle} (${catalogProducts.size})",
                                color = OnEmeraldContainer,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    HorizontalDivider(color = BorderHairline)

                    // GST Slabs (0%, 5%, 12%, 18%) — 5%/12%/18% locked unless shop GST Number is configured
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.gstSlabLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GST_SLABS.forEach { slab ->
                                val slabAllowed = slab == 0 || hasGstNumber
                                val selected = if (hasGstNumber) draft.effectiveGstPercent == slab else slab == 0
                                FilterChip(
                                    selected = selected,
                                    enabled = slabAllowed,
                                    onClick = { onGstChanged(slab) },
                                    label = {
                                        Text(
                                            text = "$slab%",
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalBluePrimary,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("gst_chip_$slab")
                                )
                            }
                        }
                    }

                    // Discount Input
                    OutlinedTextField(
                        value = draft.discountText,
                        onValueChange = onDiscountChanged,
                        label = { Text(strings.discountLabel) },
                        placeholder = { Text("0") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("discount_input")
                    )

                    // Live Totals Breakdown Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SummaryLine(
                                label = strings.subtotalLabel,
                                value = IndianCurrencyFormatter.formatInr(draft.subtotal)
                            )
                            if (draft.discountAmount > 0.0) {
                                SummaryLine(
                                    label = strings.discountLabel,
                                    value = "-${IndianCurrencyFormatter.formatInr(draft.discountAmount)}",
                                    valueColor = EmeraldAction
                                )
                            }
                            if (draft.effectiveGstPercent > 0) {
                                SummaryLine(
                                    label = "${strings.gstAmountLabel} (${draft.effectiveGstPercent}%)",
                                    value = IndianCurrencyFormatter.formatInr(draft.gstAmount)
                                )
                            }
                            HorizontalDivider(
                                color = BorderHairline,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.grandTotalLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RoyalBluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = IndianCurrencyFormatter.formatInr(draft.grandTotal),
                                    style = AmountDisplayStyle,
                                    color = EmeraldAction
                                )
                            }
                        }
                    }

                    // Free quota subtle indicator
                    val proEnabled = profile?.proEnabled == true
                    if (!proEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onOpenProModal)
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(
                                    strings.freeQuotaBanner,
                                    monthlyBillCount.coerceAtMost(HipFreemiumConfig.FREE_MONTHLY_INVOICE_LIMIT)
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = strings.proBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberPro,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Primary Generate Branded Invoice + UPI QR Button
                    Button(
                        onClick = onGenerateBill,
                        enabled = !isSavingBill,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("generate_bill_button")
                    ) {
                        if (isSavingBill) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(strings.savingBill, style = MaterialTheme.typography.titleMedium)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.QrCode2,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = strings.generateBillBtn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QuickCatalogPickerDialog(
    strings: HipStrings,
    products: List<ShopProduct>,
    onSelectProduct: (ShopProduct) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val matches = remember(products, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) products
        else products.filter {
            it.name.lowercase().contains(q) || it.unit.lowercase().contains(q)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp)
                .testTag("quick_catalog_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.catalogPickerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalBluePrimary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.closeBtn)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchProductsPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, tint = RoyalBluePrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_picker_search_input")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(matches, key = { it.id.ifBlank { it.name } }) { product ->
                        val bmp = remember(product.imageBase64) {
                            ProductImageUtils.decodeBase64ToBitmap(product.imageBase64)
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectProduct(product) }
                                .testTag("catalog_pick_item_${product.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RoyalBlueContainer,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = product.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Inventory2,
                                                contentDescription = null,
                                                tint = RoyalBluePrimary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${IndianCurrencyFormatter.formatInr(product.rate)} / ${product.unit.ifBlank { "pcs" }}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldAction,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = strings.addItemBtn,
                                    tint = RoyalBluePrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceHeroCard(
    strings: HipStrings,
    isListening: Boolean,
    hasExistingItems: Boolean,
    autoCorrectEnabled: Boolean,
    recordingSeconds: Int,
    micLevel: Float,
    aiParseState: AiParseState,
    isOcrParsing: Boolean,
    canUseProFeatures: Boolean,
    voiceError: String?,
    orderInputText: String,
    onMicClick: () -> Unit,
    onToggleAutoCorrect: () -> Unit,
    onOrderInputChanged: (String) -> Unit,
    onParseClick: () -> Unit,
    onScanParcheeClick: () -> Unit,
    onTrySampleClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.24f else 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isListening) 650 else 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val dynamicRmsBoost = if (isListening) (micLevel * 0.28f).coerceIn(0f, 0.28f) else 0f
    val formattedTimer = remember(recordingSeconds) {
        val mins = recordingSeconds / 60
        val secs = recordingSeconds % 60
        String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (hasExistingItems && !isListening) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = EmeraldContainer,
                    border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.35f)),
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Text(
                        text = strings.voiceAddMoreBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = OnEmeraldContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Central Glowing Microphone Button
            Box(
                modifier = Modifier.size(126.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .scale(pulseScale + dynamicRmsBoost)
                        .clip(CircleShape)
                        .background(
                            if (isListening) EmeraldAction.copy(alpha = 0.24f)
                            else RoyalBluePrimary.copy(alpha = 0.14f)
                        )
                )
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                if (isListening) listOf(EmeraldAction, Color(0xFF047857))
                                else listOf(RoyalBluePrimary, RoyalBlueDark)
                            )
                        )
                        .clickable(onClick = onMicClick)
                        .testTag("voice_mic_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = if (isListening) strings.tapToStop else strings.tapToSpeak,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = when {
                    isOcrParsing -> strings.aiScanningParcheeMsg
                    aiParseState is AiParseState.Parsing -> strings.aiParsingMessage
                    isListening -> "${strings.listeningNow} ($formattedTimer)"
                    else -> strings.tapToSpeak
                },
                style = MaterialTheme.typography.titleLarge,
                color = if (isListening) EmeraldAction else RoyalBluePrimary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = if (isListening) strings.tapToStop else strings.voiceHintExample,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            // Smart Voice Auto-Correct Toggle Chip
            FilterChip(
                selected = autoCorrectEnabled,
                onClick = onToggleAutoCorrect,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.AutoFixHigh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = if (autoCorrectEnabled) strings.autoCorrectOnLabel else strings.autoCorrectOffLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EmeraldContainer,
                    selectedLabelColor = OnEmeraldContainer,
                    selectedLeadingIconColor = OnEmeraldContainer
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = autoCorrectEnabled,
                    borderColor = BorderHairline,
                    selectedBorderColor = EmeraldAction.copy(alpha = 0.5f)
                ),
                modifier = Modifier.testTag("voice_autocorrect_toggle")
            )

            AnimatedVisibility(visible = aiParseState is AiParseState.Parsing || isOcrParsing) {
                Row(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoyalBlueContainer)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = RoyalBluePrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (isOcrParsing) strings.aiScanningParcheeMsg else strings.aiParsingMessage,
                        style = MaterialTheme.typography.labelLarge,
                        color = RoyalBluePrimary
                    )
                }
            }

            if (voiceError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberProContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Text(
                        text = voiceError,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnAmberProContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (aiParseState is AiParseState.Error) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ErrorContainerLight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Text(
                        text = aiParseState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnErrorContainerLight,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = BorderHairline)
            Spacer(Modifier.height(12.dp))

            // Fallback Text Box for typing or pasting WhatsApp messages
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.fallbackTextHeader,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = onTrySampleClick,
                    enabled = aiParseState !is AiParseState.Parsing,
                    modifier = Modifier.testTag("try_sample_order_button")
                ) {
                    Text(
                        text = strings.trySampleBtn,
                        style = MaterialTheme.typography.labelMedium,
                        color = RoyalBluePrimary
                    )
                }
            }

            OutlinedTextField(
                value = orderInputText,
                onValueChange = onOrderInputChanged,
                placeholder = { Text(strings.fallbackTextPlaceholder, style = MaterialTheme.typography.bodySmall) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalBluePrimary,
                    unfocusedBorderColor = BorderHairline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fallback_order_input")
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onParseClick,
                    enabled = orderInputText.isNotBlank() && aiParseState !is AiParseState.Parsing && !isOcrParsing,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("parse_order_ai_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.parseOrderBtn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onScanParcheeClick,
                    enabled = aiParseState !is AiParseState.Parsing && !isOcrParsing,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, if (canUseProFeatures) EmeraldAction else AmberPro),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("scan_parchee_button")
                ) {
                    Icon(
                        imageVector = if (canUseProFeatures) Icons.Filled.CameraAlt else Icons.Filled.Lock,
                        contentDescription = strings.scanParcheeBtn,
                        tint = if (canUseProFeatures) EmeraldAction else AmberPro,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = strings.scanParcheeBtn,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (canUseProFeatures) EmeraldAction else OnAmberProContainer,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ScanParcheeDialog(
    strings: HipStrings,
    onTakePhoto: () -> Unit,
    onUploadPhoto: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("scan_parchee_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.scanParcheeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalBluePrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.closeBtn)
                    }
                }
                Text(
                    text = strings.scanParcheeSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onTakePhoto,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("scan_parchee_camera_button")
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.scanTakePhotoBtn, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onUploadPhoto,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, EmeraldAction),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("scan_parchee_gallery_button")
                ) {
                    Icon(
                        Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        tint = EmeraldAction,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(strings.scanUploadPhotoBtn, color = EmeraldAction, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BillTypeChip(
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
        border = BorderStroke(
            width = 1.dp,
            color = if (selected && !locked) RoyalBluePrimary else BorderHairline
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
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

@Composable
private fun DraftItemRowCard(
    index: Int,
    item: DraftLineItem,
    canDelete: Boolean,
    strings: HipStrings,
    onUpdate: (String?, String?, String?, String?) -> Unit,
    onDelete: () -> Unit
) {
    var unitMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("draft_item_card_$index")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = item.name,
                    onValueChange = { onUpdate(it, null, null, null) },
                    label = { Text("${strings.itemNameLabel} #${index + 1}") },
                    placeholder = { Text(strings.itemNamePlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("item_name_input_$index")
                )
                if (canDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_item_button_$index")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = strings.deleteBtn,
                            tint = ErrorCrimson
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = item.quantityText,
                    onValueChange = { onUpdate(null, it, null, null) },
                    label = { Text(strings.qtyLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("item_qty_input_$index")
                )

                // Unit dropdown selector
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = item.unit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.unitLabel) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { unitMenuExpanded = true }
                            .testTag("item_unit_selector_$index")
                    )
                    DropdownMenu(
                        expanded = unitMenuExpanded,
                        onDismissRequest = { unitMenuExpanded = false }
                    ) {
                        COMMON_UNITS.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(u) },
                                onClick = {
                                    onUpdate(null, null, u, null)
                                    unitMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = item.rateText,
                    onValueChange = { onUpdate(null, null, null, it) },
                    label = { Text(strings.rateLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("item_rate_input_$index")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${strings.amountLabel}: ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = IndianCurrencyFormatter.formatInr(item.amount),
                    style = AmountMediumStyle,
                    color = RoyalBluePrimary
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = AmountMediumStyle,
            color = valueColor
        )
    }
}
