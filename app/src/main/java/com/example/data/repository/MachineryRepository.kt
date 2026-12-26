package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

class MachineryRepository(
    private val database: MasterMachineryDatabase,
    private val appScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    private val equipmentDao = database.equipmentDao()
    private val maintenanceDao = database.maintenanceDao()
    private val telemetryDao = database.telemetryDao()
    private val emiDao = database.emiDao()
    private val operatorDao = database.operatorDao()

    val allEquipment: Flow<List<EquipmentEntity>> = equipmentDao.getAllEquipment()
    val allSchedules: Flow<List<MaintenanceScheduleEntity>> = maintenanceDao.getAllSchedules()
    val allPayments: Flow<List<EMIPaymentEntity>> = emiDao.getAllPayments()
    val allOperators: Flow<List<OperatorEntity>> = operatorDao.getAllOperators()

    fun getEquipmentTelemetry(id: String): Flow<List<TelemetryPointEntity>> =
        telemetryDao.getRecentTelemetry(id)

    init {
        appScope.launch {
            seedInitialDataIfEmpty()
        }
    }

    private suspend fun seedInitialDataIfEmpty() {
        val existing = equipmentDao.getAllEquipment().firstOrNull()
        if (existing.isNullOrEmpty()) {
            val initialEquipment = listOf(
                EquipmentEntity(
                    id = "CAT-336",
                    name = "Caterpillar 336 Heavy Excavator",
                    category = "Earthmoving",
                    status = "OPERATIONAL",
                    operatingHours = 3420.5,
                    healthScore = 94,
                    tempC = 78.4,
                    vibrationMmS = 1.6,
                    rpm = 1800,
                    hydraulicPressurePsi = 3450.0,
                    fuelLevelPct = 78,
                    lastServicedDate = "2026-08-15",
                    nextServiceDueHours = 3500.0,
                    assignedOperator = "Rajesh Vaghela",
                    location = "Sector 4 Quarry",
                    rentalRatePerDay = 850.0,
                    isRented = true,
                    loanPrincipal = 280000.0,
                    loanPaid = 195000.0,
                    monthlyEmi = 4200.0
                ),
                EquipmentEntity(
                    id = "KOM-PC210",
                    name = "Komatsu PC210-10 Excavator",
                    category = "Excavation",
                    status = "WARNING",
                    operatingHours = 4180.2,
                    healthScore = 68,
                    tempC = 92.1,
                    vibrationMmS = 4.8,
                    rpm = 1950,
                    hydraulicPressurePsi = 2900.0,
                    fuelLevelPct = 42,
                    lastServicedDate = "2026-07-20",
                    nextServiceDueHours = 4200.0,
                    assignedOperator = "Amit Solanki",
                    location = "North Yard Depot",
                    rentalRatePerDay = 720.0,
                    isRented = false,
                    loanPrincipal = 220000.0,
                    loanPaid = 110000.0,
                    monthlyEmi = 3600.0
                ),
                EquipmentEntity(
                    id = "HAAS-VF4",
                    name = "Haas VF-4SS CNC Machining Center",
                    category = "Precision Milling",
                    status = "OPERATIONAL",
                    operatingHours = 1950.0,
                    healthScore = 98,
                    tempC = 42.0,
                    vibrationMmS = 0.6,
                    rpm = 12000,
                    hydraulicPressurePsi = 1200.0,
                    fuelLevelPct = 95,
                    lastServicedDate = "2026-08-28",
                    nextServiceDueHours = 2500.0,
                    assignedOperator = "Pravin Patel",
                    location = "Shopfloor Bay 2",
                    rentalRatePerDay = 450.0,
                    isRented = false,
                    loanPrincipal = 140000.0,
                    loanPaid = 98000.0,
                    monthlyEmi = 2800.0
                ),
                EquipmentEntity(
                    id = "LIEB-1050",
                    name = "Liebherr LTM 1050-3.1 Mobile Crane",
                    category = "Lifting & Rigging",
                    status = "MAINTENANCE",
                    operatingHours = 5240.8,
                    healthScore = 52,
                    tempC = 65.0,
                    vibrationMmS = 2.2,
                    rpm = 800,
                    hydraulicPressurePsi = 2100.0,
                    fuelLevelPct = 60,
                    lastServicedDate = "2026-06-10",
                    nextServiceDueHours = 5200.0,
                    assignedOperator = "Harish Chavda",
                    location = "Hangar Service Bay 1",
                    rentalRatePerDay = 1200.0,
                    isRented = true,
                    loanPrincipal = 450000.0,
                    loanPaid = 380000.0,
                    monthlyEmi = 6500.0
                ),
                EquipmentEntity(
                    id = "ATLAS-GA75",
                    name = "Atlas Copco GA 75+ Rotary Compressor",
                    category = "Pneumatics",
                    status = "OPERATIONAL",
                    operatingHours = 7820.4,
                    healthScore = 91,
                    tempC = 74.2,
                    vibrationMmS = 1.1,
                    rpm = 2950,
                    hydraulicPressurePsi = 135.0,
                    fuelLevelPct = 100,
                    lastServicedDate = "2026-08-05",
                    nextServiceDueHours = 8000.0,
                    assignedOperator = "Dinesh Rathod",
                    location = "Power Annex Station",
                    rentalRatePerDay = 280.0,
                    isRented = false,
                    loanPrincipal = 65000.0,
                    loanPaid = 55000.0,
                    monthlyEmi = 1200.0
                ),
                EquipmentEntity(
                    id = "CAT-C18",
                    name = "CAT C18 Industrial Diesel Generator",
                    category = "Power Generation",
                    status = "IDLE",
                    operatingHours = 890.0,
                    healthScore = 96,
                    tempC = 32.0,
                    vibrationMmS = 0.8,
                    rpm = 0,
                    hydraulicPressurePsi = 0.0,
                    fuelLevelPct = 92,
                    lastServicedDate = "2026-08-01",
                    nextServiceDueHours = 1500.0,
                    assignedOperator = "Ketan Trivedi",
                    location = "Emergency Standby Bay",
                    rentalRatePerDay = 650.0,
                    isRented = false,
                    loanPrincipal = 115000.0,
                    loanPaid = 70000.0,
                    monthlyEmi = 2100.0
                )
            )
            equipmentDao.insertAll(initialEquipment)

            val initialSchedules = listOf(
                MaintenanceScheduleEntity(
                    equipmentId = "KOM-PC210",
                    equipmentName = "Komatsu PC210-10 Excavator",
                    title = "Overhaul Hydraulic Actuator & Seal Replacement",
                    serviceType = "Hydraulic Overhaul",
                    dueDate = "2026-09-08",
                    priority = "CRITICAL",
                    status = "PENDING",
                    technicianName = "Suresh Panchal",
                    estimatedCost = 2850.0,
                    notes = "High vibration (4.8 mm/s) and hydraulic pressure drop detected during trenching."
                ),
                MaintenanceScheduleEntity(
                    equipmentId = "LIEB-1050",
                    equipmentName = "Liebherr LTM 1050-3.1 Mobile Crane",
                    title = "5000-Hour Boom Cable Recertification & Winch Inspection",
                    serviceType = "Routine Inspection",
                    dueDate = "2026-09-05",
                    priority = "HIGH",
                    status = "IN_PROGRESS",
                    technicianName = "Vikram Barot",
                    estimatedCost = 4200.0,
                    notes = "Mandatory safety recertification under OSHA and ISO 9927 standards."
                ),
                MaintenanceScheduleEntity(
                    equipmentId = "CAT-336",
                    equipmentName = "Caterpillar 336 Heavy Excavator",
                    title = "250-Hour Engine Lube, Oil & Fuel Filter Replacement",
                    serviceType = "Oil & Filter Replacement",
                    dueDate = "2026-09-12",
                    priority = "MEDIUM",
                    status = "PENDING",
                    technicianName = "Manish Jadav",
                    estimatedCost = 920.0,
                    notes = "Operating hours approaching 3500 hr maintenance interval."
                ),
                MaintenanceScheduleEntity(
                    equipmentId = "HAAS-VF4",
                    equipmentName = "Haas VF-4SS CNC Machining Center",
                    title = "Spindle High-Speed Vibration Analysis & Linear Guide Lube",
                    serviceType = "Sensor Calibration",
                    dueDate = "2026-08-28",
                    priority = "LOW",
                    status = "COMPLETED",
                    technicianName = "Pravin Patel",
                    estimatedCost = 480.0,
                    notes = "Spindle balanced within 0.6 mm/s tolerance. Ready for aero machining.",
                    completedDate = "2026-08-28"
                )
            )
            maintenanceDao.insertAll(initialSchedules)

            // Seed initial telemetry trend points for CAT-336 and KOM-PC210
            val now = System.currentTimeMillis()
            val points = mutableListOf<TelemetryPointEntity>()
            for (i in 15 downTo 0) {
                val t = now - (i * 60000L)
                points.add(
                    TelemetryPointEntity(
                        equipmentId = "CAT-336",
                        timestamp = t,
                        temperature = 77.0 + (i % 3) * 0.8 + Random.nextDouble(-0.5, 0.5),
                        vibration = 1.5 + (i % 2) * 0.2 + Random.nextDouble(-0.1, 0.1),
                        rpm = 1780 + (i * 4) + Random.nextInt(-20, 20),
                        hydraulicPressure = 3420.0 + Random.nextDouble(-40.0, 40.0),
                        efficiencyOEE = 93.5 + Random.nextDouble(-1.5, 1.5)
                    )
                )
                points.add(
                    TelemetryPointEntity(
                        equipmentId = "KOM-PC210",
                        timestamp = t,
                        temperature = 88.0 + (15 - i) * 0.3 + Random.nextDouble(-0.5, 0.5),
                        vibration = 4.2 + (15 - i) * 0.05 + Random.nextDouble(-0.2, 0.2),
                        rpm = 1920 + Random.nextInt(-30, 30),
                        hydraulicPressure = 2950.0 - (15 - i) * 5.0,
                        efficiencyOEE = 71.0 - (15 - i) * 0.3
                    )
                )
            }
            telemetryDao.insertAll(points)

            val initialPayments = listOf(
                EMIPaymentEntity(
                    equipmentId = "CAT-336",
                    equipmentName = "Caterpillar 336 Heavy Excavator",
                    amount = 4200.0,
                    date = "2026-09-01",
                    narrationEn = "Monthly EMI installment for Caterpillar 336 (Installment 38 of 60)",
                    narrationGu = "કેટરપિલર ૩૩૬ માટે માસિક EMI હપ્તો (હપ્તો ૩૮ / ૬૦)",
                    receiptNumber = "MM-FIN-2026-0901",
                    status = "PAID"
                ),
                EMIPaymentEntity(
                    equipmentId = "LIEB-1050",
                    equipmentName = "Liebherr LTM 1050-3.1 Mobile Crane",
                    amount = 6500.0,
                    date = "2026-08-25",
                    narrationEn = "Heavy Crane Lease Installment payment via Bank Wire",
                    narrationGu = "હેવી ક્રેન લીઝ હપ્તા ચુકવણી બેંક વાયર દ્વારા",
                    receiptNumber = "MM-FIN-2026-0884",
                    status = "PAID"
                ),
                EMIPaymentEntity(
                    equipmentId = "KOM-PC210",
                    equipmentName = "Komatsu PC210-10 Excavator",
                    amount = 3600.0,
                    date = "2026-08-10",
                    narrationEn = "Quarterly financing installment recorded",
                    narrationGu = "ત્રિમાસિક ધિરાણ હપ્તો નોંધાયો",
                    receiptNumber = "MM-FIN-2026-0812",
                    status = "PAID"
                ),
                EMIPaymentEntity(
                    equipmentId = "HAAS-VF4",
                    equipmentName = "Haas VF-4SS CNC Machining Center",
                    amount = 2800.0,
                    date = "2026-09-15",
                    narrationEn = "Upcoming scheduled CNC equipment installment",
                    narrationGu = "આગામી સુનિશ્ચિત CNC સાધન હપ્તો",
                    receiptNumber = "MM-FIN-2026-0945",
                    status = "SCHEDULED"
                )
            )
            emiDao.insertAll(initialPayments)

            val initialOperators = listOf(
                OperatorEntity(
                    id = "OP-101",
                    name = "Rajesh Vaghela",
                    licenseNumber = "GJ-01-HE-2019-883",
                    certificationTier = "Heavy Earthmoving Class A",
                    shiftStatus = "ON_SHIFT",
                    safetyRating = 4.95,
                    totalHoursLogged = 4250.0,
                    assignedMachineId = "CAT-336"
                ),
                OperatorEntity(
                    id = "OP-102",
                    name = "Amit Solanki",
                    licenseNumber = "GJ-05-HE-2021-419",
                    certificationTier = "Hydraulic Excavator Specialist",
                    shiftStatus = "ON_SHIFT",
                    safetyRating = 4.82,
                    totalHoursLogged = 2980.0,
                    assignedMachineId = "KOM-PC210"
                ),
                OperatorEntity(
                    id = "OP-103",
                    name = "Pravin Patel",
                    licenseNumber = "GJ-06-CNC-2017-102",
                    certificationTier = "Master CNC Machinist & Programmer",
                    shiftStatus = "ON_SHIFT",
                    safetyRating = 5.0,
                    totalHoursLogged = 6120.0,
                    assignedMachineId = "HAAS-VF4"
                ),
                OperatorEntity(
                    id = "OP-104",
                    name = "Harish Chavda",
                    licenseNumber = "GJ-01-CR-2015-774",
                    certificationTier = "Mobile Crane Master Rigger Level III",
                    shiftStatus = "RESTING",
                    safetyRating = 4.91,
                    totalHoursLogged = 7890.0,
                    assignedMachineId = "LIEB-1050"
                )
            )
            operatorDao.insertAll(initialOperators)
        }
    }

    suspend fun addEquipment(equipment: EquipmentEntity) {
        equipmentDao.insertEquipment(equipment)
    }

    suspend fun updateEquipment(equipment: EquipmentEntity) {
        equipmentDao.updateEquipment(equipment)
    }

    suspend fun updateEquipmentStatus(id: String, status: String) {
        equipmentDao.updateStatus(id, status)
    }

    suspend fun deleteEquipment(id: String) {
        equipmentDao.deleteEquipmentById(id)
    }

    suspend fun scheduleMaintenance(schedule: MaintenanceScheduleEntity): Long {
        return maintenanceDao.insertSchedule(schedule)
    }

    suspend fun updateScheduleStatus(id: Long, status: String) {
        val completedDate = if (status == "COMPLETED") {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        } else null
        maintenanceDao.updateScheduleStatus(id, status, completedDate)
    }

    suspend fun deleteSchedule(id: Long) {
        maintenanceDao.deleteSchedule(id)
    }

    suspend fun logEMIPayment(payment: EMIPaymentEntity) {
        emiDao.insertPayment(payment)
        // Also update equipment loan paid amount
        val eq = equipmentDao.getEquipmentById(payment.equipmentId).firstOrNull()
        if (eq != null) {
            val updatedPaid = (eq.loanPaid + payment.amount).coerceAtMost(eq.loanPrincipal)
            equipmentDao.updateEquipment(eq.copy(loanPaid = updatedPaid))
        }
    }

    suspend fun toggleOperatorShift(id: String, currentStatus: String) {
        val next = if (currentStatus == "ON_SHIFT") "RESTING" else "ON_SHIFT"
        operatorDao.updateShiftStatus(id, next)
    }

    suspend fun injectTelemetrySample(equipmentId: String, temp: Double, vib: Double, rpm: Int, pressure: Double) {
        val oee = (100.0 - (vib * 4.0) - (temp - 70.0).coerceAtLeast(0.0) * 0.5).coerceIn(40.0, 99.5)
        telemetryDao.insertTelemetry(
            TelemetryPointEntity(
                equipmentId = equipmentId,
                timestamp = System.currentTimeMillis(),
                temperature = temp,
                vibration = vib,
                rpm = rpm,
                hydraulicPressure = pressure,
                efficiencyOEE = oee
            )
        )
        equipmentDao.updateTelemetry(equipmentId, temp, vib, rpm, pressure, 0.05)
    }
}
