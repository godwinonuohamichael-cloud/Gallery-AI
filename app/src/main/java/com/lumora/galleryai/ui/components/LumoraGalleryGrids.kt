package com.lumora.galleryai.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LumoraAlbumGridItem(val name: String, val photos: List<PhotoItem>)

/** Original Compose photo grid with date group headers and selection semantics. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LumoraPhotoGrid(
    photos: List<PhotoItem>,
    selectedPhotoIds: Set<Long>,
    onOpenPhoto: (PhotoItem) -> Unit,
    onToggleSelection: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = remember { SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()) }
    val today = remember { formatter.format(Date()) }
    val groups = remember(photos) {
        photos.groupBy { formatter.format(Date(it.dateAddedSeconds * 1000L)) }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 88.dp),
        modifier = modifier,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        groups.forEach { (date, dayPhotos) ->
            item(key = "date_$date", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    if (date == today) "Today" else date,
                    modifier = Modifier.fillMaxWidth().padding(start = 3.dp, top = 11.dp, bottom = 7.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
            items(dayPhotos, key = { it.id }) { photo ->
                val selected = photo.id in selectedPhotoIds
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .combinedClickable(
                            onClick = {
                                if (selected) onToggleSelection(photo.id) else onOpenPhoto(photo)
                            },
                            onLongClick = { onToggleSelection(photo.id) }
                        )
                        .then(
                            if (selected) Modifier.border(
                                2.dp,
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(10.dp)
                            ) else Modifier
                        )
                ) {
                    AsyncImage(
                        model = photo.uri,
                        contentDescription = photo.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    if (selected) {
                        Box(
                            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            Surface(
                                modifier = Modifier.padding(7.dp).size(23.dp),
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            ) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Editorial album cards with oversized covers and a floating count badge. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LumoraAlbumGrid(
    albums: List<LumoraAlbumGridItem>,
    onOpenPhoto: (PhotoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 148.dp),
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 7.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(13.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(albums, key = { it.name }) { album ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
                    .combinedClickable(onClick = { album.photos.firstOrNull()?.let(onOpenPhoto) })
            ) {
                Box(
                    Modifier.fillMaxWidth().aspectRatio(1.12f)
                        .clip(RoundedCornerShape(19.dp))
                ) {
                    AsyncImage(
                        model = album.photos.firstOrNull()?.uri,
                        contentDescription = "${album.name} album cover",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.24f))
                            )
                        )
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd).padding(9.dp),
                        color = Color.Black.copy(alpha = 0.52f),
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Text(
                            album.photos.size.toString(),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp)) {
                    Text(
                        album.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        "${album.photos.size} photos",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}