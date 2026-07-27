package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.DateRangeFilterCard
import com.example.ui.theme.KoperasiPrimary
import com.example.ui.theme.KoperasiSecondary
import com.example.ui.theme.KoperasiTertiary
import com.example.ui.theme.StatusActive
import com.example.ui.viewmodel.KoperasiViewModel
import com.example.utils.CurrencyUtils
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.CircularProgressIndicator
import com.example.ui.theme.StatusActive

@Composable
fun DashboardScreen(
    viewModel: KoperasiViewModel,
    onNavigateToNasabah: () -> Unit,
    onNavigateToPinjaman: () -> Unit,
    onNavigateToSimpanan: () -> Unit,
    onOpenAddNasabahDialog: () -> Unit,
    onOpenAddPinjamanDialog: () -> Unit,
    onOpenAddSimpananDialog: () -> Unit
) {
    val countActiveNasabah by viewModel.countActiveNasabah.collectAsStateWithLifecycle()
    val totalSimpanan by viewModel.totalSimpanan.collectAsStateWithLifecycle()
    val totalSisaPinjaman by viewModel.totalSisaPinjamanAktif.collectAsStateWithLifecycle()
    val totalCicilanTerkumpul by viewModel.totalCicilanTerkumpul.collectAsStateWithLifecycle()
    val allSimpanan by viewModel.allSimpanan.collectAsStateWithLifecycle()
    val allCicilan by viewModel.allCicilan.collectAsStateWithLifecycle()
    val allNasabah by viewModel.allNasabah.collectAsStateWithLifecycle()

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isOnlineCloudConnected by viewModel.isOnlineCloudConnected.collectAsStateWithLifecycle()
    val lastSyncTime by viewModel.lastSyncTime.collectAsStateWithLifecycle()
    val isSyncingNow by viewModel.isSyncingNow.collectAsStateWithLifecycle()

    val nasabahMap = allNasabah.associateBy { it.id }
    var dashboardSearchQuery by remember { mutableStateOf("") }
    var filterStartDate by remember { mutableStateOf("") }
    var filterEndDate by remember { mutableStateOf("") }

    val recentSimpanan = remember(allSimpanan, dashboardSearchQuery, filterStartDate, filterEndDate, nasabahMap) {
        var list = allSimpanan
        if (filterStartDate.isNotBlank() || filterEndDate.isNotBlank()) {
            list = list.filter { CurrencyUtils.isDateInRange(it.tanggal, filterStartDate, filterEndDate) }
        }
        if (dashboardSearchQuery.isNotBlank()) {
            list = list.filter { sim ->
                val nas = nasabahMap[sim.nasabahId]
                sim.jenisSimpanan.contains(dashboardSearchQuery, ignoreCase = true) ||
                        sim.catatan.contains(dashboardSearchQuery, ignoreCase = true) ||
                        (nas?.nama?.contains(dashboardSearchQuery, ignoreCase = true) == true) ||
                        (nas?.nik?.contains(dashboardSearchQuery) == true)
            }
        }
        if (dashboardSearchQuery.isBlank() && filterStartDate.isBlank() && filterEndDate.isBlank()) list.take(5) else list
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Banner Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sukses_bersama_banner_1785138505174),
                    contentDescription = "Koperasi Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    KoperasiPrimary.copy(alpha = 0.95f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sukses_bersama_logo_1785138489486),
                            contentDescription = "Logo",
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "KOPERASI SIMPAN PINJAM",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "SUKSES BERSAMA",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Online Cloud Central Database Sync Status Bar Item
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = KoperasiPrimary.copy(alpha = 0.08f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, KoperasiPrimary.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = KoperasiPrimary.copy(alpha = 0.15f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = null,
                                    tint = KoperasiPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "DATABASE PUSAT ONLINE",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = KoperasiPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = StatusActive
                                ) {
                                    Text(
                                        "SYNCED",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Logged as: ${currentUser?.nama ?: "Admin"} (${currentUser?.role?.label ?: "Admin"})",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.triggerCloudSync() },
                        enabled = !isSyncingNow,
                        colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        if (isSyncingNow) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sync Cloud", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Search Bar & Search Button Item
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = dashboardSearchQuery,
                        onValueChange = { dashboardSearchQuery = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_search_input"),
                        placeholder = { Text("Cari nasabah or transaksi...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = KoperasiPrimary) },
                        trailingIcon = {
                            if (dashboardSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { dashboardSearchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = {
                            // Instant search triggered
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("dashboard_search_button")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Cari", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cari", fontWeight = FontWeight.Bold)
                    }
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
                title = "Filter Tanggal Transaksi"
            )
        }

        // Quick Stats Cards Grid
        item {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ringkasan Keuangan & Anggota",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = KoperasiPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Nasabah Aktif",
                        value = "$countActiveNasabah Orang",
                        icon = Icons.Default.People,
                        cardColor = KoperasiPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToNasabah
                    )
                    StatCard(
                        title = "Total Simpanan",
                        value = CurrencyUtils.formatRupiah(totalSimpanan ?: 0.0),
                        icon = Icons.Default.Savings,
                        cardColor = KoperasiSecondary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToSimpanan
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Sisa Pinjaman",
                        value = CurrencyUtils.formatRupiah(totalSisaPinjaman ?: 0.0),
                        icon = Icons.Default.AccountBalanceWallet,
                        cardColor = KoperasiTertiary,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToPinjaman
                    )
                    StatCard(
                        title = "Cicilan Masuk",
                        value = CurrencyUtils.formatRupiah(totalCicilanTerkumpul ?: 0.0),
                        icon = Icons.Default.Payments,
                        cardColor = StatusActive,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToPinjaman
                    )
                }
            }
        }

        // Quick Action Shortcuts
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    text = "Aksi Cepat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = KoperasiPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    item {
                        QuickActionButton(
                            label = "+ Registrasi Nasabah",
                            icon = Icons.Default.PersonAdd,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = KoperasiPrimary,
                            onClick = onOpenAddNasabahDialog
                        )
                    }
                    item {
                        QuickActionButton(
                            label = "+ Simpanan Baru",
                            icon = Icons.Default.Savings,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = KoperasiSecondary,
                            onClick = onOpenAddSimpananDialog
                        )
                    }
                    item {
                        QuickActionButton(
                            label = "+ Pinjaman Baru",
                            icon = Icons.Default.Add,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = KoperasiTertiary,
                            onClick = onOpenAddPinjamanDialog
                        )
                    }
                }
            }
        }

        // Recent Activity Feed
        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Aktivitas Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = KoperasiPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (recentSimpanan.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada transaksi simpanan tercatat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
            }
        } else {
            items(recentSimpanan, key = { "simpanan_${it.id}" }) { simpanan ->
                val nasabah = nasabahMap[simpanan.nasabahId]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (simpanan.tipeTransaksi == "SETOR")
                                MaterialTheme.colorScheme.secondaryContainer
                            else
                                MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (simpanan.tipeTransaksi == "SETOR")
                                        Icons.Default.ArrowDownward
                                    else
                                        Icons.Default.ArrowUpward,
                                    contentDescription = simpanan.tipeTransaksi,
                                    tint = if (simpanan.tipeTransaksi == "SETOR")
                                        KoperasiSecondary
                                    else
                                        MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = nasabah?.nama ?: "Nasabah #${simpanan.nasabahId}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Simpanan ${simpanan.jenisSimpanan.lowercase().replaceFirstChar { it.uppercase() }} • ${simpanan.tanggal}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        Text(
                            text = "${if (simpanan.tipeTransaksi == "SETOR") "+" else "-"} ${CurrencyUtils.formatRupiah(simpanan.jumlah)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (simpanan.tipeTransaksi == "SETOR") KoperasiSecondary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    cardColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun QuickActionButton(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
