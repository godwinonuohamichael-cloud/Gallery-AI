package com.lumora.galleryai.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoAdjustmentsTest {
    @Test
    fun defaultAdjustmentsProduceAnIdentityMatrix() {
        val values = PhotoAdjustments().colorMatrixValues()
        assertEquals(20, values.size)
        val expected = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        values.indices.forEach { index ->
            assertEquals("matrix[$index]", expected[index], values[index], 0.0001f)
        }
    }

    @Test
    fun brightnessAddsTheSameOffsetToAllColourChannels() {
        val values = PhotoAdjustments(brightness = 0.2f).colorMatrixValues()
        assertEquals(51f, values[4], 0.001f)
        assertEquals(51f, values[9], 0.001f)
        assertEquals(51f, values[14], 0.001f)
    }

    @Test
    fun warmthShiftsRedAndBlueInOppositeDirections() {
        val values = PhotoAdjustments(warmth = 0.5f).colorMatrixValues()
        assertEquals(12f, values[4], 0.001f)
        assertEquals(0f, values[9], 0.001f)
        assertEquals(-12f, values[14], 0.001f)
    }

    @Test
    fun sliderValuesAreClampedAndFinite() {
        val values = PhotoAdjustments(
            brightness = 9f,
            contrast = -3f,
            saturation = 8f,
            warmth = -9f
        ).colorMatrixValues()
        assertEquals(20, values.size)
        assertTrue(values.all { it.isFinite() })
        assertEquals(0.5f, values[0] / (0.213f + 0.787f * 2f), 0.001f)
        assertEquals(63.75f + 128f * 0.5f, values[4] - (-12f), 0.01f)
    }

    @Test
    fun rotationNormalizesQuarterTurnsAndFullTurns() {
        assertEquals(90, PhotoAdjustments(rotationDegrees = 90).normalizedRotationDegrees())
        assertEquals(180, PhotoAdjustments(rotationDegrees = 180).normalizedRotationDegrees())
        assertEquals(270, PhotoAdjustments(rotationDegrees = 270).normalizedRotationDegrees())
        assertEquals(0, PhotoAdjustments(rotationDegrees = 360).normalizedRotationDegrees())
    }

    @Test
    fun rotationNormalizesNegativeAndMultipleTurns() {
        assertEquals(270, PhotoAdjustments(rotationDegrees = -90).normalizedRotationDegrees())
        assertEquals(90, PhotoAdjustments(rotationDegrees = 450).normalizedRotationDegrees())
    }
}