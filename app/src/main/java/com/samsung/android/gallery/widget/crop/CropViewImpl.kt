package com.samsung.android.gallery.widget.crop

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

/** LUMORA crop-frame adapter for the imported Samsung cropper layout. */
class CropViewImpl @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private var aspectRatio: Float? = null
    private val density = resources.displayMetrics.density
    private val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x99000000.toInt() }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF7F7F7.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x99FFFFFF.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 0.8f * density
    }
    private val cropRect = RectF()

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        setWillNotDraw(false)
    }

    fun setAspectRatio(value: Float?) {
        aspectRatio = value?.takeIf { it.isFinite() && it > 0f }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val widthF = width.toFloat()
        val heightF = height.toFloat()
        if (widthF <= 0f || heightF <= 0f) return
        val margin = 0.045f * min(widthF, heightF)
        val availableWidth = widthF - margin * 2f
        val availableHeight = heightF - margin * 2f
        val ratio = aspectRatio
        if (ratio == null) {
            cropRect.set(margin, margin, widthF - margin, heightF - margin)
        } else if (availableWidth / availableHeight > ratio) {
            val cropHeight = availableHeight
            val cropWidth = cropHeight * ratio
            val left = (widthF - cropWidth) / 2f
            cropRect.set(left, margin, left + cropWidth, margin + cropHeight)
        } else {
            val cropWidth = availableWidth
            val cropHeight = cropWidth / ratio
            val top = (heightF - cropHeight) / 2f
            cropRect.set(margin, top, margin + cropWidth, top + cropHeight)
        }
        val outside = Path().apply {
            fillType = Path.FillType.EVEN_ODD
            addRect(0f, 0f, widthF, heightF, Path.Direction.CW)
            addRect(cropRect, Path.Direction.CW)
        }
        canvas.drawPath(outside, scrimPaint)
        canvas.drawRect(cropRect, borderPaint)
        val x1 = cropRect.left + cropRect.width() / 3f
        val x2 = cropRect.left + cropRect.width() * 2f / 3f
        val y1 = cropRect.top + cropRect.height() / 3f
        val y2 = cropRect.top + cropRect.height() * 2f / 3f
        canvas.drawLine(x1, cropRect.top, x1, cropRect.bottom, gridPaint)
        canvas.drawLine(x2, cropRect.top, x2, cropRect.bottom, gridPaint)
        canvas.drawLine(cropRect.left, y1, cropRect.right, y1, gridPaint)
        canvas.drawLine(cropRect.left, y2, cropRect.right, y2, gridPaint)
    }
}