package com.example.mobileprogramming.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileprogramming.R
import com.example.mobileprogramming.data.entity.Trip
import com.example.mobileprogramming.databinding.ActivityAdminBinding
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private lateinit var repository: Repository
    private var selectedTripType = "BUS"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(applicationContext)

        // Back button
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        updateStats()
        
        // Trip type spinner with dark theme
        val tripTypes = arrayOf(getString(R.string.bus), getString(R.string.flight))
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tripTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTripType.adapter = adapter
        binding.spinnerTripType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedTripType = if (position == 0) "BUS" else "FLIGHT"
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        
        // Configure EditText for Turkish keyboard support
        configureTurkishInput()
        
        // Date Picker
        binding.etDate.setOnClickListener { showDatePicker() }
        
        // Time Picker
        binding.etTime.setOnClickListener { showTimePicker() }

        binding.btnAddTrip.setOnClickListener {
            val origin = binding.etOrigin.text.toString().trim()
            val dest = binding.etDestination.text.toString().trim()
            val date = binding.etDate.text.toString()
            val time = binding.etTime.text.toString()
            val priceStr = binding.etPrice.text.toString()

            if (origin.isNotEmpty() && dest.isNotEmpty() && date.isNotEmpty() && time.isNotEmpty() && priceStr.isNotEmpty()) {
                val price = priceStr.toDoubleOrNull()
                if (price != null) {
                    val totalSeats = if (selectedTripType == "FLIGHT") 150 else 40
                    lifecycleScope.launch {
                        repository.addTrip(
                            Trip(
                                origin = origin,
                                destination = dest,
                                date = date,
                                time = time,
                                price = price,
                                totalSeats = totalSeats,
                                tripType = selectedTripType
                            )
                        )
                        Toast.makeText(this@AdminActivity, getString(R.string.trip_published), Toast.LENGTH_SHORT).show()
                        clearFields()
                        updateStats()
                    }
                } else {
                    Toast.makeText(this, getString(R.string.invalid_price), Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.btnDeleteTrip.setOnClickListener {
            val idStr = binding.etDeleteTripId.text.toString()
            if (idStr.isNotEmpty()) {
                val id = idStr.toIntOrNull()
                if (id != null) {
                    lifecycleScope.launch {
                        val trip = repository.getTripById(id)
                        if (trip != null) {
                            repository.deleteTrip(trip)
                            Toast.makeText(this@AdminActivity, getString(R.string.trip_deleted), Toast.LENGTH_SHORT).show()
                            binding.etDeleteTripId.text.clear()
                            updateStats()
                        } else {
                            Toast.makeText(this@AdminActivity, getString(R.string.trip_not_found), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
        
        binding.btnLogout.setOnClickListener {
            val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
            prefs.edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
    
    private fun configureTurkishInput() {
        // Use TYPE_CLASS_TEXT without suggestions for Turkish support
        val turkishInputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
        
        binding.etOrigin.inputType = turkishInputType
        binding.etDestination.inputType = turkishInputType
        
        // Set Turkish locale hint
        binding.etOrigin.imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI
        binding.etDestination.imeOptions = android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI
    }
    
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, R.style.DarkDatePickerTheme, { _, year, month, day ->
            binding.etDate.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day))
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.minDate = System.currentTimeMillis()
        }.show()
    }
    
    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        TimePickerDialog(this, R.style.DarkTimePickerTheme, { _, hour, minute ->
            binding.etTime.setText(String.format(Locale.US, "%02d:%02d", hour, minute))
        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
    }
    
    private fun updateStats() {
        lifecycleScope.launch {
            val trips = repository.getAllTrips()
            binding.tvTotalTrips.text = trips.size.toString()
            val dummyRevenue = trips.sumOf { it.price } * 5
            binding.tvRevenue.text = "${dummyRevenue.toInt()} TL" 
        }
    }

    private fun clearFields() {
        binding.etOrigin.text.clear()
        binding.etDestination.text.clear()
        binding.etDate.text.clear()
        binding.etTime.text.clear()
        binding.etPrice.text.clear()
    }
}
