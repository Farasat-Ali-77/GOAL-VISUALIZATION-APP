package com.example.labprojectmad

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.example.labprojectmad.databinding.ActivityGoalDetailBinding

class GoalDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGoalDetailBinding
    private var goalTitle: String? = null
    private var goalDesc: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoalDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Week 5: Use 'Bundles' to pass data between activities.
        goalTitle = intent.getStringExtra("GOAL_TITLE")
        goalDesc = intent.getStringExtra("GOAL_DESC")

        binding.tvDetailTitle.text = goalTitle ?: "No Title"
        binding.tvDetailDesc.text = goalDesc ?: "No Description"

        // Week 4: Event listener
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    // Week 4: Custom menu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.detail_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_share -> {
                shareGoal()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun shareGoal() {
        // Week 5: Using Implicit Intent to share data
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Check out my goal: $goalTitle")
            putExtra(Intent.EXTRA_TEXT, "I'm working on: $goalTitle\n\nDetails: $goalDesc")
        }
        startActivity(Intent.createChooser(shareIntent, "Share Goal via"))
    }
}
