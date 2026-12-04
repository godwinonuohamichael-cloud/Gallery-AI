package com.lumora.galleryai.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.ByteBufferExtractor
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.imagesegmenter.ImageSegmenter

data class SegmentationValidationResult(
    val success: Boolean,
    val message: String,
    val elapsedMillis: Long? = null,
    val maskWidth: Int? = null,
    val maskHeight: Int? = null,
    val backgroundPixels: Int? = null,
    val personPixels: Int? = null
)

/**
 * Executes the Google MediaPipe Selfie Segmenter model through MediaPipe Tasks on-device.
 * The synthetic bitmap is intentionally not a real person/photo; this test validates
 * model/runtime compatibility and the mask output contract, not segmentation accuracy.
 */
object SegmentationSmokeTest {
    private const val MODEL_ASSET = "models/selfie_segmenter.tflite"
    private const val MODEL_SHA256 =
        "191ac9529ae506ee0beefa6b2c945a172dab9d07d1e802a290a4e4038226658b"

    fun run(context: Context): SegmentationValidationResult {
        var bitmap: Bitmap? = null
        var mpImage: com.google.mediapipe.framework.image.MPImage? = null
        var categoryMaskImage: com.google.mediapipe.framework.image.MPImage? = null
        var segmenter: ImageSegmenter? = null
        var maskResult: com.google.mediapipe.tasks.vision.imagesegmenter.ImageSegmenterResult? = null

        return try {
            // Asset hash is pinned in the model registry and verified on the host before packaging.
            context.assets.open(MODEL_ASSET).use { input ->
                val digest = java.security.MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(32 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    digest.update(buffer, 0, read)
                }
                val hash = digest.digest().joinToString("") { "%02x".format(it) }
                check(hash == MODEL_SHA256) { "Selfie Segmenter asset SHA-256 mismatch" }
            }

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

            val activeSegmenter = ImageSegmenter.createFromOptions(context.applicationContext, options)
            segmenter = activeSegmenter
            val testBitmap = createSyntheticInput()
            bitmap = testBitmap
            val testImage = BitmapImageBuilder(testBitmap).build()
            mpImage = testImage

            val started = System.nanoTime()
            val result = activeSegmenter.segment(testImage)
            maskResult = result
            val elapsed = (System.nanoTime() - started) / 1_000_000L

            val categoryMask = result.categoryMask().orElseThrow {
                IllegalStateException("MediaPipe did not return the requested category mask")
            }
            categoryMaskImage = categoryMask
            val width = categoryMask.width
            val height = categoryMask.height
            check(width == 256 && height == 256) {
                "Unexpected category mask dimensions: ${width}x${height}"
            }

            val maskBytes = ByteBufferExtractor.extract(categoryMask)
                ?: error("MediaPipe returned an empty mask buffer")
            maskBytes.rewind()
            check(maskBytes.remaining() >= width * height) {
                "Category mask buffer is shorter than its declared dimensions"
            }

            val categoryCounts = linkedMapOf<Int, Int>()
            repeat(width * height) {
                val category = maskBytes.get().toInt() and 0xFF
                categoryCounts[category] = (categoryCounts[category] ?: 0) + 1
            }
            check(categoryCounts.values.sum() == width * height) {
                "Category mask pixel count is invalid"
            }

            // Derive the binary class labels from known points in this synthetic
            // fixture instead of assuming which byte value means foreground.
            val personLabel = maskBytes.get(128 * width + 128).toInt() and 0xFF
            val backgroundLabel = maskBytes.get(4 * width + 4).toInt() and 0xFF
            check(personLabel != backgroundLabel) {
                "The model did not distinguish the synthetic person centre from the background corner"
            }

            val person = categoryCounts[personLabel] ?: 0
            val background = categoryCounts[backgroundLabel] ?: 0
            val unexpected = categoryCounts.keys.filter {
                it != personLabel && it != backgroundLabel
            }
            check(unexpected.isEmpty()) {
                "Unexpected mask labels: ${categoryCounts.entries.sortedBy { it.key }.joinToString { "${it.key}=${it.value}" }}"
            }
            check(background + person == width * height) { "Category mask pixel count is invalid" }

            SegmentationValidationResult(
                success = true,
                message = "MediaPipe CPU inference passed. Binary category encoding: background=${backgroundLabel}, person=${personLabel}. Valid 256×256 mask returned.",
                elapsedMillis = elapsed,
                maskWidth = width,
                maskHeight = height,
                backgroundPixels = background,
                personPixels = person
            )
        } catch (failure: Throwable) {
            SegmentationValidationResult(
                success = false,
                message = failure.message?.take(220) ?: failure.javaClass.simpleName
            )
        } finally {
            runCatching { categoryMaskImage?.close() }
            runCatching { mpImage?.close() }
            runCatching { segmenter?.close() }
            runCatching { bitmap?.recycle() }
        }
    }

    private fun createSyntheticInput(): Bitmap {
        val bitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.rgb(128, 150, 164))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(32, 35, 42) }
        canvas.drawOval(78f, 28f, 178f, 146f, paint)
        canvas.drawRoundRect(62f, 118f, 194f, 250f, 35f, 35f, paint)
        return bitmap
    }
}