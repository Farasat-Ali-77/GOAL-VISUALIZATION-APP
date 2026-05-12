package com.example.labprojectmad.ui.fragments

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.labprojectmad.R
import com.example.labprojectmad.data.Goal
import com.example.labprojectmad.databinding.ItemGoalBinding

class GoalAdapter(
    private val onProgressUpdate: (Goal, Float) -> Unit,
    private val onDelete: (Goal) -> Unit,
    private val onItemClick: (Goal) -> Unit // Week 4 & 5: Click listener for details
) : ListAdapter<Goal, GoalAdapter.GoalViewHolder>(GoalDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val binding = ItemGoalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GoalViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GoalViewHolder(private val binding: ItemGoalBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(goal: Goal) {
            binding.tvTitle.text = goal.title
            binding.tvDescription.text = goal.description
            binding.tvCategory.text = goal.category
            binding.tvProgressPercent.text = "${(goal.progress * 100).toInt()}%"
            binding.progressIndicator.progress = (goal.progress * 100).toInt()

            val context = binding.root.context
            val categoryColor = when (goal.category) {
                "Fitness" -> ContextCompat.getColor(context, R.color.goal_green)
                "Study" -> ContextCompat.getColor(context, R.color.goal_blue)
                "Finance" -> ContextCompat.getColor(context, R.color.goal_orange)
                "Personal" -> ContextCompat.getColor(context, R.color.goal_purple)
                else -> ContextCompat.getColor(context, R.color.goal_pink)
            }

            val lightColor = when (goal.category) {
                "Fitness" -> ContextCompat.getColor(context, R.color.light_green)
                "Study" -> ContextCompat.getColor(context, R.color.light_blue)
                "Finance" -> ContextCompat.getColor(context, R.color.light_orange)
                "Personal" -> ContextCompat.getColor(context, R.color.light_purple)
                else -> ContextCompat.getColor(context, R.color.light_pink)
            }

            binding.cardCategory.setCardBackgroundColor(lightColor)
            binding.tvCategory.setTextColor(categoryColor)
            binding.progressIndicator.setIndicatorColor(categoryColor)
            binding.progressIndicator.trackColor = lightColor
            binding.btnPlus.setBackgroundColor(categoryColor)

            binding.btnPlus.setOnClickListener {
                onProgressUpdate(goal, (goal.currentValue + 10f).coerceAtMost(goal.targetValue))
            }
            binding.btnMinus.setOnClickListener {
                onProgressUpdate(goal, (goal.currentValue - 10f).coerceAtLeast(0f))
            }
            binding.btnDelete.setOnClickListener {
                onDelete(goal)
            }
            
            // Week 4 & 5: Item click to show details
            binding.root.setOnClickListener {
                onItemClick(goal)
            }
        }
    }

    class GoalDiffCallback : DiffUtil.ItemCallback<Goal>() {
        override fun areItemsTheSame(oldItem: Goal, newItem: Goal): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Goal, newItem: Goal): Boolean = oldItem == newItem
    }
}
