package com.example.armadaku.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.armadaku.model.AssignmentDto
import com.example.armadaku.model.BusDto
import com.example.armadaku.model.UserDto
import com.example.armadaku.ui.components.*
import com.example.armadaku.viewmodel.AssignmentViewModel

@Composable
fun AssignmentListScreen(
    assignmentViewModel: AssignmentViewModel,
    isAdmin: Boolean
) {
    val uiState by assignmentViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showFormDialog by remember { mutableStateOf(false) }
    var editingAssignment by remember { mutableStateOf<AssignmentDto?>(null) }
    var deletingAssignment by remember { mutableStateOf<AssignmentDto?>(null) }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            assignmentViewModel.clearActionMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0.dp),
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = {
                    editingAssignment = null
                    assignmentViewModel.loadFormOptions()
                    showFormDialog = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Buat Penugasan")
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
            Text(
                text = if (isAdmin) "Manajemen Penugasan" else "Tugas Perjalanan Saya",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            AppSearchBar(
                query = uiState.searchQuery,
                onQueryChange = { assignmentViewModel.onSearchChange(it) },
                placeholder = "Cari rute, plat bus, pengemudi, atau status..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.assignments.isEmpty() -> LoadingView()
                uiState.errorMessage != null && uiState.assignments.isEmpty() -> {
                    ErrorView(message = uiState.errorMessage!!, onRetry = { assignmentViewModel.loadAssignments() })
                }
                uiState.assignments.isEmpty() -> EmptyStateView("Belum ada data penugasan perjalanan.")
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(uiState.assignments, key = { it.id }) { asg ->
                            AssignmentItemCard(
                                assignment = asg,
                                isAdmin = isAdmin,
                                onEdit = {
                                    editingAssignment = asg
                                    assignmentViewModel.loadFormOptions()
                                    showFormDialog = true
                                },
                                onDelete = { deletingAssignment = asg },
                                onDriverUpdateStatus = { newStatus ->
                                    assignmentViewModel.updateStatusDriver(asg.id, newStatus)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        AssignmentFormDialog(
            initialAssignment = editingAssignment,
            buses = uiState.availableBuses,
            drivers = uiState.drivers,
            onDismiss = { showFormDialog = false },
            onSave = { busId, driverId, asal, tujuan, tanggal, catatan, status ->
                assignmentViewModel.saveAssignment(
                    id = editingAssignment?.id,
                    busId = busId,
                    driverId = driverId,
                    ruteAsal = asal,
                    ruteTujuan = tujuan,
                    tanggalBerangkat = tanggal,
                    catatanTugas = catatan,
                    statusTugas = status
                ) {
                    showFormDialog = false
                }
            }
        )
    }

    deletingAssignment?.let { asg ->
        AlertDialog(
            onDismissRequest = { deletingAssignment = null },
            title = { Text("Hapus Penugasan") },
            text = { Text("Hapus jadwal rute ${asg.rute_asal} → ${asg.rute_tujuan}?") },
            confirmButton = {
                TextButton(onClick = {
                    assignmentViewModel.deleteAssignment(asg.id)
                    deletingAssignment = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingAssignment = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun AssignmentItemCard(
    assignment: AssignmentDto,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDriverUpdateStatus: (String) -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${assignment.rute_asal} → ${assignment.rute_tujuan}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(status = assignment.status_tugas)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Bus: ${assignment.nomor_plat ?: "-"} (${assignment.merk_karoseri ?: "-"})",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Pengemudi: ${assignment.nama_driver ?: "-"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Berangkat: ${assignment.tanggal_berangkat.take(10)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!assignment.catatan_tugas.isNullOrBlank()) {
                Text(
                    text = "Catatan: ${assignment.catatan_tugas}",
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
            } else {
                // Tombol aksi cepat khusus DRIVER
                when (assignment.status_tugas) {
                    "Terjadwal" -> {
                        Button(
                            onClick = { onDriverUpdateStatus("Berjalan") },
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mulai Perjalanan")
                        }
                    }
                    "Berjalan" -> {
                        Button(
                            onClick = { onDriverUpdateStatus("Selesai") },
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Selesaikan Tugas")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignmentFormDialog(
    initialAssignment: AssignmentDto?,
    buses: List<BusDto>,
    drivers: List<UserDto>,
    onDismiss: () -> Unit,
    onSave: (Int, Int, String, String, String, String, String) -> Unit
) {
    var selectedBusId by remember { mutableStateOf(initialAssignment?.bus_id ?: (buses.firstOrNull()?.id ?: 0)) }
    var selectedDriverId by remember { mutableStateOf(initialAssignment?.driver_id ?: (drivers.firstOrNull()?.id ?: 0)) }
    var ruteAsal by remember { mutableStateOf(initialAssignment?.rute_asal ?: "") }
    var ruteTujuan by remember { mutableStateOf(initialAssignment?.rute_tujuan ?: "") }
    var tanggal by remember { mutableStateOf(initialAssignment?.tanggal_berangkat?.take(10) ?: "2026-12-15") }
    var catatan by remember { mutableStateOf(initialAssignment?.catatan_tugas ?: "") }
    var statusTugas by remember { mutableStateOf(initialAssignment?.status_tugas ?: "Terjadwal") }

    var busExpanded by remember { mutableStateOf(false) }
    var driverExpanded by remember { mutableStateOf(false) }
    val statusOptions = listOf("Terjadwal", "Berjalan", "Selesai", "Dibatalkan")

    LaunchedEffect(buses, drivers) {
        if (selectedBusId == 0 && buses.isNotEmpty()) selectedBusId = buses.first().id
        if (selectedDriverId == 0 && drivers.isNotEmpty()) selectedDriverId = drivers.first().id
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialAssignment == null) "Buat Penugasan Baru" else "Edit Penugasan") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Dropdown Pilih Bus
                ExposedDropdownMenuBox(expanded = busExpanded, onExpandedChange = { busExpanded = !busExpanded }) {
                    val selectedBusLabel = buses.find { it.id == selectedBusId }?.let { "${it.nomor_plat} - ${it.merk_karoseri}" }
                        ?: "Pilih Armada Bus"
                    OutlinedTextField(
                        value = selectedBusLabel,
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

                // Dropdown Pilih Pengemudi
                ExposedDropdownMenuBox(expanded = driverExpanded, onExpandedChange = { driverExpanded = !driverExpanded }) {
                    val selectedDriverLabel = drivers.find { it.id == selectedDriverId }?.nama_lengkap ?: "Pilih Pengemudi"
                    OutlinedTextField(
                        value = selectedDriverLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pengemudi (Driver)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = driverExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = driverExpanded, onDismissRequest = { driverExpanded = false }) {
                        drivers.forEach { driver ->
                            DropdownMenuItem(
                                text = { Text(driver.nama_lengkap) },
                                onClick = {
                                    selectedDriverId = driver.id
                                    driverExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = ruteAsal,
                    onValueChange = { ruteAsal = it },
                    label = { Text("Kota Asal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ruteTujuan,
                    onValueChange = { ruteTujuan = it },
                    label = { Text("Kota Tujuan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tanggal,
                    onValueChange = { tanggal = it },
                    label = { Text("Tanggal Berangkat (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan Tugas (Opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (initialAssignment != null) {
                    Text("Status Tugas:", style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        statusOptions.forEach { opt ->
                            FilterChip(
                                selected = statusTugas == opt,
                                onClick = { statusTugas = opt },
                                label = { Text(opt) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedBusId, selectedDriverId, ruteAsal, ruteTujuan, tanggal, catatan, statusTugas) }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}