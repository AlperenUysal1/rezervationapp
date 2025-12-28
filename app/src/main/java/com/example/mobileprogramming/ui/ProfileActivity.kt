package com.example.mobileprogramming.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileprogramming.R
import com.example.mobileprogramming.databinding.ActivityProfileBinding
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var repository: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(applicationContext)
        
        // Back button
        binding.toolbar.setNavigationOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }
        
        loadProfile()
        
        // Reservations card click
        binding.cardReservations.setOnClickListener {
            startActivity(Intent(this, ReservationHistoryActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
        
        // Favorites card click
        binding.cardFavorites.setOnClickListener {
            startActivity(Intent(this, FavoritesActivity::class.java))
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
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
    
    override fun onResume() {
        super.onResume()
        loadProfile() // Refresh when coming back
    }
    
    private fun loadProfile() {
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        val username = prefs.getString("USERNAME", getString(R.string.username))
        val isAdmin = prefs.getBoolean("IS_ADMIN", false)
        val userId = prefs.getInt("USER_ID", -1)
        
        binding.tvUsername.text = username
        binding.tvUserType.text = if (isAdmin) getString(R.string.administrator) else getString(R.string.passenger)
        
        val favorites = prefs.getStringSet("FAVORITE_TRIPS", emptySet())
        binding.tvFavorites.text = (favorites?.size ?: 0).toString()
        
        if (userId != -1) {
            lifecycleScope.launch {
                val tickets = repository.getTicketsForUser(userId)
                binding.tvTotalReservations.text = tickets.size.toString()
            }
        }
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
