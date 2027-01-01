package com.example.parkingupnvj

import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetBehavior

fun AppCompatActivity.confirmSheet(title: String, message: String, action: String, accept: () -> Unit) {
    val dialog = BottomSheetDialog(this)
    val content = layoutInflater.inflate(R.layout.sheet_confirm, null)
    dialog.setContentView(content)
    content.findViewById<TextView>(R.id.confirmHeading).text = title
    content.findViewById<TextView>(R.id.confirmMessage).text = message
    content.findViewById<TextView>(R.id.confirmAction).apply {
        text = action
        setOnClickListener {
            isEnabled = false
            dialog.dismiss()
            accept()
        }
    }
    content.findViewById<TextView>(R.id.confirmCancel).setOnClickListener { dialog.dismiss() }
    dialog.setOnShowListener { dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED }
    dialog.show()
}
