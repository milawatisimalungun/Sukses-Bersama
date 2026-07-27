package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cicilan")
data class CicilanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val pinjamanId: Long,
    val nasabahId: Long,
    val angsuranKe: Int,
    val jumlahBayar: Double,
    val tanggalBayar: String,
    val catatan: String = ""
)
