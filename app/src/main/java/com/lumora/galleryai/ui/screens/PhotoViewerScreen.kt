package com.lumora.galleryai.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.lumora.galleryai.data.PhotoDetails
import com.lumora.galleryai.data.PhotoDetailsRepository
import com.lumora.galleryai.data.PhotoItem
import com.lumora.galleryai.ui.components.LumoraGlassButton
import com.lumora.galleryai.ui.components.LumoraGlassIconButton
import com.lumora.galleryai.ui.components.LumoraGlassPanel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoViewerScreen(
    uri: Uri,
    title: String,
    photos: List<PhotoItem>,
    favoritePhotoIds: Set<Long>,
    onNavigate: (PhotoItem) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val context = LocalContext.current
    val currentIndex = remember(uri, photos) { photos.indexOfFirst { it.uri == uri } }
    val currentPhoto = photos.getOrNull(currentIndex)
    var zoomScale by remember(uri) { mutableFloatStateOf(1f) }
    var offsetX by remember(uri) { mutableFloatStateOf(0f) }
    var offsetY by remember(uri) { mutableFloatStateOf(0f) }
    var controlsVisible by remember(uri) { mutableStateOf(true) }
    var showDetails by remember(uri) { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var photoDetails by remember(uri) { mutableStateOf<PhotoDetails?>(null) }
    var loadingDetails by remember(uri) { mutableStateOf(false) }
    var detailsError by remember(uri) { mutableStateOf<String?>(null) }
    val detailsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isFavorite = currentPhoto?.id?.let { it in favoritePhotoIds } == true

    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val nextScale = (zoomScale * zoomChange).coerceIn(1f, 5f)
        zoomScale = nextScale
        if (nextScale <= 1.01f) {
            offsetX = 0f
            offsetY = 0f
        } else {
            offsetX += panChange.x
            offsetY += panChange.y
        }
    }

    LaunchedEffect(showDetails, uri) {
        if (showDetails && photoDetails == null && !loadingDetails) {
            loadingDetails = true
            detailsError = null
            try {
                photoDetails = withContext(Dispatchers.IO) {
                    PhotoDetailsRepository.load(context, uri)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Throwable) {
                detailsError = failure.message?.take(180) ?: "Photo information is unavailable."
            } finally {
                loadingDetails = false
            }
        }
    }

    fun sharePhoto() {
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(share, "Share photo"))
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF05070D))) {
        AsyncImage(
            model = uri,
            contentDescription = title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoomScale
                    scaleY = zoomScale
                    translationX = offsetX
                    translationY = offsetY
                }
                .pointerInput(controlsVisible, zoomScale) {
                    detectTapGestures(
                        onTap = {
                            if (zoomScale > 1.05f) {
                                zoomScale = 1f
                                offsetX = 0f
                                offsetY = 0f
                            } else {
                                controlsVisible = !controlsVisible
                            }
                        },
                        onDoubleTap = {
                            zoomScale = if (zoomScale > 1.05f) 1f else 2.4f
                            if (zoomScale == 1f) {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    )
                }
                .transformable(transformState)
        )

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LumoraGlassIconButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack
                )
                LumoraGlassPanel(
                    modifier = Modifier.weight(1f).height(48.dp),
                    cornerRadius = 17
                ) {
                    Column(
                        Modifier.fillMaxSize().padding(horizontal = 14.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            title,
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1
                        )
                        if (zoomScale > 1.05f) {
                            Text(
                                "${(zoomScale * 100).toInt()}% zoom",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                LumoraGlassIconButton(
                    icon = Icons.Outlined.Share,
                    contentDescription = "Share photo",
                    onClick = { sharePhoto() }
                )
                Box {
                    LumoraGlassIconButton(
                        icon = Icons.Outlined.MoreVert,
                        contentDescription = "More options",
                        onClick = { showMoreMenu = true }
                    )
                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (isFavorite) "Remove from favourites" else "Add to favourites") },
                            leadingIcon = {
                                Icon(
                                    if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = null
                                )
                            },
                            enabled = currentPhoto != null,
                            onClick = {
                                showMoreMenu = false
                                currentPhoto?.let { onToggleFavorite(it.id) }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Photo details") },
                            leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                            onClick = { showMoreMenu = false; showDetails = true }
                        )
                        DropdownMenuItem(
                            text = { Text("Edit photo") },
                            leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                            onClick = { showMoreMenu = false; onEdit() }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = controlsVisible && currentIndex >= 0 && photos.size > 1,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 82.dp)
        ) {
            LumoraGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 20) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        "PHOTO ${currentIndex + 1} / ${photos.size}",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(photos, key = { it.id }) { item ->
                            val shape = RoundedCornerShape(10.dp)
                            AsyncImage(
                                model = item.uri,
                                contentDescription = item.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(shape)
                                    .border(
                                        width = if (item.uri == uri) 2.dp else 1.dp,
                                        color = if (item.uri == uri) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.38f),
                                        shape = shape
                                    )
                                    .clickable { if (item.uri != uri) onNavigate(item) }
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .navigationBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            LumoraGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 24) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LumoraGlassButton(
                        text = if (isFavorite) "Saved" else "Favourite",
                        icon = if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                        onClick = { currentPhoto?.let { onToggleFavorite(it.id) } },
                        modifier = Modifier.weight(1f),
                        filled = isFavorite
                    )
                    LumoraGlassButton(
                        text = "Details",
                        icon = Icons.Outlined.Info,
                        onClick = { showDetails = true },
                        modifier = Modifier.weight(1f),
                        filled = false
                    )
                    LumoraGlassButton(
                        text = "Edit",
                        icon = Icons.Outlined.Edit,
                        onClick = onEdit,
                        modifier = Modifier.weight(1f),
                        filled = true
                    )
                }
            }
        }
    }

    if (showDetails) {
        ModalBottomSheet(
            onDismissRequest = { showDetails = false },
            sheetState = detailsSheetState,
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            contentColor = MaterialTheme.colorScheme.onSurface,
            dragHandle = {
                Surface(
                    Modifier.padding(vertical = 10.dp).size(width = 34.dp, height = 4.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.30f)
                ) {}
            }
        ) {
            Column(
                Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Photo details", style = MaterialTheme.typography.headlineSmall)
                when {
                    loadingDetails -> Text(
                        "Loading photo information…",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    detailsError != null -> Text(
                        detailsError!!,
                        color = MaterialTheme.colorScheme.error
                    )
                    photoDetails != null -> {
                        val details = photoDetails!!
                        DetailLine("Name", details.name)
                        details.dimensions?.let { DetailLine("Dimensions", it) }
                        details.format?.let { DetailLine("Format", it) }
                        details.fileSize?.let { DetailLine("File size", it) }
                        details.dateAdded?.let { DetailLine("Added", it) }
                        androidx.compose.material3.HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                        Text(
                            "Location information is not shown. Your original photo remains unchanged.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> Text("No additional information is available for this photo.")
                }
                Spacer(Modifier.size(8.dp))
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}