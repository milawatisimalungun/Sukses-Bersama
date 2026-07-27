package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.UserRole
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LaporanScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NasabahScreen
import com.example.ui.screens.PinjamanScreen
import com.example.ui.screens.SimpananScreen
import com.example.ui.theme.KoperasiPrimary
import com.example.ui.theme.StatusActive
import com.example.ui.viewmodel.KoperasiViewModel

import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Group
import com.example.ui.screens.UserManagementDialog

enum class KoperasiNavDestination(
    val title: String,
    val icon: ImageVector,
    val testTag: String
) {
    DASHBOARD("Dashboard", Icons.Default.Dashboard, "nav_dashboard"),
    NASABAH("Nasabah", Icons.Default.People, "nav_nasabah"),
    PINJAMAN("Pinjaman", Icons.Default.AccountBalanceWallet, "nav_pinjaman"),
    SIMPANAN("Simpanan", Icons.Default.Savings, "nav_simpanan"),
    LAPORAN("Laporan", Icons.Default.Assessment, "nav_laporan")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: KoperasiViewModel) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isOnlineCloudConnected by viewModel.isOnlineCloudConnected.collectAsStateWithLifecycle()

    // If not logged in, display Login Screen
    if (currentUser == null) {
        LoginScreen(viewModel = viewModel)
        return
    }

    val user = currentUser!!
    var currentTab by remember { mutableStateOf(KoperasiNavDestination.DASHBOARD) }

    var showUserManagementDialog by remember { mutableStateOf(false) }
    var triggerAddNasabahDialog by remember { mutableStateOf(false) }
    var triggerAddPinjamanDialog by remember { mutableStateOf(false) }
    var triggerAddSimpananDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sukses_bersama_logo_1785138489486),
                                contentDescription = "Logo App",
                                modifier = Modifier.padding(2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "SUKSES BERSAMA",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isOnlineCloudConnected) StatusActive else Color.Gray
                                ) {
                                    Text(
                                        text = if (isOnlineCloudConnected) "ONLINE" else "OFFLINE",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${user.nama} (${user.role.label})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                actions = {
                    // Kelola User & Online Database Button
                    IconButton(
                        onClick = { showUserManagementDialog = true },
                        modifier = Modifier.testTag("btn_user_management")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = "Kelola User Online",
                            tint = Color.White
                        )
                    }

                    // User Badge & Logout Button
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.padding(end = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(user.role.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }

                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = KoperasiPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = KoperasiPrimary
            ) {
                KoperasiNavDestination.entries.forEach { destination ->
                    val selected = currentTab == destination
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = destination },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.title
                            )
                        },
                        label = { Text(destination.title, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KoperasiPrimary,
                            selectedTextColor = KoperasiPrimary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag(destination.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                KoperasiNavDestination.DASHBOARD -> {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToNasabah = { currentTab = KoperasiNavDestination.NASABAH },
                        onNavigateToPinjaman = { currentTab = KoperasiNavDestination.PINJAMAN },
                        onNavigateToSimpanan = { currentTab = KoperasiNavDestination.SIMPANAN },
                        onOpenAddNasabahDialog = {
                            currentTab = KoperasiNavDestination.NASABAH
                            triggerAddNasabahDialog = true
                        },
                        onOpenAddPinjamanDialog = {
                            currentTab = KoperasiNavDestination.PINJAMAN
                            triggerAddPinjamanDialog = true
                        },
                        onOpenAddSimpananDialog = {
                            currentTab = KoperasiNavDestination.SIMPANAN
                            triggerAddSimpananDialog = true
                        }
                    )
                }

                KoperasiNavDestination.NASABAH -> {
                    NasabahScreen(
                        viewModel = viewModel,
                        showAddDialogInitially = triggerAddNasabahDialog,
                        onDialogHandled = { triggerAddNasabahDialog = false }
                    )
                }

                KoperasiNavDestination.PINJAMAN -> {
                    PinjamanScreen(
                        viewModel = viewModel,
                        showAddDialogInitially = triggerAddPinjamanDialog,
                        onDialogHandled = { triggerAddPinjamanDialog = false }
                    )
                }

                KoperasiNavDestination.SIMPANAN -> {
                    SimpananScreen(
                        viewModel = viewModel,
                        showAddDialogInitially = triggerAddSimpananDialog,
                        onDialogHandled = { triggerAddSimpananDialog = false }
                    )
                }

                KoperasiNavDestination.LAPORAN -> {
                    LaporanScreen(viewModel = viewModel)
                }
            }
        }

        if (showUserManagementDialog) {
            UserManagementDialog(
                viewModel = viewModel,
                onDismiss = { showUserManagementDialog = false }
            )
        }
    }
}

