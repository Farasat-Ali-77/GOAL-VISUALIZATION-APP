package com.example.labprojectmad.ui

import android.app.Application
import android.content.Intent
import android.widget.Toast
import androidx.lifecycle.*
import com.example.labprojectmad.data.Goal
import com.example.labprojectmad.data.GoalDatabase
import com.example.labprojectmad.data.GoalRepository
import com.example.labprojectmad.data.CategoryCount
import com.example.labprojectmad.util.NotificationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class GoalViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GoalRepository
    private val notificationHelper = NotificationHelper(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    val allGoals: LiveData<List<Goal>>
    val totalGoals: LiveData<Int>
    val completedGoals: LiveData<Int>
    val categoryDistribution: LiveData<List<CategoryCount>>
    val monthlyTrends: LiveData<Map<String, Int>>

    // Search and Filtered Goals
    val filteredGoals: StateFlow<List<Goal>>

    private val _goalTip = MutableLiveData<String?>()
    val goalTip: LiveData<String?> = _goalTip

    init {
        val database = GoalDatabase.getDatabase(application)
        repository = GoalRepository(database.goalDao())
        
        allGoals = repository.allGoals.asLiveData()
        totalGoals = repository.totalGoalsCount.asLiveData()
        completedGoals = repository.completedGoalsCount.asLiveData()
        categoryDistribution = repository.categoryDistribution.asLiveData()
        
        monthlyTrends = repository.allGoals.map { goals ->
            val calendar = Calendar.getInstance()
            val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            val trends = mutableMapOf<String, Int>()
            
            for (i in 5 downTo 0) {
                val tempCal = Calendar.getInstance()
                tempCal.add(Calendar.MONTH, -i)
                trends[months[tempCal.get(Calendar.MONTH)]] = 0
            }

            goals.forEach { goal ->
                calendar.timeInMillis = goal.deadline
                val month = months[calendar.get(Calendar.MONTH)]
                if (trends.containsKey(month)) {
                    trends[month] = (trends[month] ?: 0) + 1
                }
            }
            trends
        }.asLiveData()

        filteredGoals = combine(
            _searchQuery,
            _selectedCategory,
            repository.allGoals
        ) { query, category, goalsList ->
            goalsList.filter { goal ->
                val matchesQuery = query.isEmpty() || 
                    goal.title.contains(query, ignoreCase = true) || 
                    goal.description.contains(query, ignoreCase = true)
                val matchesCategory = category == null || goal.category == category
                matchesQuery && matchesCategory
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun addGoal(title: String, description: String, target: Float, category: String) {
        viewModelScope.launch {
            val newGoal = Goal(
                title = title,
                description = description,
                targetValue = target,
                category = category
            )
            repository.insertGoal(newGoal)
            showToast("Goal \"$title\" added successfully!")
            notificationHelper.showGoalNotification("New Goal Added", "You've set a new goal: $title")
        }
    }

    fun updateGoal(goal: Goal) {
        viewModelScope.launch {
            repository.updateGoal(goal)
            showToast("Goal \"${goal.title}\" updated")
        }
    }

    fun updateProgress(goal: Goal, newValue: Float) {
        viewModelScope.launch {
            val wasCompleted = goal.isCompleted
            val isNowCompleted = newValue >= goal.targetValue
            val updatedGoal = goal.copy(
                currentValue = newValue,
                isCompleted = isNowCompleted
            )
            repository.updateGoal(updatedGoal)
            
            if (isNowCompleted && !wasCompleted) {
                showToast("Congratulations! Goal \"${goal.title}\" completed!")
                notificationHelper.showGoalNotification("Goal Completed! 🎉", "Awesome job completing: ${goal.title}")
            } else {
                showToast("Progress updated for \"${goal.title}\"")
            }
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            showToast("Goal \"${goal.title}\" deleted")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
    }

    fun fetchGoalTip() {
        val tips = listOf(
            "Break your goals into smaller, manageable tasks.",
            "Stay consistent, even small progress counts!",
            "Visualize your success every day.",
            "Review your progress weekly to stay on track.",
            "Celebrate small wins along the way!"
        )
        _goalTip.value = tips.random()
    }

    fun shareSummary(context: android.content.Context) {
        val total = totalGoals.value ?: 0
        val completed = completedGoals.value ?: 0
        val summary = "Hey! I've completed $completed out of $total goals on Goal Tracker! 🚀"
        
        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        context.startActivity(Intent.createChooser(intent, "Share Progress"))
    }
}
