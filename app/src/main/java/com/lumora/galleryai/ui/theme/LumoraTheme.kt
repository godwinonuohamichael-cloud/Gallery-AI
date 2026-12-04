package com.lumora.galleryai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import com.lumora.galleryai.ui.components.LumoraAmbientBackdrop
import com.lumora.galleryai.ui.components.LocalLumoraGlassSettings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.lumora.galleryai.data.ThemeSettings

/**
 * LUMORA's original visual language: deep ink, luminous violet, cool aqua,
 * and softly layered glass. No Samsung Gallery resource tokens are used.
 */
@Composable
fun LumoraTheme(settings: ThemeSettings, content: @Composable () -> Unit) {
    val dark = if (settings.followSystem) isSystemInDarkTheme() else settings.darkMode
    val accent = Color(settings.accentArgb)

    val scheme = if (dark) {
        val background = Color(0xFF090C16)
        val surface = Color(0xFF111827)
        val surfaceVariant = Color(0xFF1C2638)
        val foreground = Color(0xFFF1F3FA)
        val muted = Color(0xFFA4AEC2)
        darkColorScheme(
            primary = accent,
            onPrimary = Color(0xFF11101C),
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = Color(0xFFE8E3FF),
            inversePrimary = Color(0xFF6553C8),
            secondary = Color(0xFF79D9D0),
            onSecondary = Color(0xFF08211F),
            secondaryContainer = Color(0xFF173B3A),
            onSecondaryContainer = Color(0xFFB9F2EC),
            tertiary = Color(0xFFFFC18D),
            onTertiary = Color(0xFF2B1608),
            background = background,
            onBackground = foreground,
            surface = surface,
            onSurface = foreground,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = muted,
            inverseSurface = Color(0xFFE9ECF5),
            inverseOnSurface = Color(0xFF1B2230),
            error = Color(0xFFFF7B83),
            onError = Color(0xFF2B090D),
            errorContainer = Color(0xFF542027),
            onErrorContainer = Color(0xFFFFDADF),
            outline = Color(0xFF58647A),
            outlineVariant = Color(0xFF303B50),
            scrim = Color(0x99030710)
        )
    } else {
        val background = Color(0xFFF3F5FB)
        val surface = Color(0xFFFCFDFF)
        val surfaceVariant = Color(0xFFE9EDF6)
        val foreground = Color(0xFF171B2A)
        val muted = Color(0xFF687187)
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.13f),
            onPrimaryContainer = Color(0xFF352A77),
            inversePrimary = Color(0xFFC6BEFF),
            secondary = Color(0xFF287D78),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFD5F2EE),
            onSecondaryContainer = Color(0xFF123E3B),
            tertiary = Color(0xFFAA5F2D),
            onTertiary = Color.White,
            background = background,
            onBackground = foreground,
            surface = surface,
            onSurface = foreground,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = muted,
            inverseSurface = Color(0xFF242A39),
            inverseOnSurface = Color(0xFFF4F6FC),
            error = Color(0xFFB32635),
            onError = Color.White,
            errorContainer = Color(0xFFFFDADF),
            onErrorContainer = Color(0xFF790B1B),
            outline = Color(0xFF9AA4B8),
            outlineVariant = Color(0xFFD4DAE6),
            scrim = Color(0x66070A12)
        )
    }

    val shapes = Shapes(
        extraSmall = RoundedCornerShape(10.dp),
        small = RoundedCornerShape(16.dp),
        medium = RoundedCornerShape(22.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(34.dp)
    )

    MaterialTheme(colorScheme = scheme, shapes = shapes, typography = MaterialTheme.typography) {
        CompositionLocalProvider(LocalLumoraGlassSettings provides settings) {
            Surface(color = scheme.background, contentColor = scheme.onBackground) {
                Box(Modifier.fillMaxSize()) {
                    LumoraAmbientBackdrop(Modifier.fillMaxSize())
                    content()
                }
            }
        }
    }
}