package com.example.parkingupnvj

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.util.AttributeSet
import android.view.View

class SuccessMark(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val tick = Path()
    private val measure = PathMeasure()
    private val segment = Path()
    private var fraction = 1f
    private var animator: ValueAnimator? = null

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        pen.strokeWidth = w * .068f
        measure.setPath(tick.apply {
            rewind()
            moveTo(w * .245f, h * .51f)
            lineTo(w * .425f, h * .685f)
            lineTo(w * .76f, h * .33f)
        }, false)
    }
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!ValueAnimator.areAnimatorsEnabled()) return
        reveal(dy = 0, scale = .82f)
        fraction = 0f
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 370L
            addUpdateListener {
                fraction = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }
    override fun onDraw(canvas: Canvas) {
        segment.rewind()
        measure.getSegment(0f, measure.length * fraction, segment, true)
        canvas.drawPath(segment, pen)
    }
    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        fraction = 1f
        super.onDetachedFromWindow()
    }
}
