package com.vidro.gestorgastos.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vidro.gestorgastos.data.RefuelEntity
import com.vidro.gestorgastos.data.VehicleEntity
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vehicles: List<VehicleEntity>,
    refuels: List<RefuelEntity>,
    monthlyBudget: Double,
    getDefaultPrice: (String) -> Double,
    onAddRefuelClick: () -> Unit,
    onSetBudgetClick: () -> Unit
) {
    val totalSpent = refuels.sumOf { it.totalCost }
    val remaining = monthlyBudget - totalSpent
    val progress = if (monthlyBudget > 0) (totalSpent / monthlyBudget).toFloat().coerceIn(0f, 1f) else 0f

    val vehicleMap = vehicles.associateBy { it.id }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestor de Combustível") },
                actions = {
                    IconButton(onClick = onSetBudgetClick) {
                        Icon(Icons.Default.Settings, contentDescription = "Definir Orçamento")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddRefuelClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Abastecer") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Orçamento do Mês", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = onSetBudgetClick) {
                                Text("Alterar")
                            }
                        }

                        Text(
                            text = "R$ ${String.format(Locale.US, "%.2f", totalSpent)} / R$ ${String.format(Locale.US, "%.2f", monthlyBudget)}",
                            style = MaterialTheme.typography.headlineMedium
                        )

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                        )

                        Text(
                            text = if (remaining >= 0) "Restante: R$ ${String.format(Locale.US, "%.2f", remaining)}"
                                   else "Orçamento estourado em R$ ${String.format(Locale.US, "%.2f", -remaining)}!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (remaining >= 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            item {
                Text("Resumo por Veículo", style = MaterialTheme.typography.titleLarge)
            }

            items(vehicles) { vehicle ->
                val vehicleRefuels = refuels.filter { it.vehicleId == vehicle.id }
                val vehicleSpent = vehicleRefuels.sumOf { it.totalCost }
                val vehicleLiters = vehicleRefuels.sumOf { it.liters }
                val estimatedRange = vehicleLiters * vehicle.averageConsumption

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = vehicle.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = vehicle.type, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(text = "Gasto no mês: R$ ${String.format(Locale.US, "%.2f", vehicleSpent)}")
                        Text(text = "Combustível abastecido: ${String.format(Locale.US, "%.2f", vehicleLiters)} L")
                        Text(text = "Média cadastrada: ${vehicle.averageConsumption} km/l")
                        Text(text = "Autonomia estimada: ~${String.format(Locale.US, "%.1f", estimatedRange)} km", color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            item {
                Text("Últimos Abastecimentos", style = MaterialTheme.typography.titleLarge)
            }

            if (refuels.isEmpty()) {
                item {
                    Text("Nenhum abastecimento recente.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(refuels.take(5)) { refuel ->
                    val vehicle = vehicleMap[refuel.vehicleId]
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = vehicle?.name ?: "Veículo", style = MaterialTheme.typography.bodyMedium)
                                Text(text = "${refuel.fuelType} • ${refuel.liters} L", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(text = "R$ ${refuel.totalCost}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
