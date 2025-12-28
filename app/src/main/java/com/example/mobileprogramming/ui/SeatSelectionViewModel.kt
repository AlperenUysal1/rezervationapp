package com.example.mobileprogramming.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mobileprogramming.data.entity.Ticket
import com.example.mobileprogramming.data.entity.Trip
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch

class SeatSelectionViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = Repository(application)
    
    private val _trip = MutableLiveData<Trip?>()
    val trip: LiveData<Trip?> = _trip
    
    private val _seatList = MutableLiveData<List<Seat>>()
    val seatList: LiveData<List<Seat>> = _seatList
    
    private val _selectedSeats = MutableLiveData<MutableList<Int>>(mutableListOf())
    val selectedSeats: LiveData<MutableList<Int>> = _selectedSeats
    
    private val _bookingComplete = MutableLiveData<Boolean>()
    val bookingComplete: LiveData<Boolean> = _bookingComplete
    
    var tripId: Int = -1
    var tripPrice: Double = 0.0
    
    fun loadTripAndSeats(tripId: Int) {
        this.tripId = tripId
        viewModelScope.launch {
            val tripData = repository.getTripById(tripId)
            _trip.postValue(tripData)
            
            if (tripData != null) {
                tripPrice = tripData.price
                val bookedSeats = repository.getBookedSeats(tripId)
                val currentSelected = _selectedSeats.value ?: mutableListOf()
                
                val seats = (1..tripData.totalSeats).map { seatNum ->
                    Seat(
                        number = seatNum,
                        isBooked = bookedSeats.contains(seatNum),
                        isSelected = currentSelected.contains(seatNum)
                    )
                }
                _seatList.postValue(seats)
            }
        }
    }
    
    fun toggleSeat(seatNumber: Int): ToggleResult {
        val currentSeats = _seatList.value?.toMutableList() ?: return ToggleResult.ERROR
        val currentSelected = _selectedSeats.value ?: mutableListOf()
        
        val seatIndex = currentSeats.indexOfFirst { it.number == seatNumber }
        if (seatIndex == -1) return ToggleResult.ERROR
        
        val seat = currentSeats[seatIndex]
        
        if (seat.isBooked) {
            return ToggleResult.ALREADY_BOOKED
        }
        
        if (seat.isSelected) {
            // Deselect
            currentSeats[seatIndex] = seat.copy(isSelected = false)
            currentSelected.remove(seatNumber)
            _selectedSeats.value = currentSelected
            _seatList.value = currentSeats
            return ToggleResult.DESELECTED
        } else {
            // Select
            if (currentSelected.size >= 3) {
                return ToggleResult.MAX_REACHED
            }
            currentSeats[seatIndex] = seat.copy(isSelected = true)
            currentSelected.add(seatNumber)
            _selectedSeats.value = currentSelected
            _seatList.value = currentSeats
            return ToggleResult.SELECTED
        }
    }
    
    fun bookSeats(userId: Int) {
        val seatsToBook = _selectedSeats.value ?: return
        
        viewModelScope.launch {
            seatsToBook.forEach { seatNum ->
                repository.bookTicket(Ticket(tripId = tripId, userId = userId, seatNumber = seatNum))
            }
            _bookingComplete.postValue(true)
        }
    }
    
    fun getSelectedCount(): Int = _selectedSeats.value?.size ?: 0
    
    fun getTotalPrice(): Double = getSelectedCount() * tripPrice
    
    fun getSelectedSeatsList(): List<Int> = _selectedSeats.value?.toList() ?: emptyList()
}

enum class ToggleResult {
    SELECTED, DESELECTED, ALREADY_BOOKED, MAX_REACHED, ERROR
}
