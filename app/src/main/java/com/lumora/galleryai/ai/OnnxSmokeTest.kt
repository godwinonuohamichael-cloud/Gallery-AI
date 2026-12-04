package com.lumora.galleryai.ai

import android.content.Context
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.min

data class ModelValidationResult(
    val success: Boolean,
    val message: String,
    val elapsedMillis: Long? = null,
    val inputShape: String? = null,
    val outputShape: String? = null,
    val outputMin: Float? = null,
    val outputMax: Float? = null,
    val backend: String = "ONNX Runtime CPU"
)

/**
 * Runs an actual model inference on a deterministic synthetic RGB image.
 * This validates the model graph, external weights, runtime load, execution and output tensor.
 */
object OnnxSmokeTest {
    private val inputDimensions = longArrayOf(1, 3, 128, 128)
    private val outputDimensions = longArrayOf(1, 3, 512, 512)

    fun run(context: Context): ModelValidationResult {
        return try {
            val installed = ModelInstaller.install(context.applicationContext)
            val environment = OrtEnvironment.getEnvironment()
            val options = OrtSession.SessionOptions()
            options.setIntraOpNumThreads(2)
            options.setInterOpNumThreads(1)

            options.use {
                environment.createSession(installed.modelFile.absolutePath, it).use { session ->
                    val inputName = session.inputNames.firstOrNull()
                        ?: error("The ONNX model has no input node")
                    val outputName = session.outputNames.firstOrNull()
                        ?: error("The ONNX model has no output node")

                    val declaredInput = session.inputInfo[inputName]?.info as? TensorInfo
                        ?: error("The ONNX input is not a tensor")
                    check(declaredInput.shape.contentEquals(inputDimensions)) {
                        "Unexpected model input shape: ${declaredInput.shape.contentToString()}"
                    }

                    val inputBuffer = createTestInput()
                    OnnxTensor.createTensor(environment, inputBuffer, inputDimensions).use { input ->
                        val startedAt = System.nanoTime()
                        session.run(mapOf(inputName to input)).use { result ->
                            val output = result.get(0) as? OnnxTensor
                                ?: error("The ONNX output is not a tensor")
                            val outputInfo = output.info as TensorInfo
                            val actualOutputShape = outputInfo.shape
                            check(actualOutputShape.contentEquals(outputDimensions)) {
                                "Unexpected model output shape: ${actualOutputShape.contentToString()}"
                            }

                            val values = output.floatBuffer
                                ?: error("The model output is not a float tensor")
                            var minimum = Float.POSITIVE_INFINITY
                            var maximum = Float.NEGATIVE_INFINITY
                            var count = 0
                            while (values.hasRemaining()) {
                                val value = values.get()
                                check(value.isFinite()) { "Model produced a non-finite output value" }
                                minimum = min(minimum, value)
                                maximum = max(maximum, value)
                                count++
                            }
                            val elapsed = (System.nanoTime() - startedAt) / 1_000_000L
                            check(count == 786_432) { "Unexpected output element count: $count" }

                            ModelValidationResult(
                                success = true,
                                message = "Model loaded and produced a valid 4× RGB output. Both model files passed SHA-256 verification.",
                                elapsedMillis = elapsed,
                                inputShape = inputDimensions.contentToString(),
                                outputShape = actualOutputShape.contentToString(),
                                outputMin = minimum,
                                outputMax = maximum
                            )
                        }
                    }
                }
            }
        } catch (failure: Throwable) {
            ModelValidationResult(
                success = false,
                message = failure.message?.take(220) ?: failure.javaClass.simpleName
            )
        }
    }

    private fun createTestInput() = ByteBuffer
        .allocateDirect(3 * 128 * 128 * Float.SIZE_BYTES)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            for (channel in 0 until 3) {
                for (y in 0 until 128) {
                    for (x in 0 until 128) {
                        val value = when (channel) {
                            0 -> x / 127f
                            1 -> y / 127f
                            else -> ((x + y) % 128) / 127f
                        }
                        put(value)
                    }
                }
            }
            rewind()
        }
}