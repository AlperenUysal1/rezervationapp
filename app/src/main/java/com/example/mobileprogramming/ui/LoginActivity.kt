package com.example.mobileprogramming.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileprogramming.R
import com.example.mobileprogramming.databinding.ActivityLoginBinding
import com.example.mobileprogramming.repository.Repository
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var repository: Repository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = Repository(applicationContext)
        val prefs = getSharedPreferences("user_session", MODE_PRIVATE)
        
        // Check if already logged in
        val savedUserId = prefs.getInt("USER_ID", -1)
        if (savedUserId != -1) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                lifecycleScope.launch {
                    val user = repository.login(username)
                    if (user != null && user.password == password) {
                        prefs.edit()
                            .putInt("USER_ID", user.id)
                            .putString("USERNAME", user.username)
                            .putBoolean("IS_ADMIN", user.isAdmin)
                            .apply()

                        if (user.isAdmin) {
                            startActivity(Intent(this@LoginActivity, AdminActivity::class.java))
                        } else {
                            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        }
                        finish()
                    } else {
                        Toast.makeText(this@LoginActivity, getString(R.string.invalid_credentials), Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, getString(R.string.fill_all_fields), Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvAdminLogin.setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }
    }
}
