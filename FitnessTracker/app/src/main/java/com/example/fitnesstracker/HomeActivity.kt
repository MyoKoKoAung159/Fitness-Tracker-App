package com.example.fitnesstracker

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.fitnesstracker.data.db.AppDatabase
import com.example.fitnesstracker.databinding.ActivityHomeBinding
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.mikhaellopez.circularprogressbar.CircularProgressBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*
import java.text.SimpleDateFormat

class HomeActivity : AppCompatActivity() {
    lateinit var binding: ActivityHomeBinding
    private lateinit var email: String
    private var userId: Int = -1
    private lateinit var db: AppDatabase

    // New UI elements for displaying calorie goal progress
    private lateinit var goalCaloriesProgressBar: CircularProgressBar
    private lateinit var currentCaloriesProgressBar: CircularProgressBar
    private lateinit var goalCaloriesTextView: TextView
    private lateinit var currentCaloriesTextView: TextView
    private lateinit var noGoalTextView: TextView
    private var hasCalorieGoal = false
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private lateinit var activityCaloriesBarChart: BarChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set toolbar
        setSupportActionBar(binding.toolbar)
        db = AppDatabase.getInstance(this)
        email = intent.getStringExtra("email") ?: ""
        userId = intent.getIntExtra("userId", -1)
        Log.d("HomeActivity", "Received userId: $userId")

        // Initialize new UI elements
        goalCaloriesProgressBar = findViewById(R.id.goalCaloriesProgressBar)
        currentCaloriesProgressBar = findViewById(R.id.currentCaloriesProgressBar)
        goalCaloriesTextView = findViewById(R.id.goalCaloriesTextView)
        currentCaloriesTextView = findViewById(R.id.currentCaloriesTextView)
        noGoalTextView = findViewById(R.id.noGoalTextView)
        val setGoalButton = findViewById<Button>(R.id.create_goal_button)
        activityCaloriesBarChart = findViewById(R.id.activityCaloriesBarChart)
        configureBarChart()

        lifecycleScope.launch(Dispatchers.IO) {
            val user = db.userDao().getUserByEmail(email)
            withContext(Dispatchers.Main) {
                user?.let {
                    // Fetch and display calorie goal progress
                    fetchAndDisplayCalorieGoalProgress()
                    fetchAndDisplayActivityCalories()
                } ?: run {
                    Toast.makeText(this@HomeActivity, "Error: User data not found", Toast.LENGTH_LONG)
                        .show()
                }
            }
        }

        // Drawer toggle (hamburger menu)
        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Bottom Navigation
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.button_home -> {
                    if (!hasCalorieGoal) {
                        Toast.makeText(
                            this@HomeActivity,
                            "Please create a calorie goal first",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnItemSelectedListener false // Added to prevent navigation
                    }
                    true
                }
                R.id.button_activity -> {
                    val workIntent = Intent(this@HomeActivity, WorkoutActivity::class.java)
                    workIntent.putExtra("userId", userId)
                    workIntent.putExtra("email", email)
                    startActivity(workIntent)
                    true
                }
                else -> false
            }
        }
        binding.navigationDrawer.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_edit -> {
                    startActivity(Intent(this, EditActivity::class.java).putExtra("email", email))
                    binding.drawerLayout.closeDrawers()
                    true
                }
                R.id.nav_logout -> {
                    Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        // Set OnClickListener for the button.
        setGoalButton.setOnClickListener {
            // Start the CreateGoalActivity
            val intent = Intent(this, CreateGoalActivity::class.java)
            intent.putExtra("userId", userId) // Pass the user ID
            startActivity(intent)
        }
    }
    private fun configureBarChart() {
        activityCaloriesBarChart.description.isEnabled = false
        activityCaloriesBarChart.setDrawGridBackground(false)
        activityCaloriesBarChart.setPinchZoom(false)
        activityCaloriesBarChart.setScaleEnabled(false)
        activityCaloriesBarChart.xAxis.setDrawGridLines(false)
        activityCaloriesBarChart.axisLeft.setDrawGridLines(false)
        activityCaloriesBarChart.axisRight.setDrawGridLines(false)
        activityCaloriesBarChart.xAxis.labelRotationAngle = 0f
    }
    private fun fetchAndDisplayActivityCalories() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val calendar = Calendar.getInstance()
                val today = calendar.time
                val dayFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val todayString = dayFormat.format(today)

                Log.d("HomeActivity", "Fetching activity data for: $todayString")

                val activities = db.activityDao().getActivitiesListByUserId(userId)
                    .filter { dayFormat.format(Date(it.date_time)) == todayString }
                    .sortedBy { it.activity_type } // Sort by activity type for consistent stacking

                Log.d("HomeActivity", "Fetched activities for today: $activities")

                val dailyCalories = mutableMapOf<String, Double>()

                for (activity in activities) {
                    val activityType = activity.activity_type?.lowercase(Locale.getDefault()) ?: "unknown"
                    val calories = activity.calories_burned?.toDouble() ?: 0.0
                    dailyCalories[activityType] = (dailyCalories[activityType] ?: 0.0) + calories
                }

                Log.d("HomeActivity", "Today's Calories: $dailyCalories")

                val barEntries = ArrayList<BarEntry>()
                val xLabels = ArrayList<String>()
                val stackColors = intArrayOf(
                    ContextCompat.getColor(this@HomeActivity, R.color.white),
                    ContextCompat.getColor(this@HomeActivity, R.color.black),
                    ContextCompat.getColor(this@HomeActivity, R.color.red)
                )
                val labelOrder = arrayOf("running", "cycling", "weightlifting")
                val yValues = FloatArray(labelOrder.size)

                for ((index, activityLabel) in labelOrder.withIndex()) {
                    yValues[index] = (dailyCalories[activityLabel] ?: 0.0).toFloat()
                }

                barEntries.add(BarEntry(0f, yValues))
                xLabels.add(todayString.substring(5)) // Display only month-day

                Log.d("HomeActivity", "Bar Entries (today): $barEntries")
                Log.d("HomeActivity", "X-Axis Labels: $xLabels")

                val dataSet = BarDataSet(barEntries, "Calories Burned")
                dataSet.colors = stackColors.toList()
                dataSet.stackLabels = arrayOf("Running", "Cycling", "WeightLifting")

                val barData = BarData(dataSet)
                barData.barWidth = 0.8f

                withContext(Dispatchers.Main) {
                    activityCaloriesBarChart.data = barData

                    val xAxis = activityCaloriesBarChart.xAxis
                    xAxis.valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(xLabels)
                    xAxis.position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
                    xAxis.setDrawLabels(true)
                    xAxis.granularity = 1f
                    xAxis.setDrawGridLines(false) // Remove vertical grid lines

                    activityCaloriesBarChart.axisLeft.setDrawGridLines(false) // Remove horizontal grid lines
                    activityCaloriesBarChart.axisRight.isEnabled = false
                    activityCaloriesBarChart.description.isEnabled = false // Remove description label

                    activityCaloriesBarChart.legend.isEnabled = true
                    activityCaloriesBarChart.legend.verticalAlignment = com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM
                    activityCaloriesBarChart.legend.horizontalAlignment = com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER
                    activityCaloriesBarChart.legend.orientation = com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL
                    activityCaloriesBarChart.legend.setDrawInside(false)

                    activityCaloriesBarChart.animateY(1500)
                    activityCaloriesBarChart.invalidate()
                }

            } catch (e: Exception) {
                Log.e("HomeActivity", "Error fetching today's activity data: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@HomeActivity,
                        "Error fetching today's activity data for graph: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }


    private fun fetchAndDisplayCalorieGoalProgress() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Get the user's calorie goals
                val calorieGoals = db.FitnessGoalDao().getFitnessGoalsByUserId(userId)
                Log.d("HomeActivity", "All calorie goals for user $userId: $calorieGoals") // Log all goals

                // Find the latest calorie goal
                val calorieGoal = calorieGoals.maxByOrNull { it.startDate } // Changed to startDate

                Log.d("HomeActivity", "Latest calorieGoal: $calorieGoal")

                if (calorieGoal == null) {
                    withContext(Dispatchers.Main) {
                        goalCaloriesProgressBar.visibility = View.GONE
                        currentCaloriesProgressBar.visibility = View.GONE
                        goalCaloriesTextView.visibility = View.GONE
                        currentCaloriesTextView.visibility = View.GONE
                        noGoalTextView.visibility = View.VISIBLE
                        hasCalorieGoal = false
                    }
                    return@launch
                } else {
                    withContext(Dispatchers.Main) {
                        goalCaloriesProgressBar.visibility = View.VISIBLE
                        currentCaloriesProgressBar.visibility = View.VISIBLE
                        goalCaloriesTextView.visibility = View.VISIBLE
                        currentCaloriesTextView.visibility = View.VISIBLE
                        noGoalTextView.visibility = View.GONE
                        hasCalorieGoal = true
                    }
                }

                val calendar = Calendar.getInstance()
                calendar.time = calorieGoal.startDate // Use the goal's start date
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                val startOfWeek = calendar.time

                calendar.time = calorieGoal.endDate
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                val endOfWeek = calendar.time

                Log.d("HomeActivity", "Start of Week: ${dateFormat.format(startOfWeek)}")
                Log.d("HomeActivity", "End of Week: ${dateFormat.format(endOfWeek)}")

                // Get the user's activities for the week
                val activities = db.activityDao().getActivitiesListByUserId(userId)
                    .filter {
                        val activityDate = Date(it.date_time)
                        activityDate in startOfWeek..endOfWeek
                    }

                // Calculate total calories burned
                val totalCaloriesBurned = activities.sumOf { it.calories_burned?.toDouble() ?: 0.0 }

                withContext(Dispatchers.Main) {
                    // Update the UI with the goal and progress
                    goalCaloriesTextView.text = "Goal: ${calorieGoal.targetValue} ${calorieGoal.targetUnit}"
                    currentCaloriesTextView.text =
                        "Current: ${String.format("%.2f", totalCaloriesBurned)} ${calorieGoal.targetUnit}"

                    Log.d("HomeActivity", "Goal Calories: ${calorieGoal.targetValue}")
                    Log.d("HomeActivity", "Current Calories: $totalCaloriesBurned")

                    // Set progress bar values
                    goalCaloriesProgressBar.progressMax = calorieGoal.targetValue.toFloat()
                    goalCaloriesProgressBar.progress = totalCaloriesBurned.toFloat()
                    currentCaloriesProgressBar.progressMax = calorieGoal.targetValue.toFloat()
                    currentCaloriesProgressBar.progress = totalCaloriesBurned.toFloat()

                    // Set progress bar colors based on goal completion
                    if (totalCaloriesBurned >= calorieGoal.targetValue) {
                        val successColor = ContextCompat.getColor(this@HomeActivity, R.color.green)
                        goalCaloriesProgressBar.progressBarColor = successColor
                        currentCaloriesProgressBar.progressBarColor = successColor

                        // "Restart" the progress bars with a slight delay
                        lifecycleScope.launch {
                            delay(200)
                            goalCaloriesProgressBar.progress = 0f
                            currentCaloriesProgressBar.progress = 0f
                            delay(200)
                            goalCaloriesProgressBar.progress = totalCaloriesBurned.toFloat()
                            currentCaloriesProgressBar.progress = totalCaloriesBurned.toFloat()
                        }
                    } else {
                        val defaultColor = ContextCompat.getColor(this@HomeActivity, R.color.white)
                        goalCaloriesProgressBar.progressBarColor = defaultColor
                        currentCaloriesProgressBar.progressBarColor = defaultColor
                    }
                }
            } catch (e: Exception) {
                Log.e("HomeActivity", "Error fetching data: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@HomeActivity,
                        "Error fetching data: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
