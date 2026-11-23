package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.projeklaundry_danis.databinding.FragmentHomeBinding
import com.example.projeklaundry_danis.tutorial.TutorialMessageActivity

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        binding.infoButton.setOnClickListener {
            startActivity(Intent(requireContext(), TutorialMessageActivity::class.java))
        }
        binding.viewAllProductsButton.setOnClickListener {
            (activity as? HomeActivity)?.openProducts()
        }
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
