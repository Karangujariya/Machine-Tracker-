package com.example.data.remote

/**
 * Cloud Firestore NoSQL Data Contract for Master Machinery (mastermachinery.ai.studio).
 * Optimized for multi-tenant scalability, subcollection queries, and bilingual narration (en/gu).
 */
data class LocalizedString(
    val en: String = "",
    val gu: String = ""
)

data class FirestoreEquipmentDoc(
    val machineId: String = "",
    val name: String = "",
    val category: String = "",
    val status: String = "OPERATIONAL", // OPERATIONAL, WARNING, MAINTENANCE, IDLE
    val operatingHours: Double = 0.0,
    val healthScore: Int = 100,
    val tempC: Double = 75.0,
    val vibrationMmS: Double = 1.2,
    val rpm: Int = 1800,
    val hydraulicPressurePsi: Double = 3200.0,
    val fuelLevelPct: Int = 100,
    val lastServicedDate: String = "",
    val nextServiceDueHours: Double = 0.0,
    val assignedOperator: String = "",
    val location: String = "",
    val rentalRatePerDay: Double = 0.0,
    val isRented: Boolean = false,
    val selectedLanguage: String = "en",
    val updatedAt: Long = System.currentTimeMillis()
)

data class FirestoreMaintenanceDoc(
    val scheduleId: String = "",
    val equipmentId: String = "",
    val equipmentName: String = "",
    val title: LocalizedString = LocalizedString(),
    val serviceType: String = "Routine Inspection",
    val dueDate: String = "",
    val priority: String = "MEDIUM", // LOW, MEDIUM, HIGH, CRITICAL
    val status: String = "PENDING", // PENDING, IN_PROGRESS, COMPLETED
    val technicianName: String = "",
    val estimatedCost: Double = 0.0,
    val notes: LocalizedString = LocalizedString(),
    val completedDate: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class FirestoreEMIPaymentDoc(
    val paymentId: String = "",
    val equipmentId: String = "",
    val equipmentName: String = "",
    val amount: Double = 0.0,
    val date: String = "",
    val narration: LocalizedString = LocalizedString(),
    val receiptNumber: String = "",
    val status: String = "PAID",
    val selectedLanguage: String = "en",
    val recordedByUid: String = ""
)
