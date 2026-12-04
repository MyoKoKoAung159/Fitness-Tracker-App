package com.example.fitnesstracker

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fitnesstracker.data.db.AppDatabase
import com.example.fitnesstracker.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    private lateinit var email: String
    private var userId: Int = -1
    private lateinit var db: AppDatabase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = AppDatabase.getInstance(this)
        email = intent.getStringExtra("email") ?: ""
        lifecycleScope.launch {
            userId = getUserIdFromDatabase(email)
            Log.d("MainActivity", "Fetched userId: $userId for email: $email")
            updateUI()
        }

        // Set the button click listener OUTSIDE the coroutine
        binding.MainBtn.setOnClickListener {
            if (userId != -1) {
                val intent = Intent(this@MainActivity, HomeActivity::class.java)
                intent.putExtra("email", email)
                intent.putExtra("userId", userId)
                startActivity(intent)
                finish()
            } else {
                // You can show a toast or dialog indicating it's still loading
                Toast.makeText(this, "Please wait, loading user data...", Toast.LENGTH_SHORT).show()
            }
        }

    }
    private suspend fun getUserIdFromDatabase(email: String): Int {
        //  Use Room to query the user ID.  This should be done on a background thread.
        return db.userDao().getUserIdByEmail(email) ?: -1
    }

    // Add this method to expose the user ID
    fun getUserId(): Int {
        return userId
    }
    private fun updateUI() {
        // Update UI here once userId is loaded
        if (userId == -1) {
            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
        } else {
            // Continue with UI setup if userId is valid
        }
    }
}