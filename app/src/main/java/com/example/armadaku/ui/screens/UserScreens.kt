package com.example.armadaku.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.armadaku.model.UserDto
import com.example.armadaku.ui.components.*
import com.example.armadaku.viewmodel.UserViewModel

@Composable
fun UserListScreen(userViewModel: UserViewModel) {
    val uiState by userViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserDto?>(null) }
    var deletingUser by remember { mutableStateOf<UserDto?>(null) }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            userViewModel.clearActionMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingUser = null
                showFormDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pengguna")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("Manajemen Pengguna", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            AppSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { userViewModel.onSearchChange(it) },
                placeholder = "Cari nama, email, atau peran..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.users.isEmpty() -> LoadingView()
                uiState.errorMessage != null && uiState.users.isEmpty() -> {
                    ErrorView(message = uiState.errorMessage!!, onRetry = { userViewModel.loadUsers() })
                }
                uiState.users.isEmpty() -> EmptyStateView("Belum ada data pengguna.")
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.users, key = { it.id }) { user ->
                            UserItemCard(
                                user = user,
                                onEdit = {
                                    editingUser = user
                                    showFormDialog = true
                                },
                                onDelete = { deletingUser = user }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        UserFormDialog(
            initialUser = editingUser,
            onDismiss = { showFormDialog = false },
            onSave = { nama, email, telepon, role, password ->
                userViewModel.saveUser(
                    id = editingUser?.id,
                    nama = nama,
                    email = email,
                    noTelepon = telepon,
                    role = role,
                    password = password
                ) {
                    showFormDialog = false
                }
            }
        )
    }

    deletingUser?.let { user ->
        AlertDialog(
            onDismissRequest = { deletingUser = null },
            title = { Text("Hapus Pengguna") },
            text = { Text("Yakin ingin menghapus akun ${user.nama_lengkap} (${user.email})?") },
            confirmButton = {
                TextButton(onClick = {
                    userViewModel.deleteUser(user.id)
                    deletingUser = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingUser = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun UserItemCard(
    user: UserDto,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(user.nama_lengkap, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                StatusBadge(status = user.role)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(user.email, style = MaterialTheme.typography.bodyMedium)
            Text(
                "No. Telepon: ${user.no_telepon}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ubah")
                }
                TextButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun UserFormDialog(
    initialUser: UserDto?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var nama by remember { mutableStateOf(initialUser?.nama_lengkap ?: "") }
    var email by remember { mutableStateOf(initialUser?.email ?: "") }
    var telepon by remember { mutableStateOf(initialUser?.no_telepon ?: "") }
    var role by remember { mutableStateOf(initialUser?.role ?: "DRIVER") }
    var password by remember { mutableStateOf("") }
    val roleOptions = listOf("DRIVER", "ADMIN")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialUser == null) "Tambah Pengguna" else "Edit Pengguna") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telepon,
                    onValueChange = { telepon = it },
                    label = { Text("No. Telepon") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (initialUser == null) {
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (min. 8 karakter)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text("Peran Akun:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    roleOptions.forEach { opt ->
                        FilterChip(
                            selected = role == opt,
                            onClick = { role = opt },
                            label = { Text(opt) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nama, email, telepon, role, password) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}