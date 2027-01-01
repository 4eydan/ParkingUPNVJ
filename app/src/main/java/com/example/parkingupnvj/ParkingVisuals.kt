package com.example.parkingupnvj

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.recyclerview.widget.RecyclerView

class TicketSeam(context: Context, attrs: AttributeSet) : View(context, attrs) {
    private val cut = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(243,246,252) }
    private val dash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(183,199,220)
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density
        pathEffect = DashPathEffect(floatArrayOf(5f * strokeWidth,4f * strokeWidth),0f)
    }
    override fun onDraw(canvas: Canvas) {
        val y = height / 2f
        canvas.drawCircle(0f,y,y,cut)
        canvas.drawCircle(width.toFloat(),y,y,cut)
        canvas.drawLine(y*1.6f,y,width-y*1.6f,y,dash)
    }
}

class ParkingLane(context: Context) : RecyclerView.ItemDecoration() {
    private val dp = context.resources.displayMetrics.density
    private val road = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(70,87,112) }
    private val stripe = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = dp * 1.6f
        strokeCap = Paint.Cap.ROUND
    }
    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        if (parent.getChildAdapterPosition(view) in 0..3) outRect.bottom = (40 * dp).toInt()
    }
    override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        val first = parent.findViewHolderForAdapterPosition(0)?.itemView ?: return
        val y = first.bottom + 23 * dp
        val mid = parent.width / 2f
        c.drawRoundRect(0f,y-16*dp,parent.width.toFloat(),y+16*dp,6*dp,6*dp,road)
        var x = 10*dp
        while (x < mid-30*dp) {
            c.drawLine(x,y,x+10*dp,y,stripe)
            c.drawLine(parent.width-x,y,parent.width-x-10*dp,y,stripe)
            x += 20*dp
        }
        c.drawLine(mid-12*dp,y,mid+12*dp,y,stripe)
        for (sign in listOf(-1,1)) c.drawLine(mid+6*dp,y+sign*6*dp,mid+12*dp,y,stripe)
    }
}
