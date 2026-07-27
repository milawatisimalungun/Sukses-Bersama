package com.example.data.repository

import com.example.data.dao.CicilanDao
import com.example.data.dao.NasabahDao
import com.example.data.dao.PinjamanDao
import com.example.data.dao.SimpananDao
import com.example.data.dao.UserDao
import com.example.data.model.CicilanEntity
import com.example.data.model.NasabahEntity
import com.example.data.model.PinjamanEntity
import com.example.data.model.SimpananEntity
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

class KoperasiRepository(
    private val nasabahDao: NasabahDao,
    private val simpananDao: SimpananDao,
    private val pinjamanDao: PinjamanDao,
    private val cicilanDao: CicilanDao,
    private val userDao: UserDao
) {
    // User Management
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()
    suspend fun getUserByUsername(username: String): UserEntity? = userDao.getUserByUsername(username)
    suspend fun insertUser(user: UserEntity): Long = userDao.insertUser(user)
    suspend fun updateUser(user: UserEntity) = userDao.updateUser(user)
    suspend fun deleteUser(user: UserEntity) = userDao.deleteUser(user)
    // Nasabah
    val allNasabah: Flow<List<NasabahEntity>> = nasabahDao.getAllNasabah()
    val activeNasabah: Flow<List<NasabahEntity>> = nasabahDao.getActiveNasabah()
    val keluarNasabah: Flow<List<NasabahEntity>> = nasabahDao.getKeluarNasabah()
    val countActiveNasabah: Flow<Int> = nasabahDao.getCountActiveNasabah()

    suspend fun getNasabahById(id: Long): NasabahEntity? = nasabahDao.getNasabahById(id)
    suspend fun insertNasabah(nasabah: NasabahEntity): Long = nasabahDao.insertNasabah(nasabah)
    suspend fun updateNasabah(nasabah: NasabahEntity) = nasabahDao.updateNasabah(nasabah)
    suspend fun deleteNasabah(nasabah: NasabahEntity) = nasabahDao.deleteNasabah(nasabah)

    // Simpanan
    val allSimpanan: Flow<List<SimpananEntity>> = simpananDao.getAllSimpanan()
    val totalSimpanan: Flow<Double?> = simpananDao.getTotalSimpananAll()

    fun getSimpananByNasabah(nasabahId: Long): Flow<List<SimpananEntity>> =
        simpananDao.getSimpananByNasabah(nasabahId)

    fun getTotalSimpananByNasabah(nasabahId: Long): Flow<Double?> =
        simpananDao.getTotalSimpananByNasabah(nasabahId)

    suspend fun insertSimpanan(simpanan: SimpananEntity): Long =
        simpananDao.insertSimpanan(simpanan)

    // Pinjaman
    val allPinjaman: Flow<List<PinjamanEntity>> = pinjamanDao.getAllPinjaman()
    val activePinjaman: Flow<List<PinjamanEntity>> = pinjamanDao.getActivePinjaman()
    val totalSisaPinjamanAktif: Flow<Double?> = pinjamanDao.getTotalSisaPinjamanAktif()
    val totalPinjamanDisalurkan: Flow<Double?> = pinjamanDao.getTotalPinjamanDisalurkan()

    fun getPinjamanByNasabah(nasabahId: Long): Flow<List<PinjamanEntity>> =
        pinjamanDao.getPinjamanByNasabah(nasabahId)

    suspend fun getPinjamanById(id: Long): PinjamanEntity? = pinjamanDao.getPinjamanById(id)
    suspend fun insertPinjaman(pinjaman: PinjamanEntity): Long = pinjamanDao.insertPinjaman(pinjaman)
    suspend fun updatePinjaman(pinjaman: PinjamanEntity) = pinjamanDao.updatePinjaman(pinjaman)

    // Cicilan
    val allCicilan: Flow<List<CicilanEntity>> = cicilanDao.getAllCicilan()
    val totalCicilanTerkumpul: Flow<Double?> = cicilanDao.getTotalCicilanTerkumpul()

    fun getCicilanByPinjaman(pinjamanId: Long): Flow<List<CicilanEntity>> =
        cicilanDao.getCicilanByPinjaman(pinjamanId)

    fun getCicilanByNasabah(nasabahId: Long): Flow<List<CicilanEntity>> =
        cicilanDao.getCicilanByNasabah(nasabahId)

    suspend fun payCicilan(
        cicilan: CicilanEntity,
        currentPinjaman: PinjamanEntity
    ) {
        cicilanDao.insertCicilan(cicilan)
        val newSisa = (currentPinjaman.sisaPinjaman - cicilan.jumlahBayar).coerceAtLeast(0.0)
        val newStatus = if (newSisa <= 0.0) "LUNAS" else "BERJALAN"
        val updatedPinjaman = currentPinjaman.copy(
            sisaPinjaman = newSisa,
            status = newStatus
        )
        pinjamanDao.updatePinjaman(updatedPinjaman)
    }

    suspend fun updateCicilan(
        updatedCicilan: CicilanEntity,
        oldJumlahBayar: Double
    ) {
        cicilanDao.updateCicilan(updatedCicilan)
        val currentPinjaman = pinjamanDao.getPinjamanById(updatedCicilan.pinjamanId)
        if (currentPinjaman != null) {
            val difference = updatedCicilan.jumlahBayar - oldJumlahBayar
            val newSisa = (currentPinjaman.sisaPinjaman - difference).coerceAtLeast(0.0)
            val newStatus = if (newSisa <= 0.0) "LUNAS" else "BERJALAN"
            val updatedPinjaman = currentPinjaman.copy(
                sisaPinjaman = newSisa,
                status = newStatus
            )
            pinjamanDao.updatePinjaman(updatedPinjaman)
        }
    }

    suspend fun getNextAngsuranKe(pinjamanId: Long): Int {
        return cicilanDao.getJumlahCicilanDibayar(pinjamanId) + 1
    }
}
