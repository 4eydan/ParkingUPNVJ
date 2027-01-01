package com.example.parkingupnvj

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ParkingRepository(private val db: AppDatabase) {
    suspend fun pay(area: String, selectedSlot: String, type: String, plate: String, method: String, gateLocation: String?): Transaksi = withContext(Dispatchers.IO) {
        db.runInTransaction(java.util.concurrent.Callable {
            val dao = db.parkingDao()
            check(dao.getLatestActiveTransactionSync() == null) { "Anda masih memiliki tiket aktif." }
            val unit = dao.getUnitByLahanAndName(area, selectedSlot)
            check(unit != null && !unit.is_used) { "Slot tidak tersedia. Pilih kembali." }
            unit.is_used = true
            dao.updateUnit(unit)
            Transaksi(tipe_kendaraan = type, identitas_kendaraan = plate,
                waktu_masuk = System.currentTimeMillis(), is_paid = true,
                jumlah_dibayarkan = ParkingCore.price(type), alat_pembayaran = method,
                slotId = selectedSlot, lahanId = area, gateLocation = gateLocation.orEmpty()).also { dao.insertTransaksi(it) }
        })
    }

    suspend fun exit(id: String): Transaksi = withContext(Dispatchers.IO) {
        db.runInTransaction(java.util.concurrent.Callable {
            val dao = db.parkingDao()
            val active = dao.getTransaction(id)
            check(active != null && active.is_paid && !active.is_completed) { "Tiket tidak aktif." }
            val unit = dao.getUnitByLahanAndName(active.lahanId, active.slotId)
            check(unit != null) { "Slot tidak ditemukan." }
            unit.is_used = false
            dao.updateUnit(unit)
            active.is_completed = true
            active.waktu_keluar = System.currentTimeMillis()
            active.durasi_menit = ParkingCore.minutes(active.waktu_masuk, active.waktu_keluar)
            dao.updateTransaksi(active)
            active
        })
    }

}
