package com.example.labprojectmad.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY deadline ASC")
    fun getAllGoals(): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE title LIKE '%' || :searchQuery || '%' OR description LIKE '%' || :searchQuery || '%' ORDER BY deadline ASC")
    fun searchGoals(searchQuery: String): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE category = :category ORDER BY deadline ASC")
    fun getGoalsByCategory(category: String): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE isCompleted = :isCompleted ORDER BY deadline ASC")
    fun getGoalsByStatus(isCompleted: Boolean): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE id = :id")
    suspend fun getGoalById(id: Int): Goal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: Goal)

    @Update
    suspend fun updateGoal(goal: Goal)

    @Delete
    suspend fun deleteGoal(goal: Goal)

    @Query("SELECT COUNT(*) FROM goals")
    fun getGoalsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM goals WHERE isCompleted = 1")
    fun getCompletedGoalsCount(): Flow<Int>
    
    @Query("SELECT category, COUNT(*) as count FROM goals GROUP BY category")
    fun getCategoryDistribution(): Flow<List<CategoryCount>>
}

data class CategoryCount(
    val category: String,
    val count: Int
)
