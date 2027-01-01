package com.example.parkingupnvj

import java.io.Serializable

data class ParkingArea(
    val parkingName: String,
    val location: String,
    val vehicleType: String,
    val availableSlots: Int,
    val totalSlots: Int
) : Serializable {

    val isAvailable: Boolean get() = availableSlots > 0

    val slotDisplay: String get() = "$availableSlots / $totalSlots"

    companion object {
        const val TYPE_CAR = "Car"
        const val TYPE_MOTOR = "Motorcycle"
    }
}
