package com.worklenz.mvp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY isCompleted ASC, dueDateMillis ASC")
    fun observeGoals(): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE isCompleted = 0 ORDER BY dueDateMillis ASC")
    fun observeActiveGoals(): Flow<List<Goal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: Goal): Long

    @Update
    suspend fun update(goal: Goal)

    @Query("UPDATE goals SET isCompleted = :isCompleted, progress = :progress WHERE id = :id")
    suspend fun updateCompletion(id: Long, isCompleted: Boolean, progress: Int)
}
