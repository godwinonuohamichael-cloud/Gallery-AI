package com.lumora.galleryai.ai

import android.content.Context
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

data class InstalledModel(
    val modelFile: File,
    val weightsFile: File,
    val modelSha256: String,
    val weightsSha256: String
)

/**
 * Installs the paired ONNX graph + external weight data into app-private storage.
 * The model is only considered installed after both files match their pinned SHA-256 values.
 */
object ModelInstaller {
    const val MODEL_ID = "real-esrgan-general-x4v3"
    private const val ASSET_MODEL = "models/real_esrgan_general_x4v3.onnx"
    private const val ASSET_WEIGHTS = "models/real_esrgan_general_x4v3.data"

    private const val EXPECTED_MODEL_SHA256 =
        "ca44c913c9669c5e656d25bc900da6856e828b98422c17f31ddec69d99b331a0"
    private const val EXPECTED_WEIGHTS_SHA256 =
        "512d0ec9940c2e9d85d27f2952f12a0b77b7841dc22df4ce9f3ea458bc98f37f"

    fun install(context: Context): InstalledModel {
        val modelDir = File(context.filesDir, "models/$MODEL_ID")
        if (!modelDir.exists() && !modelDir.mkdirs()) {
            error("Could not create private model directory")
        }

        val modelFile = File(modelDir, "real_esrgan_general_x4v3.onnx")
        val weightsFile = File(modelDir, "real_esrgan_general_x4v3.data")

        installAsset(context, ASSET_MODEL, modelFile, EXPECTED_MODEL_SHA256)
        installAsset(context, ASSET_WEIGHTS, weightsFile, EXPECTED_WEIGHTS_SHA256)

        val modelHash = sha256(modelFile)
        val weightsHash = sha256(weightsFile)
        check(modelHash == EXPECTED_MODEL_SHA256) { "ONNX graph checksum mismatch" }
        check(weightsHash == EXPECTED_WEIGHTS_SHA256) { "External weights checksum mismatch" }

        return InstalledModel(
            modelFile = modelFile,
            weightsFile = weightsFile,
            modelSha256 = modelHash,
            weightsSha256 = weightsHash
        )
    }

    private fun installAsset(context: Context, assetName: String, destination: File, expectedHash: String) {
        if (destination.isFile && sha256(destination) == expectedHash) return

        val temp = File(destination.parentFile, destination.name + ".partial")
        if (temp.exists()) temp.delete()

        try {
            context.assets.open(assetName).use { input ->
                FileOutputStream(temp).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                    output.fd.sync()
                }
            }
            check(sha256(temp) == expectedHash) { "Checksum mismatch while installing $assetName" }
            if (destination.exists() && !destination.delete()) {
                error("Could not replace invalid model file: ${destination.name}")
            }
            check(temp.renameTo(destination)) { "Could not finalize model file: ${destination.name}" }
        } catch (failure: Throwable) {
            temp.delete()
            throw failure
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}