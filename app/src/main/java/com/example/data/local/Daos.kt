package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment ORDER BY healthScore ASC")
    fun getAllEquipment(): Flow<List<EquipmentEntity>>

    @Query("SELECT * FROM equipment WHERE id = :id")
    fun getEquipmentById(id: String): Flow<EquipmentEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipment(equipment: EquipmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(equipmentList: List<EquipmentEntity>)

    @Update
    suspend fun updateEquipment(equipment: EquipmentEntity)

    @Query("UPDATE equipment SET tempC = :temp, vibrationMmS = :vib, rpm = :rpm, hydraulicPressurePsi = :pressure, operatingHours = operatingHours + :addedHours WHERE id = :id")
    suspend fun updateTelemetry(id: String, temp: Double, vib: Double, rpm: Int, pressure: Double, addedHours: Double)

    @Query("UPDATE equipment SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM equipment WHERE id = :id")
    suspend fun deleteEquipmentById(id: String)
}

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_schedules ORDER BY CASE priority WHEN 'CRITICAL' THEN 1 WHEN 'HIGH' THEN 2 WHEN 'MEDIUM' THEN 3 ELSE 4 END, dueDate ASC")
    fun getAllSchedules(): Flow<List<MaintenanceScheduleEntity>>

    @Query("SELECT * FROM maintenance_schedules WHERE equipmentId = :eqId")
    fun getSchedulesByEquipment(eqId: String): Flow<List<MaintenanceScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: MaintenanceScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schedules: List<MaintenanceScheduleEntity>)

    @Query("UPDATE maintenance_schedules SET status = :status, completedDate = :completedDate WHERE id = :id")
    suspend fun updateScheduleStatus(id: Long, status: String, completedDate: String?)

    @Query("DELETE FROM maintenance_schedules WHERE id = :id")
    suspend fun deleteSchedule(id: Long)
}

@Dao
interface TelemetryDao {
    @Query("SELECT * FROM telemetry_points WHERE equipmentId = :equipmentId ORDER BY timestamp DESC LIMIT 30")
    fun getRecentTelemetry(equipmentId: String): Flow<List<TelemetryPointEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTelemetry(point: TelemetryPointEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(points: List<TelemetryPointEntity>)
}

@Dao
interface EMIDao {
    @Query("SELECT * FROM emi_payments ORDER BY date DESC")
    fun getAllPayments(): Flow<List<EMIPaymentEntity>>

    @Query("SELECT * FROM emi_payments WHERE equipmentId = :eqId ORDER BY date DESC")
    fun getPaymentsByEquipment(eqId: String): Flow<List<EMIPaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: EMIPaymentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(payments: List<EMIPaymentEntity>)
}

@Dao
interface OperatorDao {
    @Query("SELECT * FROM operators ORDER BY safetyRating DESC")
    fun getAllOperators(): Flow<List<OperatorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(operators: List<OperatorEntity>)

    @Query("UPDATE operators SET shiftStatus = :status WHERE id = :id")
    suspend fun updateShiftStatus(id: String, status: String)
}
