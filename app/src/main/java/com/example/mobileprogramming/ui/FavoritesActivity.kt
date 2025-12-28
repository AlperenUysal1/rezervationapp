package com.example.mobileprogramming.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileprogramming.R
import com.example.mobileprogramming.databinding.ActivityFavoritesBinding
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch

class FavoritesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritesBinding
    private lateinit var repository: Repository
    private lateinit var tripAdapter: TripAdapter
    private var favoriteIds = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(applicationContext)

        // Back button
        binding.toolbar.setNavigationOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        // Load favorites from SharedPreferences
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        favoriteIds = prefs.getStringSet("FAVORITE_TRIPS", mutableSetOf())?.toMutableSet() ?: mutableSetOf()

        setupRecyclerView()
        loadFavorites()
    }

    private fun setupRecyclerView() {
        tripAdapter = TripAdapter(
            emptyList(),
            onTripClick = { trip ->
                val intent = Intent(this, SeatSelectionActivity::class.java)
                intent.putExtra("TRIP_ID", trip.id)
                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
            },
            onFavoriteClick = { trip ->
                toggleFavorite(trip.id.toString())
            }
        )
        tripAdapter.updateFavorites(favoriteIds)
        binding.rvFavorites.layoutManager = LinearLayoutManager(this)
        binding.rvFavorites.adapter = tripAdapter
    }

    private fun loadFavorites() {
        lifecycleScope.launch {
            if (favoriteIds.isEmpty()) {
                binding.emptyState.visibility = View.VISIBLE
                binding.rvFavorites.visibility = View.GONE
            } else {
                val allTrips = repository.getAllTrips()
                val favoriteTrips = allTrips.filter { favoriteIds.contains(it.id.toString()) }
                
                if (favoriteTrips.isEmpty()) {
                    binding.emptyState.visibility = View.VISIBLE
                    binding.rvFavorites.visibility = View.GONE
                } else {
                    binding.emptyState.visibility = View.GONE
                    binding.rvFavorites.visibility = View.VISIBLE
                    tripAdapter.updateList(favoriteTrips)
                    tripAdapter.updateFavorites(favoriteIds)
                }
            }
        }
    }

    private fun toggleFavorite(tripId: String) {
        if (favoriteIds.contains(tripId)) {
            favoriteIds.remove(tripId)
        } else {
            favoriteIds.add(tripId)
        }
        
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        prefs.edit().putStringSet("FAVORITE_TRIPS", favoriteIds).apply()
        
        // Reload favorites
        loadFavorites()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
