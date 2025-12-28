package com.example.mobileprogramming.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileprogramming.R
import com.example.mobileprogramming.databinding.ActivityHistoryBinding
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch

class ReservationHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var repository: Repository
    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(applicationContext)
        
        // Back button
        binding.toolbar.setNavigationOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        historyAdapter = HistoryAdapter(emptyList()) { historyItem ->
            showCancelDialog(historyItem)
        }
        binding.rvHistory.adapter = historyAdapter

        loadHistory()
    }

    private fun showCancelDialog(historyItem: HistoryItem) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.cancel_reservation))
            .setMessage(getString(R.string.cancel_confirm_message, 
                historyItem.trip.origin, 
                historyItem.trip.destination, 
                historyItem.ticket.seatNumber))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                cancelTicket(historyItem)
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }

    private fun cancelTicket(historyItem: HistoryItem) {
        lifecycleScope.launch {
            repository.cancelTicket(historyItem.ticket)
            Toast.makeText(this@ReservationHistoryActivity, getString(R.string.reservation_cancelled), Toast.LENGTH_SHORT).show()
            loadHistory()
        }
    }

    private fun loadHistory() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val userId = prefs.getInt("USER_ID", -1)

        if (userId != -1) {
            lifecycleScope.launch {
                val tickets = repository.getTicketsForUser(userId)
                val historyList = mutableListOf<HistoryItem>()

                for (ticket in tickets) {
                    val trip = repository.getTripById(ticket.tripId)
                    if (trip != null) {
                        historyList.add(HistoryItem(ticket, trip))
                    }
                }
                
                historyList.sortByDescending { it.ticket.id }
                historyAdapter.updateList(historyList)
                
                if (historyList.isEmpty()) {
                    binding.rvHistory.visibility = View.GONE
                    binding.tvEmptyState.visibility = View.VISIBLE
                } else {
                    binding.rvHistory.visibility = View.VISIBLE
                    binding.tvEmptyState.visibility = View.GONE
                }
            }
        }
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
