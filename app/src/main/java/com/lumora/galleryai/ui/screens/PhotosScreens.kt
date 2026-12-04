package com.lumora.galleryai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.lumora.galleryai.data.PhotoItem
import com.lumora.galleryai.ui.samsung.SamsungPhotoGrid
import com.lumora.galleryai.ui.samsung.SamsungAlbumGrid
import com.lumora.galleryai.ui.samsung.SamsungAlbumItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.lumora.galleryai.ui.components.LumoraEmptyState
import com.lumora.galleryai.ui.components.LumoraPageHeader
import com.lumora.galleryai.ui.components.LumoraSectionHeader
import com.lumora.galleryai.ui.components.LumoraStatusPill
import com.lumora.galleryai.ui.components.LumoraStatusTone

@Composable
fun PhotosScreen(
    photos: List<PhotoItem>,
    hasPermission: Boolean,
    loading: Boolean,
    onRequestPermission: () -> Unit,
    onPickPhoto: () -> Unit,
    onOpenPhoto: (PhotoItem) -> Unit,
    selectedPhotoIds: Set<Long>,
    onTogglePhotoSelection: (Long) -> Unit,
    onSelectAllVisible: (Set<Long>) -> Unit,
    onClearSelection: () -> Unit,
    onShareSelected: (List<PhotoItem>) -> Unit,
    onDeleteSelected: (List<PhotoItem>) -> Unit,
    actionStatus: String?
) {
    var searchQuery by remember { mutableStateOf("") }
    var newestFirst by remember { mutableStateOf(true) }
    var searchExpanded by remember { mutableStateOf(false) }
    var showMoreActions by remember { mutableStateOf(false) }
    val visiblePhotos = remember(photos, searchQuery, newestFirst) {
        val photosById = photos.associateBy { it.id }
        com.lumora.galleryai.data.PhotoGalleryQuery.filterAndSort(
            photos = photos.map { photo ->
                com.lumora.galleryai.data.PhotoGalleryEntry(
                    id = photo.id,
                    name = photo.name,
                    dateAddedSeconds = photo.dateAddedSeconds,
                    albumName = photo.albumName
                )
            },
            query = searchQuery,
            newestFirst = newestFirst
        ).mapNotNull { entry -> photosById[entry.id] }
    }
    val selectionMode = selectedPhotoIds.isNotEmpty()
    val selectedPhotos = remember(photos, selectedPhotoIds) {
        photos.filter { it.id in selectedPhotoIds }
    }
    val dateFormatter = remember { SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()) }
    val todayLabel = remember { dateFormatter.format(Date()) }
    val dateGroups = remember(visiblePhotos) {
        visiblePhotos.groupBy { dateFormatter.format(Date(it.dateAddedSeconds * 1000L)) }
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Text(
                    "${selectedPhotoIds.size} selected",
                    modifier = Modifier.weight(1f).padding(start = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onClearSelection) {
                    androidx.compose.material3.Icon(Icons.Outlined.Close, contentDescription = "Clear selection")
                }
            } else {
                IconButton(onClick = onPickPhoto) {
                    androidx.compose.material3.Icon(Icons.Outlined.Add, contentDescription = "Import photos")
                }
                IconButton(onClick = { searchExpanded = !searchExpanded }) {
                    androidx.compose.material3.Icon(Icons.Outlined.Search, contentDescription = "Search photos")
                }
                Box {
                    IconButton(onClick = { showMoreActions = true }) {
                        androidx.compose.material3.Icon(Icons.Outlined.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(
                        expanded = showMoreActions,
                        onDismissRequest = { showMoreActions = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Newest first") },
                            onClick = { newestFirst = true; showMoreActions = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Oldest first") },
                            onClick = { newestFirst = false; showMoreActions = false }
                        )
                    }
                }
            }
        }
        if (searchExpanded || searchQuery.isNotBlank()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                singleLine = true,
                placeholder = { Text("Search pictures or albums") },
                leadingIcon = { androidx.compose.material3.Icon(Icons.Outlined.Search, contentDescription = null) },
                shape = RoundedCornerShape(16.dp)
            )
        }

        Spacer(Modifier.height(2.dp))
        if (selectionMode && hasPermission && !loading) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { onSelectAllVisible(visiblePhotos.mapTo(mutableSetOf()) { it.id }) }
                ) {
                    Text("Select all")
                }
                OutlinedButton(
                    onClick = { onShareSelected(selectedPhotos) },
                    enabled = selectedPhotos.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    androidx.compose.material3.Icon(Icons.Outlined.Share, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Share")
                }
                Button(
                    onClick = { onDeleteSelected(selectedPhotos) },
                    enabled = selectedPhotos.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    androidx.compose.material3.Icon(Icons.Outlined.Delete, contentDescription = null)
                    Spacer(Modifier.size(6.dp))
                    Text("Delete")
                }
            }
        }
        actionStatus?.let { message ->
            Text(
                message,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 5.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))

        when {
            !hasPermission -> Box(
                Modifier.fillMaxSize().padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                LumoraEmptyState(
                    icon = Icons.Outlined.Lock,
                    title = "Your gallery, your permission",
                    description = "Allow access to display the photos you choose to share with LUMORA. You can also import a single image with Android's secure photo picker.",
                    actionLabel = "Allow photo access",
                    onAction = onRequestPermission
                )
            }
            loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading your photos…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            photos.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                LumoraEmptyState(
                    icon = Icons.Outlined.PhotoLibrary,
                    title = "A fresh canvas",
                    description = "Your accessible photo library is empty. Choose an image with Android's secure photo picker to get started.",
                    actionLabel = "Choose a photo",
                    onAction = onPickPhoto
                )
            }
            photos.isNotEmpty() && visiblePhotos.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                LumoraEmptyState(
                    icon = Icons.Outlined.Search,
                    title = "No matching photos",
                    description = "Try another filename or album name, or clear your search."
                )
            }
            else -> SamsungPhotoGrid(
                photos = visiblePhotos,
                selectedPhotoIds = selectedPhotoIds,
                onOpenPhoto = onOpenPhoto,
                onToggleSelection = onTogglePhotoSelection,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
}

private enum class AlbumSortMode(val label: String) {
    MOST_PHOTOS("Most photos"),
    ALPHABETICAL("A–Z"),
    RECENT("Recently active")
}

@Composable
fun AlbumsScreen(
    photos: List<PhotoItem>,
    onOpenPhoto: (PhotoItem) -> Unit,
    onPickPhoto: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(AlbumSortMode.MOST_PHOTOS) }
    val visibleAlbums = remember(photos, searchQuery, sortMode) {
        photos.groupBy { it.albumName }
            .entries
            .filter { entry ->
                searchQuery.isBlank() || entry.key.contains(searchQuery.trim(), ignoreCase = true)
            }
            .sortedWith { first, second ->
                when (sortMode) {
                    AlbumSortMode.MOST_PHOTOS -> {
                        val countOrder = second.value.size.compareTo(first.value.size)
                        if (countOrder != 0) countOrder
                        else first.key.lowercase(Locale.ROOT).compareTo(second.key.lowercase(Locale.ROOT))
                    }
                    AlbumSortMode.ALPHABETICAL ->
                        first.key.lowercase(Locale.ROOT).compareTo(second.key.lowercase(Locale.ROOT))
                    AlbumSortMode.RECENT -> {
                        val firstRecent = first.value.maxOfOrNull { it.dateAddedSeconds } ?: 0L
                        val secondRecent = second.value.maxOfOrNull { it.dateAddedSeconds } ?: 0L
                        val recentOrder = secondRecent.compareTo(firstRecent)
                        if (recentOrder != 0) recentOrder
                        else first.key.lowercase(Locale.ROOT).compareTo(second.key.lowercase(Locale.ROOT))
                    }
                }
            }
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPickPhoto) {
                androidx.compose.material3.Icon(Icons.Outlined.Add, contentDescription = "Import photos")
            }
            IconButton(onClick = { showSearch = !showSearch }) {
                androidx.compose.material3.Icon(Icons.Outlined.Search, contentDescription = "Search albums")
            }
            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    androidx.compose.material3.Icon(Icons.Outlined.MoreVert, contentDescription = "Album options")
                }
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    AlbumSortMode.entries.forEach { mode ->
                        DropdownMenuItem(
                            text = { Text(mode.label) },
                            onClick = { sortMode = mode; showSortMenu = false }
                        )
                    }
                }
            }
        }
        if (showSearch || searchQuery.isNotBlank()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                singleLine = true,
                placeholder = { Text("Search albums") },
                leadingIcon = { androidx.compose.material3.Icon(Icons.Outlined.Search, contentDescription = null) },
                shape = RoundedCornerShape(16.dp)
            )
        }
        LumoraSectionHeader(
            title = "Essential albums",
            trailingText = if (photos.isEmpty()) "0 albums" else "${visibleAlbums.size}",
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
        )

        when {
            photos.isEmpty() -> Box(Modifier.fillMaxSize().padding(22.dp), contentAlignment = Alignment.Center) {
                LumoraEmptyState(
                    icon = Icons.Outlined.Collections,
                    title = "Albums will appear here",
                    description = "Once LUMORA can access your photos, collections from your device will be shown here."
                )
            }
            visibleAlbums.isEmpty() -> Box(Modifier.fillMaxSize().padding(22.dp), contentAlignment = Alignment.Center) {
                LumoraEmptyState(
                    icon = Icons.Outlined.Search,
                    title = "No matching albums",
                    description = "Try another album name or clear your search."
                )
            }
            else -> SamsungAlbumGrid(
                albums = visibleAlbums.map { SamsungAlbumItem(it.key, it.value) },
                onOpenPhoto = onOpenPhoto,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
        }
    }
}