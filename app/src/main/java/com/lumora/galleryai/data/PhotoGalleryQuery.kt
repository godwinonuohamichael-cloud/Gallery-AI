package com.lumora.galleryai.data

data class PhotoGalleryEntry(
    val id: Long,
    val name: String,
    val dateAddedSeconds: Long,
    val albumName: String
)

/**
 * Pure gallery query logic. Search matches the filename or the containing
 * album; sorting is deterministic when multiple files share the same date.
 */
object PhotoGalleryQuery {
    fun filterAndSort(
        photos: List<PhotoGalleryEntry>,
        query: String,
        newestFirst: Boolean
    ): List<PhotoGalleryEntry> {
        val normalizedQuery = query.trim()
        val filtered = if (normalizedQuery.isEmpty()) {
            photos
        } else {
            photos.filter { photo ->
                photo.name.contains(normalizedQuery, ignoreCase = true) ||
                    photo.albumName.contains(normalizedQuery, ignoreCase = true)
            }
        }

        val comparator = compareBy<PhotoGalleryEntry> { it.dateAddedSeconds }
            .thenBy { it.id }
        return if (newestFirst) filtered.sortedWith(comparator.reversed())
        else filtered.sortedWith(comparator)
    }
}