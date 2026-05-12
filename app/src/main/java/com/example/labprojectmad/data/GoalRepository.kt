package com.example.labprojectmad.data

import kotlinx.coroutines.flow.Flow

class GoalRepository(private val goalDao: GoalDao) {
    val allGoals: Flow<List<Goal>> = goalDao.getAllGoals()
    val totalGoalsCount: Flow<Int> = goalDao.getGoalsCount()
    val completedGoalsCount: Flow<Int> = goalDao.getCompletedGoalsCount()
    val categoryDistribution: Flow<List<CategoryCount>> = goalDao.getCategoryDistribution()

    fun searchGoals(query: String): Flow<List<Goal>> = goalDao.searchGoals(query)
    
    fun getGoalsByCategory(category: String): Flow<List<Goal>> = goalDao.getGoalsByCategory(category)
    
    fun getGoalsByStatus(isCompleted: Boolean): Flow<List<Goal>> = goalDao.getGoalsByStatus(isCompleted)

    suspend fun insertGoal(goal: Goal) {
        goalDao.insertGoal(goal)
    }

    suspend fun updateGoal(goal: Goal) {
        goalDao.updateGoal(goal)
    }

    suspend fun deleteGoal(goal: Goal) {
        goalDao.deleteGoal(goal)
    }

    suspend fun getGoalById(id: Int): Goal? {
        return goalDao.getGoalById(id)
    }
}
