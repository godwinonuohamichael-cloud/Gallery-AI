package com.lumora.galleryai.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.lumoraStore by preferencesDataStore(name = "lumora_preferences")

private const val SAMSUNG_GALLERY_BLUE: Long = 0xFF387AFF

data class ThemeSettings(
    val preset: String = "LUMORA Signature",
    val darkMode: Boolean = true,
    val followSystem: Boolean = false,
    val accentArgb: Long = SAMSUNG_GALLERY_BLUE,
    val glassIntensity: Float = 0.72f,
    val blurIntensity: Float = 0.24f,
    val reducedMotion: Boolean = false
)

class ThemeStore(private val context: Context) {
    private object Keys {
        val preset = stringPreferencesKey("theme_preset")
        val dark = booleanPreferencesKey("dark_mode")
        val followSystem = booleanPreferencesKey("follow_system_theme")
        val accent = longPreferencesKey("accent_argb")
        val glass = floatPreferencesKey("glass_intensity")
        val blur = floatPreferencesKey("blur_intensity")
        val reducedMotion = booleanPreferencesKey("reduced_motion")
    }

    val settings = context.lumoraStore.data.map { p ->
        ThemeSettings(
            preset = p[Keys.preset] ?: "LUMORA Signature",
            darkMode = p[Keys.dark] ?: true,
            followSystem = p[Keys.followSystem] ?: false,
            accentArgb = p[Keys.accent] ?: SAMSUNG_GALLERY_BLUE,
            glassIntensity = p[Keys.glass] ?: 0.72f,
            blurIntensity = p[Keys.blur] ?: 0.24f,
            reducedMotion = p[Keys.reducedMotion] ?: false
        )
    }

    suspend fun update(transform: (ThemeSettings) -> ThemeSettings) {
        context.lumoraStore.edit { p ->
            val current = ThemeSettings(
                preset = p[Keys.preset] ?: "LUMORA Signature",
                darkMode = p[Keys.dark] ?: true,
                followSystem = p[Keys.followSystem] ?: false,
                accentArgb = p[Keys.accent] ?: SAMSUNG_GALLERY_BLUE,
                glassIntensity = p[Keys.glass] ?: 0.72f,
                blurIntensity = p[Keys.blur] ?: 0.24f,
                reducedMotion = p[Keys.reducedMotion] ?: false
            )
            val next = transform(current)
            p[Keys.preset] = next.preset
            p[Keys.dark] = next.darkMode
            p[Keys.followSystem] = next.followSystem
            p[Keys.accent] = next.accentArgb
            p[Keys.glass] = next.glassIntensity.coerceIn(0f, 1f)
            p[Keys.blur] = next.blurIntensity.coerceIn(0f, 1f)
            p[Keys.reducedMotion] = next.reducedMotion
        }
    }
}