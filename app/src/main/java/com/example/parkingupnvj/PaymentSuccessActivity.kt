package com.example.parkingupnvj

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.appcompat.app.AppCompatActivity

class PaymentSuccessActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_GATE_LOCATION = "extra_gate_location"
        const val EXTRA_SLOT_ID = "extra_slot_id"
        const val EXTRA_VEHICLE_PLATE = "extra_vehicle_plate"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_success)
        animateEntrance()

        lifecycleScope.launch {
            delay(1500)
            if (!isFinishing && !isDestroyed) navigateToActiveTicket()
        }
    }

    private fun navigateToActiveTicket() {
        startActivity(Intent(this, ActiveTicketActivity::class.java).apply { putExtras(this@PaymentSuccessActivity.intent) })
        finish()
    }
}
