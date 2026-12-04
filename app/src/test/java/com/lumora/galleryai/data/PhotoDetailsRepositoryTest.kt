package com.lumora.galleryai.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhotoDetailsRepositoryTest {
    @Test
    fun formatsBytesBelowOneKilobyte() {
        assertEquals("0 B", PhotoDetailsRepository.formatBytes(0L))
        assertEquals("512 B", PhotoDetailsRepository.formatBytes(512L))
    }

    @Test
    fun formatsKilobytesAndMegabytes() {
        assertEquals("1.0 KB", PhotoDetailsRepository.formatBytes(1024L))
        assertEquals("1.5 MB", PhotoDetailsRepository.formatBytes(1_572_864L))
    }

    @Test
    fun rejectsUnknownAndNegativeFileSizes() {
        assertNull(PhotoDetailsRepository.formatBytes(null))
        assertNull(PhotoDetailsRepository.formatBytes(-1L))
    }
}