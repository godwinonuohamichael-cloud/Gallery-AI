package com.samsung.android.gallery.widget.photoview

import android.content.Context
import android.graphics.Matrix
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.appcompat.widget.AppCompatImageView
import kotlin.math.min

/**
 * LUMORA-owned implementation of the view contract required by the original
 * Samsung viewer XML: fit-center, pinch zoom, pan and double-tap zoom.
 */
class PhotoViewCompat @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {
    var onSingleTap: (() -> Unit)? = null
    var onZoomChanged: ((Float) -> Unit)? = null

    private val baseMatrix = Matrix()
    private val displayMatrix = Matrix()
    private var zoom = 1f

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val nextZoom = (zoom * detector.scaleFactor).coerceIn(1f, 6f)
                val factor = nextZoom / zoom
                if (factor != 1f) {
                    displayMatrix.postScale(factor, factor, detector.focusX, detector.focusY)
                    zoom = nextZoom
                    if (zoom <= 1.01f) resetZoom() else {
                        imageMatrix = displayMatrix
                        onZoomChanged?.invoke(zoom)
                    }
                }
                return true
            }
        }
    )

    private val gestureDetector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapConfirmed(event: MotionEvent): Boolean {
                performClick()
                onSingleTap?.invoke()
                return true
            }

            override fun onDoubleTap(event: MotionEvent): Boolean {
                if (zoom > 1.05f) resetZoom() else {
                    displayMatrix.postScale(2.5f, 2.5f, event.x, event.y)
                    zoom = 2.5f
                    imageMatrix = displayMatrix
                    onZoomChanged?.invoke(zoom)
                }
                return true
            }

            override fun onScroll(
                first: MotionEvent?,
                current: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                if (zoom <= 1.01f) return false
                displayMatrix.postTranslate(-distanceX, -distanceY)
                imageMatrix = displayMatrix
                return true
            }
        }
    )

    init {
        scaleType = ScaleType.MATRIX
        isClickable = true
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        post { fitImageToView() }
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        fitImageToView()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val scaleHandled = scaleDetector.onTouchEvent(event)
        val gestureHandled = gestureDetector.onTouchEvent(event)
        return scaleHandled || gestureHandled || isClickable
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    fun resetZoom() {
        zoom = 1f
        displayMatrix.set(baseMatrix)
        imageMatrix = displayMatrix
        onZoomChanged?.invoke(zoom)
    }

    private fun fitImageToView() {
        val image = drawable ?: return
        if (width <= paddingLeft + paddingRight || height <= paddingTop + paddingBottom) return
        val imageWidth = image.intrinsicWidth.toFloat().takeIf { it > 0f } ?: width.toFloat()
        val imageHeight = image.intrinsicHeight.toFloat().takeIf { it > 0f } ?: height.toFloat()
        val availableWidth = (width - paddingLeft - paddingRight).toFloat()
        val availableHeight = (height - paddingTop - paddingBottom).toFloat()
        val fitScale = min(availableWidth / imageWidth, availableHeight / imageHeight)
        val offsetX = paddingLeft + (availableWidth - imageWidth * fitScale) / 2f
        val offsetY = paddingTop + (availableHeight - imageHeight * fitScale) / 2f
        baseMatrix.reset()
        baseMatrix.setScale(fitScale, fitScale)
        baseMatrix.postTranslate(offsetX, offsetY)
        resetZoom()
    }
}