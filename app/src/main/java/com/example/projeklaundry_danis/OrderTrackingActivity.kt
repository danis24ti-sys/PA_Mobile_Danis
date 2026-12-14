package com.example.projeklaundry_danis

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projeklaundry_danis.data.api.SupabaseApiClient
import com.example.projeklaundry_danis.data.model.OrderModel
import com.example.projeklaundry_danis.databinding.ActivityOrderTrackingBinding
import com.google.gson.JsonParseException
import kotlinx.coroutines.launch
import java.io.IOException

class OrderTrackingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderTrackingBinding
    private lateinit var stepsAdapter: TrackingStepAdapter
    private var order: OrderModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderTrackingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        stepsAdapter = TrackingStepAdapter()
        binding.trackingTimeline.layoutManager = LinearLayoutManager(this)
        binding.trackingTimeline.adapter = stepsAdapter
        binding.orderDetailButton.setOnClickListener {
            order?.let { startActivity(OrderDetailActivity.intent(this, it)) }
                ?: Toast.makeText(this, "Detail pesanan belum tersedia", Toast.LENGTH_SHORT).show()
        }

        val id = intent.getIntExtra(EXTRA_ORDER_ID, -1)
        binding.trackingOrderCode.text = "Kode pesanan #${id.takeIf { it >= 0 } ?: "-"}"
        if (id < 0) {
            binding.trackingStatusText.text = "ID pesanan tidak tersedia."
            stepsAdapter.setActiveStep(-1)
        } else {
            loadOrder(id)
        }
    }

    private fun loadOrder(id: Int) {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.service.getOrder("eq.$id")
                val found = response.body()?.firstOrNull()
                if (response.isSuccessful && found != null) {
                    order = found
                    binding.trackingOrderCode.text = "Kode pesanan #${found.id}"
                    binding.trackingStatusText.text =
                        "${trackingHeadline(found.status)}\nStatus: ${found.status}"
                    stepsAdapter.setActiveStep(stageIndex(found.status))
                } else {
                    binding.trackingStatusText.text = if (response.isSuccessful) {
                        "Pesanan tidak ditemukan."
                    } else {
                        "Gagal memuat pesanan (${response.code()})."
                    }
                    stepsAdapter.setActiveStep(-1)
                }
            } catch (error: IOException) {
                binding.trackingStatusText.text = "Tidak dapat memuat pesanan. Periksa koneksi internet."
                stepsAdapter.setActiveStep(-1)
            } catch (error: JsonParseException) {
                binding.trackingStatusText.text = "Format detail pesanan tidak valid."
                stepsAdapter.setActiveStep(-1)
            }
        }
    }

    private fun stageIndex(value: String): Int {
        val status = value.lowercase()
        return when {
            listOf("selesai", "complete", "delivered").any(status::contains) -> 5
            listOf("siap diantar", "siap diambil", "ready").any(status::contains) -> 4
            listOf("kering", "setrika", "lipat").any(status::contains) -> 3
            listOf("cuci", "washing", "wash").any(status::contains) -> 2
            listOf("jemput", "pickup", "kurir").any(status::contains) -> 1
            else -> 0
        }
    }

    private fun trackingHeadline(value: String): String =
        if (OrdersAdapter.isOrderCompleted(value)) "Pesananmu sudah selesai"
        else "Cucianmu sedang dirawat"

    companion object {
        const val EXTRA_ORDER_ID = "order_id"
    }
}
