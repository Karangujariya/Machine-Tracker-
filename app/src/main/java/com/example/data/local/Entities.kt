package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipment")
data class EquipmentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val status: String, // OPERATIONAL, WARNING, MAINTENANCE, IDLE
    val operatingHours: Double,
    val healthScore: Int,
    val tempC: Double,
    val vibrationMmS: Double,
    val rpm: Int,
    val hydraulicPressurePsi: Double,
    val fuelLevelPct: Int,
    val lastServicedDate: String,
    val nextServiceDueHours: Double,
    val assignedOperator: String,
    val location: String,
    val rentalRatePerDay: Double,
    val isRented: Boolean,
    val loanPrincipal: Double,
    val loanPaid: Double,
    val monthlyEmi: Double
)

@Entity(tableName = "maintenance_schedules")
data class MaintenanceScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipmentId: String,
    val equipmentName: String,
    val title: String,
    val serviceType: String, // Routine, Oil Change, Hydraulic Overhaul, Bearing Swap, Sensor Calibration
    val dueDate: String,
    val priority: String, // LOW, MEDIUM, HIGH, CRITICAL
    val status: String, // PENDING, IN_PROGRESS, COMPLETED
    val technicianName: String,
    val estimatedCost: Double,
    val notes: String,
    val completedDate: String? = null
)

@Entity(tableName = "telemetry_points")
data class TelemetryPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipmentId: String,
    val timestamp: Long,
    val temperature: Double,
    val vibration: Double,
    val rpm: Int,
    val hydraulicPressure: Double,
    val efficiencyOEE: Double
)

@Entity(tableName = "emi_payments")
data class EMIPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipmentId: String,
    val equipmentName: String,
    val amount: Double,
    val date: String,
    val narrationEn: String,
    val narrationGu: String,
    val receiptNumber: String,
    val status: String // PAID, SCHEDULED
)

@Entity(tableName = "operators")
data class OperatorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val licenseNumber: String,
    val certificationTier: String,
    val shiftStatus: String, // ON_SHIFT, RESTING
    val safetyRating: Double,
    val totalHoursLogged: Double,
    val assignedMachineId: String
)
