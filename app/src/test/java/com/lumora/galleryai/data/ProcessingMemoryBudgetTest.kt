package com.lumora.galleryai.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProcessingMemoryBudgetTest {
    @Test
    fun standardAndLowMemoryProfilesUseDifferentPersistentBudgets() {
        assertEquals(900_000L, ProcessingMemoryBudget.maxInputPixels(false))
        assertEquals(450_000L, ProcessingMemoryBudget.maxInputPixels(true))
    }

    @Test
    fun imagesBelowBudgetKeepTheirOriginalDimensions() {
        assertEquals(
            BoundedDecodeSize(1200, 600),
            ProcessingMemoryBudget.calculateDecodeSize(1200, 600, 900_000L)
        )
        assertEquals(
            BoundedDecodeSize(600, 600),
            ProcessingMemoryBudget.calculateDecodeSize(600, 600, 450_000L)
        )
    }

    @Test
    fun largeImagesAreReducedWithinStandardBudget() {
        val result = ProcessingMemoryBudget.calculateDecodeSize(6000, 4000, 900_000L)
        assertTrue(result.width > 0 && result.height > 0)
        assertTrue(result.pixelCount <= 900_000L)
        assertTrue(result.width.toDouble() / result.height.toDouble() > 1.49)
    }

    @Test
    fun lowMemoryBudgetProducesSmallerDecodeThanStandardBudget() {
        val standard = ProcessingMemoryBudget.calculateDecodeSize(6000, 4000, 900_000L)
        val lowMemory = ProcessingMemoryBudget.calculateDecodeSize(6000, 4000, 450_000L)
        assertTrue(lowMemory.pixelCount <= 450_000L)
        assertTrue(lowMemory.pixelCount < standard.pixelCount)
    }

    @Test
    fun veryThinPanoramaStillKeepsAtLeastOnePixelPerDimension() {
        val result = ProcessingMemoryBudget.calculateDecodeSize(40000, 1, 450_000L)
        assertTrue(result.width >= 1)
        assertEquals(1, result.height)
        assertTrue(result.pixelCount <= 450_000L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroPixelBudgetIsRejected() {
        ProcessingMemoryBudget.calculateDecodeSize(10, 10, 0L)
    }
}