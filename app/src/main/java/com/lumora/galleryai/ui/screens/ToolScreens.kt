package com.lumora.galleryai.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoSizeSelectLarge
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lumora.galleryai.data.PhotoAdjustments
import com.lumora.galleryai.data.PhotoCropPreset
import com.lumora.galleryai.data.ThemeSettings
import com.lumora.galleryai.ui.components.LumoraBackHeader
import com.lumora.galleryai.ui.components.LumoraGlassPanel
import com.lumora.galleryai.ui.components.LumoraGlassButton
import com.lumora.galleryai.ui.components.LumoraGlassChip
import com.lumora.galleryai.ui.components.LumoraEmptyState
import com.lumora.galleryai.ui.components.LumoraPageHeader
import com.lumora.galleryai.ui.components.LumoraSectionHeader
import com.lumora.galleryai.ui.components.LumoraStatusPill
import com.lumora.galleryai.ui.components.LumoraStatusTone

@Composable
fun AiStudioScreen(
    modelReady: Boolean,
    modelChecking: Boolean,
    modelStatus: String,
    segmentationReady: Boolean,
    segmentationStatus: String,
    onChoosePhoto: () -> Unit,
    onOpenBackgroundIsolation: () -> Unit,
    onRecheck: () -> Unit,
    onOpenModelManager: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        LumoraPageHeader(
            eyebrow = "LUMORA STUDIO",
            title = "Your creative studio",
            subtitle = "Thoughtful tools. On-device processing. Your originals stay untouched."
        )

        StudioLaunchCard(
            icon = Icons.Outlined.PhotoSizeSelectLarge,
            title = "Enhance photos",
            detail = "Real-ESRGAN · genuine local 4× super-resolution",
            action = "Open enhancer",
            status = if (modelReady) "Ready" else if (modelChecking) "Testing" else "Check model",
            onClick = onChoosePhoto
        )
        StudioLaunchCard(
            icon = Icons.Outlined.ImageSearch,
            title = "Remove background",
            detail = "Isolate a person and export a transparent PNG or replacement-background JPEG",
            action = "Open background tool",
            status = if (segmentationReady) "Ready" else if (modelChecking) "Testing" else "Check model",
            onClick = onOpenBackgroundIsolation
        )

        LumoraSectionHeader("On-device model health", "Local engines")
        LumoraGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26) {
            Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ToolIconTile(Icons.Outlined.PhotoSizeSelectLarge)
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Photo enhancement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Real-ESRGAN General x4v3 · 4×", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LumoraStatusPill(
                        label = when {
                            modelChecking -> "Testing"
                            modelReady -> "Validated"
                            else -> "Not ready"
                        },
                        tone = when {
                            modelChecking -> LumoraStatusTone.Working
                            modelReady -> LumoraStatusTone.Ready
                            else -> LumoraStatusTone.Caution
                        }
                    )
                }
                Text(
                    when {
                        modelChecking -> "Preparing the verified model and running its on-device inference check."
                        modelReady -> modelStatus
                        else -> "The model needs a successful device test before enhancement can be used. $modelStatus"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
                    LumoraGlassButton(
                        text = if (modelChecking) "Testing…" else "Run model test",
                        onClick = onRecheck,
                        enabled = !modelChecking,
                        filled = false
                    )
                }
            }
        }

        LumoraSectionHeader("Model library", "On-device status")
        LumoraGlassButton(
            text = "Open Model Manager",
            onClick = onOpenModelManager,
            modifier = Modifier.fillMaxWidth(),
            filled = false
        )
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            ModelFeatureRow(
                icon = Icons.Outlined.ImageSearch,
                title = "Background isolation",
                detail = segmentationStatus,
                status = when {
                    modelChecking -> "Testing"
                    segmentationReady -> "Validated"
                    else -> "Not ready"
                },
                tone = when {
                    modelChecking -> LumoraStatusTone.Working
                    segmentationReady -> LumoraStatusTone.Ready
                    else -> LumoraStatusTone.Caution
                }
            )
            ModelFeatureRow(
                Icons.Outlined.AutoAwesome,
                "AI denoising",
                "NAFNet candidate · model and redistribution terms are still being reviewed",
                "Under review",
                LumoraStatusTone.Quiet
            )
            ModelFeatureRow(
                Icons.Outlined.Face,
                "Face restoration",
                "Pretrained-weight terms must be confirmed before installation",
                "Not installed",
                LumoraStatusTone.Quiet
            )
            ModelFeatureRow(
                Icons.Outlined.Memory,
                "Object removal",
                "Local inpainting model · compatibility and licence review pending",
                "Not installed",
                LumoraStatusTone.Quiet
            )
        }
        Text(
            "A model validation check confirms that the bundled model can load and run its test input. It does not guarantee results for every photograph.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StudioLaunchCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String,
    action: String,
    status: String,
    onClick: () -> Unit
) {
    LumoraGlassPanel(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        cornerRadius = 24
    ) {
        Row(
            Modifier.fillMaxWidth().padding(17.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            ToolIconTile(icon)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(action, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            LumoraStatusPill(
                label = status,
                tone = if (status == "Ready") LumoraStatusTone.Ready else if (status == "Testing") LumoraStatusTone.Working else LumoraStatusTone.Quiet
            )
        }
    }
}

@Composable
private fun ToolIconTile(icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Box(
        Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp))
    }
}

@Composable
private fun ModelFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String,
    status: String,
    tone: LumoraStatusTone
) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(19.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.44f))
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(23.dp))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LumoraStatusPill(status, tone)
    }
}

@Composable
fun EditorScreen(
    photoUri: android.net.Uri?,
    onBack: () -> Unit,
    enhancedBitmap: Bitmap?,
    enhancementScale: Int,
    modelReady: Boolean,
    isProcessing: Boolean,
    isSaving: Boolean,
    isSavingAdjustedCopy: Boolean,
    adjustedSaveStatus: String?,
    progress: Float,
    processingError: String?,
    saveStatus: String?,
    enhancementSummary: String?,
    onChoosePhoto: () -> Unit,
    onUpscale: (Int) -> Unit,
    onSaveResult: () -> Unit,
    onSaveAdjustedCopy: (PhotoAdjustments) -> Unit,
    onCancel: () -> Unit,
    onClearResult: () -> Unit,
    onOpenAi: () -> Unit,
    onOpenBackgroundIsolation: () -> Unit
) {
    val compareFraction = remember(photoUri, enhancedBitmap) { mutableFloatStateOf(0.5f) }
    var requestedScale by remember(photoUri) { mutableIntStateOf(4) }
    var brightness by remember(photoUri) { mutableFloatStateOf(0f) }
    var contrast by remember(photoUri) { mutableFloatStateOf(1f) }
    var saturation by remember(photoUri) { mutableFloatStateOf(1f) }
    var warmth by remember(photoUri) { mutableFloatStateOf(0f) }
    var rotationDegrees by remember(photoUri) { mutableIntStateOf(0) }
    var cropPreset by remember(photoUri) { mutableStateOf(PhotoCropPreset.ORIGINAL) }
    val photoAdjustments = PhotoAdjustments(
        brightness, contrast, saturation, warmth, rotationDegrees, cropPreset
    )
    val previewColorFilter = remember(photoAdjustments) {
        ColorFilter.colorMatrix(ColorMatrix(photoAdjustments.colorMatrixValues()))
    }

    Column(
        Modifier.fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        LumoraBackHeader(
            eyebrow = "LUMORA STUDIO",
            title = "Photo editor",
            subtitle = "Make a new version. Your original stays untouched.",
            onBack = onBack
        )

        if (photoUri == null) {
            LumoraEmptyState(
                icon = Icons.Outlined.AutoAwesome,
                title = "Start with a photograph",
                description = "Choose an image with Android's secure photo picker. LUMORA works on a separate copy and keeps your original unchanged.",
                actionLabel = "Choose photograph",
                onAction = onChoosePhoto
            )
            LumoraStatusPill("Local processing · no photo uploads", LumoraStatusTone.Ready)
        } else {
            LumoraSectionHeader(
                title = if (enhancedBitmap == null) "Original photograph" else "Before & after",
                trailingText = if (enhancedBitmap != null) "${enhancementScale}× output" else "Preview"
            )

            LumoraGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 25) {
                BoxWithConstraints(
                    Modifier.fillMaxWidth().height(370.dp).padding(7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val cropRatio = if (enhancedBitmap == null) cropPreset.aspectRatio else null
                    val frameWidth = if (cropRatio == null) maxWidth else minOf(maxWidth, maxHeight * cropRatio)
                    val frameHeight = if (cropRatio == null) maxHeight else frameWidth / cropRatio
                    val turnSideways = cropRatio != null && rotationDegrees % 180 != 0
                    Box(
                        Modifier.width(frameWidth).height(frameHeight)
                            .clip(RoundedCornerShape(19.dp))
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .width(if (turnSideways) frameHeight else frameWidth)
                                .height(if (turnSideways) frameWidth else frameHeight)
                                .graphicsLayer {
                                    rotationZ = if (enhancedBitmap == null) rotationDegrees.toFloat() else 0f
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            coil.compose.AsyncImage(
                                model = photoUri,
                                contentDescription = "Original photograph",
                                contentScale = if (cropRatio == null) {
                                    androidx.compose.ui.layout.ContentScale.Fit
                                } else {
                                    androidx.compose.ui.layout.ContentScale.Crop
                                },
                                colorFilter = if (enhancedBitmap == null) previewColorFilter else null,
                                modifier = Modifier.fillMaxSize()
                            )

                            // LUMORA draws its own crop frame and rule-of-thirds grid in Compose.
                            if (cropRatio != null) {
                                androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                                    val stroke = 1.dp.toPx()
                                    val inset = stroke / 2f
                                    val frame = androidx.compose.ui.geometry.Rect(
                                        inset,
                                        inset,
                                        size.width - inset,
                                        size.height - inset
                                    )
                                    drawRoundRect(
                                        color = Color.White.copy(alpha = 0.92f),
                                        topLeft = frame.topLeft,
                                        size = frame.size,
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                                    )
                                    for (fraction in listOf(1f / 3f, 2f / 3f)) {
                                        val x = size.width * fraction
                                        val y = size.height * fraction
                                        drawLine(
                                            Color.White.copy(alpha = 0.34f),
                                            androidx.compose.ui.geometry.Offset(x, 0f),
                                            androidx.compose.ui.geometry.Offset(x, size.height),
                                            strokeWidth = 0.8.dp.toPx()
                                        )
                                        drawLine(
                                            Color.White.copy(alpha = 0.34f),
                                            androidx.compose.ui.geometry.Offset(0f, y),
                                            androidx.compose.ui.geometry.Offset(size.width, y),
                                            strokeWidth = 0.8.dp.toPx()
                                        )
                                    }
                                }
                            }
                        }
                        if (enhancedBitmap != null) {
                            Image(
                                bitmap = enhancedBitmap.asImageBitmap(),
                                contentDescription = "AI enhanced photograph",
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().drawWithContent {
                                    clipRect(right = size.width * compareFraction.floatValue) {
                                        this@drawWithContent.drawContent()
                                    }
                                }
                            )
                            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                                val x = size.width * compareFraction.floatValue
                                drawLine(
                                    color = Color.White.copy(alpha = 0.96f),
                                    start = androidx.compose.ui.geometry.Offset(x, 0f),
                                    end = androidx.compose.ui.geometry.Offset(x, size.height),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                    }
                }
            }

            if (enhancedBitmap == null) {
                LumoraGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 22) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text("Photo adjustments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Preview is live. Save creates a separate JPEG copy; the source stays unchanged.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Crop", style = MaterialTheme.typography.labelLarge)
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            PhotoCropPreset.entries.forEach { preset ->
                                LumoraGlassChip(
                                    label = preset.label,
                                    selected = cropPreset == preset,
                                    onClick = { cropPreset = preset },
                                    enabled = !isSavingAdjustedCopy
                                )
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Rotation · ${rotationDegrees}°", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                            LumoraGlassButton(
                                text = "Rotate 90°",
                                onClick = { rotationDegrees = (rotationDegrees + 90) % 360 },
                                enabled = !isSavingAdjustedCopy,
                                filled = false
                            )
                        }
                        Text("Brightness · ${(brightness * 100).toInt()}", style = MaterialTheme.typography.labelLarge)
                        Slider(value = brightness, onValueChange = { brightness = it }, valueRange = -0.25f..0.25f, enabled = !isSavingAdjustedCopy)
                        Text("Contrast · ${"%.2f".format(contrast)}×", style = MaterialTheme.typography.labelLarge)
                        Slider(value = contrast, onValueChange = { contrast = it }, valueRange = 0.5f..1.5f, enabled = !isSavingAdjustedCopy)
                        Text("Saturation · ${"%.2f".format(saturation)}×", style = MaterialTheme.typography.labelLarge)
                        Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..2f, enabled = !isSavingAdjustedCopy)
                        Text("Warmth · ${(warmth * 100).toInt()}", style = MaterialTheme.typography.labelLarge)
                        Slider(value = warmth, onValueChange = { warmth = it }, valueRange = -0.5f..0.5f, enabled = !isSavingAdjustedCopy)
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LumoraGlassButton(
                                text = "Reset",
                                onClick = {
                                    brightness = 0f
                                    contrast = 1f
                                    saturation = 1f
                                    warmth = 0f
                                    rotationDegrees = 0
                                    cropPreset = PhotoCropPreset.ORIGINAL
                                },
                                enabled = !isSavingAdjustedCopy,
                                modifier = Modifier.weight(1f),
                                filled = false
                            )
                            LumoraGlassButton(
                                text = if (isSavingAdjustedCopy) "Saving…" else "Save adjusted copy",
                                onClick = { onSaveAdjustedCopy(photoAdjustments) },
                                enabled = !isSavingAdjustedCopy,
                                modifier = Modifier.weight(1.4f),
                                filled = true
                            )
                        }
                        adjustedSaveStatus?.let {
                            Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (enhancedBitmap != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Enhanced", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Original", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Slider(
                    value = compareFraction.floatValue,
                    onValueChange = { compareFraction.floatValue = it },
                    valueRange = 0f..1f
                )
                enhancementSummary?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Text(
                    "Real-ESRGAN 4× model inference · choose 2× output (downsampled) or full 4× output.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LumoraGlassChip(
                        label = "2× output",
                        selected = requestedScale == 2,
                        onClick = { requestedScale = 2 }
                    )
                    LumoraGlassChip(
                        label = "4× output",
                        selected = requestedScale == 4,
                        onClick = { requestedScale = 4 }
                    )
                }
            }

            if (isProcessing) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(99.dp))
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Processing ${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                    LumoraGlassButton(text = "Cancel", onClick = onCancel, filled = false)
                }
            } else if (enhancedBitmap != null) {
                LumoraGlassButton(
                    text = if (isSaving) "Saving…" else "Save enhanced copy",
                    onClick = onSaveResult,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    filled = true
                )
                LumoraGlassButton(
                    text = "Discard result",
                    onClick = onClearResult,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    filled = false
                )
            } else {
                LumoraGlassButton(
                    text = "Enhance photo · ${requestedScale}×",
                    icon = Icons.Outlined.AutoAwesome,
                    onClick = { onUpscale(requestedScale) },
                    enabled = modelReady,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    filled = true
                )
                if (!modelReady) {
                    Text(
                        "The local model must pass its device test before enhancement is enabled.",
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

            LumoraGlassButton(
                text = "Remove background with AI",
                icon = Icons.Outlined.ImageSearch,
                onClick = onOpenBackgroundIsolation,
                enabled = !isProcessing && !isSaving,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                filled = false
            )

            processingError?.let {
                LumoraStatusPill(it, LumoraStatusTone.Error, modifier = Modifier.fillMaxWidth())
            }
            saveStatus?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
            LumoraGlassButton(
                text = "Choose another photo",
                onClick = onChoosePhoto,
                enabled = !isProcessing && !isSaving,
                modifier = Modifier.fillMaxWidth(),
                filled = false
            )
        }
    }
}

@Composable
fun SettingsScreen(
    settings: ThemeSettings,
    modelReady: Boolean,
    modelStatus: String,
    lowMemoryMode: Boolean,
    onLowMemoryModeChange: (Boolean) -> Unit,
    onOpenTheme: () -> Unit,
    onOpenModelManager: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        LumoraPageHeader(
            eyebrow = "PREFERENCES",
            title = "Settings",
            subtitle = "Shape the experience around the way you work."
        )
        SettingsActionCard(
            icon = Icons.Outlined.Palette,
            title = "Theme Studio",
            detail = "${settings.preset} · appearance, accent and glass",
            action = "Customize",
            onClick = onOpenTheme
        )
        SettingsActionCard(
            icon = Icons.Outlined.Memory,
            title = "AI model manager",
            detail = if (modelReady) "Validated · $modelStatus" else modelStatus,
            action = "Open",
            onClick = onOpenModelManager
        )
        LumoraGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 21) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Low-memory processing", fontWeight = FontWeight.SemiBold)
                    Text(
                        if (lowMemoryMode) {
                            "On · AI input decode capped at 450,000 pixels. Uses less bitmap memory, with reduced output detail on large photos."
                        } else {
                            "Off · Standard AI input decode capped at 900,000 pixels for more detail on large photos."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = lowMemoryMode,
                    onCheckedChange = onLowMemoryModeChange
                )
            }
        }
        LumoraGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 21) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(25.dp))
                Column(Modifier.weight(1f).padding(start = 13.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Privacy", fontWeight = FontWeight.SemiBold)
                    Text(
                        "AI processing runs on this device. LUMORA saves edited copies and does not overwrite your originals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LumoraStatusPill("Local", LumoraStatusTone.Ready)
            }
        }
        Spacer(Modifier.height(3.dp))
        Text("LUMORA AI · Build 0.1.0", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    detail: String,
    action: String,
    onClick: () -> Unit
) {
    LumoraGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 21) {
        Row(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ToolIconTile(icon)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LumoraGlassButton(text = action, onClick = onClick, filled = false)
        }
    }
}