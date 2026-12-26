package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EquipmentEntity::class,
        MaintenanceScheduleEntity::class,
        TelemetryPointEntity::class,
        EMIPaymentEntity::class,
        OperatorEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MasterMachineryDatabase : RoomDatabase() {
    abstract fun equipmentDao(): EquipmentDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun telemetryDao(): TelemetryDao
    abstract fun emiDao(): EMIDao
    abstract fun operatorDao(): OperatorDao

    companion object {
        @Volatile
        private var INSTANCE: MasterMachineryDatabase? = null

        fun getInstance(context: Context): MasterMachineryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MasterMachineryDatabase::class.java,
                    "master_machinery.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
