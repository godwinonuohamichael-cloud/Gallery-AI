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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.lumora.galleryai.data.ThemeSettings

@Composable
fun GlassSurface(
    settings: ThemeSettings,
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    val base = MaterialTheme.colorScheme.surface
    val alpha = 0.38f + settings.glassIntensity * 0.42f
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        base.copy(alpha = alpha),
                        base.copy(alpha = alpha * 0.88f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.055f + settings.glassIntensity * 0.07f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.055f))
                ),
                shape = shape
            ),
        content = content
    )
}