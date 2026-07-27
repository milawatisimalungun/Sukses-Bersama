package com.example.data.model

enum class UserRole(val label: String) {
    ADMIN("Admin Koperasi"),
    KASIR("Kasir / Bendahara"),
    ANGGOTA("Anggota / Nasabah")
}

data class UserAccount(
    val id: Long,
    val username: String,
    val passwordHash: String,
    val nama: String,
    val role: UserRole,
    val nasabahId: Long? = null
)
