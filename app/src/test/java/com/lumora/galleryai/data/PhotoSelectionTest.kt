package com.lumora.galleryai.data

import org.junit.Assert.assertEquals
import org.junit.Test

class PhotoSelectionTest {
    @Test
    fun toggleAddsAnUnselectedPhoto() {
        assertEquals(setOf(12L), PhotoSelection.toggle(emptySet(), 12L))
    }

    @Test
    fun toggleRemovesAnAlreadySelectedPhoto() {
        assertEquals(setOf(7L), PhotoSelection.toggle(setOf(7L, 12L), 12L))
    }

    @Test
    fun selectAllVisiblePreservesExistingSelectionAndAddsVisibleIds() {
        assertEquals(
            setOf(3L, 7L, 12L),
            PhotoSelection.selectAllVisible(setOf(3L), listOf(7L, 12L))
        )
    }

    @Test
    fun selectingAllVisibleDoesNotDuplicateIds() {
        assertEquals(
            setOf(3L, 7L),
            PhotoSelection.selectAllVisible(setOf(3L, 7L), listOf(3L, 7L))
        )
    }

    @Test
    fun selectingAnEmptyVisibleListPreservesCurrentSelection() {
        assertEquals(
            setOf(3L, 7L),
            PhotoSelection.selectAllVisible(setOf(3L, 7L), emptyList())
        )
    }
}