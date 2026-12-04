package com.example.fitnesstracker

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.android.volley.AuthFailureError
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.fitnesstracker.data.db.AppDatabase
import com.example.fitnesstracker.databinding.ActivityProfileBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException

class ProfileActivity : AppCompatActivity() {
    lateinit var binding: ActivityProfileBinding
    private lateinit var email: String
    private lateinit var db: AppDatabase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = AppDatabase.getInstance(this)
        email = intent.getStringExtra("email") ?: ""

        binding.ProfileNextBtn.setOnClickListener {
            updateProfile()
        }
    }
    fun updateProfile(){
        val ageStr = binding.ageText.text.toString()
        val weightStr = binding.weightText.text.toString()
        val heightStr = binding.HeightText.text.toString()
        val url = "http://192.168.1.103:8000/update_profile.php"
        if (ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }
        val age = ageStr.toIntOrNull()
        val height = heightStr.toFloatOrNull()
        val weight = weightStr.toFloatOrNull()
        val request = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                lifecycleScope.launch(Dispatchers.IO) { // Use lifecycleScope for Room operations
                    try {
                        if (response == "true") {
                            // Successfully updated on the server, now update Room
                            val user = db.userDao().getUserByEmail(email) // Get user from Room
                            if (user != null) {
                                val updatedUser = user.copy(
                                    age = age,
                                    height_cm = height,
                                    weight_kg = weight
                                )
                                db.userDao().update(updatedUser) // Update user in Room

                                withContext(Dispatchers.Main) {
                                    Toast.makeText(
                                        this@ProfileActivity,
                                        "Successfully Complete your Profile",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    val intent = Intent(this@ProfileActivity, LoginActivity::class.java)
                                    intent.putExtra("email", email)
                                    startActivity(intent)
                                    finish()
                                }
                            } else {
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(
                                        this@ProfileActivity,
                                        "User not found in local database",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    // Consider navigating back to register or login
                                }
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(this@ProfileActivity, response, Toast.LENGTH_LONG).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@ProfileActivity,
                                "Error updating profile: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            },
            object : Response.ErrorListener {
                override fun onErrorResponse(error: VolleyError?) {
                    Toast.makeText(applicationContext,error!!.message,Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            @Throws(AuthFailureError::class)
            override fun getParams(): MutableMap<String, String> {
                val params=HashMap<String,String> ()
                params.put("phpFunction","updateProfile")
                params["email"] = email
                params["age"] = age.toString()
                params["height"] = height.toString()
                params["weight"] = weight.toString()
                return params
            }
        }
        Volley.newRequestQueue(this).add(request)
    }
}