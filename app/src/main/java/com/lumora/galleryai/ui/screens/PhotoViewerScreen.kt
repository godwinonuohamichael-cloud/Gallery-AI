package com.lumora.galleryai.ui.screens

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.Coil
import coil.request.ImageRequest
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.RoundedCornerShape
import com.lumora.galleryai.R
import com.lumora.galleryai.data.PhotoDetails
import com.lumora.galleryai.data.PhotoDetailsRepository
import com.lumora.galleryai.data.PhotoItem
import com.samsung.android.gallery.widget.photoview.PhotoViewCompat
import com.samsung.android.gallery.widget.toolbar.GalleryToolbar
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
    var controlsVisible by remember(uri) { mutableStateOf(true) }
    var showDetails by remember(uri) { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var photoDetails by remember(uri) { mutableStateOf<PhotoDetails?>(null) }
    var loadingDetails by remember(uri) { mutableStateOf(false) }
    var detailsError by remember(uri) { mutableStateOf<String?>(null) }
    val detailsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(showDetails, uri) {
        if (showDetails && photoDetails == null && !loadingDetails) {
            loadingDetails = true
            detailsError = null
            try {
                photoDetails = withContext(Dispatchers.IO) { PhotoDetailsRepository.load(context, uri) }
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

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // Original Samsung viewer content layout, connected to LUMORA's media URI.
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { viewContext ->
                LayoutInflater.from(viewContext).inflate(R.layout.sgr_content_viewer_layout, null, false).apply {
                    val photo = findViewById<PhotoViewCompat>(R.id.sgr_photo_view)
                        ?: error("Samsung viewer layout did not expose sgr_photo_view")
                    photo.contentDescription = title
                    photo.onSingleTap = { controlsVisible = !controlsVisible }
                    photo.onZoomChanged = { zoomScale = it }
                    photo.tag = uri.toString()
                    Coil.imageLoader(viewContext).enqueue(
                        ImageRequest.Builder(viewContext).data(uri).crossfade(false).target(photo).build()
                    )
                }
            },
            update = { host ->
                val photo = host.findViewById<PhotoViewCompat>(R.id.sgr_photo_view)
                    ?: error("Samsung viewer layout did not expose sgr_photo_view")
                photo.contentDescription = title
                photo.onSingleTap = { controlsVisible = !controlsVisible }
                photo.onZoomChanged = { zoomScale = it }
                if (photo.tag != uri.toString()) {
                    photo.tag = uri.toString()
                    photo.resetZoom()
                    Coil.imageLoader(context).enqueue(
                        ImageRequest.Builder(context).data(uri).crossfade(false).target(photo).build()
                    )
                }
            }
        )

        // Original Samsung dark viewer toolbar.
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                    .height(dimensionResource(R.dimen.sgr_toolbar_height)),
                factory = { viewContext ->
                    LayoutInflater.from(viewContext).inflate(R.layout.sgr_toolbar_viewer_dark, null, false).apply {
                        val toolbar = findViewById<GalleryToolbar>(R.id.sgr_toolbar)
                            ?: error("Samsung viewer toolbar was not found")
                        toolbar.navigationIcon = ContextCompat.getDrawable(viewContext, R.drawable.sgr_gallery_ic_ab_back)
                            ?.mutate()?.apply { setTint(android.graphics.Color.WHITE) }
                        toolbar.setNavigationOnClickListener { onBack() }
                        toolbar.title = title
                        toolbar.subtitle = if (zoomScale > 1f) "Zoomed · ${(zoomScale * 100).toInt()}%" else null
                        toolbar.setTitleTextColor(android.graphics.Color.WHITE)
                        toolbar.setSubtitleTextColor(0xBFFFFFFF.toInt())
                        toolbar.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        toolbar.menu.add(Menu.NONE, MENU_SHARE, 0, "Share")
                            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                        toolbar.menu.add(Menu.NONE, MENU_MORE, 1, "More")
                            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                        toolbar.setOnMenuItemClickListener { item ->
                            when (item.itemId) {
                                MENU_SHARE -> { sharePhoto(); true }
                                MENU_MORE -> { showMoreMenu = true; true }
                                else -> false
                            }
                        }
                    }
                },
                update = { host ->
                    val toolbar = host.findViewById<GalleryToolbar>(R.id.sgr_toolbar)
                    toolbar?.title = title
                    toolbar?.subtitle = if (zoomScale > 1f) "Zoomed · ${(zoomScale * 100).toInt()}%" else null
                    toolbar?.setNavigationOnClickListener { onBack() }
                    toolbar?.setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            MENU_SHARE -> { sharePhoto(); true }
                            MENU_MORE -> { showMoreMenu = true; true }
                            else -> false
                        }
                    }
                }
            )
        }

        // Filmstrip navigation: thumbnails are drawn from LUMORA's current
        // MediaStore result set; tapping one changes the displayed photo.
        AnimatedVisibility(
            visible = controlsVisible && currentIndex >= 0 && photos.size > 1,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                        dimensionResource(R.dimen.sgr_sesl_bottom_navigation_floating_height) + 28.dp
                )
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.58f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "Photo ${currentIndex + 1} of ${photos.size}",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.86f)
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
                                        else Color.White.copy(alpha = 0.24f),
                                        shape = shape
                                    )
                                    .clickable { if (item.uri != uri) onNavigate(item) }
                            )
                        }
                    }
                }
            }
        }

        // Original Samsung floating viewer toolbar. LUMORA owns every action.
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 12.dp)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxWidth()
                    .height(dimensionResource(R.dimen.sgr_sesl_bottom_navigation_floating_height)),
                factory = { viewContext ->
                    LayoutInflater.from(viewContext).inflate(R.layout.sgr_floating_toolbar_viewer, null, false).apply {
                        val toolbar = findViewById<GalleryToolbar>(R.id.sgr_toolbar)
                            ?: error("Samsung floating viewer toolbar was not found")
                        toolbar.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        toolbar.menu.add(Menu.NONE, MENU_SHARE, 0, "Share")
                            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                        toolbar.menu.add(Menu.NONE, MENU_EDIT, 1, "Edit")
                            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                        toolbar.menu.add(Menu.NONE, MENU_DETAILS, 2, "Details")
                            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                        toolbar.menu.add(Menu.NONE, MENU_MORE, 3, "More")
                            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                        toolbar.setOnMenuItemClickListener { item ->
                            when (item.itemId) {
                                MENU_SHARE -> { sharePhoto(); true }
                                MENU_EDIT -> { onEdit(); true }
                                MENU_DETAILS -> { showDetails = true; true }
                                MENU_MORE -> { showMoreMenu = true; true }
                                else -> false
                            }
                        }
                    }
                },
                update = { host ->
                    host.findViewById<GalleryToolbar>(R.id.sgr_toolbar)?.setOnMenuItemClickListener { item ->
                        when (item.itemId) {
                            MENU_SHARE -> { sharePhoto(); true }
                            MENU_EDIT -> { onEdit(); true }
                            MENU_DETAILS -> { showDetails = true; true }
                            MENU_MORE -> { showMoreMenu = true; true }
                            else -> false
                        }
                    }
                }
            )
        }

        Box(
            Modifier.align(Alignment.TopEnd).padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 58.dp,
                end = 8.dp
            )
        ) {
            DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                DropdownMenuItem(
                    text = {
                        Text(
                            if (currentPhoto?.id?.let { it in favoritePhotoIds } == true) "Remove from favourites"
                            else "Add to favourites"
                        )
                    },
                    leadingIcon = { Icon(Icons.Outlined.FavoriteBorder, null) },
                    enabled = currentPhoto != null,
                    onClick = {
                        showMoreMenu = false
                        currentPhoto?.let { onToggleFavorite(it.id) }
                    }
                )
                DropdownMenuItem(
                    text = { Text("Photo details") },
                    leadingIcon = { Icon(Icons.Outlined.Info, null) },
                    onClick = { showMoreMenu = false; showDetails = true }
                )
                DropdownMenuItem(
                    text = { Text("Edit photo") },
                    leadingIcon = { Icon(Icons.Outlined.Edit, null) },
                    onClick = { showMoreMenu = false; onEdit() }
                )
            }
        }
    }

    if (showDetails) {
        ModalBottomSheet(
            onDismissRequest = { showDetails = false },
            sheetState = detailsSheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            dragHandle = {
                Surface(
                    Modifier.padding(vertical = 10.dp).size(width = 32.dp, height = 4.dp),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                ) {}
            }
        ) {
            Column(
                Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Photo details", style = MaterialTheme.typography.headlineSmall)
                when {
                    loadingDetails -> Text("Loading photo information…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    detailsError != null -> Text(detailsError!!, color = MaterialTheme.colorScheme.error)
                    photoDetails != null -> {
                        val details = photoDetails!!
                        DetailLine("Name", details.name)
                        details.dimensions?.let { DetailLine("Dimensions", it) }
                        details.format?.let { DetailLine("Format", it) }
                        details.fileSize?.let { DetailLine("File size", it) }
                        details.dateAdded?.let { DetailLine("Added", it) }
                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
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

private const val MENU_SHARE = 1101
private const val MENU_EDIT = 1102
private const val MENU_DETAILS = 1103
private const val MENU_MORE = 1104