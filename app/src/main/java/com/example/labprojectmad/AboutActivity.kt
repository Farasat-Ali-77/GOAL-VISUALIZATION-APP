package com.example.labprojectmad

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.labprojectmad.databinding.ActivityAboutBinding

class AboutActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Week 5: Use 'Bundles' to pass data between activities.
        val extraData = intent.getStringExtra("EXTRA_DATA")
        if (extraData != null) {
            binding.tvPassedData.text = extraData
        }

        binding.btnBack.setOnClickListener {
            // Week 2: Button functionality
            finish()
        }
    }
}
