package com.example.mobileprogramming.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileprogramming.R
import com.example.mobileprogramming.data.entity.User
import com.example.mobileprogramming.databinding.ActivityRegisterBinding
import com.example.mobileprogramming.repository.Repository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var repository: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(applicationContext)

        // Back button
        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
        }

        binding.btnRegister.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val username = binding.etRegUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val password = binding.etRegPassword.text.toString()

            // Validation
            when {
                fullName.isEmpty() -> {
                    showError(getString(R.string.error_empty_name))
                }
                username.isEmpty() -> {
                    showError(getString(R.string.error_empty_username))
                }
                password.isEmpty() -> {
                    showError(getString(R.string.error_empty_password))
                }
                password.length < 3 -> {
                    showError(getString(R.string.error_short_password))
                }
                else -> {
                    lifecycleScope.launch {
                        val existingUser = repository.login(username)
                        if (existingUser == null) {
                            repository.register(User(
                                username = username, 
                                password = password,
                                fullName = fullName,
                                email = email,
                                phone = phone
                            ))
                            showSuccess(getString(R.string.user_created))
                            // Delay finish to show the snackbar
                            binding.root.postDelayed({
                                finish()
                                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
                            }, 1500)
                        } else {
                            showError(getString(R.string.username_exists))
                        }
                    }
                }
            }
        }
    }
    
    private fun showSuccess(message: String) {
        Snackbar.make(binding.coordinatorLayout, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(getColor(R.color.success_color))
            .setTextColor(getColor(R.color.white))
            .show()
    }
    
    private fun showError(message: String) {
        Snackbar.make(binding.coordinatorLayout, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(getColor(R.color.error_color))
            .setTextColor(getColor(R.color.white))
            .show()
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
