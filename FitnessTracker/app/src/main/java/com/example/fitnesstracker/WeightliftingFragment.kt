package com.example.fitnesstracker

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.fitnesstracker.data.db.AppDatabase
import com.example.fitnesstracker.data.db.entity.Activity
import kotlinx.coroutines.launch
import org.json.JSONObject

class WeightliftingFragment : Fragment() {

    private var userId: Int = -1
    private lateinit var db: AppDatabase
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var displayTextView: TextView
    private lateinit var imageView1: ImageView
    private lateinit var imageView2: ImageView
    private lateinit var imageView3: ImageView
    private lateinit var imageView4: ImageView
    private lateinit var imageView5: ImageView
    private lateinit var imageView6: ImageView
    private lateinit var imageView7: ImageView
    private lateinit var imageView8: ImageView

    private var isTracking = false
    private var sets = 0
    private var reps = 0
    private var weightLiftedKg = 0f
    private var caloriesBurned = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase.getInstance(requireContext())
        userId = arguments?.getInt("userId") ?: -1
        Log.d("WeightliftingFragment", "onCreate: userId = $userId")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_weightlifting, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        startButton = view.findViewById(R.id.startButton)
        stopButton = view.findViewById(R.id.stopButton)
        displayTextView = view.findViewById(R.id.displayTextView)
        imageView1 = view.findViewById(R.id.imageView1)
        imageView2 = view.findViewById(R.id.imageView2)
        imageView3 = view.findViewById(R.id.imageView3)
        imageView4 = view.findViewById(R.id.imageView4)
        imageView5 = view.findViewById(R.id.imageView5)
        imageView6 = view.findViewById(R.id.imageView6)
        imageView7 = view.findViewById(R.id.imageView7)
        imageView8 = view.findViewById(R.id.imageView8)

        // Set images for weightlifting exercises (replace with your actual image resources)
        imageView1.setImageResource(R.drawable.weightlifting_image_1) // Example
        imageView2.setImageResource(R.drawable.weightlifting_image_2) // Example
        imageView3.setImageResource(R.drawable.weightlifting_image_3) // Example
        imageView4.setImageResource(R.drawable.weightlifting_image_4) // Example
        imageView5.setImageResource(R.drawable.weightlifting_image_5) // Example
        imageView6.setImageResource(R.drawable.weightlifting_image_6) // Example
        imageView7.setImageResource(R.drawable.weightlifting_image_7) // Example
        imageView8.setImageResource(R.drawable.weightlifting_image_8) // Example

        startButton.setOnClickListener {
            startWorkout()
        }
        stopButton.setOnClickListener {
            stopWorkout()
        }
        stopButton.isEnabled = false
    }

    private fun startWorkout() {
        if (!isTracking) {
            isTracking = true
            startButton.isEnabled = false
            stopButton.isEnabled = true
            displayTextView.text = "Workout Started"
            sets = 0
            reps = 0
            weightLiftedKg = 0f
            caloriesBurned = 0f
        }
    }

    private fun stopWorkout() {
        if (isTracking) {
            isTracking = false
            startButton.isEnabled = true
            stopButton.isEnabled = false
            sets = 3 // Example
            reps = 10 // Example
            weightLiftedKg = 70f // Example
            caloriesBurned = calculateCalories()

            displayTextView.text =
                "Workout Ended\nSets: $sets\nReps: $reps\nWeight: $weightLiftedKg kg\nCalories Burned: $caloriesBurned"

            saveWeightliftingData()
        }
    }

    private fun calculateCalories(): Float {
        //  Replace  this  with  your  actual  calorie  calculation  formula
        // This is a placeholder example
        return (sets * reps * weightLiftedKg * 0.1).toFloat()
    }

    private fun saveWeightliftingData() {
        val newActivity = Activity(
            user_id = userId,
            activity_type = "weightlifting",
            duration_minutes = 0f,
            distance_km = 0f,
            sets = sets,
            reps = reps,
            weight_lifted_kg = weightLiftedKg,
            calories_burned = caloriesBurned,
            date_time = System.currentTimeMillis()
        )

        lifecycleScope.launch {
            try {
                db.activityDao().insertActivity(newActivity)
                uploadToMySQL(newActivity)
                Toast.makeText(requireContext(), "Weightlifting data saved!", Toast.LENGTH_SHORT)
                    .show()
                clearWorkoutData()

            } catch (e: Exception) {
                Log.e("WeightliftingFragment", "Error saving data: ${e.message}")
                Toast.makeText(
                    requireContext(),
                    "Failed to save weightlifting data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun clearWorkoutData() {
        sets = 0
        reps = 0
        weightLiftedKg = 0f
        caloriesBurned = 0f
        displayTextView.text = ""
    }

    private fun uploadToMySQL(activity: Activity) {
        val jsonObject = JSONObject().apply {
            put("user_id", activity.user_id)
            put("activity_type", activity.activity_type)
            put("duration_minutes", activity.duration_minutes)
            put("distance_km", activity.distance_km)
            put("sets", activity.sets)
            put("reps", activity.reps)
            put("weight_lifted_kg", activity.weight_lifted_kg)
            put("calories_burned", activity.calories_burned)
            put("date_time", activity.date_time)
        }

        val request = JsonObjectRequest(
            Request.Method.POST,
            "http://192.168.1.103:8000/activity.php",
            jsonObject,
            { response -> Log.d("WeightliftingUpload", "Uploaded successfully: $response") },
            { error -> Log.e("WeightliftingUpload", "Upload failed: $error") }
        )

        Volley.newRequestQueue(requireContext()).add(request)
    }

    companion object {
        @JvmStatic
        fun newInstance(userId: Int) =
            WeightliftingFragment().apply {
                arguments = Bundle().apply {
                    putInt("userId", userId)
                }
            }
    }
}
