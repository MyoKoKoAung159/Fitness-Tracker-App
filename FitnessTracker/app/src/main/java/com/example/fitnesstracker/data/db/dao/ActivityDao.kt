package com.example.fitnesstracker.data.db.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fitnesstracker.data.db.entity.Activity

@Dao
interface ActivityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: Activity)

    @Query("SELECT * FROM activities WHERE user_id = :userId ORDER BY date_time DESC") // Corrected query
    fun getActivitiesByUserId(userId: Int): LiveData<List<Activity>>

    @Query("SELECT * FROM activities WHERE activity_type = :type ORDER BY date_time DESC")
    fun getActivitiesByType(type: String): LiveData<List<Activity>>

    @Query("SELECT * FROM activities WHERE user_id = :userId ORDER BY date_time DESC")
    suspend fun getActivitiesListByUserId(userId: Int): List<Activity>
}
