package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projeklaundry_danis.data.model.ServiceModel
import com.example.projeklaundry_danis.databinding.ActivityServiceDetailBinding
import java.text.NumberFormat
import java.util.Locale

class ServiceDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityServiceDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityServiceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val name = intent.getStringExtra(EXTRA_NAME).orEmpty().ifBlank { "Layanan laundry" }
        val price = intent.getIntExtra(EXTRA_PRICE, 0)
        val estimate = intent.getStringExtra(EXTRA_ESTIMATE).orEmpty()
        val service = ServiceModel(
            id = intent.getIntExtra(EXTRA_ID, -1).takeIf { it >= 0 },
            nama_layanan = name,
            harga = price,
            estimasi = estimate
        )
        binding.serviceNameText.text = name
        binding.servicePriceText.text =
            "${NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(price)} / kg"
        binding.serviceEstimateText.text = "Estimasi: ${estimate.ifBlank { "Hubungi kami" }}"
        binding.backButton.setOnClickListener { finish() }
        binding.selectServiceButton.setOnClickListener {
            OrderDraftManager.selectService(service)
            startActivity(Intent(this, OrderSetupActivity::class.java))
        }
    }

    companion object {
        const val EXTRA_ID = "service_id"
        const val EXTRA_NAME = "service_name"
        const val EXTRA_PRICE = "service_price"
        const val EXTRA_ESTIMATE = "service_estimate"
    }
}
