package com.vidro.gestorgastos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.vidro.gestorgastos.ui.screens.*
import com.vidro.gestorgastos.ui.theme.GestorGastosTheme
import com.vidro.gestorgastos.ui.viewmodel.FuelViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: FuelViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GestorGastosTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var selectedTab by remember { mutableIntStateOf(0) }
                    var showRefuelDialog by remember { mutableStateOf(false) }
                    var showBudgetDialog by remember { mutableStateOf(false) }

                    val vehicles by viewModel.vehicles.collectAsState()
                    val refuels by viewModel.refuels.collectAsState()
                    val monthlyBudget by viewModel.currentMonthBudget.collectAsState()

                    Scaffold(
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                                    label = { Text("Início") },
                                    selected = selectedTab == 0,
                                    onClick = { selectedTab = 0 }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Veículos") },
                                    label = { Text("Veículos") },
                                    selected = selectedTab == 1,
                                    onClick = { selectedTab = 1 }
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Histórico") },
                                    label = { Text("Histórico") },
                                    selected = selectedTab == 2,
                                    onClick = { selectedTab = 2 }
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (selectedTab) {
                                0 -> HomeScreen(
                                    vehicles = vehicles,
                                    refuels = refuels,
                                    monthlyBudget = monthlyBudget,
                                    getDefaultPrice = { type -> viewModel.getLastPrice(type) },
                                    onAddRefuelClick = { showRefuelDialog = true },
                                    onSetBudgetClick = { showBudgetDialog = true }
                                )
                                1 -> VehiclesScreen(
                                    vehicles = vehicles,
                                    onAddVehicle = { name, type, consumption -> viewModel.addVehicle(name, type, consumption) },
                                    onUpdateVehicle = { vehicle -> viewModel.updateVehicle(vehicle) },
                                    onDeleteVehicle = { vehicle -> viewModel.deleteVehicle(vehicle) }
                                )
                                2 -> HistoryScreen(
                                    refuels = refuels,
                                    vehicles = vehicles,
                                    getDefaultPrice = { type -> viewModel.getLastPrice(type) },
                                    onUpdateRefuel = { refuel -> viewModel.updateRefuel(refuel) },
                                    onDeleteRefuel = { refuel -> viewModel.deleteRefuel(refuel) }
                                )
                            }
                        }

                        if (showRefuelDialog) {
                            RefuelDialog(
                                vehicles = vehicles,
                                getDefaultPrice = { type -> viewModel.getLastPrice(type) },
                                onDismiss = { showRefuelDialog = false },
                                onSave = { vehicleId, liters, totalCost, pricePerLiter, fuelType, odometer, isFullTank, photoUri ->
                                    viewModel.addRefuel(
                                        vehicleId = vehicleId,
                                        date = System.currentTimeMillis(),
                                        liters = liters,
                                        totalCost = totalCost,
                                        pricePerLiter,
                                        fuelType = fuelType,
                                        odometer = odometer,
                                        isFullTank = isFullTank,
                                        photoUri = photoUri
                                    )
                                    showRefuelDialog = false
                                }
                            )
                        }

                        if (showBudgetDialog) {
                            BudgetDialog(
                                initialBudget = monthlyBudget,
                                onDismiss = { showBudgetDialog = false },
                                onSave = { amount ->
                                    viewModel.saveBudget(amount)
                                    showBudgetDialog = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
