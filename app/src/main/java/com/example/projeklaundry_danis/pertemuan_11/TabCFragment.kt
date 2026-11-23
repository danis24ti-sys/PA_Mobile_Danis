package com.example.projeklaundry_danis.pertemuan_11

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.projeklaundry_danis.databinding.FragmentTabCBinding

class TabCFragment : Fragment() {
    private var _binding: FragmentTabCBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabCBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val products = listOf(
            ProductModel("Cuci Kiloan", "Rp 6.500 / kg", "https://images.unsplash.com/photo-1517677208171-0bc6725a3e60?w=600"),
            ProductModel("Setrika Kiloan", "Rp 5.000 / kg", "https://images.unsplash.com/photo-1582735689369-4fe89db7114c?w=600"),
            ProductModel("Cuci Sepatu", "Rp 25.000 / pasang", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600"),
            ProductModel("Cuci Selimut", "Rp 20.000 / pcs", "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600"),
            ProductModel("Cuci Bed Cover", "Rp 35.000 / pcs", "https://images.unsplash.com/photo-1631049035182-249067d7618e?w=600"),
            ProductModel("Laundry Express", "Rp 12.000 / kg", "https://images.unsplash.com/photo-1517677208171-0bc6725a3e60?w=600"),
            ProductModel("Cuci Jaket", "Rp 18.000 / pcs", "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=600"),
            ProductModel("Cuci Tas", "Rp 30.000 / pcs", "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600"),
            ProductModel("Paket Hemat", "Rp 30.000 / 5 kg", "https://images.unsplash.com/photo-1604335399105-a0c585fd81a1?w=600"),
            ProductModel("Laundry Satuan", "Mulai Rp 15.000", "https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600")
        )

        binding.rvProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProducts.adapter = ProductAdapter(products) { product ->
            Toast.makeText(
                requireContext(),
                "${product.name} dipilih",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
