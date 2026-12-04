package com.lumora.galleryai.data

import kotlin.math.floor
import kotlin.math.sqrt

data class BoundedDecodeSize(val width: Int, val height: Int) {
    val pixelCount: Long get() = width.toLong() * height.toLong()
}

/**
 * Shared decode budgets for local image operations. Low-memory mode deliberately
 * trades some source detail for lower peak bitmap memory.
 */
object ProcessingMemoryBudget {
    const val STANDARD_MAX_INPUT_PIXELS = 900_000L
    const val LOW_MEMORY_MAX_INPUT_PIXELS = 450_000L

    fun maxInputPixels(lowMemoryMode: Boolean): Long =
        if (lowMemoryMode) LOW_MEMORY_MAX_INPUT_PIXELS else STANDARD_MAX_INPUT_PIXELS

    fun calculateDecodeSize(
        sourceWidth: Int,
        sourceHeight: Int,
        maxInputPixels: Long = STANDARD_MAX_INPUT_PIXELS
    ): BoundedDecodeSize {
        require(sourceWidth > 0 && sourceHeight > 0) { "Source dimensions must be positive" }
        require(maxInputPixels > 0L) { "Pixel budget must be positive" }

        val originalPixels = sourceWidth.toLong() * sourceHeight.toLong()
        if (originalPixels <= maxInputPixels) {
            return BoundedDecodeSize(sourceWidth, sourceHeight)
        }

        val scale = sqrt(maxInputPixels.toDouble() / originalPixels.toDouble())
        var width = floor(sourceWidth * scale).toInt().coerceAtLeast(1)
        var height = floor(sourceHeight * scale).toInt().coerceAtLeast(1)

        // Flooring usually places the result below the budget. Correct any
        // floating-point boundary overshoot without changing source aspect
        // more than necessary.
        while (width.toLong() * height.toLong() > maxInputPixels) {
            if (width >= height && width > 1) width-- else if (height > 1) height-- else break
        }
        return BoundedDecodeSize(width, height)
    }
}