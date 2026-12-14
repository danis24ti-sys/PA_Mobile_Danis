package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projeklaundry_danis.databinding.ActivityOrderSummaryBinding
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

class OrderSummaryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderSummaryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val service = OrderDraftManager.selectedService
        if (service == null) {
            finish()
            return
        }
        binding = ActivityOrderSummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        CheckoutUi.setActiveStep(binding.root, 3)

        binding.summaryServiceText.text =
            "${service.nama_layanan} • ${OrderDraftManager.weightKg} kg\n" +
                "Catatan: ${OrderDraftManager.notes.ifBlank { "-" }}"
        binding.summaryAddressText.text =
            "${OrderDraftManager.addressLabel}\n${OrderDraftManager.recipientName}\n${OrderDraftManager.address}"
        binding.summaryScheduleText.text =
            "${formatDate(OrderDraftManager.pickupDate)} • ${OrderDraftManager.pickupSlot}\n" +
                OrderDraftManager.deliveryMethod
        binding.serviceFeeText.text = "Biaya layanan: Rp${OrderDraftManager.serviceCost}"
        binding.pickupFeeText.text = "Penjemputan: Rp${OrderDraftManager.pickupFee}"
        binding.deliveryFeeText.text = "Pengantaran: Rp${OrderDraftManager.deliveryFee}"
        binding.estimatedTotalText.text = "Estimasi total: Rp${OrderDraftManager.totalCost}"

        binding.editServiceButton.setOnClickListener {
            startActivity(Intent(this, OrderSetupActivity::class.java))
        }
        binding.editAddressButton.setOnClickListener {
            startActivity(Intent(this, SelectAddressActivity::class.java))
        }
        binding.editScheduleButton.setOnClickListener {
            startActivity(Intent(this, PickupScheduleActivity::class.java))
        }
        binding.continuePaymentButton.setOnClickListener {
            startActivity(Intent(this, PaymentMethodActivity::class.java))
        }
    }

    private fun formatDate(date: String): String = try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
        parsed?.let {
            SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID")).format(it)
        } ?: date
    } catch (_: ParseException) {
        date
    }
}
