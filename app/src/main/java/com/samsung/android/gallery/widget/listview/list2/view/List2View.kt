package com.samsung.android.gallery.widget.listview.list2.view

import android.content.Context
import android.util.AttributeSet
import androidx.recyclerview.widget.RecyclerView

class List2View @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : RecyclerView(context, attrs, defStyleAttr) {
    init { overScrollMode = OVER_SCROLL_NEVER; itemAnimator = null }
}