package com.example.mobileprogramming.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileprogramming.R
import com.example.mobileprogramming.databinding.ActivityAdminLoginBinding
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch

class AdminLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminLoginBinding
    private lateinit var repository: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(applicationContext)
        
        // Back button
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnAdminLogin.setOnClickListener {
            val username = binding.etAdminUsername.text.toString().trim()
            val password = binding.etAdminPassword.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                lifecycleScope.launch {
                    val user = repository.login(username)
                    if (user != null && user.password == password && user.isAdmin) {
                        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
                        prefs.edit()
                            .putInt("USER_ID", user.id)
                            .putString("USERNAME", user.username)
                            .putBoolean("IS_ADMIN", true)
                            .apply()

                        startActivity(Intent(this@AdminLoginActivity, AdminActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this@AdminLoginActivity, getString(R.string.access_denied), Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
