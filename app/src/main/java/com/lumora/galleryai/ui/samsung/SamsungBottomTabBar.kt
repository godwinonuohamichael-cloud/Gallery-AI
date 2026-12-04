package com.lumora.galleryai.ui.samsung

import android.view.LayoutInflater
import android.view.View
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.lumora.galleryai.R
import com.samsung.android.gallery.widget.bottom.BottomTabLayout

@Composable
fun SamsungBottomTabBar(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val surfaceColor = scheme.surfaceVariant.toArgb()
    val selectedPillColor = scheme.outlineVariant.toArgb()
    val selectedForeground = scheme.onSurface.toArgb()
    val normalForeground = scheme.onSurfaceVariant.toArgb()
    val rippleColor = scheme.primary.copy(alpha = 0.12f).toArgb()

    AndroidView(
        modifier = modifier.navigationBarsPadding(),
        factory = { context ->
            val root = LayoutInflater.from(context)
                .inflate(R.layout.sgr_bottom_tab_layout, null, false)
            root.findViewById<BottomTabLayout>(R.id.sgr_tab_layout)?.apply {
                setAppearance(
                    surfaceColor,
                    selectedPillColor,
                    selectedForeground,
                    normalForeground,
                    rippleColor
                )
                setOnTabSelectedListener(onTabSelected)
            }
            root
        },
        update = { root: View ->
            root.findViewById<BottomTabLayout>(R.id.sgr_tab_layout)?.apply {
                setAppearance(
                    surfaceColor,
                    selectedPillColor,
                    selectedForeground,
                    normalForeground,
                    rippleColor
                )
                setOnTabSelectedListener(onTabSelected)
                setSelectedTab(selectedIndex)
            }
        }
    )
}