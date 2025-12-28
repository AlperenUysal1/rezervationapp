package com.example.mobileprogramming.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.mobileprogramming.data.entity.Ticket

@Dao
interface TicketDao {
    @Query("SELECT * FROM tickets WHERE tripId = :tripId")
    suspend fun getTicketsForTrip(tripId: Int): List<Ticket>

    @Insert
    suspend fun insertTicket(ticket: Ticket)
    
    @Query("SELECT * FROM tickets WHERE userId = :userId")
    suspend fun getTicketsForUser(userId: Int): List<Ticket>
    
    @Delete
    suspend fun deleteTicket(ticket: Ticket)
}
