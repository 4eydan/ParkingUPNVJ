package com.example.parkingupnvj

import java.util.Locale

data class VehicleQr(val type: String, val plate: String) {
    companion object {
        fun normalizePlate(raw: String): String? {
            val plate = raw.trim().uppercase(Locale.ROOT).replace(Regex("\\s+"), " ")
            val match = Regex("^([A-Z]{1,2}) ?([0-9]{1,4}) ?([A-Z]{0,3})$").matchEntire(plate) ?: return null
            return match.groupValues.drop(1).filter { it.isNotEmpty() }.joinToString(" ")
        }
        fun parse(raw: String): VehicleQr? {
            if (raw.length > 100) return null
            val parts = raw.split('|')
            if (parts.size != 4 || parts[0] != "PARKINGUPNVJ" || parts[1] != "1") return null
            val type = when (parts[2]) { "CAR" -> "Car"; "MOTORCYCLE" -> "Motorcycle"; else -> return null }
            return VehicleQr(type, normalizePlate(parts[3]) ?: return null)
        }
    }
}
