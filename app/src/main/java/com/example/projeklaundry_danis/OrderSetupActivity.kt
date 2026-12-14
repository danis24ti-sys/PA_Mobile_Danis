package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projeklaundry_danis.data.model.ServiceModel
import com.example.projeklaundry_danis.databinding.ActivityOrderSetupBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class OrderSetupActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderSetupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (OrderDraftManager.selectedService == null) {
            Toast.makeText(this, "Pilih layanan terlebih dahulu", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        binding = ActivityOrderSetupBinding.inflate(layoutInflater)
        setContentView(binding.root)
        CheckoutUi.setActiveStep(binding.root, 0)

        binding.laundryNotesInput.setText(OrderDraftManager.notes)
        binding.decreaseWeightButton.setOnClickListener {
            OrderDraftManager.weightKg = (OrderDraftManager.weightKg - 0.5f).coerceAtLeast(0.5f)
            refreshEstimate()
        }
        binding.increaseWeightButton.setOnClickListener {
            OrderDraftManager.weightKg += 0.5f
            refreshEstimate()
        }
        binding.changeServiceButton.setOnClickListener { showServiceChoices() }
        binding.continueAddressButton.setOnClickListener {
            OrderDraftManager.notes = binding.laundryNotesInput.text?.toString()?.trim().orEmpty()
            startActivity(Intent(this, SelectAddressActivity::class.java))
        }
        refreshEstimate()
    }

    private fun showServiceChoices() {
        val selected = OrderDraftManager.selectedService
        val options = listOf(
            selected?.takeIf { it.nama_layanan.contains("kilo", true) }
                ?: ServiceModel(nama_layanan = "Kiloan", harga = 7_000, estimasi = "2 hari"),
            selected?.takeIf { it.nama_layanan.contains("express", true) }
                ?: ServiceModel(nama_layanan = "Express", harga = 15_000, estimasi = "1 hari")
        )
        MaterialAlertDialogBuilder(this)
            .setTitle("Pilih layanan")
            .setItems(options.map { "${it.nama_layanan} • Rp${it.harga}/kg" }.toTypedArray()) { _, index ->
                OrderDraftManager.selectService(options[index])
                refreshEstimate()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun refreshEstimate() {
        val service = OrderDraftManager.selectedService ?: return
        binding.selectedServiceText.text =
            "${service.nama_layanan}\nRp${service.harga}/kg • ${service.estimasi}"
        binding.weightText.text = "${OrderDraftManager.weightKg} kg"
        binding.serviceCostText.text = "Estimasi biaya layanan: Rp${OrderDraftManager.serviceCost}"
    }
}
