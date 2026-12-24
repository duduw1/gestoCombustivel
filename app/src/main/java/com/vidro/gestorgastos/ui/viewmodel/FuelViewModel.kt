package com.vidro.gestorgastos.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.vidro.gestorgastos.data.FuelRepository
import com.vidro.gestorgastos.data.RefuelEntity
import com.vidro.gestorgastos.data.VehicleEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

class FuelViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FuelRepository(application)

    val vehicles: StateFlow<List<VehicleEntity>> = repository.vehicles
    val refuels: StateFlow<List<RefuelEntity>> = repository.refuels

    private val dateFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    private val currentMonthYear = dateFormat.format(Date())

    private val _currentMonthBudget = MutableStateFlow(repository.getBudget(currentMonthYear))
    val currentMonthBudget: StateFlow<Double> = _currentMonthBudget.asStateFlow()

    fun saveBudget(amount: Double) {
        repository.saveBudget(currentMonthYear, amount)
        _currentMonthBudget.value = amount
    }

    fun addRefuel(vehicleId: Long, date: Long, liters: Double, totalCost: Double, pricePerLiter: Double, fuelType: String, odometer: Double, isFullTank: Boolean, photoUri: String?) {
        repository.addRefuel(vehicleId, date, liters, totalCost, pricePerLiter, fuelType, odometer, isFullTank, photoUri)
    }

    fun updateRefuel(refuel: RefuelEntity) {
        repository.updateRefuel(refuel)
    }

    fun deleteRefuel(refuel: RefuelEntity) {
        repository.deleteRefuel(refuel)
    }

    fun addVehicle(name: String, type: String, consumption: Float) {
        repository.addVehicle(name, type, consumption)
    }

    fun updateVehicle(vehicle: VehicleEntity) {
        repository.updateVehicle(vehicle)
    }

    fun deleteVehicle(vehicle: VehicleEntity) {
        repository.deleteVehicle(vehicle)
    }

    fun getLastPrice(fuelType: String): Double {
        return repository.getLastPrice(fuelType)
    }
}
