package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.min

/**
 * Zero-permission image thumbnail encoder/decoder for Shop Product Catalog items.
 * Reads images selected via Android Photo Picker (`ActivityResultContracts.PickVisualMedia`),
 * center-crops and scales to <= 280px square on a clean white background, and compresses
 * to a compact JPEG Base64 string well under the 120,000-character Firestore document field cap.
 */
object ProductImageUtils {

    private const val MAX_DIM_PX = 280
    private const val MAX_BASE64_CHARS = 115_000

    suspend fun encodeUriToBase64Thumbnail(
        context: Context,
        uri: Uri
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val decoded = decodeScaledBitmap(context, uri)
                ?: return@withContext Result.failure(IllegalArgumentException("Cannot open selected image"))

            val squareSize = min(decoded.width, decoded.height).coerceAtLeast(1)
            val cropX = ((decoded.width - squareSize) / 2).coerceAtLeast(0)
            val cropY = ((decoded.height - squareSize) / 2).coerceAtLeast(0)
            val targetDim = min(squareSize, MAX_DIM_PX).coerceAtLeast(1)

            val outputBitmap = Bitmap.createBitmap(targetDim, targetDim, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(outputBitmap)
            canvas.drawColor(Color.WHITE)
            val srcRect = Rect(cropX, cropY, cropX + squareSize, cropY + squareSize)
            val dstRect = Rect(0, 0, targetDim, targetDim)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(decoded, srcRect, dstRect, paint)
            decoded.recycle()

            val baos = ByteArrayOutputStream()
            var quality = 78
            var encoded = ""
            while (quality >= 35) {
                baos.reset()
                outputBitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                if (encoded.length <= MAX_BASE64_CHARS) break
                quality -= 12
            }
            outputBitmap.recycle()

            if (encoded.isBlank() || encoded.length > MAX_BASE64_CHARS) {
                return@withContext Result.failure(IllegalStateException("Selected image is too large"))
            }
            Result.success(encoded)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver

        // Primary path on Android 9+ (API 28+): handles EXIF rotation, HEIC/WebP/PNG/JPEG,
        // and Android Photo Picker URIs in a single pass.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val source = ImageDecoder.createSource(resolver, uri)
                val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    if (w > 0 && h > 0) {
                        val minSide = min(w, h)
                        if (minSide > MAX_DIM_PX * 2) {
                            val scale = (MAX_DIM_PX * 2).toFloat() / minSide.toFloat()
                            val targetW = (w * scale).toInt().coerceAtLeast(1)
                            val targetH = (h * scale).toInt().coerceAtLeast(1)
                            decoder.setTargetSize(targetW, targetH)
                        }
                    }
                }
                if (bitmap.width > 0 && bitmap.height > 0) {
                    return bitmap
                }
            } catch (_: Throwable) {
                // Fall back to BitmapFactory stream decoding below
            }
        }

        // Fallback path using ContentResolver InputStream
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = resolver.openInputStream(uri) ?: return null
        boundsStream.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            val directStream = resolver.openInputStream(uri) ?: return null
            return directStream.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }

        var inSampleSize = 1
        while ((bounds.outWidth / inSampleSize) > MAX_DIM_PX * 2 &&
            (bounds.outHeight / inSampleSize) > MAX_DIM_PX * 2
        ) {
            inSampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decodeStream = resolver.openInputStream(uri) ?: return null
        return decodeStream.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }

    fun decodeBase64ToBitmap(base64: String): Bitmap? {
        val clean = base64.trim()
        if (clean.isBlank()) return null
        return try {
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Decodes a camera or photo picker URI into a sharp, upright Bitmap scaled so its
     * longest edge is at most [maxDimPx] (1280px default) for crisp handwritten OCR via
     * Gemini Vision while keeping payloads compact.
     */
    suspend fun decodeBitmapForOcr(
        context: Context,
        uri: Uri,
        maxDimPx: Int = 1280
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    val source = ImageDecoder.createSource(resolver, uri)
                    val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        val w = info.size.width
                        val h = info.size.height
                        val longest = maxOf(w, h)
                        if (longest > maxDimPx && w > 0 && h > 0) {
                            val scale = maxDimPx.toFloat() / longest.toFloat()
                            decoder.setTargetSize(
                                (w * scale).toInt().coerceAtLeast(1),
                                (h * scale).toInt().coerceAtLeast(1)
                            )
                        }
                    }
                    if (bitmap.width > 0 && bitmap.height > 0) {
                        return@withContext Result.success(bitmap)
                    }
                } catch (_: Throwable) {
                    // Fall back to BitmapFactory below
                }
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: return@withContext Result.failure(IllegalArgumentException("Cannot open selected image"))

            var inSampleSize = 1
            while ((bounds.outWidth / inSampleSize) > maxDimPx * 2 ||
                (bounds.outHeight / inSampleSize) > maxDimPx * 2
            ) {
                inSampleSize *= 2
            }

            val opts = BitmapFactory.Options().apply {
                this.inSampleSize = inSampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val raw = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: return@withContext Result.failure(IllegalArgumentException("Cannot open selected image"))

            val longest = maxOf(raw.width, raw.height)
            val scaled = if (longest > maxDimPx) {
                val scale = maxDimPx.toFloat() / longest.toFloat()
                val targetW = (raw.width * scale).toInt().coerceAtLeast(1)
                val targetH = (raw.height * scale).toInt().coerceAtLeast(1)
                val out = Bitmap.createScaledBitmap(raw, targetW, targetH, true)
                if (out != raw) raw.recycle()
                out
            } else {
                raw
            }
            Result.success(scaled)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
