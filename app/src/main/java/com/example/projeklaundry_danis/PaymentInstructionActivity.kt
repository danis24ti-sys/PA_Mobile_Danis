package com.example.projeklaundry_danis

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.projeklaundry_danis.data.api.SupabaseApiClient
import com.example.projeklaundry_danis.data.model.OrderModel
import com.example.projeklaundry_danis.databinding.ActivityPaymentInstructionBinding
import com.google.gson.JsonParseException
import kotlinx.coroutines.launch
import java.io.IOException

class PaymentInstructionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPaymentInstructionBinding
    private var isSubmitting = false
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentInstructionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        CheckoutUi.setActiveStep(binding.root, 3)

        binding.paymentAmountText.text = "Rp${OrderDraftManager.totalCost}"
        binding.paymentInstructionsText.text =
            "1. Buka aplikasi ${OrderDraftManager.paymentMethod}.\n" +
                "2. Pilih menu pembayaran sesuai metode.\n" +
                "3. Masukkan nomor Virtual Account dan jumlah tagihan.\n" +
                "4. Konfirmasi pembayaran, lalu periksa status di bawah."
        binding.copyAccountButton.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(
                ClipData.newPlainText("Nomor Virtual Account", "80777081234567890")
            )
            Toast.makeText(this, "Nomor rekening disalin", Toast.LENGTH_SHORT).show()
        }
        binding.checkPaymentButton.setOnClickListener { createOrder() }
        startTimer()
    }

    private fun startTimer() {
        timer = object : CountDownTimer(59 * 60 * 1000L + 42_000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                binding.paymentCountdownText.text = "%02d:%02d:%02d".format(
                    seconds / 3600,
                    (seconds % 3600) / 60,
                    seconds % 60
                )
            }

            override fun onFinish() {
                binding.paymentCountdownText.text = "00:00:00"
                binding.checkPaymentButton.isEnabled = false
                Toast.makeText(this@PaymentInstructionActivity, "Waktu pembayaran telah berakhir", Toast.LENGTH_LONG).show()
            }
        }.start()
    }

    private fun createOrder() {
        if (isSubmitting) return
        val service = OrderDraftManager.selectedService
        if (service == null) {
            Toast.makeText(this, "Detail layanan pesanan tidak tersedia", Toast.LENGTH_LONG).show()
            return
        }
        isSubmitting = true
        binding.checkPaymentButton.isEnabled = false
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.service.createOrder(
                    OrderModel(
                        nama_pelanggan = OrderDraftManager.recipientName
                            .ifBlank { SessionManager.name(this@PaymentInstructionActivity) },
                        jenis_layanan = service.nama_layanan,
                        berat_kg = OrderDraftManager.weightKg,
                        total_harga = OrderDraftManager.totalCost,
                        status = "Pembayaran diterima"
                    )
                )
                if (response.isSuccessful) {
                    val orderId = response.body()?.firstOrNull()?.id
                    OrderDraftManager.createdOrderId = orderId
                    timer?.cancel()
                    startActivity(PaymentSuccessActivity.intent(this@PaymentInstructionActivity, orderId))
                    finish()
                } else {
                    showSubmissionError("Gagal menyimpan pesanan (${response.code()})")
                }
            } catch (error: IOException) {
                showSubmissionError("Tidak dapat menghubungi server. Periksa koneksi internet.")
            } catch (error: JsonParseException) {
                showSubmissionError("Format respons pesanan dari server tidak valid.")
            }
        }
    }

    private fun showSubmissionError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        isSubmitting = false
        binding.checkPaymentButton.isEnabled = true
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
