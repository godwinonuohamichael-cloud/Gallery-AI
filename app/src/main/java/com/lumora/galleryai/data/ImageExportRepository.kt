package com.lumora.galleryai.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.ColorMatrixColorFilter
import android.graphics.RectF
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import kotlin.math.floor

object ImageExportRepository {
    private const val MAX_BACKGROUND_DECODE_PIXELS = 900_000.0

    fun saveUpscaledJpeg(context: Context, bitmap: Bitmap, outputScale: Int = 4): Uri {
        require(outputScale == 2 || outputScale == 4) { "Output scale must be 2× or 4×" }
        val displayName = "LUMORA_${outputScale}x_${System.currentTimeMillis()}.jpg"
        return saveBitmap(
            context = context,
            bitmap = bitmap,
            displayName = displayName,
            mimeType = "image/jpeg",
            format = Bitmap.CompressFormat.JPEG,
            quality = 95
        )
    }

    /**
     * Applies ordinary colour adjustments to a bounded decoded copy and exports
     * a new JPEG. ImageDecoder applies the source EXIF orientation; re-encoding
     * drops source GPS/location metadata rather than copying it forward.
     */
    fun saveAdjustedJpeg(
        context: Context,
        sourceUri: Uri,
        adjustments: PhotoAdjustments,
        maxInputPixels: Long = ProcessingMemoryBudget.STANDARD_MAX_INPUT_PIXELS
    ): Uri {
        require(maxInputPixels in setOf(
            ProcessingMemoryBudget.STANDARD_MAX_INPUT_PIXELS,
            ProcessingMemoryBudget.LOW_MEMORY_MAX_INPUT_PIXELS
        )) { "Unsupported image-processing pixel budget" }
        val source = ImageDecoder.decodeBitmap(
            ImageDecoder.createSource(context.contentResolver, sourceUri)
        ) { decoder, info, _ ->
            val width = info.size.width.coerceAtLeast(1)
            val height = info.size.height.coerceAtLeast(1)
            val bounded = calculateBackgroundDecodeSize(
                width, height, width, height,
                maxDecodePixels = maxInputPixels.toDouble()
            )
            decoder.setTargetSize(bounded.width, bounded.height)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = false
        }
        var rotatedTemporary: Bitmap? = null
        var editedTemporary: Bitmap? = null
        try {
            val rotation = adjustments.normalizedRotationDegrees()
            val rotated = if (rotation == 0) {
                source
            } else {
                Bitmap.createBitmap(
                    source,
                    0,
                    0,
                    source.width,
                    source.height,
                    Matrix().apply { postRotate(rotation.toFloat()) },
                    true
                )
            }
            rotatedTemporary = rotated.takeIf { it !== source }
            // A quarter-turn creates a distinct bitmap. Release the decoded
            // source before allocating the adjusted output to reduce overlap.
            if (rotated !== source) source.recycle()

            val crop = calculateCenterCropRect(
                rotated.width,
                rotated.height,
                adjustments.cropPreset.aspectRatio
            )
            val sourceRect = Rect(crop.left, crop.top, crop.right, crop.bottom)
            val edited = Bitmap.createBitmap(crop.width, crop.height, Bitmap.Config.ARGB_8888)
            editedTemporary = edited

            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(adjustments.colorMatrixValues())
            }
            Canvas(edited).apply {
                drawColor(android.graphics.Color.WHITE)
                drawBitmap(
                    rotated,
                    sourceRect,
                    Rect(0, 0, edited.width, edited.height),
                    paint
                )
            }
            return saveBitmap(
                context = context,
                bitmap = edited,
                displayName = "LUMORA_Edit_${System.currentTimeMillis()}.jpg",
                mimeType = "image/jpeg",
                format = Bitmap.CompressFormat.JPEG,
                quality = 95
            )
        } finally {
            rotatedTemporary?.takeUnless { it.isRecycled }?.recycle()
            if (!source.isRecycled) source.recycle()
            editedTemporary?.takeUnless { it.isRecycled }?.recycle()
        }
    }

    internal data class CropRect(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int
    ) {
        val width: Int get() = right - left
        val height: Int get() = bottom - top
    }

    /**
     * Produces a centered crop in the requested width/height ratio.
     * The original pixels and dimensions are retained when the ratio is null.
     */
    internal fun calculateCenterCropRect(
        sourceWidth: Int,
        sourceHeight: Int,
        targetAspectRatio: Float?
    ): CropRect {
        require(sourceWidth > 0 && sourceHeight > 0) { "Source dimensions must be positive" }
        if (targetAspectRatio == null) {
            return CropRect(0, 0, sourceWidth, sourceHeight)
        }
        require(targetAspectRatio.isFinite() && targetAspectRatio > 0f) {
            "Crop aspect ratio must be a positive finite number"
        }
        val sourceRatio = sourceWidth.toFloat() / sourceHeight.toFloat()
        return if (sourceRatio > targetAspectRatio) {
            val cropWidth = (sourceHeight * targetAspectRatio).toInt().coerceIn(1, sourceWidth)
            val left = (sourceWidth - cropWidth) / 2
            CropRect(left, 0, left + cropWidth, sourceHeight)
        } else {
            val cropHeight = (sourceWidth / targetAspectRatio).toInt().coerceIn(1, sourceHeight)
            val top = (sourceHeight - cropHeight) / 2
            CropRect(0, top, sourceWidth, top + cropHeight)
        }
    }

    fun saveTransparentPng(context: Context, bitmap: Bitmap): Uri {
        require(bitmap.hasAlpha()) { "The cutout image does not contain transparency" }
        val displayName = "LUMORA_Cutout_${System.currentTimeMillis()}.png"
        return saveBitmap(
            context = context,
            bitmap = bitmap,
            displayName = displayName,
            mimeType = "image/png",
            format = Bitmap.CompressFormat.PNG,
            quality = 100
        )
    }

    fun saveJpegWithBackground(context: Context, foreground: Bitmap, backgroundColor: Int): Uri {
        require(foreground.hasAlpha()) { "A transparent cutout is required" }
        val composite = Bitmap.createBitmap(
            foreground.width,
            foreground.height,
            Bitmap.Config.ARGB_8888
        )
        try {
            Canvas(composite).apply {
                drawColor(backgroundColor)
                drawBitmap(foreground, 0f, 0f, null)
            }
            val displayName = "LUMORA_Background_${System.currentTimeMillis()}.jpg"
            return saveBitmap(
                context = context,
                bitmap = composite,
                displayName = displayName,
                mimeType = "image/jpeg",
                format = Bitmap.CompressFormat.JPEG,
                quality = 95
            )
        } finally {
            composite.recycle()
        }
    }

    fun saveJpegWithPhotoBackground(
        context: Context,
        foreground: Bitmap,
        backgroundUri: Uri,
        zoom: Float = 1f,
        offsetX: Float = 0f,
        offsetY: Float = 0f,
        maxBackgroundDecodePixels: Double = MAX_BACKGROUND_DECODE_PIXELS
    ): Uri {
        require(foreground.hasAlpha()) { "A transparent cutout is required" }
        require(zoom in 1f..2f) { "Background zoom must be between 1× and 2×" }
        require(offsetX in -1f..1f && offsetY in -1f..1f) {
            "Background position must stay between -1 and 1"
        }
        val background = decodeBackgroundForComposite(
            context,
            backgroundUri,
            foreground.width,
            foreground.height,
            zoom,
            maxBackgroundDecodePixels
        )
        val composite = Bitmap.createBitmap(
            foreground.width,
            foreground.height,
            Bitmap.Config.ARGB_8888
        )
        try {
            val bounds = calculatePhotoBackgroundBounds(
                background.width,
                background.height,
                foreground.width,
                foreground.height,
                zoom,
                offsetX,
                offsetY
            )
            val destination = RectF(
                bounds.left,
                bounds.top,
                bounds.right,
                bounds.bottom
            )

            Canvas(composite).apply {
                drawColor(android.graphics.Color.BLACK)
                drawBitmap(
                    background,
                    null,
                    destination,
                    Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
                )
                drawBitmap(foreground, 0f, 0f, null)
            }

            val displayName = "LUMORA_PhotoBackground_${System.currentTimeMillis()}.jpg"
            return saveBitmap(
                context = context,
                bitmap = composite,
                displayName = displayName,
                mimeType = "image/jpeg",
                format = Bitmap.CompressFormat.JPEG,
                quality = 95
            )
        } finally {
            background.recycle()
            composite.recycle()
        }
    }

    private fun decodeBackgroundForComposite(
        context: Context,
        uri: Uri,
        targetWidth: Int,
        targetHeight: Int,
        zoom: Float,
        maxBackgroundDecodePixels: Double
    ): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val originalWidth = info.size.width.coerceAtLeast(1)
            val originalHeight = info.size.height.coerceAtLeast(1)
            val dimensions = calculateBackgroundDecodeSize(
                originalWidth,
                originalHeight,
                targetWidth,
                targetHeight,
                zoom,
                maxBackgroundDecodePixels
            )
            decoder.setTargetSize(dimensions.width, dimensions.height)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = false
        }
    }

    internal data class DecodeDimensions(val width: Int, val height: Int)

    /**
     * Decode enough pixels to cover the destination when practical, but never
     * request more than 900,000 background pixels. Extremely wide/tall photos
     * may be upscaled during compositing rather than decoded at unsafe size.
     */
    internal fun calculateBackgroundDecodeSize(
        originalWidth: Int,
        originalHeight: Int,
        targetWidth: Int,
        targetHeight: Int,
        zoom: Float = 1f,
        maxDecodePixels: Double = MAX_BACKGROUND_DECODE_PIXELS
    ): DecodeDimensions {
        require(originalWidth > 0 && originalHeight > 0) { "Background dimensions must be positive" }
        require(targetWidth > 0 && targetHeight > 0) { "Target dimensions must be positive" }
        require(zoom in 1f..2f) { "Background zoom must be between 1× and 2×" }
        require(maxDecodePixels > 0.0 && maxDecodePixels.isFinite()) { "Decode pixel budget must be positive" }

        val pixels = originalWidth.toDouble() * originalHeight.toDouble()
        val requiredScale = maxOf(
            targetWidth.toDouble() * zoom.toDouble() / originalWidth.toDouble(),
            targetHeight.toDouble() * zoom.toDouble() / originalHeight.toDouble()
        )
        val memoryScale = kotlin.math.sqrt(maxDecodePixels / pixels)
        val scale = minOf(1.0, requiredScale, memoryScale)

        return DecodeDimensions(
            width = maxOf(1, floor(originalWidth * scale).toInt()),
            height = maxOf(1, floor(originalHeight * scale).toInt())
        )
    }

    internal data class PhotoBackgroundBounds(
        val left: Float,
        val top: Float,
        val right: Float,
        val bottom: Float
    )

    /**
     * Computes the same crop/zoom/position geometry used by the Compose preview.
     * Offsets use -1 for leading/top alignment, 0 for centre and +1 for trailing/bottom.
     */
    internal fun calculatePhotoBackgroundBounds(
        backgroundWidth: Int,
        backgroundHeight: Int,
        targetWidth: Int,
        targetHeight: Int,
        zoom: Float,
        offsetX: Float,
        offsetY: Float
    ): PhotoBackgroundBounds {
        require(backgroundWidth > 0 && backgroundHeight > 0)
        require(targetWidth > 0 && targetHeight > 0)
        require(zoom in 1f..2f)
        require(offsetX in -1f..1f && offsetY in -1f..1f)

        val scale = maxOf(
            targetWidth.toFloat() / backgroundWidth.toFloat(),
            targetHeight.toFloat() / backgroundHeight.toFloat()
        ) * zoom
        val scaledWidth = backgroundWidth * scale
        val scaledHeight = backgroundHeight * scale
        val left = (targetWidth - scaledWidth) * (1f + offsetX) / 2f
        val top = (targetHeight - scaledHeight) * (1f + offsetY) / 2f

        return PhotoBackgroundBounds(
            left = left,
            top = top,
            right = left + scaledWidth,
            bottom = top + scaledHeight
        )
    }

    private fun saveBitmap(
        context: Context,
        bitmap: Bitmap,
        displayName: String,
        mimeType: String,
        format: Bitmap.CompressFormat,
        quality: Int
    ): Uri {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + "/LUMORA"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        val savedUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Android could not create the export file")

        try {
            resolver.openOutputStream(savedUri, "w")?.use { stream ->
                check(bitmap.compress(format, quality, stream)) {
                    "Image encoder could not write the export"
                }
                stream.flush()
            } ?: error("Could not open the output file")
            val publish = ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }
            check(resolver.update(savedUri, publish, null, null) == 1) {
                "The image was written but could not be published to the gallery"
            }
            return savedUri
        } catch (failure: Throwable) {
            resolver.delete(savedUri, null, null)
            throw failure
        }
    }
}