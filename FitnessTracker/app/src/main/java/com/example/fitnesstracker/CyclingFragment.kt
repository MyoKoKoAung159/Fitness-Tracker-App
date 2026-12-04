package com.example.fitnesstracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.fitnesstracker.data.db.AppDatabase
import com.example.fitnesstracker.data.db.entity.Activity
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.launch
import org.json.JSONObject

class CyclingFragment : Fragment(), OnMapReadyCallback {

    private lateinit var map: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var isTracking = false
    private var startTime = 0L
    private var distanceInMeters = 0.0
    private var lastLocation: Location? = null
    private lateinit var db: AppDatabase
    private val LOCATION_PERMISSION_REQUEST_CODE = 124 // Different request code for cycling
    private val pathPoints = mutableListOf<LatLng>()
    private var userId: Int = -1
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    companion object {
        fun newInstance(userId: Int): CyclingFragment {
            val fragment = CyclingFragment()
            val bundle = Bundle()
            bundle.putInt("userId", userId)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = AppDatabase.getInstance(requireContext())
        userId = arguments?.getInt("userId") ?: -1
        Log.d("CyclingFragment", "onCreate: userId = $userId")

        if (userId == -1) {
            Toast.makeText(
                requireContext(),
                "User ID is invalid. Please login again.",
                Toast.LENGTH_LONG
            ).show()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_cycling, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        startButton = view.findViewById(R.id.btnStart)
        stopButton = view.findViewById(R.id.btnStop)
        startButton.setOnClickListener {
            if (checkLocationPermission()) {
                startCycling()
            } else {
                requestLocationPermission()
            }
        }

        stopButton.setOnClickListener {
            stopCycling()
        }
        stopButton.isEnabled = false
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        if (checkLocationPermission()) {
            enableMyLocation()
        }
    }

    private fun checkLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            requireActivity(),
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation()
                startCycling()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Location permission is required for tracking your cycling activity.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    @Suppress("MissingPermission")
    private fun enableMyLocation() {
        if (checkLocationPermission()) {
            map.isMyLocationEnabled = true
        }
    }

    private fun startCycling() {
        pathPoints.clear()
        map.clear()
        lastLocation?.let {
            val startLatLng = LatLng(it.latitude, it.longitude)
            map.addMarker(MarkerOptions().position(startLatLng).title("Start"))
        }

        if (!checkLocationPermission()) {
            Toast.makeText(
                requireContext(),
                "Location permission not granted",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        isTracking = true
        startTime = System.currentTimeMillis()
        distanceInMeters = 0.0
        lastLocation = null
        startLocationUpdates()
        startButton.isEnabled = false
        stopButton.isEnabled = true
    }

    private fun stopCycling() {
        if (!isTracking) return

        isTracking = false
        fusedLocationClient.removeLocationUpdates(locationCallback)

        val durationMinutes = (System.currentTimeMillis() - startTime) / 60000f
        val distanceKm = distanceInMeters / 1000.0
        val calories = calculateCalories(distanceKm)

        val newActivity = Activity(
            user_id = userId,
            activity_type = "cycling",  // Changed activity type
            duration_minutes = durationMinutes,
            distance_km = distanceKm.toFloat(),
            sets = null,
            reps = null,
            weight_lifted_kg = null,
            calories_burned = calories,
            date_time = System.currentTimeMillis()
        )

        lifecycleScope.launch {
            try {
                db.activityDao().insertActivity(newActivity)
                uploadToMySQL(newActivity)
                Toast.makeText(requireContext(), "Cycling activity saved!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Log.e("CyclingFragment", "Error saving cycling activity: ${e.message}")
                Toast.makeText(
                    requireContext(),
                    "Failed to save cycling activity: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
        lastLocation?.let {
            val endLatLng = LatLng(it.latitude, it.longitude)
            map.addMarker(MarkerOptions().position(endLatLng).title("End"))
        }
        startButton.isEnabled = true
        stopButton.isEnabled = false
    }

    private fun calculateCalories(distanceKm: Double): Float {
        return (distanceKm * 30).toFloat()  // Example:  Calories burned while cycling.
    }

    @Suppress("MissingPermission")
    private fun startLocationUpdates() {
        if (!checkLocationPermission()) {
            Toast.makeText(
                requireContext(),
                "Location permission not granted",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val request =
            com.google.android.gms.location.LocationRequest.create().apply {
                interval = 5000
                fastestInterval = 2000
                priority =
                    com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY
                smallestDisplacement = 5f
            }

        fusedLocationClient.requestLocationUpdates(
            request,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            if (!isTracking) return

            for (location in result.locations) {
                if (lastLocation != null) {
                    val distance = lastLocation!!.distanceTo(location)
                    distanceInMeters += distance
                }

                lastLocation = location
                val currentLatLng = LatLng(location.latitude, location.longitude)
                map.animateCamera(
                    com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(
                        currentLatLng,
                        17f
                    )
                )
                pathPoints.add(currentLatLng)
                drawPolyline()
            }
        }
    }

    private fun drawPolyline() {
        val polylineOptions = com.google.android.gms.maps.model.PolylineOptions()
            .color(android.graphics.Color.BLUE)
            .width(10f)
            .addAll(pathPoints)
        map.clear()
        map.addPolyline(polylineOptions)
    }

    fun uploadToMySQL(activity: Activity) {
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
            "http://192.168.1.103:8000/activity.php",  // Replace with your server URL
            jsonObject,
            { response -> Log.d("CyclingUpload", "Uploaded successfully: $response") },
            { error -> Log.e("CyclingUpload", "Upload failed: $error") }
        )

        Volley.newRequestQueue(requireContext()).add(request)
    }
}
