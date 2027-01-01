package com.example.parkingupnvj
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PARKING_AREA = "extra_parking_area"
    }

    private lateinit var cardCarParkingLapangan: CardView
    private lateinit var cardCarParkingKantin: CardView
    private lateinit var cardActiveTicket: CardView
    private lateinit var tvActiveTicketInfo: TextView
    private lateinit var tvCarAvailable: TextView
    private lateinit var tvCarTotal: TextView
    private lateinit var tvMotorAvailable: TextView
    private lateinit var tvMotorTotal: TextView
    private lateinit var btnScanQR: android.widget.Button
    private lateinit var navHistory: TextView

    private lateinit var db: AppDatabase
    private var hasActiveTicket = false

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.getInstance(this)
        NotificationHelper.createNotificationChannel(this)
        requestNotificationPermissionIfNeeded()

        initViews()
        cardCarParkingLapangan.reveal(dy = 18)
        cardCarParkingKantin.reveal(dy = 18, delay = 75L)
        setupClickListeners()
        observeActiveTransaction()
        setupParkingStats()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun initViews() {
        cardCarParkingLapangan = findViewById(R.id.cardCarParkingLapangan)
        cardCarParkingKantin = findViewById(R.id.cardCarParkingKantin)
        cardActiveTicket = findViewById(R.id.cardActiveTicket)
        tvActiveTicketInfo = findViewById(R.id.tvActiveTicketInfo)

        tvCarAvailable = findViewById(R.id.tvCarAvailable)
        tvCarTotal = findViewById(R.id.tvCarTotal)
        tvMotorAvailable = findViewById(R.id.tvMotorAvailable)
        tvMotorTotal = findViewById(R.id.tvMotorTotal)

        btnScanQR = findViewById(R.id.btnScanQR)
        navHistory = findViewById(R.id.navHistory)
    }

    private fun setupClickListeners() {
        cardCarParkingLapangan.setOnClickListener {
            val area = ParkingArea("Car Parking", "Lapangan UPN & Parkiran FK", ParkingArea.TYPE_CAR, 0, 16)
            navigateToDetail(area)
        }

        cardCarParkingKantin.setOnClickListener {
            val area = ParkingArea("Motorcycle Parking", "Parkiran Kantin & Parkiran Beska", ParkingArea.TYPE_MOTOR, 0, 16)
            navigateToDetail(area)
        }

        btnScanQR.setOnClickListener {
            if (blockIfHasActiveTicket()) return@setOnClickListener
            startActivity(Intent(this, ScanQRActivity::class.java))
        }

        navHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun blockIfHasActiveTicket(): Boolean {
        if (hasActiveTicket) {
            Toast.makeText(this, "Anda masih memiliki tiket aktif! Selesaikan parkir terlebih dahulu.", Toast.LENGTH_SHORT).show()
            return true
        }
        return false
    }

    private fun setupParkingStats() {
        lifecycleScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        ParkingCore.ensureArea(db, "Car Parking")
                        ParkingCore.ensureArea(db, "Motorcycle Parking")
                    }
                    
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    android.widget.Toast.makeText(this@MainActivity, "Operasi database gagal. Coba lagi.", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        observeStats("Car Parking", tvCarAvailable, tvCarTotal, 16)
        observeStats("Motorcycle Parking", tvMotorAvailable, tvMotorTotal, 16)
    }

    private fun observeStats(areaName: String, tvAvailable: TextView, tvTotal: TextView, defaultTotal: Int) {
        val meter = findViewById<com.google.android.material.progressindicator.LinearProgressIndicator>(
            if (tvAvailable == tvCarAvailable) R.id.freeCar else R.id.freeMotor)
        meter.max = defaultTotal
        db.parkingDao().getLahanByNameLiveData(areaName).observe(this) { lahan ->
            if (lahan != null) {
                db.parkingDao().getAvailableCount(lahan.id).observe(this) { count ->
                    tvAvailable.text = count.toString()
                    meter.setProgressCompat(count, android.animation.ValueAnimator.areAnimatorsEnabled())
                }
                db.parkingDao().getTotalCountLiveData(lahan.id).observe(this) { total ->
                    tvTotal.text = " / $total"
                    meter.max = total.coerceAtLeast(1)
                }
            } else {
                tvAvailable.text = "0"
                tvTotal.text = " / $defaultTotal"
            }
        }
    }

    private fun observeActiveTransaction() {
        db.parkingDao().getLatestActiveTransaction().observe(this) { transaksi ->
            val rates = findViewById<TextView>(R.id.demoRates)
            rates.visibility = if (transaksi == null) android.view.View.VISIBLE else android.view.View.GONE
            rates.text = "Tarif simulasi per sesi\nMobil ${ParkingCore.money(ParkingCore.price("Car"))}   ·   Motor ${ParkingCore.money(ParkingCore.price("Motorcycle"))}"
            if (transaksi != null) {
                hasActiveTicket = true
                btnScanQR.text = "Tiket saya"
                (btnScanQR as com.google.android.material.button.MaterialButton).setIconResource(R.drawable.park_pass)
                btnScanQR.setOnClickListener { cardActiveTicket.performClick() }
                cardActiveTicket.visibility = android.view.View.VISIBLE
                val entry = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(transaksi.waktu_masuk))
                val location = transaksi.gateLocation.takeIf { it.isNotBlank() }?.plus(" · ").orEmpty()
                tvActiveTicketInfo.text = "${location}Slot ${transaksi.slotId}\nMasuk $entry   ·   Buka tiket →"

                cardActiveTicket.setOnClickListener {
                    val intent = Intent(this, ActiveTicketActivity::class.java).apply {
                        ParkingCore.fillTicket(this, transaksi)
                    }
                    startActivity(intent)
                }
            } else {
                hasActiveTicket = false
                btnScanQR.text = "Pindai QR"
                (btnScanQR as com.google.android.material.button.MaterialButton).setIconResource(R.drawable.park_scan)
                btnScanQR.setOnClickListener { startActivity(Intent(this, ScanQRActivity::class.java)) }
                cardActiveTicket.visibility = android.view.View.GONE
            }
        }
    }

    private fun navigateToDetail(parkingArea: ParkingArea) {
        val intent = Intent(this, DetailParkingActivity::class.java)
        intent.putExtra(EXTRA_PARKING_AREA, parkingArea)
        startActivity(intent)
    }
}
