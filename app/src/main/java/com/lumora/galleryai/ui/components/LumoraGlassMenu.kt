package com.lumora.galleryai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

private data class QuickAction(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val action: () -> Unit
)

/**
 * Compact LUMORA quick panel. Main destinations stay in the bottom navigation;
 * appearance and model controls live inside Settings, so this panel has no duplicates.
 */
@Composable
fun LumoraGlassMenuSheet(
    onDismiss: () -> Unit,
    onFavorites: () -> Unit,
    onSettings: () -> Unit
) {
    val actions = listOf(
        QuickAction("Favourites", "Your saved photos", Icons.Outlined.FavoriteBorder, onFavorites),
        QuickAction("Settings", "Appearance, AI and performance", Icons.Outlined.Settings, onSettings)
    )

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.42f))
                .clickable(onClick = onDismiss)
        )
        LumoraGlassPanel(
            modifier = Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            cornerRadius = 30,
            blurRadius = 32
        ) {
            Column(
                Modifier.fillMaxWidth().padding(start = 17.dp, end = 17.dp, top = 14.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(width = 42.dp, height = 4.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.34f))
                    )
                    Icon(
                        Icons.Outlined.Close,
                        contentDescription = "Close menu",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterEnd).size(22.dp).clickable(onClick = onDismiss)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("LUMORA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text("Quick access", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Your shortcuts. Nothing repeated.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                actions.forEach { item ->
                    LumoraGlassPanel(
                        modifier = Modifier.fillMaxWidth().clickable(onClick = item.action),
                        cornerRadius = 20,
                        blurRadius = 18
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            Box(
                                Modifier.size(42.dp).clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text(
                                    item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Text("›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
            }
        }
    }
}

[executed on device: Glory_Uju (c6f6f27d-73fa-4090-a1c6-56ac283418b3)]