package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PinjamanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PinjamanDao {
    @Query("SELECT * FROM pinjaman ORDER BY id DESC")
    fun getAllPinjaman(): Flow<List<PinjamanEntity>>

    @Query("SELECT * FROM pinjaman WHERE status = 'BERJALAN' ORDER BY id DESC")
    fun getActivePinjaman(): Flow<List<PinjamanEntity>>

    @Query("SELECT * FROM pinjaman WHERE nasabahId = :nasabahId ORDER BY id DESC")
    fun getPinjamanByNasabah(nasabahId: Long): Flow<List<PinjamanEntity>>

    @Query("SELECT * FROM pinjaman WHERE id = :id")
    suspend fun getPinjamanById(id: Long): PinjamanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPinjaman(pinjaman: PinjamanEntity): Long

    @Update
    suspend fun updatePinjaman(pinjaman: PinjamanEntity)

    @Query("SELECT SUM(sisaPinjaman) FROM pinjaman WHERE status = 'BERJALAN'")
    fun getTotalSisaPinjamanAktif(): Flow<Double?>

    @Query("SELECT SUM(totalHarusBayar) FROM pinjaman")
    fun getTotalPinjamanDisalurkan(): Flow<Double?>
}
