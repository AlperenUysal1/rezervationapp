package com.example.mobileprogramming.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileprogramming.R
import com.example.mobileprogramming.data.entity.City
import com.example.mobileprogramming.data.entity.Trip
import com.example.mobileprogramming.databinding.ActivityMainBinding
import com.example.mobileprogramming.databinding.DialogCityPickerBinding
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var repository: Repository
    private lateinit var tripAdapter: TripAdapter

    private var currentTrips = listOf<Trip>()
    private var allTrips = listOf<Trip>()
    private var favoriteIds = mutableSetOf<String>()
    private var selectedOrigin: String = ""
    private var selectedDestination: String = ""
    private var currentTripType: String = "BUS" // BUS or FLIGHT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(applicationContext)

        // Load Favorites & User Info
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val savedFavs = prefs.getStringSet("FAVORITE_TRIPS", emptySet())
        favoriteIds = savedFavs?.toMutableSet() ?: mutableSetOf()

        val username = prefs.getString("USERNAME", "Kullanıcı")
        binding.tvWelcome.text = getString(R.string.welcome) + ", $username!"

        // Setup RecyclerView
        binding.rvTrips.layoutManager = LinearLayoutManager(this)
        tripAdapter = TripAdapter(
            emptyList(), 
            onTripClick = { trip ->
                val intent = Intent(this, SeatSelectionActivity::class.java)
                intent.putExtra("TRIP_ID", trip.id)
                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            },
            onFavoriteClick = { trip ->
                toggleFavorite(trip)
            }
        )
        binding.rvTrips.adapter = tripAdapter
        tripAdapter.updateFavorites(favoriteIds)

        // Load initial data
        loadTrips()

        // City Picker for Origin
        binding.etSearchOrigin.isFocusable = false
        binding.etSearchOrigin.setOnClickListener {
            showCityPicker { city ->
                selectedOrigin = city.name
                binding.etSearchOrigin.setText(city.name)
            }
        }

        // City Picker for Destination
        binding.etSearchDestination.isFocusable = false
        binding.etSearchDestination.setOnClickListener {
            showCityPicker { city ->
                selectedDestination = city.name
                binding.etSearchDestination.setText(city.name)
            }
        }

        binding.btnSearch.setOnClickListener {
            searchTrips()
        }
        
        binding.btnFilter.setOnClickListener {
            showFilterDialog()
        }
        
        binding.btnMyTickets.setOnClickListener {
            startActivity(Intent(this, ReservationHistoryActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
        
        binding.btnLogout.setOnClickListener {
            prefs.edit().clear().apply()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
        
        // Tab switching for Bus/Flight
        setupTabs()
        
        // Bottom Navigation
        binding.bottomNav.selectedItemId = R.id.nav_home
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_tickets -> {
                    startActivity(Intent(this, ReservationHistoryActivity::class.java))
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                    true
                }
                else -> false
            }
        }
    }
    
    private fun setupTabs() {
        // Find tabs by their IDs - assuming they exist in layout
        val tabBus = binding.root.findViewById<TextView>(R.id.tabBus)
        val tabFlight = binding.root.findViewById<TextView>(R.id.tabFlight)
        
        tabBus?.setOnClickListener {
            currentTripType = "BUS"
            updateTabStyles(tabBus, tabFlight)
            filterByType()
        }
        
        tabFlight?.setOnClickListener {
            currentTripType = "FLIGHT"
            updateTabStyles(tabFlight, tabBus)
            filterByType()
        }
    }
    
    private fun updateTabStyles(selected: TextView?, unselected: TextView?) {
        selected?.apply {
            setTextColor(getColor(R.color.brand_primary))
            setBackgroundResource(R.drawable.bg_input_field)
        }
        unselected?.apply {
            setTextColor(getColor(R.color.text_secondary))
            background = null
        }
    }
    
    private fun filterByType() {
        currentTrips = allTrips.filter { it.tripType == currentTripType }
        tripAdapter.updateList(currentTrips)
    }
    
    private fun showCityPicker(onCitySelected: (City) -> Unit) {
        val dialogBinding = DialogCityPickerBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()
        
        var allCities = listOf<City>()
        val turkishLocale = java.util.Locale("tr", "TR")
        
        val cityAdapter = CityAdapter(emptyList()) { city ->
            onCitySelected(city)
            dialog.dismiss()
        }
        
        dialogBinding.rvCities.layoutManager = LinearLayoutManager(this)
        dialogBinding.rvCities.adapter = cityAdapter
        
        // Load all cities once
        lifecycleScope.launch {
            allCities = repository.getAllCities()
            cityAdapter.updateList(allCities)
        }
        
        // Turkish-aware search filter
        dialogBinding.etCitySearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim() ?: ""
                if (query.isEmpty()) {
                    cityAdapter.updateList(allCities)
                } else {
                    // Turkish locale-aware lowercase for proper İ/ı handling
                    val queryLower = query.lowercase(turkishLocale)
                    val filtered = allCities.filter { city ->
                        city.name.lowercase(turkishLocale).contains(queryLower)
                    }
                    cityAdapter.updateList(filtered)
                }
            }
        })
        
        dialog.show()
    }
    
    private fun toggleFavorite(trip: Trip) {
        val id = trip.id.toString()
        if (favoriteIds.contains(id)) {
            favoriteIds.remove(id)
        } else {
            favoriteIds.add(id)
        }
        tripAdapter.updateFavorites(favoriteIds)
        
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        prefs.edit().putStringSet("FAVORITE_TRIPS", favoriteIds).apply()
    }
    
    private fun showFilterDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_filter, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
            
        val btnApply = dialogView.findViewById<android.widget.Button>(R.id.btnApplyFilter)
        val rbPriceAsc = dialogView.findViewById<android.widget.RadioButton>(R.id.rbPriceAsc)
        val rbPriceDesc = dialogView.findViewById<android.widget.RadioButton>(R.id.rbPriceDesc)
        val cbMorning = dialogView.findViewById<android.widget.CheckBox>(R.id.cbMorning)
        val cbAfternoon = dialogView.findViewById<android.widget.CheckBox>(R.id.cbAfternoon)
        val cbEvening = dialogView.findViewById<android.widget.CheckBox>(R.id.cbEvening)
        
        btnApply.setOnClickListener {
            applyFilters(rbPriceAsc.isChecked, rbPriceDesc.isChecked, cbMorning.isChecked, cbAfternoon.isChecked, cbEvening.isChecked)
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    private fun applyFilters(sortAsc: Boolean, sortDesc: Boolean, morning: Boolean, afternoon: Boolean, evening: Boolean) {
        var filteredList = currentTrips.toMutableList()
        
        if (morning || afternoon || evening) {
            filteredList = filteredList.filter { 
                val hour = it.time.split(":")[0].toIntOrNull() ?: 0
                val isMorning = morning && (hour in 6..11)
                val isAfternoon = afternoon && (hour in 12..17)
                val isEvening = evening && (hour in 18..23)
                isMorning || isAfternoon || isEvening
            }.toMutableList()
        }
        
        if (sortAsc) {
            filteredList.sortBy { it.price }
        } else if (sortDesc) {
            filteredList.sortByDescending { it.price }
        }
        
        tripAdapter.updateList(filteredList)
    }
    
    override fun onResume() {
        super.onResume()
        binding.bottomNav.selectedItemId = R.id.nav_home
        loadTrips()
    }

    private fun loadTrips() {
        lifecycleScope.launch {
            allTrips = repository.getAllTrips()
            currentTrips = allTrips.filter { it.tripType == currentTripType }
            tripAdapter.updateList(currentTrips)
        }
    }
    
    private fun searchTrips() {
        lifecycleScope.launch {
            var trips = allTrips.filter { it.tripType == currentTripType }
            
            if (selectedOrigin.isNotEmpty()) {
                trips = trips.filter { it.origin.equals(selectedOrigin, ignoreCase = true) }
            }
            if (selectedDestination.isNotEmpty()) {
                trips = trips.filter { it.destination.equals(selectedDestination, ignoreCase = true) }
            }
            
            currentTrips = trips
            tripAdapter.updateList(trips)
        }
    }
}
