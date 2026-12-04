package com.lumora.galleryai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.lumora.galleryai.data.PhotoItem
import com.lumora.galleryai.ui.components.LumoraGlassPanel

@Composable
fun CollectionsScreen(
    photos: List<PhotoItem>,
    onOpenPhoto: (PhotoItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedAlbum by remember { mutableStateOf("All") }

    // Use only folders already represented by the local media repository. This
    // keeps the filters honest and avoids inventing categories from photo GPS.
    val albums = remember(photos) {
        photos.groupBy { it.albumName.ifBlank { "Other" } }
            .entries
            .sortedByDescending { it.value.size }
    }
    val visibleAlbums = remember(albums, searchQuery, selectedAlbum) {
        albums.filter { album ->
            (selectedAlbum == "All" || album.key == selectedAlbum) &&
                (searchQuery.isBlank() || album.key.contains(searchQuery, ignoreCase = true))
        }
    }

    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "Collections",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Browse your photos by album",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Search albums") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                shape = RoundedCornerShape(18.dp),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.58f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.38f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.56f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.26f)
                )
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val filters = listOf("All") + albums.map { it.key }
                filters.forEach { label ->
                    Surface(
                        modifier = Modifier.clip(CircleShape).clickable {
                            selectedAlbum = label
                        },
                        shape = CircleShape,
                        color = if (selectedAlbum == label) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selectedAlbum == label) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    ) {
                        Text(
                            label,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (selectedAlbum == "All") "Albums on this device" else selectedAlbum,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "${visibleAlbums.size} albums",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (visibleAlbums.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Text("No matching albums", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Try another search or choose All to see every album.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            visibleAlbums.chunked(2).forEach { albumRow ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        albumRow.forEach { album ->
                            LumoraGlassPanel(
                                modifier = Modifier.weight(1f).clickable {
                                    album.value.firstOrNull()?.let(onOpenPhoto)
                                },
                                cornerRadius = 20
                            ) {
                                Column {
                                    AsyncImage(
                                        model = album.value.firstOrNull()?.uri,
                                        contentDescription = "${album.key} album cover",
                                        modifier = Modifier.fillMaxWidth().height(126.dp)
                                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            album.key,
                                            maxLines = 1,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            "${album.value.size} photos",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        if (albumRow.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private data class MenuAction(
    val title: String,
    val icon: ImageVector,
    val action: () -> Unit,
    val enabled: Boolean = true
)

@Composable
fun GalleryMenuSheet(
    onVideos: () -> Unit,
    onFavorites: () -> Unit,
    onRecent: () -> Unit,
    onShotTypes: () -> Unit,
    onPrivateAlbum: () -> Unit,
    onTrash: () -> Unit,
    onSettings: () -> Unit,
    onStudio: () -> Unit
) {
    val actions = listOf(
        MenuAction("Videos", Icons.Outlined.Movie, onVideos),
        MenuAction("Favorites", Icons.Outlined.FavoriteBorder, onFavorites),
        MenuAction("Recent", Icons.Outlined.History, onRecent),
        MenuAction("Shot types", Icons.Outlined.PhotoCamera, onShotTypes),
        MenuAction("Private album", Icons.Outlined.Lock, onPrivateAlbum),
        MenuAction("Trash", Icons.Outlined.Delete, onTrash),
        MenuAction("Settings", Icons.Outlined.Settings, onSettings),
        MenuAction("Studio", Icons.Outlined.AutoAwesome, onStudio)
    )
    Column(
        Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Menu",
            modifier = Modifier.padding(start = 8.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth().height(184.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            items(actions) { item ->
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = item.enabled, onClick = item.action)
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LumoraGlassPanel(
                        modifier = Modifier.size(50.dp),
                        cornerRadius = 18
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Text(
                        item.title,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        minLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryPill(label: String, selected: Boolean) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
        contentColor = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface,
        shape = CircleShape
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style = MaterialTheme.typography.labelLarge)
    }
}
