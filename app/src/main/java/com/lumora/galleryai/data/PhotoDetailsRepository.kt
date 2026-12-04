package com.lumora.galleryai.data

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import java.text.DateFormat
import java.util.Date
import java.util.Locale

data class PhotoDetails(
    val name: String,
    val dimensions: String?,
    val format: String?,
    val fileSize: String?,
    val dateAdded: String?
)

/**
 * Reads basic image-file information only. It deliberately does not read or
 * expose EXIF GPS/location coordinates.
 */
object PhotoDetailsRepository {
    fun load(context: Context, uri: Uri): PhotoDetails {
        val resolver = context.contentResolver

        var displayName: String? = null
        var bytes: Long? = null
        var width: Int? = null
        var height: Int? = null
        var dateAddedSeconds: Long? = null

        runCatching {
            resolver.query(
                uri,
                arrayOf(
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.SIZE,
                    MediaStore.Images.Media.WIDTH,
                    MediaStore.Images.Media.HEIGHT,
                    MediaStore.Images.Media.DATE_ADDED
                ),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    displayName = cursor.stringOrNull(MediaStore.Images.Media.DISPLAY_NAME)
                    bytes = cursor.longOrNull(MediaStore.Images.Media.SIZE)
                    width = cursor.intOrNull(MediaStore.Images.Media.WIDTH)
                    height = cursor.intOrNull(MediaStore.Images.Media.HEIGHT)
                    dateAddedSeconds = cursor.longOrNull(MediaStore.Images.Media.DATE_ADDED)
                }
            }
        }

        // Photo Picker providers do not always expose MediaStore columns.
        // OpenableColumns is the portable fallback for name and file size.
        if (displayName.isNullOrBlank() || bytes == null) {
            runCatching {
                resolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        if (displayName.isNullOrBlank()) {
                            displayName = cursor.stringOrNull(OpenableColumns.DISPLAY_NAME)
                        }
                        if (bytes == null) bytes = cursor.longOrNull(OpenableColumns.SIZE)
                    }
                }
            }
        }

        // If dimensions were not supplied by the provider, read only the
        // encoded image header. inJustDecodeBounds avoids allocating pixels.
        if ((width ?: 0) <= 0 || (height ?: 0) <= 0) {
            runCatching {
                resolver.openInputStream(uri)?.use { input ->
                    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeStream(input, null, options)
                    if (options.outWidth > 0 && options.outHeight > 0) {
                        width = options.outWidth
                        height = options.outHeight
                    }
                }
            }
        }

        val resolvedWidth = width ?: 0
        val resolvedHeight = height ?: 0
        val mimeType = runCatching { resolver.getType(uri) }.getOrNull()
        val fileType = mimeType
            ?.substringAfter('/', missingDelimiterValue = mimeType)
            ?.uppercase(Locale.getDefault())
            ?.takeIf { it.isNotBlank() }

        return PhotoDetails(
            name = displayName?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: "Photograph",
            dimensions = if (resolvedWidth > 0 && resolvedHeight > 0) {
                "${resolvedWidth} × ${resolvedHeight} px"
            } else null,
            format = fileType,
            fileSize = formatBytes(bytes),
            dateAdded = dateAddedSeconds
                ?.takeIf { it > 0L }
                ?.let { DateFormat.getDateTimeInstance().format(Date(it * 1000L)) }
        )
    }

    internal fun formatBytes(bytes: Long?): String? {
        if (bytes == null || bytes < 0L) return null
        if (bytes < 1024L) return "$bytes B"
        val units = arrayOf("KB", "MB", "GB", "TB")
        var amount = bytes.toDouble()
        var index = -1
        do {
            amount /= 1024.0
            index++
        } while (amount >= 1024.0 && index < units.lastIndex)
        return String.format(Locale.getDefault(), "%.1f %s", amount, units[index])
    }

    private fun android.database.Cursor.stringOrNull(column: String): String? {
        val index = getColumnIndex(column)
        return if (index >= 0 && !isNull(index)) getString(index) else null
    }

    private fun android.database.Cursor.longOrNull(column: String): Long? {
        val index = getColumnIndex(column)
        return if (index >= 0 && !isNull(index)) getLong(index) else null
    }

    private fun android.database.Cursor.intOrNull(column: String): Int? {
        val index = getColumnIndex(column)
        return if (index >= 0 && !isNull(index)) getInt(index) else null
    }
}