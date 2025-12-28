package com.example.mobileprogramming.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileprogramming.R
import com.example.mobileprogramming.databinding.ActivityTicketDetailBinding
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch

class TicketDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTicketDetailBinding
    private lateinit var repository: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTicketDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(applicationContext)

        val tripId = intent.getIntExtra("TRIP_ID", -1)
        val seatNums = intent.getIntegerArrayListExtra("SEAT_NUMS") ?: arrayListOf()

        lifecycleScope.launch {
            val trip = repository.getTripById(tripId)
            if (trip != null) {
                binding.tvDetailOriginDest.text = "${trip.origin} → ${trip.destination}"
                binding.tvDetailDate.text = formatDateTurkish(trip.date)
                binding.tvDetailTime.text = trip.time
                
                if (seatNums.size == 1) {
                    binding.tvSeatLabel.text = getString(R.string.seat)
                    binding.tvDetailSeat.text = seatNums[0].toString()
                } else {
                    binding.tvSeatLabel.text = getString(R.string.seats)
                    binding.tvDetailSeat.text = seatNums.joinToString(", ")
                }
                
                val totalPrice = trip.price * seatNums.size
                binding.tvDetailPrice.text = "${totalPrice.toInt()} TL"

                binding.btnShare.setOnClickListener {
                    shareTicket(trip.origin, trip.destination, trip.date, trip.time, seatNums)
                }
            }
        }

        binding.btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
            finish()
        }
    }
    
    private fun formatDateTurkish(dateStr: String): String {
        return try {
            val parts = dateStr.split("-")
            if (parts.size == 3) {
                val months = listOf("Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara")
                val day = parts[2].toInt()
                val month = parts[1].toInt()
                "$day ${months[month - 1]}"
            } else dateStr
        } catch (e: Exception) {
            dateStr
        }
    }

    private fun shareTicket(origin: String, dest: String, date: String, time: String, seats: List<Int>) {
        val seatsStr = seats.joinToString(", ")
        val shareText = getString(R.string.share_text, origin, dest, date, time, seatsStr)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_ticket)))
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        finish()
    }
}
