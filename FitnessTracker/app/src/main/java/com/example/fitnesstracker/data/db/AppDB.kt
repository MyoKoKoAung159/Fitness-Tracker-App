package com.example.fitnesstracker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.fitnesstracker.data.db.dao.ActivityDao
import com.example.fitnesstracker.data.db.dao.FitnessGoalDao
import com.example.fitnesstracker.data.db.dao.ProgressLogDao
import com.example.fitnesstracker.data.db.dao.UserDao
import com.example.fitnesstracker.data.db.entity.Activity
import com.example.fitnesstracker.data.db.entity.FitnessGoal
import com.example.fitnesstracker.data.db.entity.ProgressLog
import com.example.fitnesstracker.data.db.entity.User

@Database(entities = [Activity::class, User::class, FitnessGoal::class,ProgressLog::class], version = 2)
@TypeConverters(DateTypeConverter::class)// Add User::class to the entities array
abstract class AppDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
    abstract fun userDao(): UserDao
    abstract fun FitnessGoalDao(): FitnessGoalDao
    abstract fun ProgressLogDao(): ProgressLogDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fitness_tracker"
                )
                    .build().also { instance = it }
            }
    }
}
