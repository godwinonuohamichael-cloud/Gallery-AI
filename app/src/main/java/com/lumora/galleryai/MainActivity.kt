package com.lumora.galleryai

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lumora.galleryai.data.IncomingImageShare
import com.lumora.galleryai.ui.LumoraApp

class MainActivity : ComponentActivity() {
    private var incomingSharedUris by mutableStateOf<List<Uri>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        incomingSharedUris = extractSharedImageUris(intent, contentResolver)
        setContent {
            LumoraApp(
                incomingSharedUris = incomingSharedUris,
                onIncomingSharedUrisConsumed = { incomingSharedUris = emptyList() }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incomingSharedUris = extractSharedImageUris(intent, contentResolver)
    }

}

internal fun extractSharedImageUris(
    intent: Intent?,
    contentResolver: android.content.ContentResolver
): List<Uri> {
    if (intent == null) return emptyList()
    if (intent.action != Intent.ACTION_SEND &&
        intent.action != Intent.ACTION_SEND_MULTIPLE
    ) return emptyList()

    val candidates = mutableListOf<String?>()
    intent.data?.toString()?.let(candidates::add)

    // Accept both documented EXTRA_STREAM shapes and ClipData. Different
    // senders populate different combinations; the helper removes repeats.
    if (Build.VERSION.SDK_INT >= 33) {
        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            ?.toString()?.let(candidates::add)
        intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
            ?.forEach { candidates += it.toString() }
    } else {
        @Suppress("DEPRECATION")
        intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
            ?.toString()?.let(candidates::add)
        @Suppress("DEPRECATION")
        intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
            ?.forEach { candidates += it.toString() }
    }

    intent.clipData?.let { clip ->
        for (index in 0 until clip.itemCount) {
            candidates += clip.getItemAt(index).uri?.toString()
        }
    }

    val declaredMimeType = intent.type
        ?: intent.clipData?.description?.takeIf { it.mimeTypeCount > 0 }?.getMimeType(0)

    return IncomingImageShare.filterImageUriStrings(
        action = intent.action,
        declaredMimeType = declaredMimeType,
        candidates = candidates,
        resolveMimeType = { uriString ->
            runCatching { contentResolver.getType(Uri.parse(uriString)) }.getOrNull()
        }
    ).mapNotNull { uriString ->
        runCatching { Uri.parse(uriString) }.getOrNull()
    }
}