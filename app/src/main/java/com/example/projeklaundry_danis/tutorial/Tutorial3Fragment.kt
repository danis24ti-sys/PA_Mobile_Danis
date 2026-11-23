package com.example.projeklaundry_danis.tutorial

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.projeklaundry_danis.R
import com.example.projeklaundry_danis.databinding.FragmentTutorialPageBinding

class Tutorial3Fragment : Fragment() {
    private var _binding: FragmentTutorialPageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTutorialPageBinding.inflate(inflater, container, false)
        binding.tutorialIllustration.setImageResource(android.R.drawable.ic_menu_compass)
        binding.tutorialTitle.setText(R.string.tutorial_title_3)
        binding.tutorialDescription.setText(R.string.tutorial_description_3)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
