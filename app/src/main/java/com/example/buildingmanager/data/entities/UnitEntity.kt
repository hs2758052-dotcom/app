
package com.example.buildingmanager.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "units")
data class UnitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val unitNumber: String,
    val residentName: String,
    val areaInSqMeters: Double,
    val phoneNumber: String,
    val balance: Double // Mani/Balance
)
