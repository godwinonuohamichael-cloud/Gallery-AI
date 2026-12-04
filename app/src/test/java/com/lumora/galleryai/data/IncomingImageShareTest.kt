package com.lumora.galleryai.data

import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Test

class IncomingImageShareTest {
    private val png = "content://provider/images/one"
    private val jpeg = "content://provider/images/two"
    private val text = "content://provider/documents/three"

    @Test
    fun acceptsSingleAndMultipleImageShareActions() {
        assertEquals(
            listOf(png),
            IncomingImageShare.filterImageUriStrings(
                Intent.ACTION_SEND, "image/png", listOf(png)
            ) { "image/png" }
        )
        assertEquals(
            listOf(png, jpeg),
            IncomingImageShare.filterImageUriStrings(
                Intent.ACTION_SEND_MULTIPLE, "image/*", listOf(png, jpeg)
            ) { "image/png" }
        )
    }

    @Test
    fun rejectsOtherActionsAndNonImageDeclaredTypes() {
        assertEquals(
            emptyList<String>(),
            IncomingImageShare.filterImageUriStrings("android.intent.action.VIEW", "image/png", listOf(png)) { "image/png" }
        )
        assertEquals(
            emptyList<String>(),
            IncomingImageShare.filterImageUriStrings(Intent.ACTION_SEND, "text/plain", listOf(png)) { "image/png" }
        )
    }

    @Test
    fun deduplicatesUrisFromExtraStreamDataAndClipDataCandidates() {
        assertEquals(
            listOf(png, jpeg),
            IncomingImageShare.filterImageUriStrings(
                Intent.ACTION_SEND_MULTIPLE,
                "image/*",
                listOf(png, jpeg, png, null, jpeg)
            ) { "image/jpeg" }
        )
    }

    @Test
    fun acceptsOnlyContentUris() {
        assertEquals(
            listOf(png),
            IncomingImageShare.filterImageUriStrings(
                Intent.ACTION_SEND,
                "image/png",
                listOf(png, "file:///sdcard/Pictures/photo.png", "https://example.com/photo.png")
            ) { "image/png" }
        )
    }

    @Test
    fun providerMimeTypeRejectsAUriThatIsNotAnImage() {
        assertEquals(
            emptyList<String>(),
            IncomingImageShare.filterImageUriStrings(
                Intent.ACTION_SEND, "image/*", listOf(text)
            ) { "application/pdf" }
        )
    }

    @Test
    fun declaredImageTypeIsFallbackWhenProviderDoesNotReportMimeType() {
        assertEquals(
            listOf(png),
            IncomingImageShare.filterImageUriStrings(
                Intent.ACTION_SEND, "image/png", listOf(png)
            ) { null }
        )
    }

    @Test
    fun missingDeclaredMimeRequiresProviderImageType() {
        assertEquals(
            listOf(png),
            IncomingImageShare.filterImageUriStrings(
                Intent.ACTION_SEND, null, listOf(png)
            ) { "image/png" }
        )
        assertEquals(
            emptyList<String>(),
            IncomingImageShare.filterImageUriStrings(
                Intent.ACTION_SEND, null, listOf(png)
            ) { null }
        )
    }
}