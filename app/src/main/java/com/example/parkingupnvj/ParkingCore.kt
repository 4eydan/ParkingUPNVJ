package com.example.parkingupnvj

import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ParkingCore {
    fun price(type: String) = if (type == "Motorcycle") 2000 else 5000
    fun money(amount: Int) = "Rp " + String.format(Locale("id", "ID"), "%,d", amount)
    fun minutes(start: Long, end: Long = System.currentTimeMillis()) = ((end - start).coerceAtLeast(0) / 60000).toInt()
    fun ensureArea(db: AppDatabase, name: String): LahanParkir {
        return db.runInTransaction(java.util.concurrent.Callable {
            val dao = db.parkingDao()
            dao.getLahanByName(name) ?: LahanParkir(nama = name).also { area ->
                dao.insertLahan(area)
                for (row in listOf("A", "B")) for (i in 1..8) {
                    dao.insertUnit(UnitLahanParkir(lahan_induk = area.id, nama = "$row-${i.toString().padStart(2, '0')}", is_used = false))
                }
            }
        })
    }
    fun fillTicket(intent: Intent, tx: Transaksi) {
        intent.putExtra(PaymentActivity.EXTRA_VEHICLE_PLATE, tx.identitas_kendaraan)
        intent.putExtra(ActiveTicketActivity.START_MS, tx.waktu_masuk)
        intent.putExtra(ActiveTicketActivity.EXTRA_TRANSACTION_ID, tx.id)
        intent.putExtra(ScanQRActivity.EXTRA_TICKET_ID, "# ${tx.slotId} UPN")
        intent.putExtra(ScanQRActivity.EXTRA_ENTRY_TIME, SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(tx.waktu_masuk)))
        val elapsed = minutes(tx.waktu_masuk)
        intent.putExtra(ScanQRActivity.EXTRA_DURATION, "${elapsed / 60}h ${elapsed % 60}m")
        intent.putExtra(ScanQRActivity.EXTRA_COST, money(if (tx.jumlah_dibayarkan > 0) tx.jumlah_dibayarkan else price(tx.tipe_kendaraan)))
        intent.putExtra(ScanQRActivity.EXTRA_VEHICLE_TYPE, tx.tipe_kendaraan)
        intent.putExtra(ScanQRActivity.EXTRA_GATE_LOCATION, tx.gateLocation)
        intent.putExtra(ActiveTicketActivity.EXTRA_SLOT_ID, tx.slotId)
        intent.putExtra(DetailParkingActivity.EXTRA_LAHAN_ID, tx.lahanId)
    }
}
