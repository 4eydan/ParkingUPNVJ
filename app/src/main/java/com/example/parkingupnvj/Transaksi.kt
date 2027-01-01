package com.example.parkingupnvj

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "transaksi")
data class Transaksi(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val userId: String = UUID.randomUUID().toString(),
    var tipe_kendaraan: String = "",       // "Car" atau "Motorcycle"
    var identitas_kendaraan: String = "",  // Plat nomor
    var waktu_masuk: Long = 0L,            // Timestamp masuk
    var waktu_keluar: Long = 0L,           // Timestamp keluar
    var durasi_menit: Int = 0,
    var jumlah_dibayarkan: Int = 0,
    var alat_pembayaran: String = "",      // "GOPAY" atau "QRIS"
    var is_paid: Boolean = false,
    var slotId: String = "",
    var lahanId: String = "",
    var gateLocation: String = "",
    var is_completed: Boolean = false      // True jika sudah keluar parkir
)
