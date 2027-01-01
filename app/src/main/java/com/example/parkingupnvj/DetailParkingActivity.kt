package com.example.parkingupnvj

import android.content.Intent
import androidx.activity.viewModels
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager

class DetailParkingActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_SELECTED_SLOT = "extra_selected_slot"
        const val EXTRA_GATE_LOCATION = "extra_gate_location"
        const val EXTRA_LAHAN_ID = "extra_lahan_id"
        const val EXTRA_IS_SELECTION_MODE = "extra_is_selection_mode"
        private const val GRID_SPAN_COUNT = 4
    }

    private var parkingArea: ParkingArea? = null
    private lateinit var db: AppDatabase
    private var currentLahanId: String = ""
    private var isSelectionMode = false
    private var gateLocation: String? = null

    private lateinit var tvBackButton: TextView
    private lateinit var tvParkingTitle: TextView
    private lateinit var tvSlotCount: TextView
    private lateinit var tabLapangan: TextView
    private lateinit var tabParkiran: TextView
    private lateinit var btnAction: Button
    private lateinit var rvSlots: androidx.recyclerview.widget.RecyclerView

    private lateinit var slotAdapter: SlotAdapter
    private var selectedSlotId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_parking)
        animateEntrance()

        db = AppDatabase.getInstance(this)

        receiveIntentData()
        initViews()
        displayParkingInfo()
        syncWithDatabase()
        setupButtonListeners()
    }

    private fun receiveIntentData() {
        val intent = intent
        parkingArea = intent.getSerializableExtra(MainActivity.EXTRA_PARKING_AREA) as? ParkingArea
        isSelectionMode = intent.getBooleanExtra(EXTRA_IS_SELECTION_MODE, false)
        gateLocation = intent.getStringExtra(EXTRA_GATE_LOCATION)
    }

    private fun initViews() {
        tvBackButton = findViewById(R.id.tvBackButton)
        tvParkingTitle = findViewById(R.id.tvParkingTitle)
        tvSlotCount = findViewById(R.id.tvSlotCount)
        tabLapangan = findViewById(R.id.tabLapangan)
        tabParkiran = findViewById(R.id.tabParkiran)
        btnAction = findViewById(R.id.btnScanQR)
        rvSlots = findViewById(R.id.rvSlots)

        rvSlots.layoutManager = GridLayoutManager(this, GRID_SPAN_COUNT)
        slotAdapter = SlotAdapter(emptyList(), isSelectionMode, parkingArea?.parkingName == "Motorcycle Parking") { slot -> onSlotSelected(slot) }
        rvSlots.adapter = slotAdapter
        rvSlots.addItemDecoration(ParkingLane(this))

        if (isSelectionMode) {
            btnAction.visibility = View.VISIBLE
            btnAction.text = "Pilih slot dahulu"
        } else {
            btnAction.visibility = View.GONE
        }
    }

    private fun onSlotSelected(slot: UnitLahanParkir) {
        if (isSelectionMode) {
            selectedSlotId = slot.nama
            showSelection()
        } else {
            Toast.makeText(this, "Silakan Scan QR di Dashboard untuk memilih slot.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun displayParkingInfo() {
        parkingArea?.let { tvParkingTitle.text = if (it.parkingName == "Car Parking") "Mobil" else "Motor" }
    }

    private val model by viewModels<ParkingViewModel>()
    private var units = emptyList<UnitLahanParkir>()

    private fun syncWithDatabase() {
        val area = parkingArea ?: return finish()
        val labels = if (area.parkingName == "Car Parking")
            listOf("Lapangan UPN", "Parkiran FK") else listOf("Parkiran Kantin", "Parkiran Beska")
        listOf(tabLapangan, tabParkiran).forEachIndexed { index, tab ->
            tab.text = labels[index]
            tab.setOnClickListener {
                if (model.zone == index) return@setOnClickListener
                val direction = index.compareTo(model.zone)
                model.zone = index
                renderZone()
                rvSlots.reveal(dx = 24 * direction, dy = 0)
            }
        }
        renderZone()
        model.failed.observe(this) {
            findViewById<TextView>(R.id.zoneHint).text = "Slot gagal dimuat. Buka kembali halaman ini."
            Toast.makeText(this, "Slot gagal dimuat. Buka kembali halaman ini.", Toast.LENGTH_LONG).show()
        }
        model.areaId.observe(this) { id ->
            currentLahanId = id
            db.parkingDao().getUnitsByLahan(id).observe(this) {
                units = it.orEmpty()
                renderZone()
            }
        }
        model.load(area.parkingName)
    }

    private fun showSelection() {
        btnAction.isEnabled = selectedSlotId != null
        btnAction.alpha = if (btnAction.isEnabled) 1f else 0.65f
        btnAction.text = selectedSlotId?.let { "Konfirmasi slot $it" } ?: "Pilih slot dahulu"
        findViewById<TextView>(R.id.zoneHint).text = when {
            !isSelectionMode -> "Pratinjau zona. Mulai dari Pindai QR di beranda untuk memilih slot."
            units.isEmpty() -> "Memuat slot…"
            else -> "Ketuk slot kosong untuk melanjutkan."
        }
    }

    private fun renderZone() {
        listOf(tabLapangan, tabParkiran).forEachIndexed { index, tab ->
            val active = model.zone == index
            tab.isSelected = active
            tab.setBackgroundResource(if (active) R.drawable.bg_tab_selected else 0)
            tab.setTextColor(getColor(if (active) R.color.colorTextWhite else R.color.colorTextSecondary))
        }
        val visible = units.filter { it.nama.startsWith(if (model.zone == 0) "A-" else "B-") }
        slotAdapter.updateSlots(visible)
        selectedSlotId = slotAdapter.getSelectedSlotName()
        showSelection()
        tvSlotCount.text = "${visible.count { !it.is_used }} / ${visible.size} slot kosong"
    }

    private fun setupButtonListeners() {
        tvBackButton.setOnClickListener { finish() }
        btnAction.setOnClickListener { if (isSelectionMode) navigateToPayment() }
    }

    private fun navigateToPayment() {
        val slot = selectedSlotId
        if (slot == null || currentLahanId.isBlank()) {
            Toast.makeText(this, "Pilih slot terlebih dahulu!", Toast.LENGTH_SHORT).show()
            return
        }

        val vehiclePlate = intent.getStringExtra(PaymentActivity.EXTRA_VEHICLE_PLATE) ?: return
        var vehicleType = parkingArea?.vehicleType ?: "Car"
        if (vehicleType == "Motorcycle Parking") vehicleType = "Motorcycle"

        val intent = Intent(this, PaymentActivity::class.java).apply {
            putExtra(PaymentActivity.EXTRA_VEHICLE_PLATE, vehiclePlate)
            putExtra(PaymentActivity.EXTRA_VEHICLE_TYPE, vehicleType)
            putExtra(PaymentActivity.EXTRA_DURATION, "Tarif tetap")
            putExtra(PaymentActivity.EXTRA_TOTAL_PRICE, if (vehicleType == "Car") "Rp 5.000" else "Rp 2.000")
            putExtra(PaymentActivity.EXTRA_SLOT_ID, slot)
            putExtra(PaymentActivity.EXTRA_GATE_LOCATION, (if (model.zone == 0) tabLapangan else tabParkiran).text.toString())
            putExtra(EXTRA_LAHAN_ID, currentLahanId)
        }
        startActivity(intent)
    }
}
