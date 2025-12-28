package com.example.mobileprogramming

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.mobileprogramming.repository.Repository

class ReservationApp : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Populate data once at app startup
        CoroutineScope(Dispatchers.IO).launch {
            val repository = Repository(applicationContext)
            repository.populateData()
        }
    }
}
