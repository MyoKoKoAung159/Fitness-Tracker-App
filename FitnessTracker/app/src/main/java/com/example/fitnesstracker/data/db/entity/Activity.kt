package com.example.fitnesstracker.data.db.entity
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class Activity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val user_id: Int,
    val activity_type: String,
    val duration_minutes: Float,
    val distance_km: Float,
    val sets: Int?,
    val reps: Int?,
    val weight_lifted_kg: Float?,
    val calories_burned: Float,
    val date_time: Long = System.currentTimeMillis()
)
