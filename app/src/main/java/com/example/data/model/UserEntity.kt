package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val passwordHash: String,
    val nama: String,
    val role: UserRole,
    val nasabahId: Long? = null,
    val isOnline: Boolean = true,
    val lastLoginTime: String = "2026-07-27 08:00"
)

fun UserEntity.toUserAccount(): UserAccount {
    return UserAccount(
        id = id,
        username = username,
        passwordHash = passwordHash,
        nama = nama,
        role = role,
        nasabahId = nasabahId
    )
}
