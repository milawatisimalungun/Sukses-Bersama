package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.NasabahEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NasabahDao {
    @Query("SELECT * FROM nasabah ORDER BY id DESC")
    fun getAllNasabah(): Flow<List<NasabahEntity>>

    @Query("SELECT * FROM nasabah WHERE status = 'AKTIF' ORDER BY nama ASC")
    fun getActiveNasabah(): Flow<List<NasabahEntity>>

    @Query("SELECT * FROM nasabah WHERE status = 'KELUAR' ORDER BY tanggalKeluar DESC")
    fun getKeluarNasabah(): Flow<List<NasabahEntity>>

    @Query("SELECT * FROM nasabah WHERE id = :id")
    suspend fun getNasabahById(id: Long): NasabahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNasabah(nasabah: NasabahEntity): Long

    @Update
    suspend fun updateNasabah(nasabah: NasabahEntity)

    @Delete
    suspend fun deleteNasabah(nasabah: NasabahEntity)

    @Query("SELECT COUNT(*) FROM nasabah WHERE status = 'AKTIF'")
    fun getCountActiveNasabah(): Flow<Int>
}
