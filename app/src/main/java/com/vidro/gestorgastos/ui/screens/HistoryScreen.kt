package com.vidro.gestorgastos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vidro.gestorgastos.data.RefuelEntity
import com.vidro.gestorgastos.data.VehicleEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    refuels: List<RefuelEntity>,
    vehicles: List<VehicleEntity>,
    getDefaultPrice: (String) -> Double,
    onUpdateRefuel: (RefuelEntity) -> Unit,
    onDeleteRefuel: (RefuelEntity) -> Unit
) {
    var editingRefuel by remember { mutableStateOf<RefuelEntity?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }

    val vehicleMap = vehicles.associateBy { it.id }
    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Histórico de Abastecimentos") })
        }
    ) { padding ->
        if (refuels.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Nenhum abastecimento registrado ainda.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(refuels) { refuel ->
                    val vehicle = vehicleMap[refuel.vehicleId]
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
                                Text(
                                    text = vehicle?.name ?: "Veículo desconhecido",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${refuel.fuelType} • ${refuel.liters} L • R$ ${refuel.totalCost}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Preço/L: R$ ${refuel.pricePerLiter} | ${dateFormat.format(Date(refuel.date))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (refuel.photoUri != null) {
                                    Text(
                                        text = "📎 Comprovante anexado",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = {
                                    editingRefuel = refuel
                                    showEditDialog = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = { onDeleteRefuel(refuel) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Excluir")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showEditDialog && editingRefuel != null) {
            RefuelDialog(
                vehicles = vehicles,
                initialRefuel = editingRefuel,
                getDefaultPrice = getDefaultPrice,
                onDismiss = { showEditDialog = false },
                onSave = { vehicleId, liters, totalCost, pricePerLiter, fuelType, odometer, isFullTank, photoUri ->
                    onUpdateRefuel(
                        editingRefuel!!.copy(
                            vehicleId = vehicleId,
                            liters = liters,
                            totalCost = totalCost,
                            pricePerLiter = pricePerLiter,
                            fuelType = fuelType,
                            odometer = odometer,
                            isFullTank = isFullTank,
                            photoUri = photoUri
                        )
                    )
                    showEditDialog = false
                }
            )
        }
    }
}
