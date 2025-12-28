package com.example.mobileprogramming.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val isAdmin: Boolean = false
)
