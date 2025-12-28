package com.example.mobileprogramming.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.mobileprogramming.data.entity.City

@Dao
interface CityDao {
    @Query("SELECT * FROM cities ORDER BY name")
    suspend fun getAllCities(): List<City>
    
    @Query("SELECT * FROM cities WHERE name LIKE '%' || :query || '%' ORDER BY name")
    suspend fun searchCities(query: String): List<City>
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCity(city: City)
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCities(cities: List<City>)
    
    @Query("SELECT COUNT(*) FROM cities")
    suspend fun getCityCount(): Int
}
