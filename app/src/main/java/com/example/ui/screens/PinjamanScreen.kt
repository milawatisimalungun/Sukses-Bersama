package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CicilanEntity
import com.example.data.model.NasabahEntity
import com.example.data.model.PinjamanEntity
import com.example.ui.components.DateRangeFilterCard
import com.example.ui.theme.KoperasiPrimary
import com.example.ui.theme.KoperasiTertiary
import com.example.ui.theme.StatusActive
import com.example.ui.theme.StatusPending
import com.example.ui.viewmodel.KoperasiViewModel
import com.example.utils.CurrencyUtils

@Composable
fun PinjamanScreen(
    viewModel: KoperasiViewModel,
    showAddDialogInitially: Boolean = false,
    onDialogHandled: () -> Unit = {}
) {
    val allPinjaman by viewModel.allPinjaman.collectAsStateWithLifecycle()
    val allNasabah by viewModel.allNasabah.collectAsStateWithLifecycle()
    val activeNasabah by viewModel.activeNasabah.collectAsStateWithLifecycle()
    val allCicilan by viewModel.allCicilan.collectAsStateWithLifecycle()

    val totalSisaPinjaman by viewModel.totalSisaPinjamanAktif.collectAsStateWithLifecycle()
    val totalPinjamanDisalurkan by viewModel.totalPinjamanDisalurkan.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Semua, 1: Berjalan, 2: Lunas
    var searchQuery by remember { mutableStateOf("") }
    var filterStartDate by remember { mutableStateOf("") }
    var filterEndDate by remember { mutableStateOf("") }
    var showAddPinjamanDialog by remember { mutableStateOf(showAddDialogInitially) }
    var pinjamanToPay by remember { mutableStateOf<PinjamanEntity?>(null) }
    var pinjamanHistoryDetail by remember { mutableStateOf<PinjamanEntity?>(null) }

    if (showAddDialogInitially && !showAddPinjamanDialog) {
        showAddPinjamanDialog = true
        onDialogHandled()
    }

    val nasabahMap = remember(allNasabah) { allNasabah.associateBy { it.id } }

    val displayList = remember(allPinjaman, selectedTabIndex, searchQuery, filterStartDate, filterEndDate, nasabahMap) {
        var baseList = when (selectedTabIndex) {
            1 -> allPinjaman.filter { it.status == "BERJALAN" }
            2 -> allPinjaman.filter { it.status == "LUNAS" }
            else -> allPinjaman
        }

        if (filterStartDate.isNotBlank() || filterEndDate.isNotBlank()) {
            baseList = baseList.filter { CurrencyUtils.isDateInRange(it.tanggalPinjam, filterStartDate, filterEndDate) }
        }

        if (searchQuery.isNotBlank()) {
            baseList = baseList.filter { pin ->
                val nas = nasabahMap[pin.nasabahId]
                pin.status.contains(searchQuery, ignoreCase = true) ||
                        (nas?.nama?.contains(searchQuery, ignoreCase = true) == true) ||
                        (nas?.nik?.contains(searchQuery) == true)
            }
        }
        baseList
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddPinjamanDialog = true },
                containerColor = KoperasiTertiary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_pinjaman_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Pinjaman Baru")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Pinjaman Baru", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("pinjaman_screen")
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
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pinjaman_search_input"),
                    placeholder = { Text("Cari pinjaman, nama, NIK...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = KoperasiPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = {
                        // Instant search triggered via state
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("pinjaman_search_button")
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Cari", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cari", fontWeight = FontWeight.Bold)
                }
            }

            // Date Range Filter Card
            DateRangeFilterCard(
                startDate = filterStartDate,
                endDate = filterEndDate,
                onDateRangeChanged = { start, end ->
                    filterStartDate = start
                    filterEndDate = end
                },
                title = "Filter Tanggal Pinjaman"
            )
            // Stats Banner Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = KoperasiPrimary)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sisa Tagihan Pinjaman",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = CurrencyUtils.formatRupiah(totalSisaPinjaman ?: 0.0),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Divider(
                        modifier = Modifier
                            .height(40.dp)
                            .width(1.dp),
                        color = Color.White.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Total Disalurkan",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = CurrencyUtils.formatRupiah(totalPinjamanDisalurkan ?: 0.0),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Tabs
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = KoperasiPrimary
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Semua (${allPinjaman.size})") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Berjalan (${allPinjaman.count { it.status == "BERJALAN" }})") }
                )
                Tab(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    text = { Text("Lunas (${allPinjaman.count { it.status == "LUNAS" }})") }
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
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Belum ada data pinjaman.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayList, key = { it.id }) { pinjaman ->
                        val nasabah = nasabahMap[pinjaman.nasabahId]
                        PinjamanCard(
                            pinjaman = pinjaman,
                            nasabah = nasabah,
                            onPayCicilanClick = { pinjamanToPay = pinjaman },
                            onHistoryClick = { pinjamanHistoryDetail = pinjaman }
                        )
                    }
                }
            }
        }
    }

    // Dialog Pinjaman Baru
    if (showAddPinjamanDialog) {
        AddPinjamanDialog(
            activeNasabah = activeNasabah,
            onDismiss = { showAddPinjamanDialog = false },
            onConfirm = { nasabahId, jumlah, bunga, tenor, tanggal ->
                viewModel.addPinjaman(nasabahId, jumlah, bunga, tenor, tanggal)
                showAddPinjamanDialog = false
            }
        )
    }

    // Dialog Bayar Cicilan
    pinjamanToPay?.let { pinjaman ->
        val nasabah = nasabahMap[pinjaman.nasabahId]
        PayCicilanDialog(
            pinjaman = pinjaman,
            nasabahName = nasabah?.nama ?: "Nasabah",
            onDismiss = { pinjamanToPay = null },
            onConfirm = { jumlahBayar, tanggalBayar, catatan ->
                viewModel.bayarCicilan(pinjaman, jumlahBayar, tanggalBayar, catatan)
                pinjamanToPay = null
            }
        )
    }

    // Dialog History Cicilan
    pinjamanHistoryDetail?.let { pinjaman ->
        val nasabah = nasabahMap[pinjaman.nasabahId]
        val cicilanList = allCicilan.filter { it.pinjamanId == pinjaman.id }
        PinjamanHistoryDialog(
            pinjaman = pinjaman,
            nasabahName = nasabah?.nama ?: "Nasabah",
            cicilanList = cicilanList,
            onUpdateCicilan = { updatedCicilan, oldAmount ->
                viewModel.updateCicilan(updatedCicilan, oldAmount)
            },
            onDismiss = { pinjamanHistoryDetail = null }
        )
    }
}

@Composable
fun PinjamanCard(
    pinjaman: PinjamanEntity,
    nasabah: NasabahEntity?,
    onPayCicilanClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    val isLunas = pinjaman.status == "LUNAS"
    val progress = if (pinjaman.totalHarusBayar > 0) {
        ((pinjaman.totalHarusBayar - pinjaman.sisaPinjaman) / pinjaman.totalHarusBayar).toFloat().coerceIn(0f, 1f)
    } else 1f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pinjaman_card_${pinjaman.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = nasabah?.nama ?: "Nasabah #${pinjaman.nasabahId}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tanggal Pinjam: ${pinjaman.tanggalPinjam}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isLunas) StatusActive.copy(alpha = 0.15f) else StatusPending.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = pinjaman.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isLunas) StatusActive else StatusPending
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Pokok Pinjaman", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(CurrencyUtils.formatRupiah(pinjaman.jumlahPinjaman), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                }
                Column {
                    Text("Tenor & Bunga", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("${pinjaman.tenorBulan} Bln (${pinjaman.bungaPersen}%)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                }
                Column {
                    Text("Angsuran / Bln", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(CurrencyUtils.formatRupiah(pinjaman.angsuranPerBulan), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = KoperasiPrimary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress bar
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Sisa Pinjaman: ${CurrencyUtils.formatRupiah(pinjaman.sisaPinjaman)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isLunas) StatusActive else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "${(progress * 100).toInt()}% Terbayar",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = if (isLunas) StatusActive else KoperasiTertiary,
                    trackColor = Color.LightGray.copy(alpha = 0.4f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onHistoryClick,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Riwayat")
                }

                if (!isLunas) {
                    Button(
                        onClick = onPayCicilanClick,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusActive),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("bayar_cicilan_btn_${pinjaman.id}")
                    ) {
                        Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Bayar Cicilan")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPinjamanDialog(
    activeNasabah: List<NasabahEntity>,
    onDismiss: () -> Unit,
    onConfirm: (nasabahId: Long, jumlah: Double, bunga: Double, tenor: Int, tanggal: String) -> Unit
) {
    var selectedNasabah by remember { mutableStateOf<NasabahEntity?>(null) }
    var expandedDropdown by remember { mutableStateOf(false) }

    var jumlahText by remember { mutableStateOf("3000000") }
    var bungaText by remember { mutableStateOf("5") }
    var tenorText by remember { mutableStateOf("6") }
    var tanggal by remember { mutableStateOf(CurrencyUtils.getCurrentDateFormatted()) }

    var errorMsg by remember { mutableStateOf("") }

    val jumlah = jumlahText.toDoubleOrNull() ?: 0.0
    val bunga = bungaText.toDoubleOrNull() ?: 0.0
    val tenor = tenorText.toIntOrNull() ?: 1

    val totalBunga = jumlah * (bunga / 100.0)
    val totalHarusBayar = jumlah + totalBunga
    val angsuranPerBulan = if (tenor > 0) totalHarusBayar / tenor else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pengajuan Pinjaman Baru", fontWeight = FontWeight.Bold, color = KoperasiPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (errorMsg.isNotEmpty()) {
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                // Nasabah Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedDropdown,
                    onExpandedChange = { expandedDropdown = !expandedDropdown }
                ) {
                    OutlinedTextField(
                        value = selectedNasabah?.nama ?: "Pilih Nasabah Aktif",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Nasabah") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("select_nasabah_dropdown")
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        activeNasabah.forEach { nasabah ->
                            DropdownMenuItem(
                                text = { Text("${nasabah.nama} (${nasabah.nik})") },
                                onClick = {
                                    selectedNasabah = nasabah
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = jumlahText,
                    onValueChange = { jumlahText = it },
                    label = { Text("Jumlah Pinjaman (Rp)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_pinjaman_jumlah")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bungaText,
                        onValueChange = { bungaText = it },
                        label = { Text("Bunga (%)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_pinjaman_bunga")
                    )
                    OutlinedTextField(
                        value = tenorText,
                        onValueChange = { tenorText = it },
                        label = { Text("Tenor (Bulan)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_pinjaman_tenor")
                    )
                }

                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal Pinjam") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Calculation Summary Preview
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Kalkulasi Simulasi:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Text("Total Bunga: ${CurrencyUtils.formatRupiah(totalBunga)}", style = MaterialTheme.typography.bodySmall)
                        Text("Total Bayar: ${CurrencyUtils.formatRupiah(totalHarusBayar)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("Angsuran / Bln: ${CurrencyUtils.formatRupiah(angsuranPerBulan)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = KoperasiPrimary)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedNasabah == null) {
                        errorMsg = "Pilih nasabah terlebih dahulu!"
                    } else if (jumlah <= 0 || tenor <= 0) {
                        errorMsg = "Jumlah pinjaman dan tenor harus valid!"
                    } else {
                        onConfirm(selectedNasabah!!.id, jumlah, bunga, tenor, tanggal)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                modifier = Modifier.testTag("submit_pinjaman_button")
            ) {
                Text("Cairkan Pinjaman")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun PayCicilanDialog(
    pinjaman: PinjamanEntity,
    nasabahName: String,
    onDismiss: () -> Unit,
    onConfirm: (jumlahBayar: Double, tanggalBayar: String, catatan: String) -> Unit
) {
    var paymentMethodTab by remember { mutableIntStateOf(0) } // 0: Tunai / Bank, 1: QRIS Barcode
    var jumlahBayarText by remember { mutableStateOf(pinjaman.angsuranPerBulan.toLong().toString()) }
    var tanggalBayar by remember { mutableStateOf(CurrencyUtils.getCurrentDateFormatted()) }
    var catatan by remember { mutableStateOf("Pembayaran Angsuran") }
    var errorMsg by remember { mutableStateOf("") }
    var qrisSuccessAnimation by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bayar Angsuran Pinjaman", fontWeight = FontWeight.Bold, color = StatusActive) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Nasabah: $nasabahName", fontWeight = FontWeight.Bold)
                Text("Sisa Tagihan: ${CurrencyUtils.formatRupiah(pinjaman.sisaPinjaman)}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

                // Method Selector Tabs
                TabRow(
                    selectedTabIndex = paymentMethodTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = StatusActive
                ) {
                    Tab(
                        selected = paymentMethodTab == 0,
                        onClick = { paymentMethodTab = 0 },
                        text = { Text("Tunai / Transfer", fontSize = 12.sp) }
                    )
                    Tab(
                        selected = paymentMethodTab == 1,
                        onClick = { paymentMethodTab = 1 },
                        text = { Text("QRIS (Scan Barcode)", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                }

                if (errorMsg.isNotEmpty()) {
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = jumlahBayarText,
                    onValueChange = { jumlahBayarText = it },
                    label = { Text("Jumlah Pembayaran (Rp)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_bayar_cicilan_jumlah")
                )

                if (paymentMethodTab == 0) {
                    // Standard Manual Cash / Transfer
                    OutlinedTextField(
                        value = tanggalBayar,
                        onValueChange = { tanggalBayar = it },
                        label = { Text("Tanggal Bayar") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text("Catatan / Keterangan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // QRIS Payment Card View
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("QRIS - NATIONAL QR CODE", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Red)
                                Text("NMAS: ID1020304050607", fontSize = 10.sp, color = Color.Gray)
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text("KSP SUKSES BERSAMA", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text("Nominal: ${CurrencyUtils.formatRupiah(jumlahBayarText.toDoubleOrNull() ?: 0.0)}", fontWeight = FontWeight.Bold, color = StatusActive)

                            Spacer(modifier = Modifier.height(10.dp))

                            // Interactive QR Canvas
                            Box(
                                modifier = Modifier
                                    .size(150.dp)
                                    .background(Color.White)
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                    val sizePx = size.width
                                    val cellSize = sizePx / 15f
                                    val paint = androidx.compose.ui.graphics.Paint().asFrameworkPaint().apply {
                                        color = android.graphics.Color.BLACK
                                    }

                                    // Draw simulated QR grid pattern & corner positioning squares
                                    for (i in 0..14) {
                                        for (j in 0..14) {
                                            // Top Left Square
                                            if ((i < 4 && j < 4) ||
                                                // Top Right Square
                                                (i > 10 && j < 4) ||
                                                // Bottom Left Square
                                                (i < 4 && j > 10) ||
                                                // Pseudorandom internal QR pixels based on index
                                                ((i * 7 + j * 13) % 3 == 0)
                                            ) {
                                                drawRect(
                                                    color = Color.Black,
                                                    topLeft = androidx.compose.ui.geometry.Offset(i * cellSize, j * cellSize),
                                                    size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (qrisSuccessAnimation) {
                                    Surface(
                                        color = StatusActive.copy(alpha = 0.9f),
                                        modifier = Modifier.fillMaxSize(),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("QRIS SUKSES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Scan QR code menggunakan m-Banking / GoPay / OVO / Dana / ShopeePay", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = jumlahBayarText.toDoubleOrNull() ?: 0.0
                    if (amount <= 0) {
                        errorMsg = "Jumlah bayar tidak valid!"
                    } else if (paymentMethodTab == 1) {
                        // QRIS Flow
                        qrisSuccessAnimation = true
                        val refNumber = (10000..99999).random()
                        val qrisCatatan = "Pembayaran via QRIS [NMAS Ref: QRIS-$refNumber]"
                        onConfirm(amount, tanggalBayar, qrisCatatan)
                    } else {
                        onConfirm(amount, tanggalBayar, catatan)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (paymentMethodTab == 1) KoperasiPrimary else StatusActive
                ),
                modifier = Modifier.testTag("submit_bayar_cicilan_button")
            ) {
                if (paymentMethodTab == 1) {
                    Text("Simulasikan Scan & Bayar QRIS")
                } else {
                    Text("Konfirmasi Bayar")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun PinjamanHistoryDialog(
    pinjaman: PinjamanEntity,
    nasabahName: String,
    cicilanList: List<CicilanEntity>,
    onUpdateCicilan: (CicilanEntity, Double) -> Unit,
    onDismiss: () -> Unit
) {
    var editingCicilan by remember { mutableStateOf<CicilanEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Riwayat Angsuran - $nasabahName", fontWeight = FontWeight.Bold, color = KoperasiPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                if (cicilanList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Belum ada riwayat angsuran dibayar.", color = Color.Gray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(cicilanList) { cicilan ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Angsuran Ke-${cicilan.angsuranKe}", fontWeight = FontWeight.Bold)
                                        Text("Tanggal: ${cicilan.tanggalBayar}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        if (cicilan.catatan.isNotBlank()) {
                                            Text(cicilan.catatan, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            CurrencyUtils.formatRupiah(cicilan.jumlahBayar),
                                            fontWeight = FontWeight.Bold,
                                            color = StatusActive
                                        )
                                        IconButton(
                                            onClick = { editingCicilan = cicilan },
                                            modifier = Modifier.testTag("edit_cicilan_btn_${cicilan.id}")
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit Angsuran",
                                                tint = KoperasiPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )

    editingCicilan?.let { cic ->
        EditCicilanDialog(
            cicilan = cic,
            onDismiss = { editingCicilan = null },
            onConfirm = { updated, oldAmt ->
                onUpdateCicilan(updated, oldAmt)
                editingCicilan = null
            }
        )
    }
}

@Composable
fun EditCicilanDialog(
    cicilan: CicilanEntity,
    onDismiss: () -> Unit,
    onConfirm: (CicilanEntity, Double) -> Unit
) {
    var jumlahBayarText by remember { mutableStateOf(cicilan.jumlahBayar.toLong().toString()) }
    var tanggalBayar by remember { mutableStateOf(cicilan.tanggalBayar) }
    var catatan by remember { mutableStateOf(cicilan.catatan) }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Cicilan Angsuran Ke-${cicilan.angsuranKe}", fontWeight = FontWeight.Bold, color = KoperasiPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (errorMsg.isNotEmpty()) {
                    Text(errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedTextField(
                    value = jumlahBayarText,
                    onValueChange = { jumlahBayarText = it },
                    label = { Text("Jumlah Bayar (Rp)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_cicilan_jumlah_input")
                )

                OutlinedTextField(
                    value = tanggalBayar,
                    onValueChange = { tanggalBayar = it },
                    label = { Text("Tanggal Bayar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_cicilan_tanggal_input")
                )

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan / Keterangan") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_cicilan_catatan_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = jumlahBayarText.toDoubleOrNull() ?: 0.0
                    if (amount <= 0) {
                        errorMsg = "Jumlah bayar tidak valid!"
                    } else {
                        val updated = cicilan.copy(
                            jumlahBayar = amount,
                            tanggalBayar = tanggalBayar,
                            catatan = catatan
                        )
                        onConfirm(updated, cicilan.jumlahBayar)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                modifier = Modifier.testTag("submit_edit_cicilan_button")
            ) {
                Text("Simpan Perubahan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun MonthFilterChipsRow(
    selectedMonth: String,
    onMonthSelected: (String) -> Unit,
    primaryColor: Color
) {
    val monthOptions = listOf(
        "SEMUA" to "Semua Bulan",
        "2026-07" to "Juli 2026",
        "2026-06" to "Juni 2026",
        "2026-05" to "Mei 2026",
        "2026-04" to "April 2026",
        "2026-03" to "Maret 2026",
        "2026-02" to "Februari 2026",
        "2026-01" to "Januari 2026"
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Filter Bulan",
                    tint = primaryColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Bulan:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        items(monthOptions) { (key, label) ->
            FilterChip(
                selected = selectedMonth == key,
                onClick = { onMonthSelected(key) },
                label = { Text(label, fontSize = 11.sp, fontWeight = if (selectedMonth == key) FontWeight.Bold else FontWeight.Normal) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = primaryColor,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}
