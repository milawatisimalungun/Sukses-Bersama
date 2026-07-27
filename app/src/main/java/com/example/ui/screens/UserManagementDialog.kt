package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.NasabahEntity
import com.example.data.model.UserAccount
import com.example.data.model.UserEntity
import com.example.data.model.UserRole
import com.example.data.model.toUserAccount
import com.example.ui.theme.KoperasiBackground
import com.example.ui.theme.KoperasiBorder
import com.example.ui.theme.KoperasiPrimary
import com.example.ui.theme.KoperasiSecondary
import com.example.ui.theme.StatusActive
import com.example.ui.viewmodel.KoperasiViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementDialog(
    viewModel: KoperasiViewModel,
    onDismiss: () -> Unit
) {
    val databaseUsers by viewModel.allDatabaseUsers.collectAsStateWithLifecycle()
    val allNasabah by viewModel.allNasabah.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isOnlineCloudConnected by viewModel.isOnlineCloudConnected.collectAsStateWithLifecycle()
    val lastSyncTime by viewModel.lastSyncTime.collectAsStateWithLifecycle()
    val isSyncingNow by viewModel.isSyncingNow.collectAsStateWithLifecycle()

    var showAddUserDialog by remember { mutableStateOf(false) }
    var userToEdit by remember { mutableStateOf<UserEntity?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = KoperasiPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Kelola User & Database Online",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Satu Database Admin Pusat Cloud",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp)
            ) {
                // Online Database Connection Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOnlineCloudConnected) KoperasiPrimary.copy(alpha = 0.08f)
                        else Color.Red.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isOnlineCloudConnected) Icons.Default.CloudDone else Icons.Default.Cloud,
                                    contentDescription = null,
                                    tint = if (isOnlineCloudConnected) KoperasiPrimary else Color.Red,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isOnlineCloudConnected) "ONLINE - Server Central Active" else "OFFLINE Mode",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isOnlineCloudConnected) KoperasiPrimary else Color.Red
                                )
                            }

                            Button(
                                onClick = { viewModel.triggerCloudSync() },
                                enabled = !isSyncingNow,
                                colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                if (isSyncingNow) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.CloudSync,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Sync Database", fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Terakhir disinkronkan: $lastSyncTime",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Server Endpoint: https://cloud-db.koperasi-suksesbersama.id/v1/sync",
                            fontSize = 10.sp,
                            color = KoperasiPrimary.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Actions Bar: Add User button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Daftar User Online (${databaseUsers.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Button(
                        onClick = { showAddUserDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = KoperasiSecondary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ User Baru", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // User List
                val displayUsers = if (databaseUsers.isEmpty()) {
                    viewModel.demoUsers.map {
                        UserEntity(
                            id = it.id,
                            username = it.username,
                            passwordHash = it.passwordHash,
                            nama = it.nama,
                            role = it.role,
                            nasabahId = it.nasabahId
                        )
                    }
                } else databaseUsers

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(displayUsers) { userItem ->
                        val isCurrentActive = currentUser?.username == userItem.username

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrentActive) StatusActive.copy(alpha = 0.12f)
                                else Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isCurrentActive) StatusActive else KoperasiBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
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
                                        color = when (userItem.role) {
                                            UserRole.ADMIN -> KoperasiPrimary.copy(alpha = 0.15f)
                                            UserRole.KASIR -> KoperasiSecondary.copy(alpha = 0.15f)
                                            UserRole.ANGGOTA -> StatusActive.copy(alpha = 0.15f)
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = when (userItem.role) {
                                                    UserRole.ADMIN -> Icons.Default.Security
                                                    UserRole.KASIR -> Icons.Default.Key
                                                    UserRole.ANGGOTA -> Icons.Default.Person
                                                },
                                                contentDescription = null,
                                                tint = when (userItem.role) {
                                                    UserRole.ADMIN -> KoperasiPrimary
                                                    UserRole.KASIR -> KoperasiSecondary
                                                    UserRole.ANGGOTA -> StatusActive
                                                },
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = userItem.nama,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            if (isCurrentActive) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = StatusActive
                                                ) {
                                                    Text(
                                                        "AKTIFF",
                                                        color = Color.White,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = "Username: @${userItem.username} • ${userItem.role.label}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )

                                        if (userItem.nasabahId != null) {
                                            val nas = allNasabah.find { it.id == userItem.nasabahId }
                                            if (nas != null) {
                                                Text(
                                                    text = "Linked Nasabah: ${nas.nama} (${nas.nik})",
                                                    fontSize = 10.sp,
                                                    color = KoperasiPrimary
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Switch account button
                                    if (!isCurrentActive) {
                                        IconButton(
                                            onClick = {
                                                viewModel.switchUser(userItem.toUserAccount())
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.SwapHoriz,
                                                contentDescription = "Switch User",
                                                tint = KoperasiPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    // Delete User button
                                    if (userItem.username != "admin") {
                                        IconButton(
                                            onClick = { viewModel.deleteUser(userItem) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Hapus User",
                                                tint = Color.Red.copy(alpha = 0.7f),
                                                modifier = Modifier.size(18.dp)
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
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary)
            ) {
                Text("Selesai")
            }
        }
    )

    // Modal to add new User
    if (showAddUserDialog) {
        AddUserModal(
            allNasabah = allNasabah,
            onDismiss = { showAddUserDialog = false },
            onSave = { newEntity ->
                viewModel.registerUser(newEntity)
                showAddUserDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddUserModal(
    allNasabah: List<NasabahEntity>,
    onDismiss: () -> Unit,
    onSave: (UserEntity) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.KASIR) }
    var selectedNasabah by remember { mutableStateOf<NasabahEntity?>(null) }

    var roleExpanded by remember { mutableStateOf(false) }
    var nasabahExpanded by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Tambah User Online Baru", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (errorText != null) {
                    Text(errorText!!, color = Color.Red, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Lengkap User") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Dropdown Role
                ExposedDropdownMenuBox(
                    expanded = roleExpanded,
                    onExpandedChange = { roleExpanded = !roleExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedRole.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Role Access Level") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = roleExpanded,
                        onDismissRequest = { roleExpanded = false }
                    ) {
                        UserRole.entries.forEach { roleItem ->
                            DropdownMenuItem(
                                text = { Text(roleItem.label) },
                                onClick = {
                                    selectedRole = roleItem
                                    roleExpanded = false
                                }
                            )
                        }
                    }
                }

                // If Role is ANGGOTA, choose Linked Nasabah
                if (selectedRole == UserRole.ANGGOTA) {
                    ExposedDropdownMenuBox(
                        expanded = nasabahExpanded,
                        onExpandedChange = { nasabahExpanded = !nasabahExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedNasabah?.let { "${it.nama} (${it.nik})" } ?: "Pilih Profil Nasabah",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Link ke Nasabah") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = nasabahExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = nasabahExpanded,
                            onDismissRequest = { nasabahExpanded = false }
                        ) {
                            allNasabah.forEach { nas ->
                                DropdownMenuItem(
                                    text = { Text("${nas.nama} - ${nas.nik}") },
                                    onClick = {
                                        selectedNasabah = nas
                                        if (nama.isBlank()) nama = nas.nama
                                        nasabahExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (username.isBlank() || password.isBlank() || nama.isBlank()) {
                        errorText = "Mohon lengkapi seluruh kolom!"
                        return@Button
                    }
                    val userEntity = UserEntity(
                        username = username.trim(),
                        passwordHash = password.trim(),
                        nama = nama.trim(),
                        role = selectedRole,
                        nasabahId = selectedNasabah?.id
                    )
                    onSave(userEntity)
                },
                colors = ButtonDefaults.buttonColors(containerColor = KoperasiPrimary)
            ) {
                Text("Simpan User")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
