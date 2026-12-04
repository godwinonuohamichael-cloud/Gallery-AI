package com.lumora.galleryai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lumora.galleryai.data.ThemeSettings
import com.lumora.galleryai.ui.components.LumoraBackHeader

private data class ThemePreset(val name: String, val accent: Long, val dark: Boolean)

private val accentPalette = listOf(
    0xFF387AFFL, 0xFF598FFFL, 0xFF2E65D4L, 0xFF88D7C9L,
    0xFFFFA8C4L, 0xFFFFB36BL, 0xFFB8D68DL, 0xFFD0D1DCL,
    0xFF7565D8L, 0xFF367E78L, 0xFFC99A70L, 0xFFE16F64L
)

private val presets = listOf(
    ThemePreset("Signature", 0xFF387AFF, true),
    ThemePreset("Midnight", 0xFF86A9FF, true),
    ThemePreset("Obsidian", 0xFFD0D1DC, true),
    ThemePreset("Aurora", 0xFF88D7C9, true),
    ThemePreset("Arctic Glass", 0xFF8FC8F4, true),
    ThemePreset("Silver Mist", 0xFF8794B7, false),
    ThemePreset("Warm Sand", 0xFFC99A70, false),
    ThemePreset("Pure Light", 0xFF7565D8, false)
)

@Composable
fun ThemeStudioScreen(
    settings: ThemeSettings,
    onChange: (ThemeSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        LumoraBackHeader(
            eyebrow = "PERSONALIZATION",
            title = "Theme Studio",
            subtitle = "Choose a look that feels right for your library.",
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        )
        Column(
            Modifier.fillMaxSize().padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(26.dp)
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text("Live appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        listOf(if (settings.preset == "LUMORA Signature" || settings.preset == "Signature") Color(0xFF387AFF) else Color(settings.accentArgb), MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)).forEach { color ->
                            Spacer(Modifier.weight(1f).height(58.dp).clip(RoundedCornerShape(14.dp)).background(color))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(settings.preset, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("Changes apply immediately and are saved on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Choose a style", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    presets.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { preset ->
                                FilterChip(
                                    selected = settings.preset == preset.name || (preset.name == "Signature" && settings.preset == "LUMORA Signature"),
                                    onClick = {
                                        onChange(settings.copy(
                                            preset = preset.name,
                                            accentArgb = preset.accent,
                                            darkMode = preset.dark,
                                            followSystem = false
                                        ))
                                    },
                                    label = { Text(preset.name) },
                                    leadingIcon = {
                                        Spacer(Modifier.size(12.dp).clip(CircleShape).background(Color(preset.accent)))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                val systemDark = isSystemInDarkTheme()
                val activeLabel = if (settings.followSystem) {
                    "Following Android system · ${if (systemDark) "Dark" else "Light"}"
                } else if (settings.darkMode) "Dark appearance" else "Light appearance"
                Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(activeLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = settings.followSystem,
                        onClick = { onChange(settings.copy(followSystem = true)) },
                        label = { Text("System") }
                    )
                    FilterChip(
                        selected = !settings.followSystem && settings.darkMode,
                        onClick = { onChange(settings.copy(followSystem = false, darkMode = true)) },
                        label = { Text("Dark") }
                    )
                    FilterChip(
                        selected = !settings.followSystem && !settings.darkMode,
                        onClick = { onChange(settings.copy(followSystem = false, darkMode = false)) },
                        label = { Text("Light") }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Accent colour", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Choose a custom accent. It updates across the app and is saved automatically.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    accentPalette.forEach { colorValue ->
                        val selected = settings.accentArgb == colorValue
                        Spacer(
                            Modifier.size(42.dp)
                                .clip(CircleShape)
                                .background(Color(colorValue))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable {
                                    onChange(settings.copy(preset = "Custom", accentArgb = colorValue))
                                }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Liquid Glass", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Surface intensity · ${(settings.glassIntensity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(value = settings.glassIntensity, onValueChange = { onChange(settings.copy(glassIntensity = it)) })
                Text("Backdrop softness · ${(settings.blurIntensity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(value = settings.blurIntensity, onValueChange = { onChange(settings.copy(blurIntensity = it)) })
                Text("Glass currently uses a translucent layered treatment; true backdrop blur will be enabled only where the device rendering path is verified.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Row(Modifier.fillMaxWidth().padding(bottom = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Reduce motion", style = MaterialTheme.typography.titleSmall)
                    Text("Favor simpler transitions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = settings.reducedMotion, onCheckedChange = { onChange(settings.copy(reducedMotion = it)) })
            }
        }
    }
}