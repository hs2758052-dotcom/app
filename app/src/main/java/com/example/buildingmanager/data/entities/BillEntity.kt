
package com.example.buildingmanager.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // WATER, ELECTRICITY, GAS
    val amount: Double,
    val date: String,
    val isPaid: Boolean
)
