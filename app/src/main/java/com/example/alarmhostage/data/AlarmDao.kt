package com.example.alarmhostage.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY hour, minute")
    fun observeAll(): Flow<List<Alarm>>
    @Insert
    suspend fun insert(alarm: Alarm): Long
    @Update
    suspend fun update(alarm: Alarm)
    @Delete
    suspend fun delete(alarm: Alarm)
}
