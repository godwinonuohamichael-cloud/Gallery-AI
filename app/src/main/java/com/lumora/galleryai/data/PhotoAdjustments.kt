package com.lumora.galleryai.data

/**
 * Non-destructive values for a standard photo adjustment pass.
 * Values are normalized for UI sliders; the source file is never modified.
 */
enum class PhotoCropPreset(val label: String, val aspectRatio: Float?) {
    ORIGINAL("Original", null),
    SQUARE("Square", 1f),
    PORTRAIT_4_5("4:5", 4f / 5f),
    LANDSCAPE_16_9("16:9", 16f / 9f)
}

data class PhotoAdjustments(
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val warmth: Float = 0f,
    val rotationDegrees: Int = 0,
    val cropPreset: PhotoCropPreset = PhotoCropPreset.ORIGINAL
) {
    fun normalizedRotationDegrees(): Int =
        ((rotationDegrees % 360) + 360) % 360

    fun colorMatrixValues(): FloatArray {
        val b = brightness.coerceIn(-0.25f, 0.25f)
        val c = contrast.coerceIn(0.5f, 1.5f)
        val s = saturation.coerceIn(0f, 2f)
        val w = warmth.coerceIn(-0.5f, 0.5f)

        val red = 0.213f + 0.787f * s
        val redGreen = 0.715f - 0.715f * s
        val redBlue = 0.072f - 0.072f * s
        val greenRed = 0.213f - 0.213f * s
        val green = 0.715f + 0.285f * s
        val greenBlue = 0.072f - 0.072f * s
        val blueRed = 0.213f - 0.213f * s
        val blueGreen = 0.715f - 0.715f * s
        val blue = 0.072f + 0.928f * s
        val neutralOffset = 128f * (1f - c) + b * 255f

        return floatArrayOf(
            red * c, redGreen * c, redBlue * c, 0f, neutralOffset + w * 24f,
            greenRed * c, green * c, greenBlue * c, 0f, neutralOffset,
            blueRed * c, blueGreen * c, blue * c, 0f, neutralOffset - w * 24f,
            0f, 0f, 0f, 1f, 0f
        )
    }

    companion object {
        fun identityValues(): FloatArray = PhotoAdjustments().colorMatrixValues()
    }
}