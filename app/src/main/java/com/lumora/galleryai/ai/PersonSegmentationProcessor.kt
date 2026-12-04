package com.lumora.galleryai.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Color
import android.net.Uri
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.ByteBufferExtractor
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.imagesegmenter.ImageSegmenter
import com.lumora.galleryai.data.ProcessingMemoryBudget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

data class PersonCutoutOutput(
    val bitmap: Bitmap,
    val width: Int,
    val height: Int,
    val subjectCoveragePercent: Int,
    val elapsedMillis: Long
)

/**
 * Creates a transparent foreground PNG candidate from a user-selected still image.
 *
 * The source is decoded with EXIF orientation applied and capped at 900,000 pixels
 * for predictable memory use on mid-range phones. The returned bitmap is a separate
 * ARGB image; the original Uri and its underlying MediaStore item are never modified.
 */
object PersonSegmentationProcessor {
    private const val MODEL_ASSET = "models/selfie_segmenter.tflite"
    private const val MODEL_SHA256 =
        "191ac9529ae506ee0beefa6b2c945a172dab9d07d1e802a290a4e4038226658b"
    suspend fun isolatePerson(
        context: Context,
        imageUri: Uri,
        maxInputPixels: Long = ProcessingMemoryBudget.STANDARD_MAX_INPUT_PIXELS
    ): PersonCutoutOutput =
        withContext(Dispatchers.IO) {
            var source: Bitmap? = null
            var mpImage: MPImage? = null
            var maskImage: MPImage? = null
            var segmenter: ImageSegmenter? = null
            var output: Bitmap? = null
            val startedAt = System.nanoTime()

            try {
                currentCoroutineContext().ensureActive()
                verifyModelAsset(context.applicationContext)
                require(maxInputPixels in setOf(
                    ProcessingMemoryBudget.STANDARD_MAX_INPUT_PIXELS,
                    ProcessingMemoryBudget.LOW_MEMORY_MAX_INPUT_PIXELS
                )) { "Unsupported image-processing pixel budget" }
                source = decodeBounded(context, imageUri, maxInputPixels)
                val inputBitmap = source
                mpImage = BitmapImageBuilder(inputBitmap).build()

                val options = ImageSegmenter.ImageSegmenterOptions.builder()
                    .setBaseOptions(
                        BaseOptions.builder()
                            .setModelAssetPath(MODEL_ASSET)
                            .build()
                    )
                    .setRunningMode(RunningMode.IMAGE)
                    .setOutputCategoryMask(true)
                    .setOutputConfidenceMasks(false)
                    .build()

                segmenter = ImageSegmenter.createFromOptions(context.applicationContext, options)
                currentCoroutineContext().ensureActive()
                val result = segmenter.segment(mpImage)
                maskImage = result.categoryMask().orElseThrow {
                    IllegalStateException("The person segmenter did not return a category mask")
                }

                val width = inputBitmap.width
                val height = inputBitmap.height
                check(maskImage.width == width && maskImage.height == height) {
                    "The segmentation mask did not match the photo dimensions"
                }

                val maskBuffer = ByteBufferExtractor.extract(maskImage)
                    ?: error("The person segmenter returned an empty mask")
                maskBuffer.rewind()
                check(maskBuffer.remaining().toLong() >= width.toLong() * height.toLong()) {
                    "The segmentation mask buffer was shorter than the photo dimensions"
                }

                val pixelCount = width * height
                // Alpha masks need only 8 bits per pixel. ByteArray halves
                // their storage compared with IntArray.
                val alphaMask = ByteArray(pixelCount)
                var foregroundPixels = 0
                val processingContext = currentCoroutineContext()
                for (index in 0 until pixelCount) {
                    if ((index and 0xFFFF) == 0) processingContext.ensureActive()
                    // This model's observed category encoding on the device fixture is
                    // 0 = person and 255 = background. Alpha must therefore be inverted.
                    val category = maskBuffer.get().toInt() and 0xFF
                    val alpha = 255 - category
                    alphaMask[index] = alpha.toByte()
                    if (alpha >= 128) foregroundPixels++
                }

                processingContext.ensureActive()
                val smoothedAlpha = softenMaskEdge(alphaMask, width, height, processingContext)
                val outputBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                output = outputBitmap

                // Compose by row rather than allocating a third full-image
                // IntArray. Only one row of ARGB pixels is held temporarily.
                val rowPixels = IntArray(width)
                for (y in 0 until height) {
                    processingContext.ensureActive()
                    inputBitmap.getPixels(rowPixels, 0, width, 0, y, width, 1)
                    val rowOffset = y * width
                    for (x in 0 until width) {
                        val index = rowOffset + x
                        val alpha = smoothedAlpha[index].toInt() and 0xFF
                        val color = rowPixels[x]
                        rowPixels[x] = if (alpha == 0) {
                            Color.TRANSPARENT
                        } else {
                            Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
                        }
                    }
                    outputBitmap.setPixels(rowPixels, 0, width, 0, y, width, 1)
                }

                val coverage = ((foregroundPixels.toDouble() / pixelCount.toDouble()) * 100.0)
                    .roundToInt()
                    .coerceIn(0, 100)
                val elapsed = (System.nanoTime() - startedAt) / 1_000_000L
                val completed = PersonCutoutOutput(
                    bitmap = outputBitmap,
                    width = width,
                    height = height,
                    subjectCoveragePercent = coverage,
                    elapsedMillis = elapsed
                )
                output = null
                completed
            } catch (failure: Throwable) {
                output?.recycle()
                throw failure
            } finally {
                runCatching { maskImage?.close() }
                runCatching { mpImage?.close() }
                runCatching { segmenter?.close() }
                source?.recycle()
            }
        }

    private fun verifyModelAsset(context: Context) {
        val digest = MessageDigest.getInstance("SHA-256")
        context.assets.open(MODEL_ASSET).use { input ->
            val buffer = ByteArray(32 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        check(actual == MODEL_SHA256) { "Selfie Segmenter asset SHA-256 mismatch" }
    }

    private fun decodeBounded(context: Context, uri: Uri, maxInputPixels: Long): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val size = ProcessingMemoryBudget.calculateDecodeSize(
                info.size.width.coerceAtLeast(1),
                info.size.height.coerceAtLeast(1),
                maxInputPixels
            )
            if (size.width != info.size.width || size.height != info.size.height) {
                decoder.setTargetSize(size.width, size.height)
            }
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = false
        }
    }

    /**
     * A small 3x3 box filter softens jagged one-pixel mask boundaries without
     * globally blurring the image. The output is still a person/background mask.
     */
    private fun softenMaskEdge(
        mask: ByteArray,
        width: Int,
        height: Int,
        processingContext: kotlin.coroutines.CoroutineContext
    ): ByteArray {
        val result = ByteArray(mask.size)
        for (y in 0 until height) {
            if ((y and 0x0F) == 0) processingContext.ensureActive()
            val top = (y - 1).coerceAtLeast(0)
            val bottom = (y + 1).coerceAtMost(height - 1)
            for (x in 0 until width) {
                val left = (x - 1).coerceAtLeast(0)
                val right = (x + 1).coerceAtMost(width - 1)
                var sum = 0
                var count = 0
                for (sampleY in top..bottom) {
                    val row = sampleY * width
                    for (sampleX in left..right) {
                        sum += mask[row + sampleX].toInt() and 0xFF
                        count++
                    }
                }
                result[y * width + x] = (sum / count).toByte()
            }
        }
        return result
    }
}