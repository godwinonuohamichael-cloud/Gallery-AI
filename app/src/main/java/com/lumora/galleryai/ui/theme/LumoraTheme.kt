package com.lumora.galleryai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import com.lumora.galleryai.R
import com.lumora.galleryai.data.ThemeSettings

/**
 * Compose bridge to the Samsung Gallery 16 color tokens imported from the
 * reference APK. The source token resources remain namespaced with sgr_.
 *
 * Light/dark variants are selected here from LUMORA's own Theme Studio
 * setting, rather than relying on the Android system night qualifier.
 */
@Composable
fun LumoraTheme(settings: ThemeSettings, content: @Composable () -> Unit) {
    val useDarkAppearance = if (settings.followSystem) isSystemInDarkTheme() else settings.darkMode

    val gray01 = colorResource(R.color.sgr_basic_token_gray_01)
    val gray05 = colorResource(R.color.sgr_basic_token_gray_05)
    val gray10 = colorResource(R.color.sgr_basic_token_gray_10)
    val gray15 = colorResource(R.color.sgr_basic_token_gray_15)
    val gray20 = colorResource(R.color.sgr_basic_token_gray_20)
    val gray30 = colorResource(R.color.sgr_basic_token_gray_30)
    val gray50 = colorResource(R.color.sgr_basic_token_gray_50)
    val gray60 = colorResource(R.color.sgr_basic_token_gray_60)
    val gray70 = colorResource(R.color.sgr_basic_token_gray_70)
    val gray80 = colorResource(R.color.sgr_basic_token_gray_80)
    val gray90 = colorResource(R.color.sgr_basic_token_gray_90)
    val gray95 = colorResource(R.color.sgr_basic_token_gray_95)
    val gray100 = colorResource(R.color.sgr_basic_token_gray_100)

    val samsungBlue = colorResource(R.color.sgr_basic_token_primary_50)
    val samsungBlueHigh = colorResource(R.color.sgr_basic_token_primary_40)
    val samsungBlueLow = colorResource(R.color.sgr_basic_token_primary_60)
    val samsungRedLight = colorResource(R.color.sgr_basic_token_red_50)
    val samsungRedDark = colorResource(R.color.sgr_basic_token_red_30)

    // Keep the existing Theme Studio custom accent feature. The stock
    // Signature preset now uses Samsung Gallery's original primary blue.
    val accent = if (
        settings.preset == "Signature" ||
        settings.preset == "LUMORA Signature" ||
        settings.preset == "Samsung Gallery"
    ) samsungBlue else Color(settings.accentArgb)

    val scheme = if (useDarkAppearance) {
        darkColorScheme(
            primary = accent,
            onPrimary = gray01,
            primaryContainer = samsungBlue.copy(alpha = 0.22f),
            onPrimaryContainer = gray01,
            inversePrimary = samsungBlueLow,
            secondary = gray20,
            onSecondary = gray100,
            secondaryContainer = gray80,
            onSecondaryContainer = gray01,
            tertiary = samsungBlueHigh,
            onTertiary = gray100,
            background = gray100,
            onBackground = gray01,
            surface = gray95,
            onSurface = gray01,
            surfaceVariant = gray80,
            onSurfaceVariant = gray30,
            inverseSurface = gray01,
            inverseOnSurface = gray100,
            error = samsungRedDark,
            onError = gray100,
            errorContainer = samsungRedDark.copy(alpha = 0.20f),
            onErrorContainer = gray01,
            outline = gray50,
            outlineVariant = gray70,
            scrim = gray100
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = gray01,
            primaryContainer = samsungBlue.copy(alpha = 0.12f),
            onPrimaryContainer = samsungBlueLow,
            inversePrimary = samsungBlueHigh,
            secondary = gray70,
            onSecondary = gray01,
            secondaryContainer = gray15,
            onSecondaryContainer = gray100,
            tertiary = samsungBlueHigh,
            onTertiary = gray01,
            background = gray05,
            onBackground = gray100,
            surface = gray01,
            onSurface = gray100,
            surfaceVariant = gray15,
            onSurfaceVariant = gray60,
            inverseSurface = gray90,
            inverseOnSurface = gray01,
            error = samsungRedLight,
            onError = gray01,
            errorContainer = samsungRedLight.copy(alpha = 0.12f),
            onErrorContainer = samsungRedLight,
            outline = gray20,
            outlineVariant = gray10,
            scrim = gray100
        )
    }

    MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography) {
        Surface(
            color = scheme.background,
            contentColor = scheme.onBackground
        ) {
            content()
        }
    }
}