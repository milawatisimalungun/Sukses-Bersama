package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.SimpananEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SimpananDao {
    @Query("SELECT * FROM simpanan ORDER BY id DESC")
    fun getAllSimpanan(): Flow<List<SimpananEntity>>

    @Query("SELECT * FROM simpanan WHERE nasabahId = :nasabahId ORDER BY id DESC")
    fun getSimpananByNasabah(nasabahId: Long): Flow<List<SimpananEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSimpanan(simpanan: SimpananEntity): Long

    @Query("SELECT SUM(CASE WHEN tipeTransaksi = 'SETOR' THEN jumlah ELSE -jumlah END) FROM simpanan")
    fun getTotalSimpananAll(): Flow<Double?>

    @Query("SELECT SUM(CASE WHEN tipeTransaksi = 'SETOR' THEN jumlah ELSE -jumlah END) FROM simpanan WHERE nasabahId = :nasabahId")
    fun getTotalSimpananByNasabah(nasabahId: Long): Flow<Double?>
}
