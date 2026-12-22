
package com.example.buildingmanager.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.buildingmanager.data.entities.UnitEntity
import com.example.buildingmanager.data.entities.ExpenseEntity
import com.example.buildingmanager.data.entities.BillEntity

@Database(entities = [UnitEntity::class, ExpenseEntity::class, BillEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun buildingDao(): BuildingDao
    
    companion object {
        // Singleton pattern implementation can go here
    }
}
