package com.example.fitnesstracker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.AuthFailureError
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.example.fitnesstracker.databinding.ActivityEditBinding
import com.example.fitnesstracker.databinding.ActivityMainBinding
import com.example.fitnesstracker.databinding.ActivityProfileBinding
import org.json.JSONException

class EditActivity : AppCompatActivity() {
    lateinit var binding : ActivityEditBinding
    private lateinit var email: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        email = intent.getStringExtra("email") ?: ""

        binding.EditBtn.setOnClickListener {
            updateProfile()
        }
    }
    fun updateProfile() {
        val age = binding.ageText.text.toString()
        val weight = binding.weightText.text.toString()
        val height = binding.HeightText.text.toString()
        val url = "http://192.168.1.103:8000/update_profile.php"
        if (age.isEmpty() || height.isEmpty() || weight.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }
        val request = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> { response ->
                try {
                    if (response == "true") {
                        Toast.makeText(this, "Successfully Edit your Profile", Toast.LENGTH_LONG)
                            .show()
                        setResult(Activity.RESULT_OK)
                        finish()
                    } else {
                        Toast.makeText(this, response, Toast.LENGTH_LONG).show()
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                    Toast.makeText(
                        applicationContext,
                        "this" + e.printStackTrace(),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            object : Response.ErrorListener {
                override fun onErrorResponse(error: VolleyError?) {
                    Toast.makeText(applicationContext, error!!.message, Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            @Throws(AuthFailureError::class)
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params.put("phpFunction", "updateProfile")
                params["email"] = email
                params["age"] = age
                params["height"] = height
                params["weight"] = weight
                return params
            }
        }
        Volley.newRequestQueue(this).add(request)
    }
}