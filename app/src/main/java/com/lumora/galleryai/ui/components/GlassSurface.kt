package com.lumora.galleryai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lumora.galleryai.data.ThemeSettings

/**
 * Lightweight native-glass panel. The layers approximate the Aceternity
 * liquid-glass treatment without expensive real-time backdrop capture.
 */
@Composable
fun GlassSurface(
    settings: ThemeSettings,
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    val base = MaterialTheme.colorScheme.surface
    val accent = MaterialTheme.colorScheme.primary
    val intensity = settings.glassIntensity.coerceIn(0f, 1f)
    val alpha = 0.58f + intensity * 0.34f

    Box(
        modifier = modifier
            .shadow(12.dp, shape, ambientColor = Color.Black.copy(alpha = 0.12f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (settings.darkMode) 0.105f else 0.78f),
                        base.copy(alpha = alpha),
                        accent.copy(alpha = 0.035f + intensity * 0.085f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (settings.darkMode) 0.24f else 0.84f),
                        accent.copy(alpha = 0.15f + intensity * 0.08f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.17f)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}