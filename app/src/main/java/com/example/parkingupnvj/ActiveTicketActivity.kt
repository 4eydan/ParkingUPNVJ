package com.example.parkingupnvj
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.*

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.OnBackPressedCallback

class ActiveTicketActivity : AppCompatActivity() {

    companion object {
        const val START_MS = "entry_millis"
        const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
        const val EXTRA_SLOT_ID = "extra_slot_id"
    }

    private lateinit var tvBackButton: TextView
    private lateinit var tvGateLocation: TextView
    private lateinit var tvVehicleType: TextView
    private lateinit var tvTicketId: TextView
    private lateinit var tvEntryTime: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvCurrentCost: TextView
    private lateinit var btnReportIssue: Button
    private lateinit var btnExitParking: Button

    private var slotId: String? = null
    private var lahanId: String? = null
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_active_ticket)
        findViewById<android.view.View>(R.id.ticketBody).reveal(dy = 28, scale = 0.975f)

        db = AppDatabase.getInstance(this)
        initViews()
        receiveAndDisplayTicketData()
        findViewById<TextView>(R.id.ticketPlate).text = intent.getStringExtra(PaymentActivity.EXTRA_VEHICLE_PLATE) ?: "—"
        val start = intent.getLongExtra(START_MS, 0L)
        if (start > 0) lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                while (isActive) {
                    val seconds = (System.currentTimeMillis() - start).coerceAtLeast(0L) / 1000
                    tvDuration.text = String.format(java.util.Locale.ROOT, "%02d:%02d:%02d", seconds/3600, seconds/60%60, seconds%60)
                    delay(1000)
                }
            }
        }
        setupClickListeners()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToMain()
            }
        })
    }

    private fun initViews() {
        tvBackButton = findViewById(R.id.tvBackButton)
        tvGateLocation = findViewById(R.id.tvGateLocation)
        tvVehicleType = findViewById(R.id.tvVehicleType)
        tvTicketId = findViewById(R.id.tvTicketId)
        tvEntryTime = findViewById(R.id.tvEntryTime)
        tvDuration = findViewById(R.id.tvDuration)
        tvCurrentCost = findViewById(R.id.tvCurrentCost)
        btnReportIssue = findViewById(R.id.btnReportIssue)
        btnExitParking = findViewById(R.id.btnExitParking)
    }

    private fun receiveAndDisplayTicketData() {
        val intent = intent ?: return

        val ticketId = intent.getStringExtra(ScanQRActivity.EXTRA_TICKET_ID)
        val entryTime = intent.getStringExtra(ScanQRActivity.EXTRA_ENTRY_TIME)
        val duration = intent.getStringExtra(ScanQRActivity.EXTRA_DURATION)
        val cost = intent.getStringExtra(ScanQRActivity.EXTRA_COST)
        val vehicleType = intent.getStringExtra(ScanQRActivity.EXTRA_VEHICLE_TYPE)
        val gateLocation = intent.getStringExtra(ScanQRActivity.EXTRA_GATE_LOCATION)

        slotId = intent.getStringExtra(EXTRA_SLOT_ID)
        lahanId = intent.getStringExtra(DetailParkingActivity.EXTRA_LAHAN_ID)

        ticketId?.let { tvTicketId.text = it }
        entryTime?.let { tvEntryTime.text = it }
        duration?.let { tvDuration.text = it }
        cost?.let { tvCurrentCost.text = it }
        vehicleType?.let { tvVehicleType.text = if (it == "Car") "Mobil" else "Motor" }
        gateLocation?.let { tvGateLocation.text = it }
    }

    private fun setupClickListeners() {
        tvBackButton.setOnClickListener { navigateToMain() }

        btnReportIssue.setOnClickListener {
            Toast.makeText(this, "Demo: pelaporan belum terhubung ke petugas parkir.", Toast.LENGTH_SHORT).show()
        }

        btnExitParking.setOnClickListener {
            confirmSheet("Keluar dari slot $slotId?", "Tiket akan ditutup dan slot kembali tersedia.", "Keluar") { processExit() }
        }
    }

    private fun processExit() {
        val id = intent.getStringExtra(EXTRA_TRANSACTION_ID) ?: return
        if (!btnExitParking.isEnabled) return
        btnExitParking.isEnabled = false
        lifecycleScope.launch {
            try {
                val tx = ParkingRepository(db).exit(id)
                run {
                    sendBroadcast(Intent(ParkingBroadcastReceiver.ACTION_TICKET_EXIT).apply {
                        setPackage(packageName)
                        putExtra(ParkingBroadcastReceiver.EXTRA_SLOT_ID, tx.slotId)
                    })
                    navigateToMain()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                run {
                    btnExitParking.isEnabled = true
                    Toast.makeText(this@ActiveTicketActivity, e.message ?: "Gagal keluar", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish()
    }
}
