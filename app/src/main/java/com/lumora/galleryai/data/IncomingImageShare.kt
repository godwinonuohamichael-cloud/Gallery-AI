package com.lumora.galleryai.data

import android.content.Intent

/**
 * URI-string validation can be tested on the JVM without Android's stubbed
 * Uri implementation. MainActivity converts accepted strings to Uri objects.
 * Incoming content URIs remain shared in-place; no extra media copy is made.
 */
object IncomingImageShare {
    fun filterImageUriStrings(
        action: String?,
        declaredMimeType: String?,
        candidates: Iterable<String?>,
        resolveMimeType: (String) -> String?
    ): List<String> {
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) {
            return emptyList()
        }
        if (declaredMimeType != null && !declaredMimeType.startsWith("image/", ignoreCase = true)) {
            return emptyList()
        }

        val unique = LinkedHashSet<String>()
        candidates.forEach { value ->
            val uriString = value?.trim()?.takeIf { it.isNotEmpty() } ?: return@forEach
            val colon = uriString.indexOf(':')
            if (colon <= 0 || !uriString.substring(0, colon).equals("content", ignoreCase = true)) {
                return@forEach
            }

            val actualMimeType = runCatching { resolveMimeType(uriString) }.getOrNull()
            val isImage = when {
                actualMimeType != null ->
                    actualMimeType.startsWith("image/", ignoreCase = true)
                declaredMimeType != null ->
                    declaredMimeType.startsWith("image/", ignoreCase = true)
                else -> false
            }
            if (isImage) unique += uriString
        }
        return unique.toList()
    }
}