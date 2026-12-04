package com.lumora.galleryai.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelCatalogTest {
    @Test
    fun catalogContainsOnlyTheTwoBundledInferenceModels() {
        assertEquals(
            setOf("real-esrgan-general-x4v3", "mediapipe-selfie-segmenter-float16"),
            ModelCatalog.bundledModels.map { it.id }.toSet()
        )
    }

    @Test
    fun realEsrganAssetSizesAndPinnedHashesMatchTheModelRegistry() {
        val model = ModelCatalog.bundledModels.single { it.id == "real-esrgan-general-x4v3" }
        assertEquals(4_994_637L, model.totalAssetBytes)
        assertEquals(2, model.assets.size)
        assertEquals(
            "ca44c913c9669c5e656d25bc900da6856e828b98422c17f31ddec69d99b331a0",
            model.assets.first().sha256
        )
        assertEquals(
            "512d0ec9940c2e9d85d27f2952f12a0b77b7841dc22df4ce9f3ea458bc98f37f",
            model.assets.last().sha256
        )
    }

    @Test
    fun segmentationAssetSizeAndHashArePinned() {
        val model = ModelCatalog.bundledModels.single { it.id == "mediapipe-selfie-segmenter-float16" }
        assertEquals(249_537L, model.totalAssetBytes)
        assertEquals(
            "191ac9529ae506ee0beefa6b2c945a172dab9d07d1e802a290a4e4038226658b",
            model.assets.single().sha256
        )
    }

    @Test
    fun byteFormattingUsesBinaryUnits() {
        assertEquals("0 B", ModelCatalog.formatBytes(0))
        assertEquals("1.0 KiB", ModelCatalog.formatBytes(1024))
        assertEquals("4.76 MiB", ModelCatalog.formatBytes(4_994_637))
    }

    @Test
    fun eachInstalledModelListsAFeatureAndLocalRuntime() {
        ModelCatalog.bundledModels.forEach { model ->
            assertTrue(model.supportedFeatures.isNotEmpty())
            assertTrue(model.runtime.contains("CPU"))
            assertTrue(model.compatibility.contains("Android API 29+"))
        }
    }
}