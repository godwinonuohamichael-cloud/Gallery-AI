package com.samsung.android.gallery.widget

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.widget.LinearLayout
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView

/** LUMORA compatibility implementation for Samsung Gallery's thumbnail view. */
class PinchImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr)

/** Samsung Gallery typography backed by AndroidX AppCompat. */
class GalleryTextView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr)

/** Safe empty-state host for original Samsung layouts. */
class NoItemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {
    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        val appNamespace = "http://schemas.android.com/apk/res-auto"
        val labelId = attrs?.getAttributeResourceValue(appNamespace, "sgr_label", 0) ?: 0
        val descriptionId = attrs?.getAttributeResourceValue(appNamespace, "sgr_description", 0) ?: 0
        val title = AppCompatTextView(context).apply {
            text = if (labelId != 0) runCatching { context.getString(labelId) }.getOrDefault("No items") else "No items"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val description = AppCompatTextView(context).apply {
            text = if (descriptionId != 0) runCatching { context.getString(descriptionId) }.getOrDefault("") else ""
            textSize = 13f
            setTextColor(0xFFB5B5B8.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(8), dp(18), 0)
        }
        addView(title, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        addView(description, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
    }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}