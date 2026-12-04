package com.lumora.galleryai.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.roundToInt
import com.lumora.galleryai.ui.components.LumoraGlassPanel
import com.lumora.galleryai.ui.components.LumoraGlassButton
import com.lumora.galleryai.ui.components.LumoraGlassChip

@Composable
fun BackgroundIsolationScreen(
    photoUri: Uri?,
    isolatedBitmap: Bitmap?,
    selectedBackgroundColor: Int?,
    onSelectBackgroundColor: (Int?) -> Unit,
    selectedBackgroundPhotoUri: Uri?,
    onChooseBackgroundPhoto: () -> Unit,
    photoBackgroundZoom: Float,
    photoBackgroundOffsetX: Float,
    photoBackgroundOffsetY: Float,
    onPhotoBackgroundZoomChange: (Float) -> Unit,
    onPhotoBackgroundOffsetXChange: (Float) -> Unit,
    onPhotoBackgroundOffsetYChange: (Float) -> Unit,
    onResetPhotoBackgroundFraming: () -> Unit,
    segmentationReady: Boolean,
    isProcessing: Boolean,
    isSaving: Boolean,
    resultSummary: String?,
    errorMessage: String?,
    saveStatus: String?,
    onBack: () -> Unit,
    onIsolate: () -> Unit,
    onSave: () -> Unit,
    onClear: () -> Unit,
    onOpenAi: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        com.lumora.galleryai.ui.components.LumoraBackHeader(
            eyebrow = "LUMORA AI",
            title = "Background isolation",
            subtitle = "Separate a person from the scene using on-device AI. Your original stays untouched.",
            onBack = onBack,
            modifier = Modifier.padding(vertical = 2.dp)
        )

        if (photoUri == null) {
            LumoraGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 22) {
                Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Outlined.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                    Text("Choose a photograph in the Editor first.", style = MaterialTheme.typography.titleMedium)
                    LumoraGlassButton(text = "Back to Editor", onClick = onBack, filled = false)
                }
            }
        } else {
            Box(
                Modifier.fillMaxWidth()
                    .height(390.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (isolatedBitmap == null) {
                    coil.compose.AsyncImage(
                        model = photoUri,
                        contentDescription = "Original photograph",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val cutoutAspectRatio =
                        isolatedBitmap.width.toFloat() / isolatedBitmap.height.toFloat()
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .aspectRatio(cutoutAspectRatio)
                                .clip(RoundedCornerShape(16.dp))
                        ) {
                            when {
                                selectedBackgroundPhotoUri != null -> {
                                    coil.compose.AsyncImage(
                                        model = selectedBackgroundPhotoUri,
                                        contentDescription = "Selected replacement background photograph",
                                        contentScale = object : ContentScale {
                                            override fun computeScaleFactor(
                                                srcSize: Size,
                                                dstSize: Size
                                            ): ScaleFactor {
                                                val base = ContentScale.Crop.computeScaleFactor(
                                                    srcSize,
                                                    dstSize
                                                )
                                                return ScaleFactor(
                                                    base.scaleX * photoBackgroundZoom,
                                                    base.scaleY * photoBackgroundZoom
                                                )
                                            }
                                        },
                                        alignment = object : Alignment {
                                            override fun align(
                                                size: IntSize,
                                                space: IntSize,
                                                layoutDirection: LayoutDirection
                                            ): IntOffset {
                                                val x = ((space.width - size.width) *
                                                    (1f + photoBackgroundOffsetX) / 2f).roundToInt()
                                                val y = ((space.height - size.height) *
                                                    (1f + photoBackgroundOffsetY) / 2f).roundToInt()
                                                return IntOffset(x, y)
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                selectedBackgroundColor == null -> {
                                    TransparencyCheckerboard(
                                        modifier = Modifier.fillMaxSize(),
                                        first = MaterialTheme.colorScheme.surface,
                                        second = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                                else -> {
                                    Box(
                                        Modifier.fillMaxSize()
                                            .background(Color(selectedBackgroundColor))
                                    )
                                }
                            }
                            Image(
                                bitmap = isolatedBitmap.asImageBitmap(),
                                contentDescription = "Person isolated on the selected background",
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            if (isolatedBitmap != null) {
                Text(
                    when {
                        selectedBackgroundPhotoUri != null -> "Cutout preview with photo background"
                        selectedBackgroundColor != null -> "Cutout preview with background"
                        else -> "Transparent cutout preview"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                resultSummary?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Background", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                val replacementColors: List<Pair<String, Int?>> = listOf(
                    "Transparent" to null,
                    "White" to android.graphics.Color.WHITE,
                    "Charcoal" to android.graphics.Color.rgb(35, 39, 48),
                    "Warm" to android.graphics.Color.rgb(225, 198, 166),
                    "Sky" to android.graphics.Color.rgb(126, 184, 222),
                    "Mint" to android.graphics.Color.rgb(133, 190, 166),
                    "Lilac" to android.graphics.Color.rgb(177, 158, 210)
                )
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    replacementColors.forEach { (label, value) ->
                        LumoraGlassChip(
                            label = label,
                            selected = selectedBackgroundPhotoUri == null && selectedBackgroundColor == value,
                            onClick = { onSelectBackgroundColor(value) }
                        )
                    }
                }
                LumoraGlassButton(
                    text = if (selectedBackgroundPhotoUri == null) "Choose a photo background" else "Change photo background",
                    icon = Icons.Outlined.Image,
                    onClick = onChooseBackgroundPhoto,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    filled = false
                )
                if (selectedBackgroundPhotoUri != null) {
                    Text(
                        "Photo zoom · ${"%.1f".format(photoBackgroundZoom)}×",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = photoBackgroundZoom,
                        onValueChange = onPhotoBackgroundZoomChange,
                        valueRange = 1f..2f,
                        enabled = !isSaving
                    )
                    Text(
                        "Horizontal position",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = photoBackgroundOffsetX,
                        onValueChange = onPhotoBackgroundOffsetXChange,
                        valueRange = -1f..1f,
                        enabled = !isSaving
                    )
                    Text(
                        "Vertical position",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = photoBackgroundOffsetY,
                        onValueChange = onPhotoBackgroundOffsetYChange,
                        valueRange = -1f..1f,
                        enabled = !isSaving
                    )
                    LumoraGlassButton(
                        text = "Reset photo framing",
                        onClick = onResetPhotoBackgroundFraming,
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth(),
                        filled = false
                    )
                }
                LumoraGlassButton(
                    text = when {
                        selectedBackgroundPhotoUri != null -> if (isSaving) "Saving JPEG…" else "Save JPEG with photo background"
                        selectedBackgroundColor == null -> if (isSaving) "Saving PNG…" else "Save transparent PNG"
                        else -> if (isSaving) "Saving JPEG…" else "Save JPEG with background"
                    },
                    onClick = onSave,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    filled = true
                )
                LumoraGlassButton(
                    text = "Discard cutout",
                    onClick = onClear,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    filled = false
                )
            } else if (isProcessing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text(
                    "Detecting the person and building a transparent cutout…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LumoraGlassButton(
                    text = "Create transparent cutout",
                    icon = Icons.Outlined.AutoAwesome,
                    onClick = onIsolate,
                    enabled = segmentationReady,
                    modifier = Modifier.fillMaxWidth(),
                    filled = true
                )
                if (!segmentationReady) {
                    Text(
                        "The segmentation model must pass its on-device check before this tool can run.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LumoraGlassButton(
                        text = "Open AI Studio",
                        onClick = onOpenAi,
                        modifier = Modifier.fillMaxWidth(),
                        filled = false
                    )
                }
            }

            errorMessage?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            saveStatus?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            Text(
                "Best suited to photos with a clearly visible person. Fine hair, motion blur, overlapping people and busy backgrounds may need further refinement. Choose a solid colour or another photo as the new background, or save the transparent PNG.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TransparencyCheckerboard(
    modifier: Modifier,
    first: Color,
    second: Color
) {
    Canvas(modifier) {
        val cell = 18.dp.toPx()
        val columns = (size.width / cell).toInt() + 1
        val rows = (size.height / cell).toInt() + 1
        for (y in 0 until rows) {
            for (x in 0 until columns) {
                drawRect(
                    color = if ((x + y) % 2 == 0) first else second,
                    topLeft = androidx.compose.ui.geometry.Offset(x * cell, y * cell),
                    size = androidx.compose.ui.geometry.Size(cell, cell)
                )
            }
        }
    }
}