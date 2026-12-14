package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.projeklaundry_danis.databinding.ActivityPaymentMethodBinding

class PaymentMethodActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPaymentMethodBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentMethodBinding.inflate(layoutInflater)
        setContentView(binding.root)
        CheckoutUi.setActiveStep(binding.root, 3)

        binding.paymentTotalText.text = "Total tagihan\nRp${OrderDraftManager.totalCost}"
        val selectedId = when (OrderDraftManager.paymentMethod) {
            "BNI Virtual Account" -> binding.bniPayment.id
            "QRIS" -> binding.qrisPayment.id
            "GoPay" -> binding.gopayPayment.id
            else -> binding.bcaPayment.id
        }
        when (selectedId) {
            binding.bcaPayment.id, binding.bniPayment.id ->
                binding.bankPaymentGroup.check(selectedId)
            else -> binding.digitalPaymentGroup.check(selectedId)
        }
        binding.bankPaymentGroup.setOnCheckedChangeListener { _, checkedId ->
            OrderDraftManager.paymentMethod = when (checkedId) {
                binding.bniPayment.id -> "BNI Virtual Account"
                else -> "BCA Virtual Account"
            }
        }
        binding.digitalPaymentGroup.setOnCheckedChangeListener { _, checkedId ->
            OrderDraftManager.paymentMethod = when (checkedId) {
                binding.gopayPayment.id -> "GoPay"
                else -> "QRIS"
            }
        }
        binding.payButton.text = "Bayar Rp${OrderDraftManager.totalCost}"
        binding.payButton.setOnClickListener {
            startActivity(Intent(this, PaymentInstructionActivity::class.java))
        }
    }
}
