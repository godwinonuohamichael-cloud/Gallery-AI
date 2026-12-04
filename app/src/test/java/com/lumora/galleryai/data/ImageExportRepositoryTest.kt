package com.lumora.galleryai.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageExportRepositoryTest {
    @Test
    fun backgroundDecodeUsesDestinationSizeForNormalLandscape() {
        val size = ImageExportRepository.calculateBackgroundDecodeSize(800, 600, 512, 512)
        assertEquals(682, size.width)
        assertEquals(512, size.height)
        assertTrue(size.width.toLong() * size.height.toLong() <= 900_000L)
    }

    @Test
    fun backgroundDecodeCapsLargeLandscapeToNineHundredThousandPixels() {
        val size = ImageExportRepository.calculateBackgroundDecodeSize(6000, 4000, 512, 512)
        assertEquals(768, size.width)
        assertEquals(512, size.height)
        assertTrue(size.width.toLong() * size.height.toLong() <= 900_000L)
    }

    @Test
    fun backgroundDecodeCapsExtremePanoramaEvenWhenUpscalingWillBeNeeded() {
        val size = ImageExportRepository.calculateBackgroundDecodeSize(40_000, 1_000, 512, 512)
        assertEquals(6_000, size.width)
        assertEquals(150, size.height)
        assertTrue(size.width.toLong() * size.height.toLong() <= 900_000L)
    }

    @Test
    fun smallBackgroundIsNotUpscaledDuringDecode() {
        val size = ImageExportRepository.calculateBackgroundDecodeSize(200, 100, 512, 512)
        assertEquals(200, size.width)
        assertEquals(100, size.height)
    }

    @Test
    fun twoTimesPhotoZoomStillRespectsBackgroundMemoryBudget() {
        val size = ImageExportRepository.calculateBackgroundDecodeSize(
            6000, 4000, 512, 512, zoom = 2f
        )
        assertEquals(1161, size.width)
        assertEquals(774, size.height)
        assertTrue(size.width.toLong() * size.height.toLong() <= 900_000L)
    }

    @Test
    fun photoBackgroundUsesCenteredCoverCropByDefault() {
        val bounds = ImageExportRepository.calculatePhotoBackgroundBounds(
            800, 600, 512, 512, 1f, 0f, 0f
        )
        assertEquals(-85.333f, bounds.left, 0.01f)
        assertEquals(0f, bounds.top, 0.01f)
        assertEquals(597.333f, bounds.right, 0.02f)
        assertEquals(512f, bounds.bottom, 0.01f)
    }

    @Test
    fun photoBackgroundZoomIncreasesCropWhileKeepingCenterByDefault() {
        val bounds = ImageExportRepository.calculatePhotoBackgroundBounds(
            800, 600, 512, 512, 2f, 0f, 0f
        )
        assertEquals(-426.667f, bounds.left, 0.02f)
        assertEquals(-256f, bounds.top, 0.02f)
        assertEquals(938.667f, bounds.right, 0.03f)
        assertEquals(768f, bounds.bottom, 0.02f)
    }

    @Test
    fun photoBackgroundHorizontalPositionMovesCropToBothEdges() {
        val left = ImageExportRepository.calculatePhotoBackgroundBounds(
            800, 600, 512, 512, 1f, -1f, 0f
        )
        val right = ImageExportRepository.calculatePhotoBackgroundBounds(
            800, 600, 512, 512, 1f, 1f, 0f
        )
        assertEquals(0f, left.left, 0.01f)
        assertEquals(682.667f, left.right, 0.02f)
        assertEquals(-170.667f, right.left, 0.02f)
        assertEquals(512f, right.right, 0.01f)
    }

    @Test
    fun photoBackgroundVerticalPositionMovesCropToBothEdges() {
        val top = ImageExportRepository.calculatePhotoBackgroundBounds(
            600, 800, 512, 512, 1f, 0f, -1f
        )
        val bottom = ImageExportRepository.calculatePhotoBackgroundBounds(
            600, 800, 512, 512, 1f, 0f, 1f
        )
        assertEquals(0f, top.top, 0.01f)
        assertEquals(682.667f, top.bottom, 0.02f)
        assertEquals(-170.667f, bottom.top, 0.02f)
        assertEquals(512f, bottom.bottom, 0.01f)
    }

    @Test
    fun originalCropPresetPreservesEntireSource() {
        val crop = ImageExportRepository.calculateCenterCropRect(1600, 900, null)
        assertEquals(0, crop.left)
        assertEquals(0, crop.top)
        assertEquals(1600, crop.right)
        assertEquals(900, crop.bottom)
    }

    @Test
    fun squareCropCentersHorizontallyOnLandscapePhoto() {
        val crop = ImageExportRepository.calculateCenterCropRect(1600, 900, 1f)
        assertEquals(350, crop.left)
        assertEquals(0, crop.top)
        assertEquals(1250, crop.right)
        assertEquals(900, crop.bottom)
        assertEquals(900, crop.width)
        assertEquals(900, crop.height)
    }

    @Test
    fun portraitFourByFiveCropCentersOnLandscapePhoto() {
        val crop = ImageExportRepository.calculateCenterCropRect(1600, 900, 4f / 5f)
        assertEquals(440, crop.left)
        assertEquals(0, crop.top)
        assertEquals(1160, crop.right)
        assertEquals(900, crop.bottom)
        assertEquals(720, crop.width)
        assertEquals(900, crop.height)
    }

    @Test
    fun landscapeSixteenByNineCropCentersVerticallyOnPortraitPhoto() {
        val crop = ImageExportRepository.calculateCenterCropRect(900, 1600, 16f / 9f)
        assertEquals(0, crop.left)
        assertEquals(547, crop.top)
        assertEquals(900, crop.right)
        assertEquals(1053, crop.bottom)
        assertEquals(900, crop.width)
        assertEquals(506, crop.height)
    }

    @Test
    fun lowMemoryPhotoBackgroundDecodeUsesTheFourHundredFiftyThousandPixelCap() {
        val standard = ImageExportRepository.calculateBackgroundDecodeSize(
            6000, 4000, 6000, 4000, 1f, 900_000.0
        )
        val lowMemory = ImageExportRepository.calculateBackgroundDecodeSize(
            6000, 4000, 6000, 4000, 1f, 450_000.0
        )
        val standardPixels = standard.width.toLong() * standard.height.toLong()
        val lowMemoryPixels = lowMemory.width.toLong() * lowMemory.height.toLong()
        assertTrue(standardPixels <= 900_000L)
        assertTrue(lowMemoryPixels <= 450_000L)
        assertTrue(lowMemoryPixels < standardPixels)
    }

}