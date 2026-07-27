package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.NasabahEntity
import com.example.ui.theme.KoperasiPrimary
import com.example.ui.theme.StatusActive
import com.example.ui.theme.StatusInactive
import com.example.ui.viewmodel.KoperasiViewModel
import com.example.utils.CurrencyUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NasabahScreen(
    viewModel: KoperasiViewModel,
    showAddDialogInitially: Boolean = false,
    onDialogHandled: () -> Unit = {}
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredNasabah by viewModel.filteredNasabah.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Semua, 1: Aktif, 2: Keluar
    var selectedMonth by remember { mutableStateOf("SEMUA") }
    var showAddDialog by remember { mutableStateOf(showAddDialogInitially) }
    var nasabahToExit by remember { mutableStateOf<NasabahEntity?>(null) }
    var selectedNasabahDetail by remember { mutableStateOf<NasabahEntity?>(null) }

    if (showAddDialogInitially && !showAddDialog) {
        showAddDialog = true
        onDialogHandled()
    }

    val displayList = remember(filteredNasabah, selectedTabIndex, selectedMonth) {
        var list = when (selectedTabIndex) {
            1 -> filteredNasabah.filter { it.status == "AKTIF" }
            2 -> filteredNasabah.filter { it.status == "KELUAR" }
            else -> filteredNasabah
        }
        if (selectedMonth != "SEMUA") {
            list = list.filter {
                it.tanggalDaftar.startsWith(selectedMonth) || (it.tanggalKeluar?.startsWith(selectedMonth) == true)
            }
        }
        list
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = KoperasiPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_nasabah_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Nasabah")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Nasabah Baru", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("nasabah_screen")
        ) {
            // Search Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nasabah_search_input"),
                    placeholder = { Text("Cari NIK, Nama, No HP...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = KoperasiPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        // Search triggers automatically via flow update
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("nasabah_search_button")
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Cari", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cari", fontWeight = FontWeight.Bold)
                }
            }

            // Month Filter Chips Row
            MonthFilterChipsRow(
                selectedMonth = selectedMonth,
                onMonthSelected = { selectedMonth = it },
                primaryColor = KoperasiPrimary
            )

            // Tabs Keluar Masuk Nasabah
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = KoperasiPrimary
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Semua (${filteredNasabah.size})") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Aktif (${filteredNasabah.count { it.status == "AKTIF" }})") }
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = { Text("Keluar (${filteredNasabah.count { it.status == "KELUAR" }})") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (displayList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Tidak ada data nasabah ditemukan.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayList, key = { it.id }) { nasabah ->
                        NasabahCard(
                            nasabah = nasabah,
                            onDetailClick = { selectedNasabahDetail = nasabah },
                            onExitClick = { nasabahToExit = nasabah },
                            onReactivateClick = { viewModel.reaktifkanNasabah(nasabah) }
                        )
                    }
                }
            }
        }
    }

    // Dialog Tambah Nasabah Masuk
    if (showAddDialog) {
        AddNasabahDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { nik, nama, noHp, alamat, tanggal, fotoUri ->
                viewModel.addNasabah(nik, nama, noHp, alamat, tanggal, fotoUri)
                showAddDialog = false
            }
        )
    }

    // Dialog Proses Nasabah Keluar
    nasabahToExit?.let { nasabah ->
        ExitNasabahDialog(
            nasabah = nasabah,
            onDismiss = { nasabahToExit = null },
            onConfirm = { tanggalKeluar, alasanKeluar ->
                viewModel.prosesKeluarNasabah(nasabah, tanggalKeluar, alasanKeluar)
                nasabahToExit = null
            }
        )
    }

    // Dialog Detail Nasabah
    selectedNasabahDetail?.let { nasabah ->
        NasabahDetailDialog(
            nasabah = nasabah,
            viewModel = viewModel,
            onDismiss = { selectedNasabahDetail = null }
        )
    }
}

@Composable
fun NasabahAvatarView(
    fotoUri: String?,
    nama: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 46,
    isAktif: Boolean = true
) {
    if (!fotoUri.isNullOrBlank()) {
        AsyncImage(
            model = fotoUri,
            contentDescription = "Foto $nama",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .background(Color.LightGray)
        )
    } else {
        Surface(
            shape = CircleShape,
            color = if (isAktif) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
            modifier = modifier.size(sizeDp.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (nama.isNotBlank()) nama.take(1).uppercase() else "N",
                    style = if (sizeDp > 40) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isAktif) KoperasiPrimary else StatusInactive
                )
            }
        }
    }
}

@Composable
fun NasabahCard(
    nasabah: NasabahEntity,
    onDetailClick: () -> Unit,
    onExitClick: () -> Unit,
    onReactivateClick: () -> Unit
) {
    val isAktif = nasabah.status == "AKTIF"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetailClick() }
            .testTag("nasabah_card_${nasabah.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Nasabah Avatar / Initial Badge
                NasabahAvatarView(
                    fotoUri = nasabah.fotoUri,
                    nama = nasabah.nama,
                    sizeDp = 48,
                    isAktif = isAktif
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = nasabah.nama,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isAktif) StatusActive.copy(alpha = 0.15f) else StatusInactive.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = nasabah.status,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isAktif) StatusActive else StatusInactive
                            )
                        }
                    }
                    Text(
                        text = "NIK: ${nasabah.nik}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = nasabah.noHp, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Daftar: ${nasabah.tanggalDaftar}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            if (!isAktif) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp), tint = StatusInactive)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Keluar: ${nasabah.tanggalKeluar ?: "-"} (${nasabah.alasanKeluar ?: "Tanpa alasan"})",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusInactive,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onDetailClick,
                    modifier = Modifier.padding(end = 8.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Detail")
                }

                if (isAktif) {
                    Button(
                        onClick = onExitClick,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusInactive),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Proses Keluar")
                    }
                } else {
                    Button(
                        onClick = onReactivateClick,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusActive),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Aktifkan Kembali")
                    }
                }
            }
        }
    }
}

@Composable
fun AddNasabahDialog(
    onDismiss: () -> Unit,
    onConfirm: (nik: String, nama: String, noHp: String, alamat: String, tanggal: String, fotoUri: String?) -> Unit
) {
    var nik by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf(CurrencyUtils.getCurrentDateFormatted()) }
    var fotoUri by remember { mutableStateOf<String?>(null) }

    var errorMsg by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { fotoUri = it.toString() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Registrasi Nasabah Baru", fontWeight = FontWeight.Bold, color = KoperasiPrimary)
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                item {
                    if (errorMsg.isNotEmpty()) {
                        Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                // Foto Profile Uploader Component
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            contentAlignment = Alignment.BottomEnd,
                            modifier = Modifier
                                .testTag("upload_nasabah_photo_box")
                                .clickable { photoPickerLauncher.launch("image/*") }
                        ) {
                            if (!fotoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = fotoUri,
                                    contentDescription = "Foto Profil Nasabah",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(KoperasiPrimary.copy(alpha = 0.1f))
                                )
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = KoperasiPrimary.copy(alpha = 0.12f),
                                    modifier = Modifier.size(80.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = "Upload Foto",
                                            tint = KoperasiPrimary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                            }

                            // Camera badge overlay
                            Surface(
                                shape = CircleShape,
                                color = KoperasiPrimary,
                                contentColor = Color.White,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (fotoUri != null) "Klik foto untuk mengganti" else "Upload Foto / Pasfoto Nasabah",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = KoperasiPrimary
                        )

                        if (fotoUri != null) {
                            TextButton(
                                onClick = { fotoUri = null },
                                modifier = Modifier.height(28.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Red)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Hapus Foto", fontSize = 10.sp, color = Color.Red)
                            }
                        }

                        // Sample Preset Photos
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Atau pilih foto sampel:", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val presetPhotos = listOf(
                                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                                "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
                                "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
                                "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150"
                            )
                            presetPhotos.forEachIndexed { idx, url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Preset Avatar $idx",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (fotoUri == url) 2.dp else 0.dp,
                                            color = if (fotoUri == url) KoperasiPrimary else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { fotoUri = url }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = nik,
                        onValueChange = { nik = it },
                        label = { Text("NIK (Nomor Induk Kependudukan)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_nasabah_nik")
                    )
                }

                item {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_nasabah_nama")
                    )
                }

                item {
                    OutlinedTextField(
                        value = noHp,
                        onValueChange = { noHp = it },
                        label = { Text("Nomor HP / WhatsApp") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_nasabah_nohp")
                    )
                }

                item {
                    OutlinedTextField(
                        value = alamat,
                        onValueChange = { alamat = it },
                        label = { Text("Alamat Lengkap") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_nasabah_alamat")
                    )
                }

                item {
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = { Text("Tanggal Bergabung") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nik.isBlank() || nama.isBlank() || noHp.isBlank()) {
                        errorMsg = "NIK, Nama, dan No HP wajib diisi!"
                    } else {
                        onConfirm(nik, nama, noHp, alamat, tanggal, fotoUri)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                modifier = Modifier.testTag("submit_nasabah_button")
            ) {
                Text("Simpan Data")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun ExitNasabahDialog(
    nasabah: NasabahEntity,
    onDismiss: () -> Unit,
    onConfirm: (tanggalKeluar: String, alasanKeluar: String) -> Unit
) {
    var tanggalKeluar by remember { mutableStateOf(CurrencyUtils.getCurrentDateFormatted()) }
    var alasanKeluar by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Proses Keluar Nasabah", fontWeight = FontWeight.Bold, color = StatusInactive)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Anda akan mengubah status nasabah ${nasabah.nama} (NIK: ${nasabah.nik}) menjadi KELUAR.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = tanggalKeluar,
                    onValueChange = { tanggalKeluar = it },
                    label = { Text("Tanggal Keluar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = alasanKeluar,
                    onValueChange = { alasanKeluar = it },
                    label = { Text("Alasan Keluar (contoh: Pindah domisili)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(tanggalKeluar, alasanKeluar) },
                colors = ButtonDefaults.buttonColors(containerColor = StatusInactive)
            ) {
                Text("Konfirmasi Keluar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun NasabahDetailDialog(
    nasabah: NasabahEntity,
    viewModel: KoperasiViewModel,
    onDismiss: () -> Unit
) {
    val allSimpanan by viewModel.allSimpanan.collectAsStateWithLifecycle()
    val allPinjaman by viewModel.allPinjaman.collectAsStateWithLifecycle()

    val simpananNasabah = allSimpanan.filter { it.nasabahId == nasabah.id }
    val pinjamanNasabah = allPinjaman.filter { it.nasabahId == nasabah.id }

    val totalSimpananNasabah = simpananNasabah.sumOf {
        if (it.tipeTransaksi == "SETOR") it.jumlah else -it.jumlah
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NasabahAvatarView(
                    fotoUri = nasabah.fotoUri,
                    nama = nasabah.nama,
                    sizeDp = 42,
                    isAktif = nasabah.status == "AKTIF"
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(nasabah.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("NIK: ${nasabah.nik}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Detail Kontak & Alamat", fontWeight = FontWeight.Bold, color = KoperasiPrimary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("No HP: ${nasabah.noHp}", style = MaterialTheme.typography.bodyMedium)
                                Text("Alamat: ${nasabah.alamat}", style = MaterialTheme.typography.bodyMedium)
                                Text("Tanggal Daftar: ${nasabah.tanggalDaftar}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                if (nasabah.status == "KELUAR") {
                                    Text("Tanggal Keluar: ${nasabah.tanggalKeluar}", style = MaterialTheme.typography.bodySmall, color = StatusInactive)
                                    Text("Alasan: ${nasabah.alasanKeluar}", style = MaterialTheme.typography.bodySmall, color = StatusInactive)
                                }
                            }
                            if (!nasabah.fotoUri.isNullOrBlank()) {
                                Spacer(modifier = Modifier.width(10.dp))
                                NasabahAvatarView(
                                    fotoUri = nasabah.fotoUri,
                                    nama = nasabah.nama,
                                    sizeDp = 64,
                                    isAktif = nasabah.status == "AKTIF"
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Saldo Simpanan", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    CurrencyUtils.formatRupiah(totalSimpananNasabah),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Pinjaman Aktif", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    "${pinjamanNasabah.count { it.status == "BERJALAN" }} Rekening",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }

                item {
                    Text("Riwayat Simpanan (${simpananNasabah.size})", fontWeight = FontWeight.Bold, color = KoperasiPrimary)
                }

                items(simpananNasabah) { sim ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${sim.jenisSimpanan} (${sim.tanggal})", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "${if (sim.tipeTransaksi == "SETOR") "+" else "-"} ${CurrencyUtils.formatRupiah(sim.jumlah)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (sim.tipeTransaksi == "SETOR") StatusActive else StatusInactive
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
