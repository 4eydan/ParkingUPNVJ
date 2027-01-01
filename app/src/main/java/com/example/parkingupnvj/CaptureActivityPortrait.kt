package com.example.parkingupnvj

import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import com.journeyapps.barcodescanner.CaptureActivity

class CaptureActivityPortrait : CaptureActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val gap = (16 * resources.displayMetrics.density).toInt()
        val label = TextView(this).apply {
            text = "Parking UPNVJ   ·   Pindai kendaraan"
            textSize = 15f
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundResource(R.drawable.v2_night)
            setPadding(gap, gap / 2, gap, gap / 2)
        }
        addContentView(label, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
            topMargin = gap * 2
        })
    }
}
