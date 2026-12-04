package com.example.fitnesstracker.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fitnesstracker.data.db.entity.FitnessGoal
import java.util.Date

@Dao
interface FitnessGoalDao {
    @Query("SELECT * FROM fitness_goals WHERE user_id = :userId")
    fun getFitnessGoalsByUserId(userId: Int): List<FitnessGoal>

    @Query("SELECT * FROM fitness_goals WHERE id = :goalId")
    fun getFitnessGoalById(goalId: Int): FitnessGoal

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFitnessGoal(fitnessGoal: FitnessGoal)

    @Update
    suspend fun updateFitnessGoal(fitnessGoal: FitnessGoal)

    @Delete
    suspend fun deleteFitnessGoal(fitnessGoal: FitnessGoal)

    @Query("SELECT * FROM fitness_goals WHERE user_id = :userId AND end_date > :currentDate")
    fun getUnachievedFitnessGoals(userId: Int, currentDate: Date): List<FitnessGoal>
}