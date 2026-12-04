package com.example.fitnesstracker.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "fitness_goals") // Corrected table name
data class FitnessGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "user_id") val userId: Int,  // Corrected field name to userId
    @ColumnInfo(name = "target_value") val targetValue: Float, // 2000
    @ColumnInfo(name = "target_unit") val targetUnit: String, //calories or steps
    @ColumnInfo(name = "start_date") val startDate: Date, //
    @ColumnInfo(name = "end_date") val endDate: Date
)