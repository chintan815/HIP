package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.localization.HipStrings
import com.example.data.model.COMMON_UNITS
import com.example.data.model.ShopProduct
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.viewmodel.CloudDataState
import com.example.util.IndianCurrencyFormatter
import com.example.util.ProductImageUtils
import kotlinx.coroutines.launch

@Composable
fun ShopProductsScreen(
    strings: HipStrings,
    productsState: CloudDataState<List<ShopProduct>>,
    filteredProducts: List<ShopProduct>,
    searchQuery: String,
    isSavingProduct: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onSaveProduct: (
        productId: String?,
        name: String,
        rateText: String,
        unit: String,
        imageBase64: String,
        onSaved: () -> Unit
    ) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var showEditorDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ShopProduct?>(null) }
    var productPendingDelete by remember { mutableStateOf<ShopProduct?>(null) }

    val totalCount = (productsState as? CloudDataState.Success)?.data?.size ?: 0

    if (showEditorDialog) {
        ProductEditorDialog(
            strings = strings,
            existingProduct = editingProduct,
            isSaving = isSavingProduct,
            onDismiss = {
                if (!isSavingProduct) {
                    showEditorDialog = false
                    editingProduct = null
                }
            },
            onShowMessage = onShowMessage,
            onSave = { name, rateText, unit, imageBase64 ->
                onSaveProduct(
                    editingProduct?.id?.takeIf { it.isNotBlank() },
                    name,
                    rateText,
                    unit,
                    imageBase64
                ) {
                    showEditorDialog = false
                    editingProduct = null
                }
            }
        )
    }

    productPendingDelete?.let { toDelete ->
        AlertDialog(
            onDismissRequest = { productPendingDelete = null },
            title = { Text(strings.deleteProductTitle, fontWeight = FontWeight.Bold) },
            text = { Text("${strings.deleteProductConfirm}\n\n• ${toDelete.name}") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(toDelete.id)
                        productPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCrimson),
                    modifier = Modifier.testTag("confirm_delete_product_button")
                ) {
                    Text(strings.deleteBtn, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { productPendingDelete = null }) {
                    Text(strings.cancelBtn)
                }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Navigation & Title Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onBack)
                        .testTag("shop_products_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backBtn,
                            tint = RoyalBluePrimary
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.shopProductsPageTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = RoyalBluePrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = String.format(strings.shopProductsCountBadge, totalCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingProduct = null
                        showEditorDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_product_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = strings.addProductBtn.removePrefix("+ "),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }

            // Voice Auto-Rate Tip Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, EmeraldAction.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = EmeraldAction,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.shopProductsAutoRateTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnEmeraldContainer,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Product Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = { Text(strings.searchProductsPlaceholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = RoyalBluePrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChanged("") },
                            modifier = Modifier.testTag("clear_product_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = strings.clearDraftBtn,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = RoyalBluePrimary,
                    unfocusedBorderColor = BorderHairline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_search_input")
            )

            // Products List / Loading / Empty
            when (productsState) {
                is CloudDataState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RoyalBluePrimary)
                    }
                }
                is CloudDataState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = productsState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ErrorCrimson,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
                is CloudDataState.Success -> {
                    if (productsState.data.isEmpty()) {
                        EmptyProductsCard(
                            strings = strings,
                            onAddClick = {
                                editingProduct = null
                                showEditorDialog = true
                            }
                        )
                    } else if (filteredProducts.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, BorderHairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = strings.noProductsMatchSearch,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(filteredProducts, key = { it.id.ifBlank { it.name } }) { product ->
                                ShopProductItemCard(
                                    product = product,
                                    strings = strings,
                                    onEdit = {
                                        editingProduct = product
                                        showEditorDialog = true
                                    },
                                    onDelete = { productPendingDelete = product }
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
private fun EmptyProductsCard(
    strings: HipStrings,
    onAddClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = RoyalBlueContainer,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Inventory2,
                        contentDescription = null,
                        tint = RoyalBluePrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                text = strings.emptyProductsTitle,
                style = MaterialTheme.typography.titleMedium,
                color = RoyalBluePrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = strings.emptyProductsSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_add_product_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(6.dp))
                Text(strings.addProductBtn.removePrefix("+ "), color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ShopProductItemCard(
    product: ShopProduct,
    strings: HipStrings,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val thumbBitmap = remember(product.imageBase64) {
        ProductImageUtils.decodeBase64ToBitmap(product.imageBase64)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("shop_product_card_${product.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Product Thumbnail or Placeholder
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RoyalBlueContainer.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier.size(62.dp)
            ) {
                if (thumbBitmap != null) {
                    Image(
                        bitmap = thumbBitmap.asImageBitmap(),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Inventory2,
                            contentDescription = product.name,
                            tint = RoyalBluePrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Product Name & Saved Rate
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldContainer
                ) {
                    Text(
                        text = "${IndianCurrencyFormatter.formatInr(product.rate)} / ${product.unit.ifBlank { "pcs" }}",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnEmeraldContainer,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Accessible 48dp Edit & Delete Actions
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("edit_product_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = strings.editProductTitle,
                        tint = RoyalBluePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("delete_product_${product.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = strings.deleteBtn,
                        tint = ErrorCrimson,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductEditorDialog(
    strings: HipStrings,
    existingProduct: ShopProduct?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSave: (name: String, rateText: String, unit: String, imageBase64: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember(existingProduct) { mutableStateOf(existingProduct?.name.orEmpty()) }
    var rateText by remember(existingProduct) {
        mutableStateOf(
            existingProduct?.rate?.takeIf { it > 0.0 }?.let { r ->
                if (r % 1.0 == 0.0) r.toLong().toString()
                else String.format(java.util.Locale.US, "%.2f", r).trimEnd('0').trimEnd('.')
            }.orEmpty()
        )
    }
    var selectedUnit by remember(existingProduct) {
        mutableStateOf(existingProduct?.unit?.ifBlank { "pcs" } ?: "pcs")
    }
    var imageBase64 by remember(existingProduct) { mutableStateOf(existingProduct?.imageBase64.orEmpty()) }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    val previewBitmap = remember(imageBase64) {
        ProductImageUtils.decodeBase64ToBitmap(imageBase64)
    }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isProcessingPhoto = true
                val res = ProductImageUtils.encodeUriToBase64Thumbnail(context, uri)
                isProcessingPhoto = false
                res.onSuccess { encoded ->
                    imageBase64 = encoded
                }.onFailure { err ->
                    onShowMessage(err.localizedMessage ?: "Unable to read selected photo")
                }
            }
        }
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
                .padding(horizontal = 18.dp, vertical = 20.dp)
                .testTag("product_editor_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(RoyalBluePrimary, RoyalBlueDark))
                        )
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Text(
                        text = if (existingProduct == null) strings.addProductTitle else strings.editProductTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(end = 36.dp)
                    )
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .testTag("close_product_editor_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = strings.closeBtn, tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Product Photo Picker (single unified option)
                    Text(
                        text = strings.productPhotoLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (previewBitmap == null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = RoyalBlueContainer.copy(alpha = 0.5f),
                            border = BorderStroke(1.5.dp, RoyalBluePrimary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !isProcessingPhoto && !isSaving) {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("pick_product_photo_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isProcessingPhoto) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(26.dp),
                                        color = RoyalBluePrimary,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AddPhotoAlternate,
                                            contentDescription = strings.pickProductPhotoBtn,
                                            tint = RoyalBluePrimary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Text(
                                            text = strings.pickProductPhotoBtn,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = RoyalBluePrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = RoyalBlueContainer.copy(alpha = 0.55f),
                                border = BorderStroke(1.5.dp, RoyalBluePrimary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .testTag("product_photo_preview_box")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isProcessingPhoto) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(26.dp),
                                            color = RoyalBluePrimary,
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        Image(
                                            bitmap = previewBitmap.asImageBitmap(),
                                            contentDescription = strings.productPhotoLabel,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    enabled = !isProcessingPhoto && !isSaving,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, RoyalBluePrimary.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("pick_product_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = RoyalBluePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = strings.changeProductPhotoBtn,
                                        color = RoyalBluePrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                TextButton(
                                    onClick = { imageBase64 = "" },
                                    enabled = !isSaving,
                                    modifier = Modifier.testTag("remove_product_photo_button")
                                ) {
                                    Text(strings.removePhotoBtn, color = ErrorCrimson, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // Product Name
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(80) },
                        label = { Text(strings.productNameLabel) },
                        placeholder = { Text(strings.productNamePlaceholder) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_name_input")
                    )

                    // Default Rate (₹)
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { rateText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
                        label = { Text(strings.productRateLabel) },
                        placeholder = { Text(strings.productRatePlaceholder) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_rate_input")
                    )

                    // Default Unit Selector Chips
                    Text(
                        text = strings.productUnitLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        COMMON_UNITS.forEach { unit ->
                            val selected = selectedUnit.equals(unit, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { selectedUnit = unit },
                                label = {
                                    Text(
                                        text = unit,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBluePrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("product_unit_$unit")
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // Save Button
                    Button(
                        onClick = { onSave(name, rateText, selectedUnit, imageBase64) },
                        enabled = !isSaving && !isProcessingPhoto,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAction),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_product_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = strings.saveProductBtn,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
