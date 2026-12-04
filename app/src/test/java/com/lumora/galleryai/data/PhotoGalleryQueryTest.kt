package com.lumora.galleryai.data

import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoGalleryQueryTest {
    private val photos = listOf(
        PhotoGalleryEntry(10L, "holiday.jpg", 100L, "Camera"),
        PhotoGalleryEntry(20L, "portrait.png", 300L, "Pictures"),
        PhotoGalleryEntry(30L, "travel-test.webp", 200L, "Imports"),
        PhotoGalleryEntry(40L, "same-date-a.jpg", 200L, "Camera"),
        PhotoGalleryEntry(41L, "same-date-b.jpg", 200L, "Camera")
    )

    @Test
    fun emptyQueryReturnsAllPhotosNewestFirst() {
        assertEquals(
            listOf(20L, 41L, 40L, 30L, 10L),
            PhotoGalleryQuery.filterAndSort(photos, "", newestFirst = true).map { it.id }
        )
    }

    @Test
    fun newestAndOldestProduceReverseChronologicalOrder() {
        val newest = PhotoGalleryQuery.filterAndSort(photos, "", newestFirst = true)
        val oldest = PhotoGalleryQuery.filterAndSort(photos, "", newestFirst = false)
        assertEquals(listOf(20L, 41L, 40L, 30L, 10L), newest.map { it.id })
        assertEquals(listOf(10L, 30L, 40L, 41L, 20L), oldest.map { it.id })
    }

    @Test
    fun searchMatchesFilenameCaseInsensitively() {
        assertEquals(
            listOf(10L),
            PhotoGalleryQuery.filterAndSort(photos, "HOLIDAY", newestFirst = true).map { it.id }
        )
    }

    @Test
    fun searchMatchesAlbumName() {
        assertEquals(
            listOf(41L, 40L, 10L),
            PhotoGalleryQuery.filterAndSort(photos, "camera", newestFirst = true).map { it.id }
        )
    }

    @Test
    fun searchTrimsWhitespaceAndReturnsEmptyForNoMatch() {
        assertEquals(
            listOf(20L),
            PhotoGalleryQuery.filterAndSort(photos, "  portrait  ", newestFirst = true).map { it.id }
        )
        assertEquals(
            emptyList<Long>(),
            PhotoGalleryQuery.filterAndSort(photos, "not-a-photo", newestFirst = true).map { it.id }
        )
    }
}