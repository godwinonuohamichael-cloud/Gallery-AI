package com.lumora.galleryai.data

/**
 * Pure selection-state helpers for the gallery. Selection is keyed by stable
 * MediaStore IDs and is never persisted or used to modify an image by itself.
 */
object PhotoSelection {
    fun toggle(selectedIds: Set<Long>, photoId: Long): Set<Long> =
        if (photoId in selectedIds) selectedIds - photoId else selectedIds + photoId

    fun selectAllVisible(selectedIds: Set<Long>, visibleIds: Iterable<Long>): Set<Long> =
        selectedIds + visibleIds
}