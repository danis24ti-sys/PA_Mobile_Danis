package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.projeklaundry_danis.data.api.SupabaseApiClient
import com.example.projeklaundry_danis.databinding.FragmentHomeBinding
import com.google.gson.JsonParseException
import com.example.projeklaundry_danis.tutorial.TutorialMessageActivity
import kotlinx.coroutines.launch
import java.io.IOException

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var latestOrderId: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        binding.greetingText.text = "Halo, ${SessionManager.name(requireContext())}!"
        binding.activeAddress.text =
            OrderDraftManager.address.ifBlank { "Atur alamat pengantaran" }
        binding.notificationsButton.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }
        binding.infoButton.setOnClickListener {
            startActivity(Intent(requireContext(), TutorialMessageActivity::class.java))
        }
        binding.viewAllProductsButton.setOnClickListener {
            (activity as? MainActivity)?.openServices()
                ?: (activity as? HomeActivity)?.openServices()
        }
        listOf(
            binding.categoryKiloan,
            binding.categorySatuan,
            binding.categorySetrika,
            binding.categoryExpress
        ).forEach { category ->
            category.setOnClickListener {
                (activity as? MainActivity)?.openServices()
                    ?: (activity as? HomeActivity)?.openServices()
            }
        }
        binding.trackOrderButton.setOnClickListener {
            latestOrderId?.let { id ->
                startActivity(Intent(requireContext(), OrderTrackingActivity::class.java).putExtra(
                    OrderTrackingActivity.EXTRA_ORDER_ID, id
                ))
            } ?: (activity as? MainActivity)?.openOrders()
        }
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadLatestOrder()
    }

    private fun loadLatestOrder() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.service.getOrders()
                if (!response.isSuccessful) {
                    binding.activeOrderInfo.text =
                        "Gagal memuat pesanan (${response.code()})."
                    return@launch
                }
                val latest = response.body()?.maxByOrNull { it.id ?: -1 }
                if (latest == null) {
                    binding.activeOrderTitle.text = "Belum ada pesanan"
                    binding.activeOrderStatus.text = "-"
                    binding.activeOrderInfo.text = "Pesanan terbaru Anda akan tampil di sini."
                    binding.trackOrderButton.setOnClickListener {
                        (activity as? MainActivity)?.openOrders()
                    }
                    return@launch
                }
                latestOrderId = latest.id
                binding.activeOrderTitle.text = "${latest.jenis_layanan} (${latest.berat_kg} kg)"
                binding.activeOrderStatus.text = latest.status
                binding.activeOrderInfo.text =
                    "ID Pesanan: ${latest.id ?: "-"} • Total: Rp${latest.total_harga}"
                binding.activeOrderCard.setOnClickListener {
                    latest.id?.let { id ->
                        startActivity(Intent(requireContext(), OrderTrackingActivity::class.java).putExtra(
                            OrderTrackingActivity.EXTRA_ORDER_ID, id
                        ))
                    }
                }
            } catch (_: IOException) {
                binding.activeOrderInfo.text =
                    "Pesanan tidak dapat dimuat. Periksa koneksi internet."
            } catch (_: JsonParseException) {
                binding.activeOrderInfo.text = "Data pesanan dari server tidak valid."
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
