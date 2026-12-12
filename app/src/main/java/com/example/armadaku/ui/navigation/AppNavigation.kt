package com.example.armadaku.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.armadaku.model.UserDto
import com.example.armadaku.ui.screens.AssignmentListScreen
import com.example.armadaku.ui.screens.BusListScreen
import com.example.armadaku.ui.screens.LoginScreen
import com.example.armadaku.ui.screens.RegisterScreen
import com.example.armadaku.viewmodel.AssignmentViewModel
import com.example.armadaku.viewmodel.AuthViewModel
import com.example.armadaku.viewmodel.BusViewModel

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
    onLogout: () -> Unit,
    busViewModel: BusViewModel = viewModel(),
    assignmentViewModel: AssignmentViewModel = viewModel()
) {
    val isAdmin = user.role == "ADMIN"
    var selectedTab by remember { mutableIntStateOf(if (isAdmin) 0 else 1) }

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
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.DirectionsBus, contentDescription = "Armada") },
                    label = { Text("Armada Bus") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = "Penugasan") },
                    label = { Text("Penugasan") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> BusListScreen(busViewModel = busViewModel, isAdmin = isAdmin)
                1 -> AssignmentListScreen(assignmentViewModel = assignmentViewModel, isAdmin = isAdmin)
            }
        }
    }
}