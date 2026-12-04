package com.example.fitnesstracker

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.android.volley.AuthFailureError
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.fitnesstracker.data.db.AppDatabase
import com.example.fitnesstracker.data.db.entity.User
import com.example.fitnesstracker.databinding.ActivityRegisterBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException

class RegisterActivity : AppCompatActivity() {
    lateinit var binding : ActivityRegisterBinding
    private lateinit var db: AppDatabase
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        db = AppDatabase.getInstance(this)
        binding.RegisterBtn.setOnClickListener {
            register()
        }
        binding.goToLoginText.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
    @SuppressLint("ApplySharedPref")
    fun register() {
        val username = binding.userNameText.text.toString().trim()
        val email = binding.emailText.text.toString().trim()
        val password = binding.passwordText.text.toString().trim()
        val url = "http://192.168.1.103:8000/register.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                lifecycleScope.launch(Dispatchers.IO) {
                    try {
                        val jsonResponse = org.json.JSONObject(response)
                        val status = jsonResponse.getString("status")

                        if (status == "success") {
                            val userJson = jsonResponse.getJSONObject("user")
                            val userId = userJson.getInt("id")
                            val userNameFromServer = userJson.getString("username")
                            val emailFromServer = userJson.getString("email")

                            val newUser = User(
                                id = userId,
                                username = userNameFromServer,
                                email = emailFromServer,
                                password = password,  // NOTE: You should hash this if storing locally!
                                age = null,
                                height_cm = null,
                                weight_kg = null,
                                login_failed_attempts = 0,
                                is_locked = false,
                                created_at = null
                            )

                            db.userDao().insert(newUser)

                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    this@RegisterActivity,
                                    "Successfully registered",
                                    Toast.LENGTH_LONG
                                ).show()
                                val intent = Intent(this@RegisterActivity, ProfileActivity::class.java)
                                intent.putExtra("email", emailFromServer)
                                startActivity(intent)
                                finish()
                            }
                        } else {
                            val errorMessage = jsonResponse.optString("message", "Registration failed.")
                            withContext(Dispatchers.Main) {
                                Toast.makeText(this@RegisterActivity, errorMessage, Toast.LENGTH_LONG).show()
                            }
                        }
                    } catch (e: JSONException) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@RegisterActivity, "Invalid server response", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@RegisterActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            },
            Response.ErrorListener { error ->
                Toast.makeText(applicationContext, "Volley Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            @Throws(AuthFailureError::class)
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "phpFunction" to "registerUser",
                    "username" to username,
                    "email" to email,
                    "password" to password
                )
            }
        }

        Volley.newRequestQueue(this).add(stringRequest)
    }
}