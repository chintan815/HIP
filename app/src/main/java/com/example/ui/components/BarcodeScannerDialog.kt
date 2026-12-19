package com.example.ui.components

import android.util.Size
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as ComposeSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.localization.HipStrings
import com.example.ui.theme.EmeraldAction
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.RoyalBluePrimary
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.EnumMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun BarcodeScannerDialog(
    strings: HipStrings,
    onBarcodeScanned: (String) -> Unit,
    onEnterManually: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var cameraUnavailable by remember { mutableStateOf(false) }
    var flashEnabled by remember { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    val hasDeliveredResult = remember { AtomicBoolean(false) }
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    val barcodeReader = remember {
        MultiFormatReader().apply {
            val hints = EnumMap<DecodeHintType, Any>(DecodeHintType::class.java).apply {
                put(
                    DecodeHintType.POSSIBLE_FORMATS,
                    listOf(
                        BarcodeFormat.EAN_13,
                        BarcodeFormat.EAN_8,
                        BarcodeFormat.UPC_A,
                        BarcodeFormat.UPC_E,
                        BarcodeFormat.CODE_128,
                        BarcodeFormat.CODE_39,
                        BarcodeFormat.ITF,
                        BarcodeFormat.QR_CODE
                    )
                )
                put(DecodeHintType.TRY_HARDER, true)
            }
            setHints(hints)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var cameraProvider: ProcessCameraProvider? = null

        providerFuture.addListener({
            runCatching {
                val provider = providerFuture.get()
                cameraProvider = provider

                val preview = Preview.Builder()
                    .build()
                    .also { it.surfaceProvider = previewView.surfaceProvider }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(1280, 720))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(analyzerExecutor) { imageProxy ->
                            if (hasDeliveredResult.get()) {
                                imageProxy.close()
                                return@setAnalyzer
                            }
                            try {
                                val decoded = decodeBarcodeFromProxy(imageProxy, barcodeReader)
                                if (!decoded.isNullOrBlank() && hasDeliveredResult.compareAndSet(false, true)) {
                                    mainExecutor.execute {
                                        onBarcodeScanned(decoded.trim().take(64))
                                    }
                                }
                            } finally {
                                imageProxy.close()
                            }
                        }
                    }

                val selector = when {
                    provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> {
                        cameraUnavailable = true
                        return@addListener
                    }
                }

                provider.unbindAll()
                val camera = provider.bindToLifecycle(lifecycleOwner, selector, preview, imageAnalysis)
                boundCamera = camera
                hasFlashUnit = camera.cameraInfo.hasFlashUnit()
            }.onFailure {
                cameraUnavailable = true
            }
        }, mainExecutor)

        onDispose {
            runCatching { cameraProvider?.unbindAll() }
            runCatching { analyzerExecutor.shutdownNow() }
        }
    }

    val scanTransition = rememberInfiniteTransition(label = "barcode_scan_line")
    val scanProgress by scanTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "barcode_scan_progress"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp)
                .testTag("barcode_scanner_dialog")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(RoyalBluePrimary, RoyalBlueDark)))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = strings.scanBarcodeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    if (hasFlashUnit && !cameraUnavailable) {
                        IconButton(
                            onClick = {
                                val next = !flashEnabled
                                flashEnabled = next
                                boundCamera?.cameraControl?.enableTorch(next)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("barcode_flash_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (flashEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                                contentDescription = strings.barcodeFlashToggle,
                                tint = if (flashEnabled) Color(0xFFFFD54F) else Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_barcode_scanner_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.closeBtn,
                            tint = Color.White
                        )
                    }
                }

                // Live Camera Preview / Fallback
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0F172A)),
                    contentAlignment = Alignment.Center
                ) {
                    if (cameraUnavailable) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.QrCodeScanner,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = strings.barcodeCameraUnavailableMsg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        AndroidView(
                            factory = { previewView },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Viewfinder Overlay Frame
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val boxWidth = size.width * 0.78f
                            val boxHeight = size.height * 0.56f
                            val left = (size.width - boxWidth) / 2f
                            val top = (size.height - boxHeight) / 2f
                            val right = left + boxWidth
                            val bottom = top + boxHeight

                            // Subtle translucent frame border
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.4f),
                                topLeft = Offset(left, top),
                                size = ComposeSize(boxWidth, boxHeight),
                                cornerRadius = CornerRadius(18f, 18f),
                                style = Stroke(width = 2.5f)
                            )

                            val cornerLen = 34f
                            val cornerStroke = Stroke(width = 7f, cap = StrokeCap.Round)
                            val accent = EmeraldAction

                            // Top-left corner
                            drawLine(accent, Offset(left, top + cornerLen), Offset(left, top), strokeWidth = cornerStroke.width, cap = cornerStroke.cap)
                            drawLine(accent, Offset(left, top), Offset(left + cornerLen, top), strokeWidth = cornerStroke.width, cap = cornerStroke.cap)
                            // Top-right corner
                            drawLine(accent, Offset(right - cornerLen, top), Offset(right, top), strokeWidth = cornerStroke.width, cap = cornerStroke.cap)
                            drawLine(accent, Offset(right, top), Offset(right, top + cornerLen), strokeWidth = cornerStroke.width, cap = cornerStroke.cap)
                            // Bottom-left corner
                            drawLine(accent, Offset(left, bottom - cornerLen), Offset(left, bottom), strokeWidth = cornerStroke.width, cap = cornerStroke.cap)
                            drawLine(accent, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeWidth = cornerStroke.width, cap = cornerStroke.cap)
                            // Bottom-right corner
                            drawLine(accent, Offset(right - cornerLen, bottom), Offset(right, bottom), strokeWidth = cornerStroke.width, cap = cornerStroke.cap)
                            drawLine(accent, Offset(right, bottom), Offset(right, bottom - cornerLen), strokeWidth = cornerStroke.width, cap = cornerStroke.cap)

                            // Animated horizontal laser line
                            val scanY = top + (boxHeight * scanProgress)
                            drawLine(
                                color = Color(0xFF34D399),
                                start = Offset(left + 12f, scanY),
                                end = Offset(right - 12f, scanY),
                                strokeWidth = 4f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Hint + Actions
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.scanBarcodeHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("cancel_barcode_scanner_button")
                        ) {
                            Text(strings.cancelBtn, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onEnterManually,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBluePrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("manual_barcode_entry_button")
                        ) {
                            Text(strings.barcodeEnterManuallyBtn, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun decodeBarcodeFromProxy(imageProxy: ImageProxy, reader: MultiFormatReader): String? {
    val plane = imageProxy.planes.firstOrNull() ?: return null
    val width = imageProxy.width
    val height = imageProxy.height
    if (width <= 0 || height <= 0) return null

    val buffer = plane.buffer
    val rowStride = plane.rowStride
    val pixelStride = plane.pixelStride

    val yData = ByteArray(width * height)
    if (pixelStride == 1 && rowStride == width) {
        buffer.rewind()
        buffer.get(yData, 0, minOf(buffer.remaining(), yData.size))
    } else {
        var dstIndex = 0
        for (row in 0 until height) {
            val rowOffset = row * rowStride
            for (col in 0 until width) {
                val srcIndex = rowOffset + col * pixelStride
                if (srcIndex < buffer.limit()) {
                    yData[dstIndex] = buffer.get(srcIndex)
                }
                dstIndex++
            }
        }
    }

    // Attempt 1: Native frame orientation
    tryDecode(yData, width, height, reader)?.let { return it }

    // Attempt 2: 90° clockwise rotation (helps 1D barcodes scanned in portrait mode)
    val rotated = ByteArray(width * height)
    for (y in 0 until height) {
        for (x in 0 until width) {
            rotated[x * height + (height - 1 - y)] = yData[y * width + x]
        }
    }
    return tryDecode(rotated, height, width, reader)
}

private fun tryDecode(data: ByteArray, width: Int, height: Int, reader: MultiFormatReader): String? {
    return try {
        val source = PlanarYUVLuminanceSource(
            data, width, height, 0, 0, width, height, false
        )
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        reader.decodeWithState(bitmap)?.text
    } catch (_: NotFoundException) {
        null
    } catch (_: Throwable) {
        null
    } finally {
        reader.reset()
    }
}
