package com.example.parkingupnvj

import org.junit.Assert.*
import org.junit.Test

class ParkingTest {
    @Test fun rates() {
        assertEquals(5000, ParkingCore.price("Car"))
        assertEquals(2000, ParkingCore.price("Motorcycle"))
    }
    @Test fun elapsedMinutes() {
        assertEquals(0, ParkingCore.minutes(5000L, 0L))
        assertEquals(1, ParkingCore.minutes(0L, 119999L))
    }
    @Test fun qr() {
        assertNull(VehicleQr.parse("PARKINGUPNVJ|1|TRUCK|B 1234 UPN"))
        assertEquals(VehicleQr("Motorcycle", "B 5678 UPN"), VehicleQr.parse("PARKINGUPNVJ|1|MOTORCYCLE|b5678upn"))
    }
}
