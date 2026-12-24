package com.vidro.gestorgastos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vidro.gestorgastos.data.VehicleEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiclesScreen(
    vehicles: List<VehicleEntity>,
    onAddVehicle: (name: String, type: String, consumption: Float) -> Unit,
    onUpdateVehicle: (VehicleEntity) -> Unit,
    onDeleteVehicle: (VehicleEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editingVehicle by remember { mutableStateOf<VehicleEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meus Veículos (Carro e Moto)") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingVehicle = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar Veículo")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(vehicles) { vehicle ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = vehicle.name, style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Tipo: ${vehicle.type}", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "Consumo médio: ${vehicle.averageConsumption} km/l", style = MaterialTheme.typography.bodyMedium)
                        }
                        Row {
                            IconButton(onClick = {
                                editingVehicle = vehicle
                                showDialog = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar")
                            }
                            IconButton(onClick = { onDeleteVehicle(vehicle) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Excluir")
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            VehicleDialog(
                initialVehicle = editingVehicle,
                onDismiss = { showDialog = false },
                onSave = { name, type, consumption ->
                    if (editingVehicle == null) {
                        onAddVehicle(name, type, consumption)
                    } else {
                        onUpdateVehicle(editingVehicle!!.copy(name = name, type = type, averageConsumption = consumption))
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun VehicleDialog(
    initialVehicle: VehicleEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Float) -> Unit
) {
    var name by remember { mutableStateOf(initialVehicle?.name ?: "") }
    var type by remember { mutableStateOf(initialVehicle?.type ?: "CARRO") }
    var consumptionStr by remember { mutableStateOf(initialVehicle?.averageConsumption?.toString() ?: "10.0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialVehicle == null) "Novo Veículo" else "Editar Veículo") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome (Ex: Meu Carro)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Tipo", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("CARRO", "MOTO").forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(if (t == "CARRO") "Carro" else "Moto") }
                        )
                    }
                }

                OutlinedTextField(
                    value = consumptionStr,
                    onValueChange = { consumptionStr = it },
                    label = { Text("Consumo Médio (km/l)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val c = consumptionStr.toFloatOrNull() ?: 10.0f
                    if (name.isNotBlank()) {
                        onSave(name, type, c)
                        onDismiss()
                    }
                }
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
