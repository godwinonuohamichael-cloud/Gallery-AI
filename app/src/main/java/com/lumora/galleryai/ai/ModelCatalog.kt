package com.lumora.galleryai.ai

data class ModelAssetRecord(
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String
)

data class ModelCatalogEntry(
    val id: String,
    val name: String,
    val release: String,
    val description: String,
    val supportedFeatures: List<String>,
    val runtime: String,
    val precision: String,
    val storage: String,
    val compatibility: String,
    val source: String,
    val license: String,
    val assets: List<ModelAssetRecord>
) {
    val totalAssetBytes: Long
        get() = assets.sumOf { it.sizeBytes }
}

/**
 * Facts for models currently bundled in the application. This is not a model
 * downloader. Checksums are pinned here and re-checked by the inference paths.
 */
object ModelCatalog {
    val bundledModels: List<ModelCatalogEntry> = listOf(
        ModelCatalogEntry(
            id = "real-esrgan-general-x4v3",
            name = "Real-ESRGAN General x4v3",
            release = "Qualcomm AI Hub export v0.67.0",
            description = "General-purpose single-image super-resolution model. The bundled checkpoint is a true 4× model.",
            supportedFeatures = listOf(
                "4× photo super-resolution",
                "2× saved-size option derived by downsampling the 4× model output",
                "Tiled processing with progress and cancellation"
            ),
            runtime = "ONNX Runtime Android 1.30.0 · CPU execution provider",
            precision = "Float32 ONNX · NCHW RGB · values normalized to 0–1",
            storage = "Bundled graph and external weights; installed to app-private files/models/real-esrgan-general-x4v3/ before inference",
            compatibility = "LUMORA supports ARM64-v8a and Android API 29+. Actual inference validated on Samsung Galaxy A26 5G (SM-A266B), Android API 37.",
            source = "https://qaihub-public-assets.s3.us-west-2.amazonaws.com/qai-hub-models/models/real_esrgan_general_x4v3/releases/v0.67.0/real_esrgan_general_x4v3-onnx-float.zip",
            license = "Model package metadata identifies BSD-3-Clause. License copy: licenses/REAL_ESRGAN_LICENSE.txt.",
            assets = listOf(
                ModelAssetRecord(
                    "real_esrgan_general_x4v3.onnx",
                    158_541L,
                    "ca44c913c9669c5e656d25bc900da6856e828b98422c17f31ddec69d99b331a0"
                ),
                ModelAssetRecord(
                    "real_esrgan_general_x4v3.data",
                    4_836_096L,
                    "512d0ec9940c2e9d85d27f2952f12a0b77b7841dc22df4ce9f3ea458bc98f37f"
                )
            )
        ),
        ModelCatalogEntry(
            id = "mediapipe-selfie-segmenter-float16",
            name = "MediaPipe Selfie Segmenter",
            release = "Google public asset alias: latest · float16 (SHA-256 pinned)",
            description = "On-device person/background category-mask model used to create a transparent foreground cutout.",
            supportedFeatures = listOf(
                "Person/background segmentation for still images",
                "Transparent PNG cutout",
                "Solid-colour or custom-photo background composition"
            ),
            runtime = "MediaPipe Tasks Vision Android 1.2.3 · IMAGE mode · CPU",
            precision = "Float16 TFLite",
            storage = "Bundled in app APK at assets/models/selfie_segmenter.tflite; no separate download required",
            compatibility = "LUMORA supports ARM64-v8a and Android API 29+. Actual inference validated on Samsung Galaxy A26 5G (SM-A266B), Android API 37.",
            source = "https://storage.googleapis.com/mediapipe-models/image_segmenter/selfie_segmenter/float16/latest/selfie_segmenter.tflite",
            license = "License copy: licenses/MEDIAPIPE_LICENSE.txt. Review upstream notices before redistribution.",
            assets = listOf(
                ModelAssetRecord(
                    "selfie_segmenter.tflite",
                    249_537L,
                    "191ac9529ae506ee0beefa6b2c945a172dab9d07d1e802a290a4e4038226658b"
                )
            )
        )
    )

    fun formatBytes(bytes: Long): String {
        require(bytes >= 0L)
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> String.format(java.util.Locale.ROOT, "%.1f KiB", bytes / 1024.0)
            else -> String.format(java.util.Locale.ROOT, "%.2f MiB", bytes / (1024.0 * 1024.0))
        }
    }
}