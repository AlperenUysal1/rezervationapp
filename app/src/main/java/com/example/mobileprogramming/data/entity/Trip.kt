package com.example.mobileprogramming.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val origin: String,
    val destination: String,
    val date: String, // Format: YYYY-MM-DD
    val time: String, // Format: HH:MM
    val price: Double,
    val totalSeats: Int = 40,
    val tripType: String = "BUS" // BUS or FLIGHT
)
