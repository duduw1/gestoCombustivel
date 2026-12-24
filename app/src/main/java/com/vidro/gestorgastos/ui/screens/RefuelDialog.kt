package com.vidro.gestorgastos.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.vidro.gestorgastos.data.RefuelEntity
import com.vidro.gestorgastos.data.VehicleEntity
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RefuelDialog(
    vehicles: List<VehicleEntity>,
    initialRefuel: RefuelEntity? = null,
    getDefaultPrice: (String) -> Double,
    onDismiss: () -> Unit,
    onSave: (vehicleId: Long, liters: Double, totalCost: Double, pricePerLiter: Double, fuelType: String, odometer: Double, isFullTank: Boolean, photoUri: String?) -> Unit
) {
    if (vehicles.isEmpty()) return

    var selectedVehicleId by remember { mutableStateOf(initialRefuel?.vehicleId ?: vehicles.first().id) }
    var fuelType by remember { mutableStateOf(initialRefuel?.fuelType ?: "COMUM") }

    var pricePerLiterStr by remember {
        mutableStateOf(initialRefuel?.pricePerLiter?.toString() ?: getDefaultPrice(fuelType).toString())
    }
    var litersStr by remember { mutableStateOf(initialRefuel?.liters?.toString() ?: "") }
    var totalCostStr by remember { mutableStateOf(initialRefuel?.totalCost?.toString() ?: "") }
    var odometerStr by remember { mutableStateOf(initialRefuel?.odometer?.toString() ?: "") }
    var isFullTank by remember { mutableStateOf(initialRefuel?.isFullTank ?: true) }
    var photoUri by remember { mutableStateOf(initialRefuel?.photoUri) }

    val selectedVehicle = vehicles.find { it.id == selectedVehicleId }
    val isMoto = selectedVehicle?.type == "MOTO"
    val maxTankCapacity = if (isMoto) 16.0 else 60.0

    val litersVal = litersStr.toDoubleOrNull() ?: 0.0
    val exceedsCapacity = isFullTank && litersVal > maxTankCapacity

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    LaunchedEffect(fuelType) {
        if (initialRefuel == null) {
            pricePerLiterStr = getDefaultPrice(fuelType).toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialRefuel == null) "Registrar Abastecimento" else "Editar Abastecimento") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Veículo", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    vehicles.forEach { v ->
                        FilterChip(
                            selected = selectedVehicleId == v.id,
                            onClick = { selectedVehicleId = v.id },
                            label = { Text(v.name) }
                        )
                    }
                }

                Text("Tipo de Combustível", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("COMUM", "ADITIVADA").forEach { type ->
                        FilterChip(
                            selected = fuelType == type,
                            onClick = {
                                fuelType = type
                                pricePerLiterStr = getDefaultPrice(type).toString()
                            },
                            label = { Text(if (type == "COMUM") "Comum" else "Aditivada") }
                        )
                    }
                }

                OutlinedTextField(
                    value = pricePerLiterStr,
                    onValueChange = {
                        pricePerLiterStr = it
                        val p = it.toDoubleOrNull() ?: 0.0
                        val l = litersStr.toDoubleOrNull() ?: 0.0
                        if (p > 0 && l > 0) {
                            totalCostStr = String.format(Locale.US, "%.2f", p * l)
                        }
                    },
                    label = { Text("Preço por Litro (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = litersStr,
                    onValueChange = {
                        litersStr = it
                        val l = it.toDoubleOrNull() ?: 0.0
                        val p = pricePerLiterStr.toDoubleOrNull() ?: 0.0
                        if (l > 0 && p > 0) {
                            totalCostStr = String.format(Locale.US, "%.2f", l * p)
                        }
                    },
                    label = { Text("Litros") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                if (exceedsCapacity) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Atenção: Capacidade máxima da moto é 16L. Verifique os litros ou KM.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                OutlinedTextField(
                    value = totalCostStr,
                    onValueChange = {
                        totalCostStr = it
                        val c = it.toDoubleOrNull() ?: 0.0
                        val p = pricePerLiterStr.toDoubleOrNull() ?: 0.0
                        if (c > 0 && p > 0) {
                            litersStr = String.format(Locale.US, "%.2f", c / p)
                        }
                    },
                    label = { Text("Valor Total (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = odometerStr,
                    onValueChange = { odometerStr = it },
                    label = { Text("Quilometragem Atual (KM)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Completou o Tanque?", style = MaterialTheme.typography.bodyMedium)
                        Text("Necessário para calcular consumo exato (km/l)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = isFullTank,
                        onCheckedChange = { isFullTank = it }
                    )
                }

                OutlinedButton(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (photoUri == null) "Anexar Comprovante / Foto" else "Comprovante Anexado ✓")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val liters = litersStr.toDoubleOrNull() ?: 0.0
                    val totalCost = totalCostStr.toDoubleOrNull() ?: 0.0
                    val pricePerLiter = pricePerLiterStr.toDoubleOrNull() ?: 0.0
                    val odometer = odometerStr.toDoubleOrNull() ?: 0.0
                    if (liters > 0 && totalCost > 0) {
                        onSave(selectedVehicleId, liters, totalCost, pricePerLiter, fuelType, odometer, isFullTank, photoUri)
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
