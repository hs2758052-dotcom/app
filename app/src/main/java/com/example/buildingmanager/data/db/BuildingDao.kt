
package com.example.buildingmanager.data.db

import androidx.room.*
import com.example.buildingmanager.data.entities.UnitEntity
import com.example.buildingmanager.data.entities.ExpenseEntity
import com.example.buildingmanager.data.entities.BillEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BuildingDao {
    @Query("SELECT * FROM units")
    fun getAllUnits(): Flow<List<UnitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnit(unit: UnitEntity)

    @Query("SELECT * FROM expenses")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)
    
    // More methods as needed
}
