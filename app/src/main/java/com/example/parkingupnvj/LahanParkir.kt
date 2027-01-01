package com.example.parkingupnvj

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "lahan_parkir")
data class LahanParkir(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    var nama: String = ""
)
