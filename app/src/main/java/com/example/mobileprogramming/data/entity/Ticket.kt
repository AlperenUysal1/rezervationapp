package com.example.mobileprogramming.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tripId: Int,
    val userId: Int,
    val seatNumber: Int
)
