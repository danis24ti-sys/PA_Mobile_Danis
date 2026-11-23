package com.example.projeklaundry_danis.tutorial

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projeklaundry_danis.databinding.ActivityTutorialMessageBinding

class TutorialMessageActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTutorialMessageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTutorialMessageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tutorialMessageViewPager.apply {
            adapter = TutorialFragmentAdapter(this@TutorialMessageActivity)
            offscreenPageLimit = 3
        }
        binding.dotIndicator.attachTo(binding.tutorialMessageViewPager)
    }
}
