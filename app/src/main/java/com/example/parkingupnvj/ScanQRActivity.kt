package com.example.parkingupnvj

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ScanQRActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TICKET_ID = "extra_ticket_id"
        const val EXTRA_ENTRY_TIME = "extra_entry_time"
        const val EXTRA_DURATION = "extra_duration"
        const val EXTRA_COST = "extra_cost"
        const val EXTRA_VEHICLE_TYPE = "extra_vehicle_type"
        const val EXTRA_GATE_LOCATION = "extra_gate_location"
    }

    private var gateLocation: String = "Gate B - Engineering Faculty"

    private lateinit var tvBackButton: TextView
    private lateinit var btnScanQR: Button

    private val scanner = registerForActivityResult(ScanContract()) { result ->
        val raw = result.contents
        if (raw != null) {
            val vehicle = VehicleQr.parse(raw)
            if (vehicle == null) {
                Toast.makeText(this, "QR tidak valid untuk ParkingUPNVJ", Toast.LENGTH_LONG).show()
            } else {
                confirmSheet("Konfirmasi kendaraan", "${vehicle.type} • ${vehicle.plate}\nPembayaran hanya simulasi.", "Lanjut") { navigateToSlots(vehicle.type, vehicle.plate) }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan_qr)
        animateEntrance()

        receiveSlotData()
        initViews()
        setupClickListeners()
    }

    private fun receiveSlotData() {
        intent?.getStringExtra(DetailParkingActivity.EXTRA_GATE_LOCATION)?.let {
            gateLocation = it
        }
    }

    private fun initViews() {
        tvBackButton = findViewById(R.id.tvBackButton)
        btnScanQR = findViewById(R.id.btnScanQR)
        btnScanQR.text = "Buka kamera"
    }

    private fun setupClickListeners() {
        tvBackButton.setOnClickListener { finish() }
        btnScanQR.setOnClickListener {
            if (!packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_CAMERA_ANY)) {
                Toast.makeText(this, "Kamera tidak tersedia. Gunakan Demo Mode.", Toast.LENGTH_LONG).show()
            } else {
                scanner.launch(ScanOptions().apply {
                    setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    setCaptureActivity(CaptureActivityPortrait::class.java)
                    setOrientationLocked(true)
                    setPrompt("Arahkan kamera ke QR kendaraan")
                    setBeepEnabled(false)
                })
            }
        }
        findViewById<Button>(R.id.btnDemoMode).setOnClickListener {
            showDemoSheet(::navigateToSlots)
        }
    }

    private fun navigateToSlots(vehicleType: String, vehiclePlate: String) {
        val intent = Intent(this, DetailParkingActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_PARKING_AREA, ParkingArea(if (vehicleType == "Car") "Car Parking" else "Motorcycle Parking", gateLocation, vehicleType, 0, 16))
            putExtra(DetailParkingActivity.EXTRA_IS_SELECTION_MODE, true)
            putExtra(PaymentActivity.EXTRA_VEHICLE_PLATE, vehiclePlate)
            putExtra(PaymentActivity.EXTRA_VEHICLE_TYPE, vehicleType)
            putExtra(PaymentActivity.EXTRA_DURATION, "Flat rate (demo)")
            putExtra(PaymentActivity.EXTRA_TOTAL_PRICE, if (vehicleType == "Car") "Rp 5.000" else "Rp 2.000")
            putExtra(PaymentActivity.EXTRA_GATE_LOCATION, gateLocation)
        }
        startActivity(intent)
        finish()
    }
}
