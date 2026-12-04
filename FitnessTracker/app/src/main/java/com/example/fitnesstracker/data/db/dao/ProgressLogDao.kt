package com.example.fitnesstracker.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fitnesstracker.data.db.entity.ProgressLog

@Dao
interface ProgressLogDao {
    @Query("SELECT * FROM progress_logs WHERE goal_id = :goalId ORDER BY progress_date ASC")
    fun getProgressLogsByGoalId(goalId: Int): List<ProgressLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressLog(progressLog: ProgressLog)

    @Update
    suspend fun updateProgressLog(progressLog: ProgressLog)

    @Delete
    suspend fun deleteProgressLog(progressLog: ProgressLog)
}