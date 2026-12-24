package com.vidro.gestorgastos.data

data class VehicleEntity(
    val id: Long = System.currentTimeMillis() + (0..1000).random(),
    val name: String,
    val type: String, // "CARRO" or "MOTO"
    val averageConsumption: Float // km/l
)

data class RefuelEntity(
    val id: Long = System.currentTimeMillis() + (0..1000).random(),
    val vehicleId: Long,
    val date: Long, // timestamp
    val liters: Double,
    val totalCost: Double,
    val pricePerLiter: Double,
    val fuelType: String, // "COMUM" or "ADITIVADA"
    val odometer: Double = 0.0, // km
    val isFullTank: Boolean = true, // true if tank was filled completely
    val photoUri: String? = null // local URI for attached receipt photo
)
