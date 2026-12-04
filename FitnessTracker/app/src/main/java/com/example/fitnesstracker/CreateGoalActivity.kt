package com.example.fitnesstracker

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fitnesstracker.data.db.AppDatabase
import com.example.fitnesstracker.data.db.entity.FitnessGoal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class CreateGoalActivity : AppCompatActivity() {

    // Removed goalNameSpinner
    private lateinit var goalTargetValueEditText: EditText
    private lateinit var goalTargetUnitEditText: EditText
    private lateinit var goalStartDateEditText: EditText
    private lateinit var goalEndDateEditText: EditText
    private lateinit var saveGoalButton: Button
    private lateinit var db: AppDatabase
    private var userId: Int = -1
    // Removed goalName variable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_goal)

        // Initialize UI elements
        goalTargetValueEditText = findViewById(R.id.goal_target_value_edit_text)
        goalTargetUnitEditText = findViewById(R.id.goal_target_unit_edit_text)
        goalStartDateEditText = findViewById(R.id.goal_start_date_edit_text)
        goalEndDateEditText = findViewById(R.id.goal_end_date_edit_text)
        saveGoalButton = findViewById(R.id.save_goal_button)
        db = AppDatabase.getInstance(this)
        userId = intent.getIntExtra("userId", -1)

        if (userId == -1) {
            Toast.makeText(this, "Error: User ID not found", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Removed Spinner population and listener

        // Set click listener for the save button
        saveGoalButton.setOnClickListener {
            saveFitnessGoal()
        }
    }

    private fun saveFitnessGoal() {
        // Get input values
        val targetValueStr = goalTargetValueEditText.text.toString().trim()
        val targetUnit = goalTargetUnitEditText.text.toString().trim()
        val startDateStr = goalStartDateEditText.text.toString().trim()
        val endDateStr = goalEndDateEditText.text.toString().trim()

        // Basic input validation
        if (targetValueStr.isEmpty() || targetUnit.isEmpty() || startDateStr.isEmpty() || endDateStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val targetValue = targetValueStr.toFloatOrNull()
        if (targetValue == null) {
            Toast.makeText(this, "Invalid target value", Toast.LENGTH_SHORT).show()
            return
        }

        // Parse dates
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val startDate: Date? = try {
            dateFormat.parse(startDateStr)
        } catch (e: Exception) {
            Toast.makeText(this, "Invalid start date format (yyyy-MM-dd)", Toast.LENGTH_SHORT).show()
            return
        }

        val endDate: Date? = try {
            dateFormat.parse(endDateStr)
        } catch (e: Exception) {
            Toast.makeText(this, "Invalid end date format (yyyy-MM-dd)", Toast.LENGTH_SHORT).show()
            return
        }

        if (endDate != null && startDate != null && endDate.before(startDate)) {
            Toast.makeText(this, "End date cannot be before start date", Toast.LENGTH_SHORT).show()
            return
        }

        // Create FitnessGoal object (without goalType)
        val fitnessGoal = FitnessGoal(
            userId = userId,
            targetValue = targetValue,
            targetUnit = targetUnit,
            startDate = startDate!!,
            endDate = endDate!!
        )

        // Save to database using coroutines
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                db.FitnessGoalDao().insertFitnessGoal(fitnessGoal)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@CreateGoalActivity, "Goal saved successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } catch (e: Exception) {
                Log.e("CreateGoalActivity", "Error saving goal: ${e.message}")
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@CreateGoalActivity, "Failed to save goal: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}