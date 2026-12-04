package com.example.fitnesstracker.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "progress_logs",
    foreignKeys = [
        ForeignKey(
            entity = FitnessGoal::class,
            parentColumns = ["id"],
            childColumns = ["goal_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("user_id"), Index("goal_id")] // Added index for goal_id
)
data class ProgressLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "goal_id") val goalId: Int,
    @ColumnInfo(name = "user_id") val userId: Int,
    @ColumnInfo(name = "progress_value") val progressValue: Float,
    @ColumnInfo(name = "progress_date") val progressDate: Date
)