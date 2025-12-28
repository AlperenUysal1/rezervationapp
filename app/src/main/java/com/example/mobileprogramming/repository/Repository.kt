package com.example.mobileprogramming.repository

import android.content.Context
import com.example.mobileprogramming.data.AppDatabase
import com.example.mobileprogramming.data.entity.City
import com.example.mobileprogramming.data.entity.Ticket
import com.example.mobileprogramming.data.entity.Trip
import com.example.mobileprogramming.data.entity.User

class Repository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val userDao = db.userDao()
    private val tripDao = db.tripDao()
    private val ticketDao = db.ticketDao()
    private val cityDao = db.cityDao()

    // User Operations
    suspend fun login(username: String): User? = userDao.getUserByUsername(username)
    suspend fun register(user: User) = userDao.insertUser(user)

    // Trip Operations
    suspend fun getAllTrips() = tripDao.getAllTrips()
    suspend fun getTripsByType(type: String) = tripDao.getTripsByType(type)
    suspend fun searchTrips(query: String) = tripDao.searchTrips(query)
    suspend fun addTrip(trip: Trip) = tripDao.insertTrip(trip)
    suspend fun getTripById(id: Int) = tripDao.getTripById(id)
    suspend fun deleteTrip(trip: Trip) = tripDao.deleteTrip(trip)

    // Ticket Operations
    suspend fun getBookedSeats(tripId: Int): List<Int> {
        return ticketDao.getTicketsForTrip(tripId).map { it.seatNumber }
    }
    suspend fun bookTicket(ticket: Ticket) = ticketDao.insertTicket(ticket)
    suspend fun cancelTicket(ticket: Ticket) = ticketDao.deleteTicket(ticket)
    suspend fun getTicketsForUser(userId: Int) = ticketDao.getTicketsForUser(userId)

    // City Operations
    suspend fun getAllCities() = cityDao.getAllCities()
    suspend fun searchCities(query: String) = cityDao.searchCities(query)

    // Pre-populate Data
    suspend fun populateData() {
        // Check if data already exists
        if (userDao.getUserByUsername("admin") == null) {
            // Default users
            userDao.insertUser(User(username = "admin", password = "123", fullName = "Sistem Yöneticisi", isAdmin = true))
            userDao.insertUser(User(username = "user", password = "123", fullName = "Test Kullanıcı", isAdmin = false))
        }
        
        // Populate cities if empty
        if (cityDao.getCityCount() == 0) {
            val defaultCities = listOf(
                City(name = "İstanbul"),
                City(name = "Ankara"),
                City(name = "İzmir"),
                City(name = "Bursa"),
                City(name = "Adana"),
                City(name = "Antalya"),
                City(name = "Konya"),
                City(name = "Gaziantep"),
                City(name = "Mersin"),
                City(name = "Diyarbakır")
            )
            cityDao.insertCities(defaultCities)
        }
        
        // Populate trips if empty
        val existingTrips = tripDao.getAllTrips()
        if (existingTrips.isEmpty()) {
            // BUS trips - bidirectional
            val busTripPairs = listOf(
                Triple("İstanbul", "Ankara", 500.0),
                Triple("İstanbul", "İzmir", 450.0),
                Triple("İstanbul", "Bursa", 200.0),
                Triple("Ankara", "İzmir", 400.0),
                Triple("Ankara", "Adana", 350.0),
                Triple("İzmir", "Antalya", 300.0),
                Triple("Bursa", "Ankara", 380.0),
                Triple("Adana", "Mersin", 100.0)
            )
            
            var hour = 8
            for ((origin, dest, price) in busTripPairs) {
                // Forward trip
                tripDao.insertTrip(Trip(
                    origin = origin, 
                    destination = dest, 
                    date = "2025-12-30", 
                    time = String.format("%02d:00", hour), 
                    price = price,
                    tripType = "BUS"
                ))
                // Return trip
                tripDao.insertTrip(Trip(
                    origin = dest, 
                    destination = origin, 
                    date = "2025-12-30", 
                    time = String.format("%02d:30", hour + 2), 
                    price = price,
                    tripType = "BUS"
                ))
                hour = (hour + 2) % 20 + 6
            }
            
            // FLIGHT trips - bidirectional
            val flightTripPairs = listOf(
                Triple("İstanbul", "Ankara", 800.0),
                Triple("İstanbul", "İzmir", 750.0),
                Triple("İstanbul", "Antalya", 900.0),
                Triple("Ankara", "İzmir", 850.0),
                Triple("İzmir", "Adana", 700.0)
            )
            
            hour = 7
            for ((origin, dest, price) in flightTripPairs) {
                // Forward flight
                tripDao.insertTrip(Trip(
                    origin = origin, 
                    destination = dest, 
                    date = "2025-12-31", 
                    time = String.format("%02d:00", hour), 
                    price = price,
                    totalSeats = 150,
                    tripType = "FLIGHT"
                ))
                // Return flight
                tripDao.insertTrip(Trip(
                    origin = dest, 
                    destination = origin, 
                    date = "2025-12-31", 
                    time = String.format("%02d:00", hour + 4), 
                    price = price,
                    totalSeats = 150,
                    tripType = "FLIGHT"
                ))
                hour = (hour + 3) % 18 + 6
            }
        }
    }
}
