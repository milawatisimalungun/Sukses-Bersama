package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CicilanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CicilanDao {
    @Query("SELECT * FROM cicilan ORDER BY id DESC")
    fun getAllCicilan(): Flow<List<CicilanEntity>>

    @Query("SELECT * FROM cicilan WHERE pinjamanId = :pinjamanId ORDER BY angsuranKe ASC")
    fun getCicilanByPinjaman(pinjamanId: Long): Flow<List<CicilanEntity>>

    @Query("SELECT * FROM cicilan WHERE nasabahId = :nasabahId ORDER BY id DESC")
    fun getCicilanByNasabah(nasabahId: Long): Flow<List<CicilanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCicilan(cicilan: CicilanEntity): Long

    @Update
    suspend fun updateCicilan(cicilan: CicilanEntity)

    @Delete
    suspend fun deleteCicilan(cicilan: CicilanEntity)

    @Query("SELECT SUM(jumlahBayar) FROM cicilan")
    fun getTotalCicilanTerkumpul(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM cicilan WHERE pinjamanId = :pinjamanId")
    suspend fun getJumlahCicilanDibayar(pinjamanId: Long): Int
}
