package com.example.mobileprogramming.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.mobileprogramming.data.entity.User

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Insert
    suspend fun insertUser(user: User): Long
}
