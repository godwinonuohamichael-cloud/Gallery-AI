package com.lumora.galleryai.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.graphics.drawscope.Stroke
import com.lumora.galleryai.data.ThemeSettings
import dev.blurengine.mrsluffy.compose.blurSurface

/** Visual preferences shared by every LUMORA glass component. */
val LocalLumoraGlassSettings = staticCompositionLocalOf { ThemeSettings() }

/**
 * Real-time frosted surface. Blur Engine captures the window behind the panel;
 * its liquid-glass shader supplies rim light, gloss and (on API 33+) refraction.
 * The translucent overlays below tune the same material to LUMORA's violet/aqua palette.
 */
@Composable
fun LumoraGlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    blurRadius: Int = 22,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    val surface = MaterialTheme.colorScheme.surface
    val accent = MaterialTheme.colorScheme.primary
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.45f
    val glass = LocalLumoraGlassSettings.current.glassIntensity.coerceIn(0f, 1f)
    val frost = LocalLumoraGlassSettings.current.blurIntensity.coerceIn(0f, 1f)
    val effectiveRadius = (blurRadius * (0.55f + frost * 0.8f)).coerceIn(8f, 40f)
    val elevatedModifier = modifier.shadow(
        if (blurRadius >= 24) (7f + glass * 7f).dp else 2.dp,
        shape,
        ambientColor = accent.copy(alpha = if (blurRadius >= 24) 0.12f else 0.045f)
    )
    // Keep full backdrop capture for a few large glass planes only. Repeated
    // buttons, chips and tiles use the same frosted/rim-lit material without
    // creating dozens of continuously refreshed blur captures while scrolling.
    val glassModifier = if (blurRadius >= 24) {
        elevatedModifier.blurSurface {
            radius = effectiveRadius.dp
            tint(surface.copy(alpha = if (dark) 0.18f + frost * 0.12f else 0.10f + frost * 0.10f))
            saturation = 1.26f
            brightness = if (dark) 1.06f else 1.02f
            downsample = 6
            cornerRadius(cornerRadius.dp)
            glass(
                refraction = (8f + glass * 9f).dp,
                edgeWidth = (10f + glass * 10f).dp,
                dispersion = 0.26f + glass * 0.16f,
                highlight = 0.76f + glass * 0.20f,
                gloss = 0.13f + glass * 0.12f
            )
        }
    } else {
        elevatedModifier
    }
    Box(
        modifier = glassModifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (dark) 0.045f + glass * 0.075f else 0.15f + glass * 0.13f),
                        surface.copy(alpha = if (dark) 0.24f + frost * 0.10f else 0.18f + frost * 0.12f),
                        accent.copy(alpha = 0.025f + glass * 0.055f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (dark) 0.44f + glass * 0.18f else 0.68f),
                        accent.copy(alpha = 0.13f + glass * 0.16f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.14f + glass * 0.08f)
                    )
                ),
                shape
            ),
        content = {
            Canvas(Modifier.matchParentSize()) {
                // Subtle travelling-light look without a continuously-running animation.
                drawLine(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.Transparent)
                    ),
                    Offset(size.width * 0.12f, 1.dp.toPx()),
                    Offset(size.width * 0.88f, 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.035f), Color.Transparent, accent.copy(alpha = 0.025f))
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.dp.toPx())
                )
            }
            content()
        }
    )
}

/** Pill/rounded glass action button with consistent press feedback and accessibility. */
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
    val accent = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val foreground = if (filled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 620f),
        label = "glass_button_press"
    )
    LumoraGlassPanel(
        modifier = modifier
            .graphicsScaleCompat(scale)
            .clip(shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .semantics { contentDescription = text },
        cornerRadius = 18,
        blurRadius = 15
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    if (filled) Brush.linearGradient(
                        listOf(accent.copy(alpha = 0.90f), accent.copy(alpha = 0.62f), accent.copy(alpha = 0.76f))
                    ) else Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.055f), Color.Transparent, accent.copy(alpha = 0.045f))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = if (enabled) foreground else foreground.copy(alpha = 0.45f), modifier = Modifier.size(18.dp))
                }
                Text(
                    text,
                    modifier = Modifier.weight(1f, fill = false),
                    color = if (enabled) foreground else foreground.copy(alpha = 0.45f),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Compact glass control for toolbars and floating controls. */
@Composable
fun LumoraGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    LumoraGlassPanel(
        modifier = modifier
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
        cornerRadius = 23,
        blurRadius = 16
    ) {
        Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.40f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** LUMORA palette light-field behind the gallery; no live photo content is blurred here. */
@Composable
fun LumoraAmbientBackdrop(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.45f
    val intensity = if (dark) 0.17f else 0.09f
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

/** Frosted selection capsule. */
@Composable
fun LumoraGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val accent = MaterialTheme.colorScheme.primary
    LumoraGlassPanel(
        modifier = modifier
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        cornerRadius = 99,
        blurRadius = 13
    ) {
        Box(
            Modifier
                .background(if (selected) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.035f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                color = when {
                    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                    selected -> accent
                    else -> MaterialTheme.colorScheme.onSurface
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/** Frosted search/input field; avoids default Material text-field chrome. */
@Composable
fun LumoraGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = Icons.Outlined.Search,
    enabled: Boolean = true,
    singleLine: Boolean = true
) {
    LumoraGlassPanel(modifier = modifier.fillMaxWidth(), cornerRadius = 18, blurRadius = 18) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
            Box(Modifier.weight(1f)) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.80f), style = MaterialTheme.typography.bodyLarge)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    singleLine = singleLine,
                    textStyle = MaterialTheme.typography.bodyLarge.merge(TextStyle(color = MaterialTheme.colorScheme.onSurface)),
                    cursorBrush = Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** GPU-light custom glass slider, with pointer and accessibility support. */
@Composable
fun LumoraGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val currentChange by rememberUpdatedState(onValueChange)
    val range = valueRange.endInclusive - valueRange.start
    val fraction = if (range <= 0f) 0f else ((value - valueRange.start) / range).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(fraction, spring(dampingRatio = 0.9f, stiffness = 900f), label = "glass_slider_thumb")
    val accent = MaterialTheme.colorScheme.primary
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .pointerInput(valueRange, enabled) {
                if (enabled) detectTapGestures { offset ->
                    currentChange(valueRange.start + (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) * range)
                }
            }
            .pointerInput(valueRange, enabled) {
                if (enabled) detectDragGestures { change, _ ->
                    change.consume()
                    currentChange(valueRange.start + (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) * range)
                }
            }
            .semantics {
                progressBarRangeInfo = androidx.compose.ui.semantics.ProgressBarRangeInfo(value, valueRange)
                if (enabled) {
                    setProgress { requested ->
                        currentChange(requested.coerceIn(valueRange.start, valueRange.endInclusive))
                        true
                    }
                }
            }
    ) {
        val thumbSize = 18.dp
        val usableWidth = (maxWidth - thumbSize).coerceAtLeast(0.dp)
        Box(
            Modifier.align(Alignment.CenterStart).fillMaxWidth().height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
        )
        Box(
            Modifier.align(Alignment.CenterStart).fillMaxWidth(animatedFraction).height(6.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(accent, MaterialTheme.colorScheme.secondary)))
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = usableWidth * animatedFraction)
                .size(thumbSize)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.dp, accent, CircleShape)
        )
    }
}

/** Glass toggle switch with a spring-driven thumb. */
@Composable
fun LumoraGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val accent = MaterialTheme.colorScheme.primary
    val track by animateColorAsState(
        if (checked) accent.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        label = "glass_switch_track"
    )
    val offset by animateFloatAsState(if (checked) 1f else 0f, spring(dampingRatio = 0.8f, stiffness = 650f), label = "glass_switch_thumb")
    LumoraGlassPanel(
        modifier = modifier
            .size(width = 54.dp, height = 32.dp)
            .clip(CircleShape)
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        cornerRadius = 99,
        blurRadius = 12
    ) {
        Box(Modifier.fillMaxWidth().height(32.dp).background(track.copy(alpha = 0.52f))) {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = (4f + offset * 22f).dp)
                    .size(24.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

/** Frosted indeterminate progress for inference stages without a known percentage. */
@Composable
fun LumoraGlassIndeterminateProgress(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "glass_indeterminate_progress")
    val travel by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing)
        ),
        label = "glass_indeterminate_progress_travel"
    )
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
    ) {
        val segmentWidth = maxWidth * 0.34f
        Box(
            Modifier
                .fillMaxHeight()
                .width(segmentWidth)
                .offset(x = (maxWidth - segmentWidth) * travel)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
        )
    }
}

/** Lightweight frosted progress line, used instead of stock progress indicators. */
@Composable
fun LumoraGlassProgress(progress: Float, modifier: Modifier = Modifier) {
    val fraction = progress.coerceIn(0f, 1f)
    Box(modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f))) {
        Box(
            Modifier.fillMaxWidth(fraction).height(6.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
        )
    }
}

// Tiny graphics helper used by the shared glass action button.
private fun Modifier.graphicsScaleCompat(scale: Float) = graphicsLayer {
    scaleX = scale
    scaleY = scale
}

[executed on device: Glory_Uju (c6f6f27d-73fa-4090-a1c6-56ac283418b3)]