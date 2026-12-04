package com.example.fitnesstracker

import android.content.Intent
import android.content.SharedPreferences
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
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.fitnesstracker.data.db.AppDatabase
import com.example.fitnesstracker.databinding.ActivityLoginBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {
    lateinit var binding: ActivityLoginBinding
    private lateinit var db: AppDatabase
    private lateinit var sharedPreferences: SharedPreferences
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = AppDatabase.getInstance(this)
        sharedPreferences = getSharedPreferences("login_prefs", MODE_PRIVATE)
        // Check if the user is already logged in
        if (sharedPreferences.getBoolean("isLoggedIn", false)) {
            val storedEmail = sharedPreferences.getString("email", null)
            val storedUserId = sharedPreferences.getInt("userId", -1)
            if (!storedEmail.isNullOrEmpty() && storedUserId != -1) {
                navigateToHome(storedEmail, storedUserId)
                finish() // Prevent going back to LoginActivity
            }
        }
        binding.LoginBtn.setOnClickListener {
            loginUser()
        }
        binding.goToRegisterText.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
    fun loginUser(){
        val email = binding.loginEmail.text.toString()
        val password = binding.loginPasswordText.text.toString()
        val url = "http://192.168.1.103:8000/login.php"
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }
        val request = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        val json = JSONObject(response)

                        if (json.optBoolean("success", false)) {
                            // Login success, now check local Room DB
                            val user = db.userDao().getUserByEmail(email)

                            withContext(Dispatchers.Main) {
                                if (user != null) {
                                    // If user exists in local DB, get userId
                                    val userId = user.id
                                    Toast.makeText(this@LoginActivity, "Login Successful", Toast.LENGTH_SHORT).show()
                                    val intent = Intent(this@LoginActivity, MainActivity::class.java)
                                    intent.putExtra("email", email)
                                    intent.putExtra("userId", userId)  // Passing userId to MainActivity
                                    startActivity(intent)
                                    finish()
                                } else {
                                    Toast.makeText(this@LoginActivity, "User not found locally. Please register again.", Toast.LENGTH_LONG).show()
                                }
                            }
                        } else {
                            val message = json.optString("message", "Invalid credentials")
                            withContext(Dispatchers.Main) {
                                Toast.makeText(this@LoginActivity, message, Toast.LENGTH_LONG).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@LoginActivity, "Error parsing response", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            @Throws(AuthFailureError::class)
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["email"] = email
                params["password"] = password
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
    private fun navigateToHome(email: String, userId: Int) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("email", email)
        intent.putExtra("userId", userId)
        startActivity(intent)
    }
}