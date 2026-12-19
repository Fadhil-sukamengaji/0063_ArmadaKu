package com.example.armadaku.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.armadaku.model.BusDto
import com.example.armadaku.ui.components.*
import com.example.armadaku.viewmodel.BusViewModel

@Composable
fun BusListScreen(
    busViewModel: BusViewModel,
    isAdmin: Boolean
) {
    val uiState by busViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingBus by remember { mutableStateOf<BusDto?>(null) }
    var deletingBus by remember { mutableStateOf<BusDto?>(null) }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            busViewModel.clearActionMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = {
                    editingBus = null
                    showFormDialog = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Bus")
                }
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
            Text("Daftar Armada Bus", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            AppSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { busViewModel.onSearchChange(it) },
                placeholder = "Cari plat nomor, karoseri, atau status..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.buses.isEmpty() -> LoadingView()
                uiState.errorMessage != null && uiState.buses.isEmpty() -> {
                    ErrorView(message = uiState.errorMessage!!, onRetry = { busViewModel.loadBuses() })
                }
                uiState.buses.isEmpty() -> EmptyStateView("Data armada bus belum tersedia.")
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.buses, key = { it.id }) { bus ->
                            BusItemCard(
                                bus = bus,
                                isAdmin = isAdmin,
                                onEdit = {
                                    editingBus = bus
                                    showFormDialog = true
                                },
                                onDelete = { deletingBus = bus }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        BusFormDialog(
            initialBus = editingBus,
            onDismiss = { showFormDialog = false },
            onSave = { plat, merk, kapasitas, status ->
                busViewModel.saveBus(
                    id = editingBus?.id,
                    nomorPlat = plat,
                    merkKaroseri = merk,
                    kapasitasStr = kapasitas,
                    statusBus = status
                ) {
                    showFormDialog = false
                }
            }
        )
    }

    deletingBus?.let { bus ->
        AlertDialog(
            onDismissRequest = { deletingBus = null },
            title = { Text("Hapus Armada Bus") },
            text = { Text("Yakin ingin menghapus bus ${bus.nomor_plat} (${bus.merk_karoseri})?") },
            confirmButton = {
                TextButton(onClick = {
                    busViewModel.deleteBus(bus.id)
                    deletingBus = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingBus = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun BusItemCard(
    bus: BusDto,
    isAdmin: Boolean,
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(bus.nomor_plat, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                StatusBadge(status = bus.status_bus)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(bus.merk_karoseri, style = MaterialTheme.typography.bodyMedium)
            Text(
                "Kapasitas: ${bus.kapasitas_kursi} Kursi",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isAdmin) {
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BusFormDialog(
    initialBus: BusDto?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var nomorPlat by remember { mutableStateOf(initialBus?.nomor_plat ?: "") }
    var merkKaroseri by remember { mutableStateOf(initialBus?.merk_karoseri ?: "") }
    var kapasitas by remember { mutableStateOf(initialBus?.kapasitas_kursi?.toString() ?: "") }
    var statusBus by remember { mutableStateOf(initialBus?.status_bus ?: "Tersedia") }
    val statusOptions = listOf("Tersedia", "Beroperasi", "Servis")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialBus == null) "Tambah Armada Bus" else "Edit Armada Bus") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nomorPlat,
                    onValueChange = { nomorPlat = it },
                    label = { Text("Nomor Plat (cth: AB 7106 YK)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = merkKaroseri,
                    onValueChange = { merkKaroseri = it },
                    label = { Text("Merk & Karoseri") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = kapasitas,
                    onValueChange = { kapasitas = it },
                    label = { Text("Kapasitas Kursi") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Status Operasional:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    statusOptions.forEach { option ->
                        FilterChip(
                            selected = statusBus == option,
                            onClick = { statusBus = option },
                            label = { Text(option) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(nomorPlat, merkKaroseri, kapasitas, statusBus) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}