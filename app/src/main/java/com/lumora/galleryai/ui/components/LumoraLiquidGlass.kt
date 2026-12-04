package com.lumora.galleryai.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.lumora.galleryai.data.ThemeSettings
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Theme Studio glass/frost preferences shared by all liquid-glass components. */
val LocalLumoraGlassSettings = staticCompositionLocalOf { ThemeSettings() }

/** Reusable, original LUMORA interpretation of a liquid-glass container. */
@Composable
fun LumoraGlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    val surface = MaterialTheme.colorScheme.surface
    val accent = MaterialTheme.colorScheme.primary
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.45f
    val glass = LocalLumoraGlassSettings.current.glassIntensity.coerceIn(0f, 1f)
    val frost = LocalLumoraGlassSettings.current.blurIntensity.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .shadow((8f + glass * 10f).dp, shape, ambientColor = accent.copy(alpha = 0.045f + glass * 0.07f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (dark) 0.07f + glass * 0.13f else 0.40f + glass * 0.28f),
                        surface.copy(alpha = if (dark) 0.61f + frost * 0.30f else 0.49f + frost * 0.39f),
                        accent.copy(alpha = 0.025f + glass * 0.095f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (dark) 0.12f + glass * 0.26f else 0.40f + glass * 0.34f),
                        accent.copy(alpha = 0.08f + glass * 0.18f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.12f + glass * 0.10f)
                    )
                ),
                shape
            ),
        content = content
    )
}

/** High-contrast glass action used for important actions and viewer controls. */
@Composable
fun LumoraGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    filled: Boolean = true,
    danger: Boolean = false
) {
    val shape = RoundedCornerShape(18.dp)
    val glass = LocalLumoraGlassSettings.current.glassIntensity.coerceIn(0f, 1f)
    val frost = LocalLumoraGlassSettings.current.blurIntensity.coerceIn(0f, 1f)
    val accent = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val content = if (filled) {
        if (danger) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
    } else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (filled) Brush.linearGradient(
                    listOf(accent, accent.copy(alpha = 0.78f))
                ) else Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.54f + frost * 0.32f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f + frost * 0.32f)
                    )
                )
            )
            .border(
                1.dp,
                if (filled) Color.White.copy(alpha = 0.20f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.14f + glass * 0.24f),
                shape
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
            Text(text, color = content, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Compact round glass control, suitable for toolbars and floating controls. */
@Composable
fun LumoraGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    LumoraGlassPanel(modifier = modifier.size(46.dp), cornerRadius = 23) {
        Box(
            Modifier
                .size(46.dp)
                .clip(CircleShape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
                .semantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.46f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Subtle ambient colour field behind chrome and panels. Photo surfaces remain
 * untouched; this draws only soft radial pools on the page background.
 */
@Composable
fun LumoraAmbientBackdrop(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.45f
    val intensity = if (dark) 0.16f else 0.085f
    Canvas(modifier) {
        val radius = size.minDimension * 0.76f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = intensity), Color.Transparent),
                center = Offset(size.width * 0.92f, size.height * 0.10f),
                radius = radius
            ),
            radius = radius,
            center = Offset(size.width * 0.92f, size.height * 0.10f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = intensity * 0.72f), Color.Transparent),
                center = Offset(size.width * 0.02f, size.height * 0.76f),
                radius = radius * 0.84f
            ),
            radius = radius * 0.84f,
            center = Offset(size.width * 0.02f, size.height * 0.76f)
        )
    }
}

/** Rounded frosted selection capsule for presets, crop ratios and colour choices. */
@Composable
fun LumoraGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val accent = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline
    val glass = LocalLumoraGlassSettings.current.glassIntensity.coerceIn(0f, 1f)
    val frost = LocalLumoraGlassSettings.current.blurIntensity.coerceIn(0f, 1f)
    val shape = CircleShape
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.27f), accent.copy(alpha = 0.13f))
                ) else Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.50f + frost * 0.32f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f + frost * 0.32f)
                    )
                )
            )
            .border(
                1.dp,
                if (selected) accent.copy(alpha = 0.24f + glass * 0.35f) else outline.copy(alpha = 0.14f + glass * 0.16f),
                shape
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = when {
                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.46f)
                selected -> accent
                else -> MaterialTheme.colorScheme.onSurface
            },
            style = MaterialTheme.typography.labelLarge
        )
    }
}