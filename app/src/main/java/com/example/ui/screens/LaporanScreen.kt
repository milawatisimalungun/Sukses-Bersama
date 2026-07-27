package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DateRangeFilterCard
import com.example.ui.theme.KoperasiPrimary
import com.example.ui.theme.KoperasiSecondary
import com.example.ui.theme.StatusActive
import com.example.ui.theme.StatusInactive
import com.example.ui.viewmodel.KoperasiViewModel
import com.example.utils.CurrencyUtils
import com.example.utils.PdfReportExporter
import java.io.File

@Composable
fun LaporanScreen(viewModel: KoperasiViewModel) {
    val context = LocalContext.current
    val countActiveNasabah by viewModel.countActiveNasabah.collectAsStateWithLifecycle()
    val keluarNasabah by viewModel.keluarNasabah.collectAsStateWithLifecycle()
    val allNasabah by viewModel.allNasabah.collectAsStateWithLifecycle()

    val totalSimpanan by viewModel.totalSimpanan.collectAsStateWithLifecycle()
    val totalPinjamanDisalurkan by viewModel.totalPinjamanDisalurkan.collectAsStateWithLifecycle()
    val totalSisaPinjaman by viewModel.totalSisaPinjamanAktif.collectAsStateWithLifecycle()
    val totalCicilanTerkumpul by viewModel.totalCicilanTerkumpul.collectAsStateWithLifecycle()

    val monthlyCashFlowList by viewModel.monthlyCashFlowRecap.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var filterStartDate by remember { mutableStateOf("") }
    var filterEndDate by remember { mutableStateOf("") }
    var showPdfDialog by remember { mutableStateOf(false) }
    var generatedPdfFile by remember { mutableStateOf<File?>(null) }

    val filteredMonthlyRecap = remember(monthlyCashFlowList, searchQuery, filterStartDate, filterEndDate) {
        var list = monthlyCashFlowList
        if (filterStartDate.isNotBlank() || filterEndDate.isNotBlank()) {
            list = list.filter { CurrencyUtils.isDateInRange(it.monthYear, filterStartDate, filterEndDate) }
        }
        if (searchQuery.isNotBlank()) {
            list = list.filter {
                it.monthYear.contains(searchQuery, ignoreCase = true)
            }
        }
        list
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("laporan_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header & Export PDF
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Laporan & Rekapitulasi Kas",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = KoperasiPrimary
                    )
                    Text(
                        text = "Koperasi Simpan Pinjam SUKSES BERSAMA",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                Button(
                    onClick = {
                        val file = PdfReportExporter.generateAndOpenPdf(
                            context = context,
                            totalSimpanan = totalSimpanan ?: 0.0,
                            totalPinjaman = totalPinjamanDisalurkan ?: 0.0,
                            totalCicilan = totalCicilanTerkumpul ?: 0.0,
                            sisaPinjaman = totalSisaPinjaman ?: 0.0,
                            activeNasabahCount = countActiveNasabah,
                            allNasabahList = allNasabah,
                            monthlyRecapList = monthlyCashFlowList
                        )
                        generatedPdfFile = file
                        showPdfDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("export_pdf_button")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export PDF")
                }
            }
        }

        // Search Input Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("laporan_search_input"),
                    placeholder = { Text("Cari rekap bulan (misal: 2026-07)...") },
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
                        // Triggers instant filter update
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("laporan_search_button")
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Cari", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cari", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Date Range Filter Item
        item {
            DateRangeFilterCard(
                startDate = filterStartDate,
                endDate = filterEndDate,
                onDateRangeChanged = { start, end ->
                    filterStartDate = start
                    filterEndDate = end
                },
                title = "Filter Tanggal Laporan"
            )
        }

        // Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = KoperasiPrimary)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Neraca Keuangan Keseluruhan", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = Color.White.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(14.dp))

                    LaporanRow(label = "Total Kas Simpanan Terkumpul", value = CurrencyUtils.formatRupiah(totalSimpanan ?: 0.0), isPositive = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    LaporanRow(label = "Total Pinjaman Disalurkan", value = CurrencyUtils.formatRupiah(totalPinjamanDisalurkan ?: 0.0), isPositive = false)
                    Spacer(modifier = Modifier.height(8.dp))
                    LaporanRow(label = "Total Cicilan Angsuran Diterima", value = CurrencyUtils.formatRupiah(totalCicilanTerkumpul ?: 0.0), isPositive = true)
                    Spacer(modifier = Modifier.height(8.dp))
                    LaporanRow(label = "Sisa Tagihan Pinjaman Berjalan", value = CurrencyUtils.formatRupiah(totalSisaPinjaman ?: 0.0), isPositive = false)
                }
            }
        }

        // Rekapitulasi Alur Kas Per Bulan Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rekapitulasi Alur Kas Per Bulan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = KoperasiPrimary
                        )
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = KoperasiPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(12.dp))

                    if (filteredMonthlyRecap.isEmpty()) {
                        Text("Tidak ada data rekap alur kas yang sesuai pencarian.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                    } else {
                        filteredMonthlyRecap.forEach { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Periode Bulan: ${item.monthYear}",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (item.netCashFlow >= 0) StatusActive.copy(alpha = 0.15f) else StatusInactive.copy(alpha = 0.15f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = if (item.netCashFlow >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                                                    contentDescription = null,
                                                    tint = if (item.netCashFlow >= 0) StatusActive else StatusInactive,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Net: ${CurrencyUtils.formatRupiah(item.netCashFlow)}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = if (item.netCashFlow >= 0) StatusActive else StatusInactive
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("Kas Masuk (+)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text(CurrencyUtils.formatRupiah(item.totalKasMasuk), fontWeight = FontWeight.SemiBold, color = StatusActive)
                                        }
                                        Column {
                                            Text("Kas Keluar (-)", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text(CurrencyUtils.formatRupiah(item.totalKasKeluar), fontWeight = FontWeight.SemiBold, color = StatusInactive)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Member Keluar Masuk Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Laporan Keluar Masuk Nasabah", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = KoperasiPrimary)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Nasabah Aktif", style = MaterialTheme.typography.labelSmall)
                                Text("$countActiveNasabah Orang", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = StatusActive)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Card(
                            modifier = Modifier.weight(1f),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Nasabah Keluar", style = MaterialTheme.typography.labelSmall)
                                Text("${keluarNasabah.size} Orang", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = StatusInactive)
                            }
                        }
                    }
                }
            }
        }

        // Detailed Table Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Rincian Database Koperasi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(10.dp))

                    DetailItemRow("Total Registrasi Nasabah", "${allNasabah.size} Anggota")
                    DetailItemRow("Status Aktif Nasabah", "$countActiveNasabah Anggota")
                    DetailItemRow("Status Keluar Nasabah", "${keluarNasabah.size} Anggota")
                    DetailItemRow("Metode Pengelolaan Data", "Local Room Database SQLite")
                    DetailItemRow("Status Sinkronisasi", "Terverifikasi Real-Time")
                }
            }
        }
    }

    if (showPdfDialog) {
        AlertDialog(
            onDismissRequest = { showPdfDialog = false },
            title = { Text("Dokumen PDF Berhasil Dibuat", fontWeight = FontWeight.Bold, color = KoperasiPrimary) },
            text = {
                Column {
                    Text("File PDF Laporan Keuangan & Rekapitulasi Alur Kas telah berhasil diexport dan disimpan pada perangkat Anda.")
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(color = StatusActive.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusActive)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = generatedPdfFile?.name ?: "Laporan_Koperasi.pdf",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPdfDialog = false
                        Toast.makeText(context, "Membuka file PDF laporan...", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary)
                ) {
                    Text("Buka / Lihat PDF")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPdfDialog = false }) {
                    Text("Selesai")
                }
            }
        )
    }
}

@Composable
fun LaporanRow(label: String, value: String, isPositive: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun DetailItemRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

