package com.example.parkingupnvj

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ParkingDao {

    // ============ CREATE ============
    @Insert
    fun insertLahan(lahan: LahanParkir)

    @Insert
    fun insertUnit(unit: UnitLahanParkir)

    @Insert
    fun insertTransaksi(transaksi: Transaksi)

    // ============ READ ============
    @Query("SELECT * FROM lahan_parkir")
    fun getAllLahan(): List<LahanParkir>

    @Query("SELECT * FROM lahan_parkir WHERE nama = :name LIMIT 1")
    fun getLahanByName(name: String): LahanParkir?

    @Query("SELECT * FROM lahan_parkir WHERE nama = :name LIMIT 1")
    fun getLahanByNameLiveData(name: String): LiveData<LahanParkir?>

    @Query("SELECT * FROM unit_lahan_parkir WHERE lahan_induk = :lahanId ORDER BY nama ASC")
    fun getUnitsByLahan(lahanId: String): LiveData<List<UnitLahanParkir>>

    @Query("SELECT * FROM unit_lahan_parkir WHERE lahan_induk = :lahanId ORDER BY nama ASC")
    fun getUnitsByLahanSync(lahanId: String): List<UnitLahanParkir>

    @Query("SELECT COUNT(*) FROM unit_lahan_parkir WHERE lahan_induk = :lahanId AND is_used = 0")
    fun getAvailableCount(lahanId: String): LiveData<Int>

    @Query("SELECT COUNT(*) FROM unit_lahan_parkir WHERE lahan_induk = :lahanId")
    fun getTotalCountLiveData(lahanId: String): LiveData<Int>

    @Query("SELECT COUNT(*) FROM unit_lahan_parkir WHERE lahan_induk = :lahanId")
    fun getTotalCount(lahanId: String): Int

    @Query("SELECT * FROM unit_lahan_parkir WHERE id = :unitId LIMIT 1")
    fun getUnitById(unitId: String): UnitLahanParkir?

    @Query("SELECT * FROM unit_lahan_parkir WHERE lahan_induk = :lahanId AND nama = :name LIMIT 1")
    fun getUnitByLahanAndName(lahanId: String, name: String): UnitLahanParkir?

    @Query("SELECT * FROM transaksi ORDER BY waktu_masuk DESC")
    fun getAllTransaksi(): LiveData<List<Transaksi>>

    @Query("SELECT * FROM transaksi WHERE is_paid = 1 AND is_completed = 0 ORDER BY waktu_masuk DESC LIMIT 1")
    fun getLatestActiveTransaction(): LiveData<Transaksi?>

    @Query("SELECT * FROM transaksi WHERE is_paid = 1 AND is_completed = 0 ORDER BY waktu_masuk DESC LIMIT 1")
    fun getLatestActiveTransactionSync(): Transaksi?

    @Query("SELECT * FROM transaksi WHERE id = :id LIMIT 1")
    fun getTransaction(id: String): Transaksi?

    // ============ UPDATE ============
    @Update
    fun updateUnit(unit: UnitLahanParkir)

    @Update
    fun updateTransaksi(transaksi: Transaksi)

    // ============ DELETE ============
    @Delete
    fun deleteTransaksi(transaksi: Transaksi)

    @Query("DELETE FROM transaksi WHERE is_completed = 1")
    fun deleteAllCompletedTransaksi()

    @Delete
    fun deleteUnit(unit: UnitLahanParkir)

    @Delete
    fun deleteLahan(lahan: LahanParkir)
}
