package com.example.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyUtils {
    fun formatRupiah(amount: Double): String {
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0
        return numberFormat.format(amount)
    }

    fun getCurrentDateFormatted(): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        return dateFormat.format(Date())
    }

    fun getCurrentTimestamp(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date())
    }

    fun parseDateToMillis(dateStr: String): Long? {
        if (dateStr.isBlank()) return null
        val formats = listOf(
            SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")),
            SimpleDateFormat("dd MMM yyyy", Locale.US),
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()),
            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
            SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        )
        for (format in formats) {
            try {
                val date = format.parse(dateStr.trim())
                if (date != null) return date.time
            } catch (_: Exception) {}
        }
        return null
    }

    fun isDateInRange(targetDateStr: String, startDateStr: String, endDateStr: String): Boolean {
        if (startDateStr.isBlank() && endDateStr.isBlank()) return true
        val targetMillis = parseDateToMillis(targetDateStr) ?: return true

        val startMillis = parseDateToMillis(startDateStr)
        val endMillis = parseDateToMillis(endDateStr)

        if (startMillis != null && targetMillis < startMillis) return false
        if (endMillis != null && targetMillis > (endMillis + 86399999L)) return false

        return true
    }
}
