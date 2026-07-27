package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "nasabah")
data class NasabahEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nik: String,
    val nama: String,
    val noHp: String,
    val alamat: String,
    val tanggalDaftar: String,
    val status: String = "AKTIF", // "AKTIF" or "KELUAR"
    val tanggalKeluar: String? = null,
    val alasanKeluar: String? = null,
    val fotoUri: String? = null
)
