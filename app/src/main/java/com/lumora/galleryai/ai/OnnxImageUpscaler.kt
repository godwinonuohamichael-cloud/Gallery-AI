package com.lumora.galleryai.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.ImageDecoder
import android.net.Uri
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import com.lumora.galleryai.data.ProcessingMemoryBudget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class UpscaleOutput(
    val bitmap: Bitmap,
    val decodedWidth: Int,
    val decodedHeight: Int,
    val outputWidth: Int,
    val outputHeight: Int,
    val tileCount: Int,
    val elapsedMillis: Long,
    val backend: String
)

/**
 * CPU-only 4x tile inference for the fixed 128x128 Real-ESRGAN General x4v3 export.
 *
 * The source is decoded at a bounded pixel count. Tiles overlap by context; only the
 * centre region of each interior tile is stitched into the destination to reduce seams.
 */
object OnnxImageUpscaler {
    private const val TILE = 128
    private const val SCALE = 4
    private const val MODEL_OUTPUT = 512
    private const val OUTPUT_ELEMENTS = 3 * MODEL_OUTPUT * MODEL_OUTPUT
    private val modelInputShape = longArrayOf(1, 3, TILE.toLong(), TILE.toLong())
    private val modelOutputShape = longArrayOf(1, 3, MODEL_OUTPUT.toLong(), MODEL_OUTPUT.toLong())

    suspend fun upscale(
        context: Context,
        imageUri: Uri,
        outputScale: Int = 4,
        maxInputPixels: Long = ProcessingMemoryBudget.STANDARD_MAX_INPUT_PIXELS,
        onProgress: suspend (completed: Int, total: Int) -> Unit
    ): UpscaleOutput = withContext(Dispatchers.IO) {
        require(outputScale == 2 || outputScale == 4) { "Output scale must be 2× or 4×" }
        require(maxInputPixels in setOf(
            ProcessingMemoryBudget.STANDARD_MAX_INPUT_PIXELS,
            ProcessingMemoryBudget.LOW_MEMORY_MAX_INPUT_PIXELS
        )) { "Unsupported image-processing pixel budget" }
        var source: Bitmap? = null
        var destination: Bitmap? = null
        var session: OrtSession? = null
        val startedAt = System.nanoTime()

        try {
            val installed = ModelInstaller.install(context.applicationContext)
            source = decodeBounded(context, imageUri, maxInputPixels)
            val src = source
            // The only bundled checkpoint is 4×. A requested 2× output is rendered
            // from genuine 4× model tiles and resampled into a 2× destination.
            val outputWidth = src.width * outputScale
            val outputHeight = src.height * outputScale
            check(outputWidth.toLong() * outputHeight.toLong() <= maxInputPixels * SCALE * SCALE + 100_000L) {
                "Decoded image exceeds the safe output-memory limit"
            }

            destination = Bitmap.createBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(destination)
            val paint = Paint(Paint.FILTER_BITMAP_FLAG)

            val xStarts = tileStarts(src.width)
            val yStarts = tileStarts(src.height)
            val totalTiles = xStarts.size * yStarts.size
            val environment = OrtEnvironment.getEnvironment()
            val runtime = OnnxRuntimeSessionFactory.create(installed.modelFile.absolutePath)
            session = runtime.session
            val backendName = runtime.backend

            val inputName = session.inputNames.firstOrNull()
                ?: error("The installed AI model does not declare an input")
            val outputName = session.outputNames.firstOrNull()
                ?: error("The installed AI model does not declare an output")
            val inputInfo = session.inputInfo[inputName]?.info as? TensorInfo
                ?: error("The AI model input is not a tensor")
            check(inputInfo.shape.contentEquals(modelInputShape)) {
                "Unexpected AI model input dimensions: ${inputInfo.shape.contentToString()}"
            }

            val tilePixels = IntArray(TILE * TILE)
            // Reuse one direct input tensor buffer across tiles to avoid per-tile allocation/GC.
            val inputBuffer = ByteBuffer.allocateDirect(
                3 * TILE * TILE * Float.SIZE_BYTES
            ).order(ByteOrder.nativeOrder()).asFloatBuffer()
            var completed = 0

            for (yIndex in yStarts.indices) {
                val top = yStarts[yIndex]
                val cropTop = cropBefore(yStarts, yIndex)
                val cropBottom = cropAfter(src.height, yStarts, yIndex)

                for (xIndex in xStarts.indices) {
                    currentCoroutineContext().ensureActive()

                    val left = xStarts[xIndex]
                    val cropLeft = cropBefore(xStarts, xIndex)
                    val cropRight = cropAfter(src.width, xStarts, xIndex)

                    readPaddedTile(src, left, top, tilePixels)
                    fillNchwInput(tilePixels, inputBuffer)

                    OnnxTensor.createTensor(environment, inputBuffer, modelInputShape).use { input ->
                        session.run(mapOf(inputName to input)).use { result ->
                            val output = result.get(outputName).orElseThrow {
                                IllegalStateException("The model did not return its expected output")
                            } as? OnnxTensor ?: error("AI output was not a tensor")

                            val outputInfo = output.info as TensorInfo
                            check(outputInfo.shape.contentEquals(modelOutputShape)) {
                                "Unexpected AI model output dimensions: ${outputInfo.shape.contentToString()}"
                            }

                            val values = output.floatBuffer ?: error("AI model returned a non-float output")
                            check(values.capacity() == OUTPUT_ELEMENTS) {
                                "Unexpected AI output buffer length: ${values.capacity()}"
                            }
                            val outputPixels = convertOutputToArgb(values)
                            val tileBitmap = Bitmap.createBitmap(
                                outputPixels,
                                MODEL_OUTPUT,
                                MODEL_OUTPUT,
                                Bitmap.Config.ARGB_8888
                            )

                            try {
                                val sourceRect = Rect(
                                    cropLeft * SCALE,
                                    cropTop * SCALE,
                                    MODEL_OUTPUT - cropRight * SCALE,
                                    MODEL_OUTPUT - cropBottom * SCALE
                                )
                                val destinationRect = Rect(
                                    left * outputScale + cropLeft * outputScale,
                                    top * outputScale + cropTop * outputScale,
                                    left * outputScale + (TILE - cropRight) * outputScale,
                                    top * outputScale + (TILE - cropBottom) * outputScale
                                )
                                if (sourceRect.width() > 0 && sourceRect.height() > 0) {
                                    canvas.drawBitmap(tileBitmap, sourceRect, destinationRect, paint)
                                }
                            } finally {
                                tileBitmap.recycle()
                            }
                        }
                    }

                    completed++
                    // Progress is persisted by WorkManager from the worker dispatcher.
                    // Avoid hopping to the UI thread once per inference tile.
                    onProgress(completed, totalTiles)
                }
            }

            UpscaleOutput(
                bitmap = destination,
                decodedWidth = src.width,
                decodedHeight = src.height,
                outputWidth = outputWidth,
                outputHeight = outputHeight,
                tileCount = totalTiles,
                elapsedMillis = (System.nanoTime() - startedAt) / 1_000_000L,
                backend = backendName
            ).also {
                destination = null
            }
        } catch (failure: Throwable) {
            destination?.recycle()
            throw failure
        } finally {
            session?.close()
            source?.recycle()
        }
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
        }
    }

    private fun tileStarts(dimension: Int): List<Int> {
        if (dimension <= TILE) return listOf(0)
        val span = dimension - TILE
        // Keep at least 24 source pixels of context overlap, distributing the final
        // remainder evenly rather than creating an almost-duplicate last tile.
        val segments = kotlin.math.ceil(span / 104.0).toInt().coerceAtLeast(1)
        return (0..segments).map { index ->
            (index * span.toDouble() / segments).roundToInt()
        }.distinct()
    }

    private fun cropBefore(starts: List<Int>, index: Int): Int {
        if (index == 0) return 0
        val step = starts[index] - starts[index - 1]
        return (64 - (step + 1) / 2).coerceIn(0, 64)
    }

    private fun cropAfter(dimension: Int, starts: List<Int>, index: Int): Int {
        if (index == starts.lastIndex) {
            return (TILE - (dimension - starts[index])).coerceIn(0, TILE)
        }
        val step = starts[index + 1] - starts[index]
        return (64 - step / 2).coerceIn(0, 64)
    }

    private fun readPaddedTile(source: Bitmap, left: Int, top: Int, output: IntArray) {
        val validWidth = min(TILE, source.width - left).coerceAtLeast(1)
        for (row in 0 until TILE) {
            val sourceY = (top + row).coerceAtMost(source.height - 1)
            val offset = row * TILE
            source.getPixels(output, offset, TILE, left, sourceY, validWidth, 1)
            val edgePixel = output[offset + validWidth - 1]
            for (x in validWidth until TILE) output[offset + x] = edgePixel
        }
    }

    private fun fillNchwInput(argb: IntArray, buffer: java.nio.FloatBuffer) {
        buffer.clear()
        for (channel in 0 until 3) {
            for (pixel in argb) {
                val value = when (channel) {
                    0 -> Color.red(pixel)
                    1 -> Color.green(pixel)
                    else -> Color.blue(pixel)
                }
                buffer.put(value / 255f)
            }
        }
        buffer.rewind()
    }

    private fun convertOutputToArgb(values: java.nio.FloatBuffer): IntArray {
        val plane = MODEL_OUTPUT * MODEL_OUTPUT
        val pixels = IntArray(plane)
        for (index in 0 until plane) {
            val red = values.get(index).coerceIn(0f, 1f).times(255f).roundToInt()
            val green = values.get(plane + index).coerceIn(0f, 1f).times(255f).roundToInt()
            val blue = values.get(plane * 2 + index).coerceIn(0f, 1f).times(255f).roundToInt()
            pixels[index] = Color.rgb(red, green, blue)
        }
        return pixels
    }
}

[executed on device: Glory_Uju (c6f6f27d-73fa-4090-a1c6-56ac283418b3)]