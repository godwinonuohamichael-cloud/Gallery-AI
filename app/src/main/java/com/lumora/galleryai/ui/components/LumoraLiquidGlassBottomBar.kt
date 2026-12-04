package com.lumora.galleryai.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.graphicsLayer

private data class LumoraNavItem(
    val label: String,
    val icon: ImageVector
)

/**
 * Native Compose adaptation of Aceternity's liquid-glass app chrome.
 *
 * The component keeps LUMORA's four real destinations and uses a spring-driven
 * selected capsule. Its layered translucent treatment is deliberately
 * lightweight for mid-range Android devices.
 */
@Composable
fun LumoraLiquidGlassBottomBar(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        LumoraNavItem("Pictures", Icons.Outlined.PhotoLibrary),
        LumoraNavItem("Albums", Icons.Outlined.Collections),
        LumoraNavItem("Studio", Icons.Outlined.AutoAwesome),
        LumoraNavItem("Menu", Icons.Outlined.Menu)
    )
    val safeIndex = selectedIndex.coerceIn(items.indices)
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outline
    val accent = MaterialTheme.colorScheme.primary
    val text = MaterialTheme.colorScheme.onSurface
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .shadow(18.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            surface.copy(alpha = 0.94f),
                            surface.copy(alpha = 0.86f),
                            surface.copy(alpha = 0.92f)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.64f), outline.copy(alpha = 0.28f))
                    ),
                    RoundedCornerShape(28.dp)
                )
        ) {
            val cellWidth = (maxWidth - 10.dp) / items.size
            val indicatorOffset by animateDpAsState(
                targetValue = cellWidth * safeIndex + 4.dp,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
                label = "liquid_glass_tab_position"
            )

            // Soft specular highlight along the top edge of the glass.
            Box(
                Modifier
                    .fillMaxWidth(0.62f)
                    .height(1.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.72f), Color.Transparent)
                        )
                    )
            )

            Box(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 5.dp, vertical = 5.dp)
            ) {
                Box(
                    Modifier
                        .offset(x = indicatorOffset)
                        .width(cellWidth - 8.dp)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    accent.copy(alpha = 0.18f),
                                    accent.copy(alpha = 0.10f),
                                    surface.copy(alpha = 0.10f)
                                )
                            )
                        )
                        .border(1.dp, accent.copy(alpha = 0.18f), CircleShape)
                )

                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    items.forEachIndexed { index, item ->
                        val isSelected = index == safeIndex
                        val iconTint by animateColorAsState(
                            if (isSelected) accent else muted,
                            animationSpec = spring(stiffness = 520f),
                            label = "liquid_glass_icon_tint"
                        )
                        val labelTint by animateColorAsState(
                            if (isSelected) text else muted,
                            animationSpec = spring(stiffness = 520f),
                            label = "liquid_glass_label_tint"
                        )
                        val iconScale by animateFloatAsState(
                            if (isSelected) 1.08f else 0.94f,
                            animationSpec = spring(dampingRatio = 0.66f, stiffness = 520f),
                            label = "liquid_glass_icon_scale"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Tab,
                                    onClick = { onTabSelected(index) }
                                )
                                .semantics { selected = isSelected },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer { scaleX = iconScale; scaleY = iconScale }
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = item.label,
                                color = labelTint,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}