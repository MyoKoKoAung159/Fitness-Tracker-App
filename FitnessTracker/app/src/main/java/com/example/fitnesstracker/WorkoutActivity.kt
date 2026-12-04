package com.example.fitnesstracker

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fitnesstracker.data.db.AppDatabase
import com.example.fitnesstracker.databinding.ActivityWorkoutBinding
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WorkoutActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWorkoutBinding
    private var userId: Int = -1
    private lateinit var email: String
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkoutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = AppDatabase.getInstance(this)
        email = intent.getStringExtra("email") ?: ""
        userId = intent.getIntExtra("userId", -1)
        Log.d("WorkoutActivity", "onCreate: Received userId: $userId, email: $email")

        // 1.  CRUCIAL: Check userId and get user data *before* doing anything else.
        if (userId == -1) {
            handleInvalidUserId() // Extract this to a separate method
            return
        }

        // 2.  Fetch user data to confirm validity.
        lifecycleScope.launch(Dispatchers.IO) {
            val user = db.userDao().getUserById(userId)
            withContext(Dispatchers.Main) {
                if (user == null) {
                    handleInvalidUserId() // Use the helper method
                    return@withContext
                } else {
                    // User data is valid, proceed with setting up the activity.
                    setupActivity()
                }
            }
        }
    }

    private fun handleInvalidUserId() {
        Toast.makeText(this, "User ID is invalid. Please login again.", Toast.LENGTH_LONG).show()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun setupActivity() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.button_home -> {
                    val homeIntent = Intent(this@WorkoutActivity, HomeActivity::class.java)
                    homeIntent.putExtra("userId", userId)
                    homeIntent.putExtra("email", email)
                    startActivity(homeIntent)
                    finish()
                    true
                }
                R.id.button_activity -> {
                    true
                }
                else -> false
            }
        }

        binding.workoutTabLayout.addTab(binding.workoutTabLayout.newTab().setText("Run"))
        binding.workoutTabLayout.addTab(binding.workoutTabLayout.newTab().setText("Cycling"))
        binding.workoutTabLayout.addTab(binding.workoutTabLayout.newTab().setText("Weightlifting"))

        // Show default content
        supportFragmentManager.beginTransaction()
            .replace(R.id.workout_content_container, RunFragment.newInstance(userId)) // Pass userId
            .commit()

        // Tab selection listener
        binding.workoutTabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                Log.d("WorkoutActivity", "onTabSelected: ${tab.text}")
                val fragment = when (tab.position) {
                    0 -> RunFragment.newInstance(userId)
                    1 -> CyclingFragment.newInstance(userId)
                    2 -> WeightliftingFragment.newInstance(userId)
                    else -> RunFragment.newInstance(userId)
                }
                supportFragmentManager.beginTransaction()
                    .replace(R.id.workout_content_container, fragment)
                    .commit()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }
}

