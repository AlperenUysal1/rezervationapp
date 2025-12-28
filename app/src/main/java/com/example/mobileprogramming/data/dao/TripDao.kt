package com.example.mobileprogramming.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.mobileprogramming.data.entity.Trip

@Dao
interface TripDao {
    @Query("SELECT * FROM trips")
    suspend fun getAllTrips(): List<Trip>

    @Query("SELECT * FROM trips WHERE origin LIKE '%' || :query || '%' OR destination LIKE '%' || :query || '%'")
    suspend fun searchTrips(query: String): List<Trip>

    @Insert
    suspend fun insertTrip(trip: Trip)

    @Delete
    suspend fun deleteTrip(trip: Trip)
    
    @Query("SELECT * FROM trips WHERE tripType = :type")
    suspend fun getTripsByType(type: String): List<Trip>
    
    @Query("SELECT * FROM trips WHERE id = :tripId")
    suspend fun getTripById(tripId: Int): Trip?
}
