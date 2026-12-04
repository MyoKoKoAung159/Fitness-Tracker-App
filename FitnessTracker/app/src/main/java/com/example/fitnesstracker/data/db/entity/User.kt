package com.example.fitnesstracker.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val password: String,
    val age: Int?,
    val height_cm: Float?,
    val weight_kg: Float?,
    val login_failed_attempts: Int?,
    val is_locked: Boolean?,
    val created_at: String?
)
