package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.KoperasiDatabase
import com.example.data.model.CicilanEntity
import com.example.data.model.MonthlyCashFlow
import com.example.data.model.NasabahEntity
import com.example.data.model.PinjamanEntity
import com.example.data.model.SimpananEntity
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.repository.KoperasiRepository
import com.example.data.model.UserEntity
import com.example.data.model.toUserAccount
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KoperasiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: KoperasiRepository

    init {
        val db = KoperasiDatabase.getDatabase(application, viewModelScope)
        repository = KoperasiRepository(
            nasabahDao = db.nasabahDao(),
            simpananDao = db.simpananDao(),
            pinjamanDao = db.pinjamanDao(),
            cicilanDao = db.cicilanDao(),
            userDao = db.userDao()
        )
    }

    // Database Users Flow
    val allDatabaseUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Online Cloud Central Database Sync States
    private val _isOnlineCloudConnected = MutableStateFlow(true)
    val isOnlineCloudConnected: StateFlow<Boolean> = _isOnlineCloudConnected.asStateFlow()

    private val _lastSyncTime = MutableStateFlow("27 Jul 2026, 08:45 WIB")
    val lastSyncTime: StateFlow<String> = _lastSyncTime.asStateFlow()

    private val _isSyncingNow = MutableStateFlow(false)
    val isSyncingNow: StateFlow<Boolean> = _isSyncingNow.asStateFlow()

    fun triggerCloudSync() {
        viewModelScope.launch {
            _isSyncingNow.value = true
            delay(1200) // Simulate cloud sync request
            _lastSyncTime.value = "27 Jul 2026, ${java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())} WIB"
            _isSyncingNow.value = false
            _isOnlineCloudConnected.value = true
        }
    }

    fun toggleOnlineMode(enabled: Boolean) {
        _isOnlineCloudConnected.value = enabled
    }

    // Default User Accounts for Auth Fallback
    val demoUsers = listOf(
        UserAccount(1, "admin", "admin123", "Ketua Koperasi Admin", UserRole.ADMIN),
        UserAccount(2, "kasir", "kasir123", "Bendahara Kasir", UserRole.KASIR),
        UserAccount(3, "anggota", "anggota123", "Budi Santoso (Anggota)", UserRole.ANGGOTA, nasabahId = 1)
    )

    private val _currentUser = MutableStateFlow<UserAccount?>(demoUsers[0]) // Default logged in as Admin for instant preview
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    fun login(usernameInput: String, passwordInput: String): Boolean {
        val dbUser = allDatabaseUsers.value.find {
            it.username.equals(usernameInput.trim(), ignoreCase = true) &&
                    it.passwordHash == passwordInput.trim()
        }
        if (dbUser != null) {
            _currentUser.value = dbUser.toUserAccount()
            _loginError.value = null
            return true
        }

        val foundDemo = demoUsers.find { 
            it.username.equals(usernameInput.trim(), ignoreCase = true) && 
            it.passwordHash == passwordInput.trim() 
        }
        return if (foundDemo != null) {
            _currentUser.value = foundDemo
            _loginError.value = null
            true
        } else {
            _loginError.value = "Username atau password salah!"
            false
        }
    }

    fun quickLogin(role: UserRole) {
        val dbUser = allDatabaseUsers.value.find { it.role == role }
        if (dbUser != null) {
            _currentUser.value = dbUser.toUserAccount()
        } else {
            val account = demoUsers.find { it.role == role } ?: demoUsers[0]
            _currentUser.value = account
        }
        _loginError.value = null
    }

    fun switchUser(user: UserAccount) {
        _currentUser.value = user
        _loginError.value = null
    }

    fun registerUser(userEntity: UserEntity) {
        viewModelScope.launch {
            repository.insertUser(userEntity)
            triggerCloudSync()
        }
    }

    fun updateUser(userEntity: UserEntity) {
        viewModelScope.launch {
            repository.updateUser(userEntity)
            triggerCloudSync()
        }
    }

    fun deleteUser(userEntity: UserEntity) {
        viewModelScope.launch {
            repository.deleteUser(userEntity)
            triggerCloudSync()
        }
    }

    fun logout() {
        _currentUser.value = null
        _loginError.value = null
    }

    // Flows
    val allNasabah: StateFlow<List<NasabahEntity>> = repository.allNasabah
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeNasabah: StateFlow<List<NasabahEntity>> = repository.activeNasabah
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val keluarNasabah: StateFlow<List<NasabahEntity>> = repository.keluarNasabah
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val countActiveNasabah: StateFlow<Int> = repository.countActiveNasabah
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val allSimpanan: StateFlow<List<SimpananEntity>> = repository.allSimpanan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalSimpanan: StateFlow<Double?> = repository.totalSimpanan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val allPinjaman: StateFlow<List<PinjamanEntity>> = repository.allPinjaman
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activePinjaman: StateFlow<List<PinjamanEntity>> = repository.activePinjaman
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalSisaPinjamanAktif: StateFlow<Double?> = repository.totalSisaPinjamanAktif
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalPinjamanDisalurkan: StateFlow<Double?> = repository.totalPinjamanDisalurkan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val allCicilan: StateFlow<List<CicilanEntity>> = repository.allCicilan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalCicilanTerkumpul: StateFlow<Double?> = repository.totalCicilanTerkumpul
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Monthly Cash Flow Recap Flow
    val monthlyCashFlowRecap: StateFlow<List<MonthlyCashFlow>> = combine(
        allSimpanan,
        allPinjaman,
        allCicilan
    ) { simpananList, pinjamanList, cicilanList ->
        val months = mutableSetOf<String>()

        simpananList.forEach { if (it.tanggal.length >= 7) months.add(it.tanggal.substring(0, 7)) }
        pinjamanList.forEach { if (it.tanggalPinjam.length >= 7) months.add(it.tanggalPinjam.substring(0, 7)) }
        cicilanList.forEach { if (it.tanggalBayar.length >= 7) months.add(it.tanggalBayar.substring(0, 7)) }

        if (months.isEmpty()) {
            months.add("2026-07")
        }

        months.sortedDescending().map { month ->
            val simpMasuk = simpananList
                .filter { it.tanggal.startsWith(month) && it.tipeTransaksi == "SETOR" }
                .sumOf { it.jumlah }

            val simpKeluar = simpananList
                .filter { it.tanggal.startsWith(month) && it.tipeTransaksi == "TARIK" }
                .sumOf { it.jumlah }

            val pinjCair = pinjamanList
                .filter { it.tanggalPinjam.startsWith(month) }
                .sumOf { it.jumlahPinjaman }

            val cicilMasuk = cicilanList
                .filter { it.tanggalBayar.startsWith(month) }
                .sumOf { it.jumlahBayar }

            MonthlyCashFlow(
                monthYear = month,
                simpananMasuk = simpMasuk,
                simpananKeluar = simpKeluar,
                pinjamanCair = pinjCair,
                cicilanMasuk = cicilMasuk
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    val filteredNasabah = combine(allNasabah, searchQuery) { list, query ->
        if (query.isBlank()) list
        else list.filter {
            it.nama.contains(query, ignoreCase = true) ||
                    it.nik.contains(query) ||
                    it.noHp.contains(query)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions
    fun addNasabah(
        nik: String,
        nama: String,
        noHp: String,
        alamat: String,
        tanggalDaftar: String,
        fotoUri: String? = null
    ) {
        viewModelScope.launch {
            val nasabah = NasabahEntity(
                nik = nik,
                nama = nama,
                noHp = noHp,
                alamat = alamat,
                tanggalDaftar = tanggalDaftar,
                status = "AKTIF",
                fotoUri = fotoUri
            )
            repository.insertNasabah(nasabah)
        }
    }

    fun prosesKeluarNasabah(
        nasabah: NasabahEntity,
        tanggalKeluar: String,
        alasanKeluar: String
    ) {
        viewModelScope.launch {
            val updated = nasabah.copy(
                status = "KELUAR",
                tanggalKeluar = tanggalKeluar,
                alasanKeluar = alasanKeluar
            )
            repository.updateNasabah(updated)
        }
    }

    fun reaktifkanNasabah(nasabah: NasabahEntity) {
        viewModelScope.launch {
            val updated = nasabah.copy(
                status = "AKTIF",
                tanggalKeluar = null,
                alasanKeluar = null
            )
            repository.updateNasabah(updated)
        }
    }

    fun addSimpanan(
        nasabahId: Long,
        jenisSimpanan: String,
        tipeTransaksi: String,
        jumlah: Double,
        tanggal: String,
        catatan: String
    ) {
        viewModelScope.launch {
            val simpanan = SimpananEntity(
                nasabahId = nasabahId,
                jenisSimpanan = jenisSimpanan,
                tipeTransaksi = tipeTransaksi,
                jumlah = jumlah,
                tanggal = tanggal,
                catatan = catatan
            )
            repository.insertSimpanan(simpanan)
        }
    }

    fun addPinjaman(
        nasabahId: Long,
        jumlahPinjaman: Double,
        bungaPersen: Double,
        tenorBulan: Int,
        tanggalPinjam: String
    ) {
        viewModelScope.launch {
            val totalBunga = jumlahPinjaman * (bungaPersen / 100.0)
            val totalHarusBayar = jumlahPinjaman + totalBunga
            val angsuranPerBulan = totalHarusBayar / tenorBulan.toDouble()

            val pinjaman = PinjamanEntity(
                nasabahId = nasabahId,
                jumlahPinjaman = jumlahPinjaman,
                bungaPersen = bungaPersen,
                tenorBulan = tenorBulan,
                totalHarusBayar = totalHarusBayar,
                angsuranPerBulan = angsuranPerBulan,
                tanggalPinjam = tanggalPinjam,
                status = "BERJALAN",
                sisaPinjaman = totalHarusBayar
            )
            repository.insertPinjaman(pinjaman)
        }
    }

    fun bayarCicilan(
        pinjaman: PinjamanEntity,
        jumlahBayar: Double,
        tanggalBayar: String,
        catatan: String
    ) {
        viewModelScope.launch {
            val angsuranKe = repository.getNextAngsuranKe(pinjaman.id)
            val cicilan = CicilanEntity(
                pinjamanId = pinjaman.id,
                nasabahId = pinjaman.nasabahId,
                angsuranKe = angsuranKe,
                jumlahBayar = jumlahBayar,
                tanggalBayar = tanggalBayar,
                catatan = catatan
            )
            repository.payCicilan(cicilan, pinjaman)
        }
    }

    fun updateCicilan(
        updatedCicilan: CicilanEntity,
        oldJumlahBayar: Double
    ) {
        viewModelScope.launch {
            repository.updateCicilan(updatedCicilan, oldJumlahBayar)
        }
    }
}

