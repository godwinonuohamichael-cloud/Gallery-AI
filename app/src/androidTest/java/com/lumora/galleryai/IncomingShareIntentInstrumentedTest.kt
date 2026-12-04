package com.lumora.galleryai

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IncomingShareIntentInstrumentedTest {
    @Test
    fun sendMultipleCollectsParcelableArrayListAndClipDataWithoutDuplicates() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val first = Uri.parse("content://test.provider/images/first")
        val second = Uri.parse("content://test.provider/images/second")
        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/png"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, arrayListOf(first, second))
            clipData = ClipData.newUri(context.contentResolver, "shared images", first).apply {
                addItem(ClipData.Item(second))
                addItem(ClipData.Item(first))
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        assertEquals(
            listOf(first, second),
            extractSharedImageUris(intent, context.contentResolver)
        )
    }

    @Test
    fun sendCollectsSingleExtraAndClipDataUriOnlyOnce() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val shared = Uri.parse("content://test.provider/images/single")
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, shared)
            clipData = ClipData.newUri(context.contentResolver, "shared image", shared)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        assertEquals(
            listOf(shared),
            extractSharedImageUris(intent, context.contentResolver)
        )
    }
}