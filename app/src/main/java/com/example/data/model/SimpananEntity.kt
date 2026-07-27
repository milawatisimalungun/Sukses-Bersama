package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "simpanan")
data class SimpananEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nasabahId: Long,
    val jenisSimpanan: String, // "POKOK", "WAJIB", "SUKARELA"
    val tipeTransaksi: String, // "SETOR", "TARIK"
    val jumlah: Double,
    val tanggal: String,
    val catatan: String = ""
)
