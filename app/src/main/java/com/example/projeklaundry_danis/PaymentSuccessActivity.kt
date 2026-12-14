package com.example.projeklaundry_danis

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projeklaundry_danis.databinding.ActivityPaymentSuccessBinding

class PaymentSuccessActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPaymentSuccessBinding
    private var orderId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderId = intent.getIntExtra(EXTRA_ORDER_ID, -1).takeIf { it >= 0 }
        val serviceName = OrderDraftManager.selectedService?.nama_layanan ?: "Pesanan laundry"
        binding.successServiceText.text = "Layanan: $serviceName"
        binding.successPaymentMethodText.text = "Pembayaran: ${OrderDraftManager.paymentMethod}"
        binding.successAmountText.text = "Total: Rp${OrderDraftManager.totalCost}"
        binding.successOrderIdText.text = "ID Pesanan: ${orderId ?: "-"}"

        binding.backHomeButton.setOnClickListener {
            OrderDraftManager.clear()
            startActivity(Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("open_home", true)
            })
            finish()
        }
        binding.trackSuccessfulOrderButton.setOnClickListener {
            val id = orderId
            if (id == null) {
                Toast.makeText(this, "ID pesanan belum tersedia", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            OrderDraftManager.clear()
            startActivity(
                Intent(this, OrderTrackingActivity::class.java)
                    .putExtra(OrderTrackingActivity.EXTRA_ORDER_ID, id)
            )
            finish()
        }
    }

    companion object {
        private const val EXTRA_ORDER_ID = "created_order_id"

        fun intent(context: Context, orderId: Int?): Intent =
            Intent(context, PaymentSuccessActivity::class.java)
                .putExtra(EXTRA_ORDER_ID, orderId ?: -1)
    }
}
