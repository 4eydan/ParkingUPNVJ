package com.example.parkingupnvj

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LahanParkir::class, UnitLahanParkir::class, Transaksi::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun parkingDao(): ParkingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "parking_database"
                )
                    .addMigrations(object : androidx.room.migration.Migration(5, 6) {
                        override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_unit_lahan_parkir_lahan_induk_nama ON unit_lahan_parkir(lahan_induk,nama)")
                        }
                    })
                    .build().also { INSTANCE = it }
            }
        }
    }
}
