package com.example.labprojectmad.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val targetValue: Float = 100f,
    val currentValue: Float = 0f,
    val category: String = "General",
    val deadline: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = false,
    val priority: String = "Medium" // High, Medium, Low
) {
    val progress: Float
        get() = if (targetValue > 0) (currentValue / targetValue).coerceIn(0f, 1f) else 0f
}
