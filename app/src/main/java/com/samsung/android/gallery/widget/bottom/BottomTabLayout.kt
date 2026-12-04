package com.samsung.android.gallery.widget.bottom

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.lumora.galleryai.R

/**
 * LUMORA compatibility implementation for Samsung's imported bottom-tab XML.
 * Dimensions come from the original resource qualifiers; actual app colors
 * are passed from the Samsung-token Compose theme.
 */
class BottomTabLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private data class Tab(val label: String, val icon: Int)

    private val tabs = listOf(
        Tab("Pictures", R.drawable.sgr_bottom_tab_ic_pictures),
        Tab("Albums", R.drawable.sgr_bottom_tab_ic_albums),
        Tab("Collections", R.drawable.sgr_bottom_tab_ic_stories),
        Tab("Menu", R.drawable.sgr_gallery_ic_ab_more)
    )

    private val itemViews = mutableListOf<LinearLayout>()
    private val iconViews = mutableListOf<ImageView>()
    private val textViews = mutableListOf<TextView>()
    private var listener: ((Int) -> Unit)? = null
    private var surfaceColor = 0xFF3A3A3D.toInt()
    private var selectedPillColor = 0xFF4D4D52.toInt()
    private var selectedForeground = Color.WHITE
    private var normalForeground = 0xFFCCCCCE.toInt()
    private var rippleColor = 0x1AFFFFFF
    var selectedIndex: Int = 0
        private set

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(
            dimen(R.dimen.sgr_sesl_bottom_navigation_floating_padding_horizontal),
            dimen(R.dimen.sgr_sesl_bottom_navigation_icon_only_mode_background_vertical_inset),
            dimen(R.dimen.sgr_sesl_bottom_navigation_floating_padding_horizontal),
            dimen(R.dimen.sgr_sesl_bottom_navigation_icon_only_mode_background_vertical_inset)
        )
        tabs.forEachIndexed { index, tab ->
            val item = LinearLayout(context).apply {
                orientation = VERTICAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                setPadding(
                    dimen(R.dimen.sgr_sesl_bottom_navigation_floating_icon_text_selected_side_padding),
                    0,
                    dimen(R.dimen.sgr_sesl_bottom_navigation_floating_icon_text_selected_side_padding),
                    0
                )
                foreground = RippleDrawable(ColorStateList.valueOf(rippleColor), null, null)
                setOnClickListener {
                    setSelectedTab(index)
                    listener?.invoke(index)
                }
            }
            val icon = ImageView(context).apply {
                setImageResource(tab.icon)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                contentDescription = tab.label
                layoutParams = LayoutParams(
                    dimen(R.dimen.sgr_sesl_bottom_navigation_icon_size),
                    dimen(R.dimen.sgr_sesl_bottom_navigation_icon_size)
                )
            }
            val label = TextView(context).apply {
                text = tab.label
                setTextSize(
                    TypedValue.COMPLEX_UNIT_PX,
                    resources.getDimension(R.dimen.sgr_sesl_bottom_navigation_floating_icon_text_mode_text_size)
                )
                gravity = Gravity.CENTER
                setPadding(
                    0,
                    dimen(R.dimen.sgr_sesl_bottom_navigation_label_padding_vertical),
                    0,
                    dimen(R.dimen.sgr_sesl_bottom_navigation_label_padding_bottom)
                )
                maxLines = 1
                includeFontPadding = false
            }
            item.addView(icon)
            item.addView(label)
            addView(item, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f))
            itemViews += item
            iconViews += icon
            textViews += label
        }
        applySurface()
        setSelectedTab(0)
    }

    fun setOnTabSelectedListener(callback: ((Int) -> Unit)?) {
        listener = callback
    }

    fun setAppearance(
        surface: Int,
        selectedPill: Int,
        selectedText: Int,
        normalText: Int,
        ripple: Int
    ) {
        surfaceColor = surface
        selectedPillColor = selectedPill
        selectedForeground = selectedText
        normalForeground = normalText
        rippleColor = ripple
        applySurface()
        setSelectedTab(selectedIndex)
    }

    fun setSelectedTab(index: Int) {
        selectedIndex = index.coerceIn(0, tabs.lastIndex)
        val iconStates = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_selected), intArrayOf()),
            intArrayOf(selectedForeground, normalForeground)
        )
        itemViews.forEachIndexed { i, item ->
            val selected = i == selectedIndex
            item.isSelected = selected
            item.background = if (selected) roundedBackground(selectedPillColor) else null
            item.foreground = RippleDrawable(ColorStateList.valueOf(rippleColor), null, null)
            iconViews[i].isSelected = selected
            iconViews[i].imageTintList = iconStates
            textViews[i].isSelected = selected
            textViews[i].setTextColor(if (selected) selectedForeground else normalForeground)
        }
    }

    private fun applySurface() {
        background = roundedBackground(surfaceColor)
    }

    private fun roundedBackground(color: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = (dimen(R.dimen.sgr_bottom_view_floating_height) / 2f)
        setColor(color)
    }

    private fun dimen(id: Int): Int = resources.getDimensionPixelSize(id)

}