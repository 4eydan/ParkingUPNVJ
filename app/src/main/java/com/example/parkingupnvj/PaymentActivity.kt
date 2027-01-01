package com.example.parkingupnvj
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity


class PaymentActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_VEHICLE_PLATE = "extra_vehicle_plate"
        const val EXTRA_VEHICLE_TYPE = "extra_vehicle_type"
        const val EXTRA_DURATION = "extra_duration"
        const val EXTRA_TOTAL_PRICE = "extra_total_price"
        const val EXTRA_SLOT_ID = "extra_slot_id"
        const val EXTRA_GATE_LOCATION = "extra_gate_location"

        private const val METHOD_GOPAY = "GOPAY"
        private const val METHOD_QRIS = "QRIS"
    }

    private var selectedPaymentMethod = METHOD_GOPAY
    private var slotId: String? = null
    private var lahanId: String? = null
    private var gateLocation: String? = null
    private var vehicleType: String? = null

    private lateinit var tvBackButton: TextView
    private lateinit var tvVehiclePlate: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvBaseRate: TextView
    private lateinit var tvTotalPrice: TextView
    private lateinit var tvAmountToPay: TextView
    private lateinit var ivVehicleIcon: ImageView
    private lateinit var ivGopayCheck: ImageView
    private lateinit var ivQrisCheck: ImageView
    private lateinit var layoutGopay: LinearLayout
    private lateinit var layoutQris: LinearLayout
    private lateinit var btnPayNow: Button

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)
        animateEntrance()

        db = AppDatabase.getInstance(this)
        receiveData()
        initViews()
        setupClickListeners()
    }

    private fun receiveData() {
        slotId = intent.getStringExtra(EXTRA_SLOT_ID)
        gateLocation = intent.getStringExtra(EXTRA_GATE_LOCATION)
        lahanId = intent.getStringExtra(DetailParkingActivity.EXTRA_LAHAN_ID)
        vehicleType = intent.getStringExtra(EXTRA_VEHICLE_TYPE)
    }

    private fun initViews() {
        tvBackButton = findViewById(R.id.tvBackButton)
        tvVehiclePlate = findViewById(R.id.tvVehiclePlate)
        tvDuration = findViewById(R.id.tvDuration)
        tvBaseRate = findViewById(R.id.tvBaseRate)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        tvAmountToPay = findViewById(R.id.tvAmountToPay)
        ivVehicleIcon = findViewById(R.id.ivVehicleIcon)
        ivGopayCheck = findViewById(R.id.ivGopayCheck)
        ivQrisCheck = findViewById(R.id.ivQrisCheck)
        layoutGopay = findViewById(R.id.layoutGopay)
        layoutQris = findViewById(R.id.layoutQris)
        btnPayNow = findViewById(R.id.btnPayNow)

        val vehiclePlate = intent.getStringExtra(EXTRA_VEHICLE_PLATE)
        val duration = intent.getStringExtra(EXTRA_DURATION)
        val totalPrice = intent.getStringExtra(EXTRA_TOTAL_PRICE)

        vehiclePlate?.let { tvVehiclePlate.text = it }
        duration?.let { tvDuration.text = it }
        totalPrice?.let {
            tvBaseRate.text = it
            tvTotalPrice.text = it
            tvAmountToPay.text = it
        }

        ivVehicleIcon.setImageResource(
            if ("Motorcycle".equals(vehicleType, ignoreCase = true)) R.drawable.park_motor else R.drawable.park_car
        )
    }

    private fun setupClickListeners() {
        tvBackButton.setOnClickListener { finish() }

        layoutGopay.setOnClickListener {
            if (selectedPaymentMethod == METHOD_GOPAY) return@setOnClickListener
            ivGopayCheck.selectionFeedback()
            selectedPaymentMethod = METHOD_GOPAY
            updatePaymentMethodUI()
        }

        layoutQris.setOnClickListener {
            if (selectedPaymentMethod == METHOD_QRIS) return@setOnClickListener
            ivQrisCheck.selectionFeedback()
            selectedPaymentMethod = METHOD_QRIS
            updatePaymentMethodUI()
        }

        findViewById<TextView>(R.id.zoneSummary).text = "$gateLocation  ·  Slot $slotId"
        updatePaymentMethodUI()
        btnPayNow.setOnClickListener { processPayment() }
    }

    private fun updatePaymentMethodUI() {
        layoutGopay.isSelected = selectedPaymentMethod == METHOD_GOPAY
        layoutQris.isSelected = selectedPaymentMethod == METHOD_QRIS
        if (selectedPaymentMethod == METHOD_GOPAY) {
            layoutGopay.setBackgroundResource(R.drawable.bg_payment_selected)
            layoutQris.setBackgroundResource(R.drawable.bg_payment_unselected)
            ivGopayCheck.setImageResource(R.drawable.ic_check_circle)
            ivQrisCheck.setImageResource(R.drawable.ic_radio_unchecked)
        } else {
            layoutQris.setBackgroundResource(R.drawable.bg_payment_selected)
            layoutGopay.setBackgroundResource(R.drawable.bg_payment_unselected)
            ivQrisCheck.setImageResource(R.drawable.ic_check_circle)
            ivGopayCheck.setImageResource(R.drawable.ic_radio_unchecked)
        }
    }

    private fun processPayment() {
        if (!btnPayNow.isEnabled) return
        val selectedSlot = slotId ?: return
        val area = lahanId ?: return
        val type = vehicleType ?: return
        val plate = tvVehiclePlate.text.toString()
        val method = selectedPaymentMethod
        val busy = findViewById<android.widget.ProgressBar>(R.id.paymentBusy)
        if (android.animation.ValueAnimator.areAnimatorsEnabled()) busy.visibility = android.view.View.VISIBLE
        layoutGopay.isEnabled = false
        layoutQris.isEnabled = false
        btnPayNow.isEnabled = false
        btnPayNow.text = "Memproses…"
        lifecycleScope.launch {
            try {
                val tx = ParkingRepository(db).pay(area, selectedSlot, type, plate, method, gateLocation)
                run {
                    sendBroadcast(Intent(ParkingBroadcastReceiver.ACTION_TICKET_ACTIVE).apply {
                        setPackage(packageName)
                        putExtra(ParkingBroadcastReceiver.EXTRA_SLOT_ID, tx.slotId)
                    })
                    startActivity(Intent(this@PaymentActivity, PaymentSuccessActivity::class.java).apply { ParkingCore.fillTicket(this, tx) })
                    finish()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                run {
                    busy.visibility = android.view.View.GONE
                    layoutGopay.isEnabled = true
                    layoutQris.isEnabled = true
                    btnPayNow.isEnabled = true
                    btnPayNow.text = "Simulasikan pembayaran"
                    Toast.makeText(this@PaymentActivity, e.message ?: "Pembayaran gagal", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
