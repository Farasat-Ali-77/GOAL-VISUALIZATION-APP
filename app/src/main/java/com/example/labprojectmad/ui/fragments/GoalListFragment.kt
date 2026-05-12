package com.example.labprojectmad.ui.fragments

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.labprojectmad.AboutActivity
import com.example.labprojectmad.GoalDetailActivity
import com.example.labprojectmad.R
import com.example.labprojectmad.databinding.DialogAddGoalBinding
import com.example.labprojectmad.databinding.FragmentGoalListBinding
import com.example.labprojectmad.ui.GoalViewModel

class GoalListFragment : Fragment() {
    private var _binding: FragmentGoalListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: GoalViewModel by viewModels()
    private lateinit var adapter: GoalAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGoalListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupMenu()

        binding.fabAddGoal.setOnClickListener {
            showAddGoalDialog()
        }
    }

    private fun setupMenu() {
        // Week 4: Display and add functionality to buttons and custom menus
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.goal_list_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_about -> {
                        // Week 5: Using intents to move from one activity to another
                        val intent = Intent(requireContext(), AboutActivity::class.java)
                        // Week 5: Use 'Bundles' to pass data
                        intent.putExtra("EXTRA_DATA", "Welcome to Goal Tracker About Page!")
                        startActivity(intent)
                        true
                    }
                    R.id.action_refresh_tip -> {
                        viewModel.fetchGoalTip()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun setupRecyclerView() {
        // Week 6: How to use Custom Adapter
        adapter = GoalAdapter(
            onProgressUpdate = { goal, newValue ->
                viewModel.updateProgress(goal, newValue)
            },
            onDelete = { goal ->
                viewModel.deleteGoal(goal)
            },
            onItemClick = { goal ->
                // Week 5: Using intents to move to DetailsActivity
                val intent = Intent(requireContext(), GoalDetailActivity::class.java)
                intent.putExtra("GOAL_TITLE", goal.title)
                intent.putExtra("GOAL_DESC", goal.description)
                startActivity(intent)
            }
        )
        binding.rvGoals.layoutManager = LinearLayoutManager(requireContext())
        binding.rvGoals.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.allGoals.observe(viewLifecycleOwner) { goals ->
            adapter.submitList(goals)
        }

        viewModel.totalGoals.observe(viewLifecycleOwner) { total ->
            binding.tvTotalCount.text = total.toString()
            updateDashboardProgress()
        }

        viewModel.completedGoals.observe(viewLifecycleOwner) { completed ->
            binding.tvCompletedCount.text = completed.toString()
            updateDashboardProgress()
        }
        
        // Week 8: Observe simulated API result
        viewModel.goalTip.observe(viewLifecycleOwner) { tip ->
            tip?.let {
                // Week 2: Toast messages
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateDashboardProgress() {
        val total = viewModel.totalGoals.value ?: 0
        val completed = viewModel.completedGoals.value ?: 0
        val percentage = if (total > 0) (completed.toFloat() / total * 100).toInt() else 0
        
        binding.dashboardProgress.progress = percentage
        binding.tvDashboardPercentage.text = "$percentage%"
    }

    private fun showAddGoalDialog() {
        // Week 2: Displaying dialog windows
        val dialogBinding = DialogAddGoalBinding.inflate(layoutInflater)
        val categories = listOf("General", "Fitness", "Study", "Finance", "Personal")
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        dialogBinding.spinnerCategory.setAdapter(categoryAdapter)

        AlertDialog.Builder(requireContext())
            .setTitle("Add New Goal")
            .setView(dialogBinding.root)
            .setPositiveButton("Add") { _, _ ->
                val title = dialogBinding.etGoalTitle.text.toString()
                val desc = dialogBinding.etGoalDescription.text.toString()
                val target = dialogBinding.etGoalTarget.text.toString().toFloatOrNull() ?: 100f
                val category = dialogBinding.spinnerCategory.text.toString()

                if (title.isNotBlank()) {
                    viewModel.addGoal(title, desc, target, category)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
