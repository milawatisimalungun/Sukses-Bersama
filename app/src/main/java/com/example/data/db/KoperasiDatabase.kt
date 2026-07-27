package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import com.example.data.model.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        NasabahEntity::class,
        SimpananEntity::class,
        PinjamanEntity::class,
        CicilanEntity::class,
        UserEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class KoperasiDatabase : RoomDatabase() {
    abstract fun nasabahDao(): NasabahDao
    abstract fun simpananDao(): SimpananDao
    abstract fun pinjamanDao(): PinjamanDao
    abstract fun cicilanDao(): CicilanDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: KoperasiDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): KoperasiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KoperasiDatabase::class.java,
                    "sukses_bersama_koperasi.db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        seedInitialData(database)
                    }
                }
            }
        }

        private suspend fun seedInitialData(database: KoperasiDatabase) {
            val nasabahDao = database.nasabahDao()
            val simpananDao = database.simpananDao()
            val pinjamanDao = database.pinjamanDao()
            val cicilanDao = database.cicilanDao()
            val userDao = database.userDao()

            // 0. Seed Default Online Admin, Kasir, and Anggota Users
            if (userDao.getUserCount() == 0) {
                userDao.insertUser(
                    UserEntity(
                        username = "admin",
                        passwordHash = "admin123",
                        nama = "Ketua Koperasi Admin",
                        role = UserRole.ADMIN
                    )
                )
                userDao.insertUser(
                    UserEntity(
                        username = "kasir",
                        passwordHash = "kasir123",
                        nama = "Bendahara Kasir",
                        role = UserRole.KASIR
                    )
                )
                userDao.insertUser(
                    UserEntity(
                        username = "anggota",
                        passwordHash = "anggota123",
                        nama = "Budi Santoso (Anggota)",
                        role = UserRole.ANGGOTA,
                        nasabahId = 1
                    )
                )
            }

            // 1. Seed Nasabah
            val n1 = nasabahDao.insertNasabah(
                NasabahEntity(
                    nik = "1271012304890001",
                    nama = "Budi Santoso",
                    noHp = "081234567890",
                    alamat = "Jl. Merdeka No. 12, Medan",
                    tanggalDaftar = "10 Jan 2025",
                    status = "AKTIF"
                )
            )

            val n2 = nasabahDao.insertNasabah(
                NasabahEntity(
                    nik = "1271025508920002",
                    nama = "Siti Rahmawati",
                    noHp = "085298765432",
                    alamat = "Jl. Sudirman No. 45, Medan",
                    tanggalDaftar = "15 Feb 2025",
                    status = "AKTIF"
                )
            )

            val n3 = nasabahDao.insertNasabah(
                NasabahEntity(
                    nik = "1271031210850003",
                    nama = "Ahmad Hidayat",
                    noHp = "082165430987",
                    alamat = "Jl. Gatot Subroto No. 88, Medan",
                    tanggalDaftar = "01 Mar 2025",
                    status = "AKTIF"
                )
            )

            val n4 = nasabahDao.insertNasabah(
                NasabahEntity(
                    nik = "1271042006780004",
                    nama = "Dewi Kurnia",
                    noHp = "081399887766",
                    alamat = "Jl. Diponegoro No. 23, Medan",
                    tanggalDaftar = "05 Jan 2024",
                    status = "KELUAR",
                    tanggalKeluar = "15 Jan 2026",
                    alasanKeluar = "Pindah domisili ke luar kota"
                )
            )

            // 2. Seed Simpanan
            simpananDao.insertSimpanan(
                SimpananEntity(
                    nasabahId = n1,
                    jenisSimpanan = "POKOK",
                    tipeTransaksi = "SETOR",
                    jumlah = 500000.0,
                    tanggal = "10 Jan 2025",
                    catatan = "Simpanan Pokok awal pendaftaran"
                )
            )
            simpananDao.insertSimpanan(
                SimpananEntity(
                    nasabahId = n1,
                    jenisSimpanan = "WAJIB",
                    tipeTransaksi = "SETOR",
                    jumlah = 100000.0,
                    tanggal = "10 Jan 2025",
                    catatan = "Simpanan Wajib bulan Jan"
                )
            )
            simpananDao.insertSimpanan(
                SimpananEntity(
                    nasabahId = n2,
                    jenisSimpanan = "POKOK",
                    tipeTransaksi = "SETOR",
                    jumlah = 500000.0,
                    tanggal = "15 Feb 2025",
                    catatan = "Simpanan Pokok awal"
                )
            )
            simpananDao.insertSimpanan(
                SimpananEntity(
                    nasabahId = n3,
                    jenisSimpanan = "SUKARELA",
                    tipeTransaksi = "SETOR",
                    jumlah = 2500000.0,
                    tanggal = "02 Mar 2025",
                    catatan = "Setoran Tabungan Sukarela"
                )
            )

            // 3. Seed Pinjaman & Cicilan
            val p1 = pinjamanDao.insertPinjaman(
                PinjamanEntity(
                    nasabahId = n1,
                    jumlahPinjaman = 5000000.0,
                    bungaPersen = 10.0, // 10% total bunga
                    tenorBulan = 5,
                    totalHarusBayar = 5500000.0,
                    angsuranPerBulan = 1100000.0,
                    tanggalPinjam = "01 Jun 2025",
                    status = "BERJALAN",
                    sisaPinjaman = 3300000.0
                )
            )

            cicilanDao.insertCicilan(
                CicilanEntity(
                    pinjamanId = p1,
                    nasabahId = n1,
                    angsuranKe = 1,
                    jumlahBayar = 1100000.0,
                    tanggalBayar = "01 Jul 2025",
                    catatan = "Pembayaran tepat waktu"
                )
            )
            cicilanDao.insertCicilan(
                CicilanEntity(
                    pinjamanId = p1,
                    nasabahId = n1,
                    angsuranKe = 2,
                    jumlahBayar = 1100000.0,
                    tanggalBayar = "01 Agu 2025",
                    catatan = "Pembayaran via Transfer BNI"
                )
            )

            val p2 = pinjamanDao.insertPinjaman(
                PinjamanEntity(
                    nasabahId = n2,
                    jumlahPinjaman = 3000000.0,
                    bungaPersen = 5.0,
                    tenorBulan = 3,
                    totalHarusBayar = 3150000.0,
                    angsuranPerBulan = 1050000.0,
                    tanggalPinjam = "10 May 2025",
                    status = "LUNAS",
                    sisaPinjaman = 0.0
                )
            )

            cicilanDao.insertCicilan(
                CicilanEntity(
                    pinjamanId = p2,
                    nasabahId = n2,
                    angsuranKe = 1,
                    jumlahBayar = 1050000.0,
                    tanggalBayar = "10 Jun 2025",
                    catatan = "Cicilan ke-1"
                )
            )
            cicilanDao.insertCicilan(
                CicilanEntity(
                    pinjamanId = p2,
                    nasabahId = n2,
                    angsuranKe = 2,
                    jumlahBayar = 1050000.0,
                    tanggalBayar = "10 Jul 2025",
                    catatan = "Cicilan ke-2"
                )
            )
            cicilanDao.insertCicilan(
                CicilanEntity(
                    pinjamanId = p2,
                    nasabahId = n2,
                    angsuranKe = 3,
                    jumlahBayar = 1050000.0,
                    tanggalBayar = "10 Agu 2025",
                    catatan = "Pelunasan pinjaman"
                )
            )
        }
    }
}
