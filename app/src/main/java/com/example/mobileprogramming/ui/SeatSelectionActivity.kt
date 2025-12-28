package com.example.mobileprogramming.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mobileprogramming.R
import com.example.mobileprogramming.databinding.ActivitySeatSelectionBinding

class SeatSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeatSelectionBinding
    private lateinit var seatAdapter: SeatAdapter
    private val viewModel: SeatSelectionViewModel by viewModels()
    private var tripId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySeatSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tripId = intent.getIntExtra("TRIP_ID", -1)

        // Back button
        binding.toolbar.setNavigationOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        setupRecyclerView()
        setupObservers()
        
        if (savedInstanceState == null) {
            viewModel.loadTripAndSeats(tripId)
        } else if (viewModel.tripId == -1) {
            viewModel.loadTripAndSeats(tripId)
        }
        
        binding.btnConfirmSelection.setOnClickListener {
            if (viewModel.getSelectedCount() > 0) {
                confirmBooking()
            } else {
                Toast.makeText(this, getString(R.string.select_at_least_one), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        binding.rvSeats.layoutManager = GridLayoutManager(this, 4)
        seatAdapter = SeatAdapter(emptyList()) { seat ->
            handleSeatSelection(seat)
        }
        binding.rvSeats.adapter = seatAdapter
    }
    
    private fun setupObservers() {
        viewModel.trip.observe(this) { trip ->
            if (trip != null) {
                binding.tvTripInfo.text = "${trip.origin} → ${trip.destination}\n${trip.date} • ${trip.time}"
            }
        }
        
        viewModel.seatList.observe(this) { seats ->
            seatAdapter.updateSeats(seats)
        }
        
        viewModel.selectedSeats.observe(this) { selected ->
            updateFooter()
        }
        
        viewModel.bookingComplete.observe(this) { complete ->
            if (complete) {
                Toast.makeText(this, getString(R.string.booking_success), Toast.LENGTH_SHORT).show()
                navigateToTicketDetail()
            }
        }
    }

    private fun handleSeatSelection(seat: Seat) {
        when (viewModel.toggleSeat(seat.number)) {
            ToggleResult.ALREADY_BOOKED -> {
                AlertDialog.Builder(this)
                    .setMessage(getString(R.string.seat_occupied, seat.number))
                    .setPositiveButton(getString(R.string.ok), null)
                    .show()
            }
            ToggleResult.MAX_REACHED -> {
                Toast.makeText(this, getString(R.string.max_seats), Toast.LENGTH_LONG).show()
            }
            ToggleResult.SELECTED -> {
                Toast.makeText(this, getString(R.string.selected_seat, seat.number), Toast.LENGTH_SHORT).show()
            }
            ToggleResult.DESELECTED -> {
                Toast.makeText(this, getString(R.string.removed_seat, seat.number), Toast.LENGTH_SHORT).show()
            }
            ToggleResult.ERROR -> {}
        }
    }
    
    private fun updateFooter() {
        val count = viewModel.getSelectedCount()
        binding.tvSelectedCount.text = "$count ${getString(R.string.seat)} ${if (count > 1) "Seçildi" else "Seçildi"}"
        binding.tvTotalPrice.text = "${getString(R.string.total_price).replace("%s", viewModel.getTotalPrice().toString())}"
    }
    
    private fun confirmBooking() {
        val count = viewModel.getSelectedCount()
        val price = viewModel.getTotalPrice()
        
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.confirm_booking))
            .setMessage(getString(R.string.confirm_booking_message, count, price.toString()))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                bookSeats()
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }

    private fun bookSeats() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val userId = prefs.getInt("USER_ID", -1)

        if (userId != -1) {
            viewModel.bookSeats(userId)
        }
    }

    private fun navigateToTicketDetail() {
        val selectedSeats = viewModel.getSelectedSeatsList()
        if (selectedSeats.isNotEmpty()) {
            val intent = Intent(this, TicketDetailActivity::class.java)
            intent.putExtra("TRIP_ID", tripId)
            intent.putIntegerArrayListExtra("SEAT_NUMS", ArrayList(selectedSeats))
            startActivity(intent)
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            finish()
        }
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
