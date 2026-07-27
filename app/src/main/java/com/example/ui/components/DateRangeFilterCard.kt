package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import com.example.ui.theme.KoperasiPrimary
import com.example.utils.CurrencyUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeFilterCard(
    startDate: String,
    endDate: String,
    onDateRangeChanged: (startDate: String, endDate: String) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Filter Rentang Tanggal"
) {
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val startPickerState = rememberDatePickerState()
    val endPickerState = rememberDatePickerState()

    val hasFilter = startDate.isNotBlank() || endDate.isNotBlank()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("date_range_filter_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = KoperasiPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = KoperasiPrimary
                    )
                }

                if (hasFilter) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = KoperasiPrimary.copy(alpha = 0.12f),
                        modifier = Modifier.clickable { onDateRangeChanged("", "") }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Default.RestartAlt,
                                contentDescription = "Reset",
                                tint = KoperasiPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Reset Filter",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = KoperasiPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Two Date Selectors: Tanggal Awal & Tanggal Akhir
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tanggal Awal (Start Date) Box
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showStartPicker = true }
                        .testTag("input_start_date"),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (startDate.isNotBlank()) KoperasiPrimary.copy(alpha = 0.08f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (startDate.isNotBlank()) KoperasiPrimary else Color.LightGray
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = if (startDate.isNotBlank()) KoperasiPrimary else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Dari Tanggal",
                                fontSize = 9.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = startDate.ifBlank { "Pilih Tanggal" },
                                fontSize = 12.sp,
                                fontWeight = if (startDate.isNotBlank()) FontWeight.Bold else FontWeight.Normal,
                                color = if (startDate.isNotBlank()) KoperasiPrimary else Color.DarkGray
                            )
                        }
                    }
                }

                Text(
                    text = "s/d",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )

                // Tanggal Akhir (End Date) Box
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showEndPicker = true }
                        .testTag("input_end_date"),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (endDate.isNotBlank()) KoperasiPrimary.copy(alpha = 0.08f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (endDate.isNotBlank()) KoperasiPrimary else Color.LightGray
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = if (endDate.isNotBlank()) KoperasiPrimary else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Sampai Tanggal",
                                fontSize = 9.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = endDate.ifBlank { "Pilih Tanggal" },
                                fontSize = 12.sp,
                                fontWeight = if (endDate.isNotBlank()) FontWeight.Bold else FontWeight.Normal,
                                color = if (endDate.isNotBlank()) KoperasiPrimary else Color.DarkGray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick Preset Date Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                item {
                    val isAll = startDate.isBlank() && endDate.isBlank()
                    FilterChip(
                        selected = isAll,
                        onClick = { onDateRangeChanged("", "") },
                        label = { Text("Semua", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KoperasiPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                item {
                    val todayStr = CurrencyUtils.getCurrentDateFormatted()
                    val isToday = startDate == todayStr && endDate == todayStr
                    FilterChip(
                        selected = isToday,
                        onClick = { onDateRangeChanged(todayStr, todayStr) },
                        label = { Text("Hari Ini", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KoperasiPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                item {
                    val is7Days = is7DaysSelected(startDate, endDate)
                    FilterChip(
                        selected = is7Days,
                        onClick = {
                            val (s, e) = get7DaysRange()
                            onDateRangeChanged(s, e)
                        },
                        label = { Text("7 Hari Terakhir", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KoperasiPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                item {
                    val isThisMonth = isCurrentMonthSelected(startDate, endDate)
                    FilterChip(
                        selected = isThisMonth,
                        onClick = {
                            val (s, e) = getCurrentMonthRange()
                            onDateRangeChanged(s, e)
                        },
                        label = { Text("Bulan Ini", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KoperasiPrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }
    }

    // Date Picker Dialog for Start Date
    if (showStartPicker) {
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    startPickerState.selectedDateMillis?.let { millis ->
                        val formatted = formatDateMillis(millis)
                        onDateRangeChanged(formatted, endDate)
                    }
                    showStartPicker = false
                }) {
                    Text("Pilih Tanggal Awal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = startPickerState)
        }
    }

    // Date Picker Dialog for End Date
    if (showEndPicker) {
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    endPickerState.selectedDateMillis?.let { millis ->
                        val formatted = formatDateMillis(millis)
                        onDateRangeChanged(startDate, formatted)
                    }
                    showEndPicker = false
                }) {
                    Text("Pilih Tanggal Akhir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = endPickerState)
        }
    }
}

private fun formatDateMillis(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    return sdf.format(Date(millis))
}

private fun get7DaysRange(): Pair<String, String> {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    val cal = Calendar.getInstance()
    val end = sdf.format(cal.time)
    cal.add(Calendar.DAY_OF_YEAR, -7)
    val start = sdf.format(cal.time)
    return Pair(start, end)
}

private fun getCurrentMonthRange(): Pair<String, String> {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_MONTH, 1)
    val start = sdf.format(cal.time)
    
    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
    val end = sdf.format(cal.time)
    return Pair(start, end)
}

private fun is7DaysSelected(s: String, e: String): Boolean {
    val (start7, end7) = get7DaysRange()
    return s == start7 && e == end7
}

private fun isCurrentMonthSelected(s: String, e: String): Boolean {
    val (startM, endM) = getCurrentMonthRange()
    return s == startM && e == endM
}
