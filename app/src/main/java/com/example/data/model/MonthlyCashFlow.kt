package com.example.data.model

data class MonthlyCashFlow(
    val monthYear: String, // e.g. "2026-07" or "Juli 2026"
    val simpananMasuk: Double,
    val simpananKeluar: Double,
    val pinjamanCair: Double,
    val cicilanMasuk: Double
) {
    val totalKasMasuk: Double
        get() = simpananMasuk + cicilanMasuk

    val totalKasKeluar: Double
        get() = simpananKeluar + pinjamanCair

    val netCashFlow: Double
        get() = totalKasMasuk - totalKasKeluar
}
