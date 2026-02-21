package com.worklenz.mvp.data

import kotlinx.coroutines.flow.Flow

class GoalRepository(private val goalDao: GoalDao) {
    fun observeGoals(): Flow<List<Goal>> = goalDao.observeGoals()
    fun observeActiveGoals(): Flow<List<Goal>> = goalDao.observeActiveGoals()

    suspend fun saveGoal(goal: Goal) {
        goalDao.upsert(goal)
    }

    suspend fun completeGoal(goal: Goal) {
        goalDao.updateCompletion(goal.id, isCompleted = true, progress = 100)
    }
}
