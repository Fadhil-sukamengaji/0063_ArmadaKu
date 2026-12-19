package com.example.armadaku.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.armadaku.model.BusDto
import com.example.armadaku.model.MaintenanceDto
import com.example.armadaku.ui.components.*
import com.example.armadaku.viewmodel.MaintenanceViewModel

@Composable
fun MaintenanceListScreen(
    maintenanceViewModel: MaintenanceViewModel,
    isAdmin: Boolean
) {
    val uiState by maintenanceViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MaintenanceDto?>(null) }
    var deletingItem by remember { mutableStateOf<MaintenanceDto?>(null) }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            maintenanceViewModel.clearActionMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = {
                    editingItem = null
                    maintenanceViewModel.loadBuses()
                    showFormDialog = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Servis")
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
            Text("Riwayat Perawatan Bus", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            AppSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { maintenanceViewModel.onSearchChange(it) },
                placeholder = "Cari plat bus, jenis perawatan, atau status..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.maintenances.isEmpty() -> LoadingView()
                uiState.errorMessage != null && uiState.maintenances.isEmpty() -> {
                    ErrorView(message = uiState.errorMessage!!, onRetry = { maintenanceViewModel.loadMaintenances() })
                }
                uiState.maintenances.isEmpty() -> EmptyStateView("Belum ada data riwayat perawatan.")
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.maintenances, key = { it.id }) { mnt ->
                            MaintenanceItemCard(
                                item = mnt,
                                isAdmin = isAdmin,
                                onEdit = {
                                    editingItem = mnt
                                    maintenanceViewModel.loadBuses()
                                    showFormDialog = true
                                },
                                onDelete = { deletingItem = mnt }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        MaintenanceFormDialog(
            initialItem = editingItem,
            buses = uiState.buses,
            onDismiss = { showFormDialog = false },
            onSave = { busId, tanggal, jenis, keterangan, odometer, status ->
                maintenanceViewModel.saveMaintenance(
                    id = editingItem?.id,
                    busId = busId,
                    tanggalServis = tanggal,
                    jenisPerawatan = jenis,
                    keteranganTeknis = keterangan,
                    odometerStr = odometer,
                    statusServis = status
                ) {
                    showFormDialog = false
                }
            }
        )
    }

    deletingItem?.let { mnt ->
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            title = { Text("Hapus Riwayat Perawatan") },
            text = { Text("Yakin ingin menghapus catatan servis '${mnt.jenis_perawatan}' untuk bus ${mnt.nomor_plat ?: ""}?") },
            confirmButton = {
                TextButton(onClick = {
                    maintenanceViewModel.deleteMaintenance(mnt.id)
                    deletingItem = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingItem = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun MaintenanceItemCard(
    item: MaintenanceDto,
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
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(item.jenis_perawatan, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(status = item.status_servis)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text("Bus: ${item.nomor_plat ?: "-"} (${item.merk_karoseri ?: "-"})", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Tanggal: ${item.tanggal_servis.take(10)}  •  Odometer: ${item.odometer_km} km",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!item.keterangan_teknis.isNullOrBlank()) {
                Text(
                    "Keterangan: ${item.keterangan_teknis}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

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
private fun MaintenanceFormDialog(
    initialItem: MaintenanceDto?,
    buses: List<BusDto>,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, String, String) -> Unit
) {
    var selectedBusId by remember { mutableStateOf(initialItem?.bus_id ?: (buses.firstOrNull()?.id ?: 0)) }
    var tanggal by remember { mutableStateOf(initialItem?.tanggal_servis?.take(10) ?: "2026-12-19") }
    var jenis by remember { mutableStateOf(initialItem?.jenis_perawatan ?: "") }
    var keterangan by remember { mutableStateOf(initialItem?.keterangan_teknis ?: "") }
    var odometer by remember { mutableStateOf(initialItem?.odometer_km?.toString() ?: "") }
    var status by remember { mutableStateOf(initialItem?.status_servis ?: "Dijadwalkan") }

    var busExpanded by remember { mutableStateOf(false) }
    val statusOptions = listOf("Dijadwalkan", "Proses", "Selesai")

    LaunchedEffect(buses) {
        if (selectedBusId == 0 && buses.isNotEmpty()) selectedBusId = buses.first().id
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialItem == null) "Tambah Riwayat Servis" else "Edit Riwayat Servis") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(expanded = busExpanded, onExpandedChange = { busExpanded = !busExpanded }) {
                    val label = buses.find { it.id == selectedBusId }?.let { "${it.nomor_plat} - ${it.merk_karoseri}" } ?: "Pilih Armada Bus"
                    OutlinedTextField(
                        value = label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Armada Bus") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = busExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = busExpanded, onDismissRequest = { busExpanded = false }) {
                        buses.forEach { bus ->
                            DropdownMenuItem(
                                text = { Text("${bus.nomor_plat} (${bus.status_bus})") },
                                onClick = {
                                    selectedBusId = bus.id
                                    busExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal Servis (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it },
                    label = { Text("Jenis Perawatan (cth: Ganti Oli)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = odometer,
                    onValueChange = { odometer = it },
                    label = { Text("Odometer (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { keterangan = it },
                    label = { Text("Keterangan Teknis (Opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Status Servis:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    statusOptions.forEach { opt ->
                        FilterChip(
                            selected = status == opt,
                            onClick = { status = opt },
                            label = { Text(opt) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedBusId, tanggal, jenis, keterangan, odometer, status) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}