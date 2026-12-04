package androidx.appcompat.widget

import android.content.Context
import android.util.AttributeSet
import android.widget.ProgressBar

/** Platform ProgressBar adapter for Samsung XML layouts that declare SeslProgressBar. */
class SeslProgressBar @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ProgressBar(context, attrs, defStyleAttr)