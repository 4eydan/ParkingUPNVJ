package com.example.parkingupnvj

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "unit_lahan_parkir",
    indices = [androidx.room.Index(value = ["lahan_induk", "nama"], unique = true)],
    foreignKeys = [ForeignKey(
        entity = LahanParkir::class,
        parentColumns = ["id"],
        childColumns = ["lahan_induk"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class UnitLahanParkir(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val lahan_induk: String,
    var nama: String = "",
    var is_used: Boolean = false
)
