package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pinjaman")
data class PinjamanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nasabahId: Long,
    val jumlahPinjaman: Double,
    val bungaPersen: Double, // % per tenor or month
    val tenorBulan: Int,
    val totalHarusBayar: Double,
    val angsuranPerBulan: Double,
    val tanggalPinjam: String,
    val status: String = "BERJALAN", // "BERJALAN" or "LUNAS"
    val sisaPinjaman: Double
)
