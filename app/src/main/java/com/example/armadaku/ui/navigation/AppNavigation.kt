package com.example.armadaku.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.armadaku.model.UserDto
import com.example.armadaku.ui.screens.*
import com.example.armadaku.viewmodel.*

private data class BottomNavTab(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AppNavigation(authViewModel: AuthViewModel = viewModel()) {
    val navController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsState()

    val startDestination = if (currentUser != null) "main" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("main") {
            currentUser?.let { user ->
                MainDashboardScreen(
                    user = user,
                    authViewModel = authViewModel,
                    onLogout = {
                        authViewModel.logout {
                            navController.navigate("login") {
                                popUpTo("main") { inclusive = true }
                            }
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainDashboardScreen(
    user: UserDto,
    authViewModel: AuthViewModel,
    onLogout: () -> Unit,
    busViewModel: BusViewModel = viewModel(),
    assignmentViewModel: AssignmentViewModel = viewModel(),
    maintenanceViewModel: MaintenanceViewModel = viewModel(),
    userViewModel: UserViewModel = viewModel(),
    notesViewModel: NotesViewModel = viewModel()
) {
    val isAdmin = user.role == "ADMIN"
    var showProfileDialog by remember { mutableStateOf(false) }

    val tabs = remember(isAdmin) {
        buildList {
            add(BottomNavTab("bus", "Armada", Icons.Default.DirectionsBus))
            add(BottomNavTab("assignment", "Tugas", Icons.Default.Assignment))
            add(BottomNavTab("maintenance", "Servis", Icons.Default.Build))
            if (isAdmin) {
                add(BottomNavTab("users", "Pengguna", Icons.Default.Group))
            }
            add(BottomNavTab("notes", "Catatan", Icons.Default.Description))
        }
    }

    var selectedTabId by remember { mutableStateOf(if (isAdmin) "bus" else "assignment") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ArmadaKu", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${user.nama_lengkap} (${user.role})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showProfileDialog = true }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil Pengguna")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTabId == tab.id,
                        onClick = { selectedTabId = tab.id },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTabId) {
                "bus" -> BusListScreen(busViewModel = busViewModel, isAdmin = isAdmin)
                "assignment" -> AssignmentListScreen(assignmentViewModel = assignmentViewModel, isAdmin = isAdmin)
                "maintenance" -> MaintenanceListScreen(maintenanceViewModel = maintenanceViewModel, isAdmin = isAdmin)
                "users" -> if (isAdmin) UserListScreen(userViewModel = userViewModel)
                "notes" -> NotesListScreen(notesViewModel = notesViewModel)
            }
        }
    }

    if (showProfileDialog) {
        var nama by remember { mutableStateOf(user.nama_lengkap) }
        var telepon by remember { mutableStateOf(user.no_telepon) }
        var statusMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("Profil Pengguna (${user.role})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = user.email,
                        onValueChange = {},
                        label = { Text("Email (Tidak dapat diubah)") },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = telepon,
                        onValueChange = { telepon = it },
                        label = { Text("No. Telepon") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    statusMsg?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    authViewModel.updateProfile(
                        namaBaru = nama,
                        noTeleponBaru = telepon,
                        onSuccess = {
                            showProfileDialog = false
                        },
                        onError = { err -> statusMsg = err }
                    )
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }
}