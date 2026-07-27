package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.NasabahEntity
import com.example.ui.components.DateRangeFilterCard
import com.example.ui.theme.KoperasiPrimary
import com.example.ui.theme.KoperasiSecondary
import com.example.ui.theme.StatusActive
import com.example.ui.theme.StatusInactive
import com.example.ui.viewmodel.KoperasiViewModel
import com.example.utils.CurrencyUtils

@Composable
fun SimpananScreen(
    viewModel: KoperasiViewModel,
    showAddDialogInitially: Boolean = false,
    onDialogHandled: () -> Unit = {}
) {
    val allSimpanan by viewModel.allSimpanan.collectAsStateWithLifecycle()
    val allNasabah by viewModel.allNasabah.collectAsStateWithLifecycle()
    val activeNasabah by viewModel.activeNasabah.collectAsStateWithLifecycle()

    var selectedFilterJenis by remember { mutableStateOf("SEMUA") } // "SEMUA", "POKOK", "WAJIB", "SUKARELA"
    var searchQuery by remember { mutableStateOf("") }
    var filterStartDate by remember { mutableStateOf("") }
    var filterEndDate by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(showAddDialogInitially) }

    if (showAddDialogInitially && !showAddDialog) {
        showAddDialog = true
        onDialogHandled()
    }

    val nasabahMap = remember(allNasabah) { allNasabah.associateBy { it.id } }

    val filteredList = remember(allSimpanan, selectedFilterJenis, searchQuery, filterStartDate, filterEndDate, nasabahMap) {
        var result = if (selectedFilterJenis == "SEMUA") allSimpanan
        else allSimpanan.filter { it.jenisSimpanan.uppercase() == selectedFilterJenis }

        if (filterStartDate.isNotBlank() || filterEndDate.isNotBlank()) {
            result = result.filter { CurrencyUtils.isDateInRange(it.tanggal, filterStartDate, filterEndDate) }
        }

        if (searchQuery.isNotBlank()) {
            result = result.filter { sim ->
                val nas = nasabahMap[sim.nasabahId]
                sim.jenisSimpanan.contains(searchQuery, ignoreCase = true) ||
                        sim.catatan.contains(searchQuery, ignoreCase = true) ||
                        (nas?.nama?.contains(searchQuery, ignoreCase = true) == true) ||
                        (nas?.nik?.contains(searchQuery) == true)
            }
        }
        result
    }

    val totalPokok = allSimpanan.filter { it.jenisSimpanan == "POKOK" }.sumOf { if (it.tipeTransaksi == "SETOR") it.jumlah else -it.jumlah }
    val totalWajib = allSimpanan.filter { it.jenisSimpanan == "WAJIB" }.sumOf { if (it.tipeTransaksi == "SETOR") it.jumlah else -it.jumlah }
    val totalSukarela = allSimpanan.filter { it.jenisSimpanan == "SUKARELA" }.sumOf { if (it.tipeTransaksi == "SETOR") it.jumlah else -it.jumlah }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = KoperasiSecondary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_simpanan_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Simpanan Baru")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Simpanan Baru", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("simpanan_screen")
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
                        .testTag("simpanan_search_input"),
                    placeholder = { Text("Cari simpanan, nama, NIK...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = KoperasiSecondary) },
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
                        // Triggers instant filter update
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KoperasiSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("simpanan_search_button")
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Cari", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cari", fontWeight = FontWeight.Bold)
                }
            }

            // Date Range Filter
            DateRangeFilterCard(
                startDate = filterStartDate,
                endDate = filterEndDate,
                onDateRangeChanged = { start, end ->
                    filterStartDate = start
                    filterEndDate = end
                },
                title = "Filter Tanggal Simpanan"
            )
            // Breakdown Cards Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = KoperasiSecondary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Breakdown Kas Simpanan", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Simpanan Pokok", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                            Text(CurrencyUtils.formatRupiah(totalPokok), fontWeight = FontWeight.Bold, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                        }
                        Column {
                            Text("Simpanan Wajib", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                            Text(CurrencyUtils.formatRupiah(totalWajib), fontWeight = FontWeight.Bold, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                        }
                        Column {
                            Text("Sukarela", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                            Text(CurrencyUtils.formatRupiah(totalSukarela), fontWeight = FontWeight.Bold, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("SEMUA", "POKOK", "WAJIB", "SUKARELA").forEach { tag ->
                    FilterChip(
                        selected = selectedFilterJenis == tag,
                        onClick = { selectedFilterJenis = tag },
                        label = { Text(tag) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Savings,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Belum ada riwayat simpanan.", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredList, key = { it.id }) { simpanan ->
                        val nasabah = nasabahMap[simpanan.nasabahId]
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("simpanan_card_${simpanan.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (simpanan.tipeTransaksi == "SETOR") MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (simpanan.tipeTransaksi == "SETOR") Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                                            contentDescription = null,
                                            tint = if (simpanan.tipeTransaksi == "SETOR") StatusActive else StatusInactive
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        nasabah?.nama ?: "Nasabah #${simpanan.nasabahId}",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "Simpanan ${simpanan.jenisSimpanan} • ${simpanan.tanggal}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    if (simpanan.catatan.isNotBlank()) {
                                        Text(simpanan.catatan, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Text(
                                    "${if (simpanan.tipeTransaksi == "SETOR") "+" else "-"} ${CurrencyUtils.formatRupiah(simpanan.jumlah)}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (simpanan.tipeTransaksi == "SETOR") StatusActive else StatusInactive,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddSimpananDialog(
            activeNasabah = activeNasabah,
            onDismiss = { showAddDialog = false },
            onConfirm = { nasabahId, jenis, tipe, jumlah, tanggal, catatan ->
                viewModel.addSimpanan(nasabahId, jenis, tipe, jumlah, tanggal, catatan)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSimpananDialog(
    activeNasabah: List<NasabahEntity>,
    onDismiss: () -> Unit,
    onConfirm: (nasabahId: Long, jenis: String, tipe: String, jumlah: Double, tanggal: String, catatan: String) -> Unit
) {
    var selectedNasabah by remember { mutableStateOf<NasabahEntity?>(null) }
    var expandedDropdown by remember { mutableStateOf(false) }

    var jenisSimpanan by remember { mutableStateOf("WAJIB") } // POKOK, WAJIB, SUKARELA
    var tipeTransaksi by remember { mutableStateOf("SETOR") } // SETOR, TARIK
    var jumlahText by remember { mutableStateOf("100000") }
    var tanggal by remember { mutableStateOf(CurrencyUtils.getCurrentDateFormatted()) }
    var catatan by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Transaksi Simpanan Baru", fontWeight = FontWeight.Bold, color = KoperasiSecondary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (errorMsg.isNotEmpty()) {
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                ExposedDropdownMenuBox(
                    expanded = expandedDropdown,
                    onExpandedChange = { expandedDropdown = !expandedDropdown }
                ) {
                    OutlinedTextField(
                        value = selectedNasabah?.nama ?: "Pilih Nasabah",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Nasabah") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("select_simpanan_nasabah_dropdown")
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

                Text("Jenis Simpanan:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("POKOK", "WAJIB", "SUKARELA").forEach { jenis ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = jenisSimpanan == jenis,
                                onClick = { jenisSimpanan = jenis }
                            )
                            Text(jenis, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Text("Tipe Transaksi:", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                Row {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = tipeTransaksi == "SETOR", onClick = { tipeTransaksi = "SETOR" })
                        Text("Setor Kas (+)", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = tipeTransaksi == "TARIK", onClick = { tipeTransaksi = "TARIK" })
                        Text("Tarik Kas (-)", style = MaterialTheme.typography.bodySmall)
                    }
                }

                OutlinedTextField(
                    value = jumlahText,
                    onValueChange = { jumlahText = it },
                    label = { Text("Jumlah Nominal (Rp)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_simpanan_jumlah")
                )

                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal Transaksi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan / Keterangan") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = jumlahText.toDoubleOrNull() ?: 0.0
                    if (selectedNasabah == null) {
                        errorMsg = "Pilih nasabah terlebih dahulu!"
                    } else if (amount <= 0) {
                        errorMsg = "Jumlah nominal simpanan tidak valid!"
                    } else {
                        onConfirm(selectedNasabah!!.id, jenisSimpanan, tipeTransaksi, amount, tanggal, catatan)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KoperasiSecondary),
                modifier = Modifier.testTag("submit_simpanan_button")
            ) {
                Text("Simpan Transaksi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
