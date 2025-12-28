package com.example.mobileprogramming.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mobileprogramming.data.dao.CityDao
import com.example.mobileprogramming.data.dao.TicketDao
import com.example.mobileprogramming.data.dao.TripDao
import com.example.mobileprogramming.data.dao.UserDao
import com.example.mobileprogramming.data.entity.City
import com.example.mobileprogramming.data.entity.Ticket
import com.example.mobileprogramming.data.entity.Trip
import com.example.mobileprogramming.data.entity.User

@Database(entities = [User::class, Trip::class, Ticket::class, City::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun tripDao(): TripDao
    abstract fun ticketDao(): TicketDao
    abstract fun cityDao(): CityDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
