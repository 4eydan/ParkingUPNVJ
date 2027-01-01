package com.example.parkingupnvj

import android.widget.*
import android.graphics.Color
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.textfield.TextInputLayout

fun ScanQRActivity.showDemoSheet(onContinue: (String, String) -> Unit) {
    val dialog = BottomSheetDialog(this)
    val content = layoutInflater.inflate(R.layout.sheet_vehicle, null)
    dialog.setContentView(content)
    val car = content.findViewById<TextView>(R.id.chooseCar)
    val bike = content.findViewById<TextView>(R.id.chooseMotor)
    val input = content.findViewById<EditText>(R.id.demoPlate)
    val field = content.findViewById<TextInputLayout>(R.id.plateField)
    val next = content.findViewById<Button>(R.id.continueDemo)
    fun select(selected: TextView) {
        for (item in listOf(car,bike)) {
            item.isSelected = item == selected
            item.setBackgroundResource(if (item.isSelected) R.drawable.bg_payment_selected else R.drawable.bg_payment_unselected)
            item.setTextColor(if (item.isSelected) getColor(R.color.colorPrimary) else getColor(R.color.colorTextPrimary))
        }
    }
    select(car)
    car.setOnClickListener { select(car) }
    bike.setOnClickListener { select(bike) }
    fun validate() {
        val raw = input.text.toString()
        val plate = VehicleQr.normalizePlate(raw)
        next.isEnabled = plate != null
        next.alpha = if (plate == null) 0.55f else 1f
        field.error = if (raw.isNotBlank() && plate == null) "Periksa format, misalnya B 1234 UPN" else null
        if (field.error == null) field.helperText = plate ?: "Contoh B 1234 UPN"
    }
    input.doAfterTextChanged { validate() }
    validate()
    next.setOnClickListener {
        val plate = VehicleQr.normalizePlate(input.text.toString()) ?: return@setOnClickListener
        next.isEnabled = false
        dialog.dismiss()
        onContinue(if (car.isSelected) "Car" else "Motorcycle", plate)
    }
    content.findViewById<TextView>(R.id.cancelDemo).setOnClickListener { dialog.dismiss() }
    dialog.setOnShowListener {
        (content.parent as? android.view.View)?.setBackgroundColor(Color.TRANSPARENT)
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
    }
    dialog.show()
}
