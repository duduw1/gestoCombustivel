package com.vidro.gestorgastos.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FuelRepository(context: Context) {
    private val prefs = context.getSharedPreferences("fuel_manager_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val vehiclesKey = "vehicles_list"
    private val refuelsKey = "refuels_list"

    private val _vehicles = MutableStateFlow<List<VehicleEntity>>(emptyList())
    val vehicles: StateFlow<List<VehicleEntity>> = _vehicles.asStateFlow()

    private val _refuels = MutableStateFlow<List<RefuelEntity>>(emptyList())
    val refuels: StateFlow<List<RefuelEntity>> = _refuels.asStateFlow()

    init {
        _vehicles.value = loadInitialVehicles()
        _refuels.value = loadRefuels()
    }

    private fun loadInitialVehicles(): List<VehicleEntity> {
        val json = prefs.getString(vehiclesKey, null)
        if (json.isNullOrEmpty()) {
            val defaults = listOf(
                VehicleEntity(id = 1L, name = "Meu Carro", type = "CARRO", averageConsumption = 11.0f),
                VehicleEntity(id = 2L, name = "Minha Moto", type = "MOTO", averageConsumption = 35.0f)
            )
            saveVehicles(defaults)
            return defaults
        }
        val type = object : TypeToken<List<VehicleEntity>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    private fun loadRefuels(): List<RefuelEntity> {
        val json = prefs.getString(refuelsKey, null)
        if (json.isNullOrEmpty()) return emptyList()
        val type = object : TypeToken<List<RefuelEntity>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    private fun saveVehicles(list: List<VehicleEntity>) {
        val json = gson.toJson(list)
        prefs.edit().putString(vehiclesKey, json).apply()
        _vehicles.value = list
    }

    private fun saveRefuels(list: List<RefuelEntity>) {
        val json = gson.toJson(list)
        prefs.edit().putString(refuelsKey, json).apply()
        _refuels.value = list
    }

    fun addVehicle(name: String, type: String, consumption: Float) {
        val current = _vehicles.value.toMutableList()
        current.add(VehicleEntity(name = name, type = type, averageConsumption = consumption))
        saveVehicles(current)
    }

    fun updateVehicle(vehicle: VehicleEntity) {
        val current = _vehicles.value.map { if (it.id == vehicle.id) vehicle else it }
        saveVehicles(current)
    }

    fun deleteVehicle(vehicle: VehicleEntity) {
        val current = _vehicles.value.filter { it.id != vehicle.id }
        saveVehicles(current)
    }

    fun addRefuel(vehicleId: Long, date: Long, liters: Double, totalCost: Double, pricePerLiter: Double, fuelType: String, odometer: Double, isFullTank: Boolean, photoUri: String?) {
        val current = _refuels.value.toMutableList()
        current.add(0, RefuelEntity(vehicleId = vehicleId, date = date, liters = liters, totalCost = totalCost, pricePerLiter = pricePerLiter, fuelType = fuelType, odometer = odometer, isFullTank = isFullTank, photoUri = photoUri))
        saveRefuels(current)
        saveLastPrice(fuelType, pricePerLiter)
    }

    fun updateRefuel(refuel: RefuelEntity) {
        val current = _refuels.value.map { if (it.id == refuel.id) refuel else it }
        saveRefuels(current)
        saveLastPrice(refuel.fuelType, refuel.pricePerLiter)
    }

    fun deleteRefuel(refuel: RefuelEntity) {
        val current = _refuels.value.filter { it.id != refuel.id }
        saveRefuels(current)
    }

    fun getBudget(monthYear: String): Double {
        return prefs.getFloat("budget_$monthYear", 0.0f).toDouble()
    }

    fun saveBudget(monthYear: String, amount: Double) {
        prefs.edit().putFloat("budget_$monthYear", amount.toFloat()).apply()
    }

    private fun saveLastPrice(fuelType: String, price: Double) {
        prefs.edit().putFloat("last_price_$fuelType", price.toFloat()).apply()
    }

    fun getLastPrice(fuelType: String): Double {
        val defaultPrice = if (fuelType == "ADITIVADA") 6.29f else 5.89f
        return prefs.getFloat("last_price_$fuelType", defaultPrice).toDouble()
    }
}
