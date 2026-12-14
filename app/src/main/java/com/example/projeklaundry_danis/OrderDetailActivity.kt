package com.example.projeklaundry_danis

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projeklaundry_danis.data.model.OrderModel
import com.example.projeklaundry_danis.databinding.ActivityOrderDetailBinding
import com.example.projeklaundry_danis.databinding.DialogOrderQrBinding
import com.example.projeklaundry_danis.utils.QrCodeHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.zxing.WriterException

class OrderDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOrderDetailBinding
    private lateinit var order: OrderModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val parsedOrder = fromIntent(intent)
        if (parsedOrder == null) {
            Toast.makeText(this, "Data pesanan tidak tersedia", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        order = parsedOrder
        binding = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.detailOrderCode.text = "ID Pesanan #${order.id}"
        binding.detailStatusText.text = "Status: ${order.status}"
        binding.detailServiceText.text =
            "Layanan: ${order.jenis_layanan}\nBerat: ${order.berat_kg} kg\nPelanggan: ${order.nama_pelanggan}"
        binding.detailAddressText.text = if (OrderDraftManager.createdOrderId == order.id) {
            "${OrderDraftManager.addressLabel}\n${OrderDraftManager.address}\n" +
                "Pengantaran: ${OrderDraftManager.deliveryMethod}"
        } else {
            "Detail alamat tidak tersedia untuk pesanan ini."
        }
        binding.detailReceiptText.text =
            "Biaya layanan: Rp${order.total_harga}\nPenjemputan: Rp0\nTotal dibayar: Rp${order.total_harga}"
        binding.receiptQrButton.setOnClickListener { showReceiptQr() }
        val isCompleted = OrdersAdapter.isOrderCompleted(order.status)
        binding.reviewOrderButton.visibility =
            if (isCompleted) android.view.View.VISIBLE else android.view.View.GONE
        binding.reviewOrderButton.setOnClickListener {
            startActivity(
                Intent(this, ReviewOrderActivity::class.java)
                    .putExtra(ReviewOrderActivity.EXTRA_ORDER_ID, order.id ?: -1)
                    .putExtra(ReviewOrderActivity.EXTRA_SERVICE, order.jenis_layanan)
                    .putExtra(ReviewOrderActivity.EXTRA_WEIGHT, order.berat_kg)
            )
        }
    }

    private fun showReceiptQr() {
        val text = "LAUNDRY-ORDER | ID: ${order.id} | Nama: ${order.nama_pelanggan} | " +
            "Layanan: ${order.jenis_layanan} | Total: Rp${order.total_harga} | Status: ${order.status}"
        val bitmap = try {
            QrCodeHelper.generateQrCode(text)
        } catch (error: WriterException) {
            Toast.makeText(this, "QR Struk tidak dapat dibuat", Toast.LENGTH_SHORT).show()
            return
        }
        val dialogBinding = DialogOrderQrBinding.inflate(layoutInflater)
        dialogBinding.receiptQrImage.setImageBitmap(bitmap)
        dialogBinding.receiptQrInfo.text =
            "Pesanan #${order.id}\n${order.jenis_layanan}\nRp${order.total_harga}"
        MaterialAlertDialogBuilder(this)
            .setTitle("QR Struk")
            .setView(dialogBinding.root)
            .setPositiveButton("Tutup", null)
            .show()
    }

    companion object {
        private const val EXTRA_ID = "detail_order_id"
        private const val EXTRA_NAME = "detail_order_name"
        private const val EXTRA_SERVICE = "detail_order_service"
        private const val EXTRA_WEIGHT = "detail_order_weight"
        private const val EXTRA_TOTAL = "detail_order_total"
        private const val EXTRA_STATUS = "detail_order_status"

        fun intent(context: Context, order: OrderModel): Intent =
            Intent(context, OrderDetailActivity::class.java)
                .putExtra(EXTRA_ID, order.id ?: -1)
                .putExtra(EXTRA_NAME, order.nama_pelanggan)
                .putExtra(EXTRA_SERVICE, order.jenis_layanan)
                .putExtra(EXTRA_WEIGHT, order.berat_kg)
                .putExtra(EXTRA_TOTAL, order.total_harga)
                .putExtra(EXTRA_STATUS, order.status)

        fun fromIntent(intent: Intent): OrderModel? {
            val id = intent.getIntExtra(EXTRA_ID, -1)
            val name = intent.getStringExtra(EXTRA_NAME) ?: return null
            val service = intent.getStringExtra(EXTRA_SERVICE) ?: return null
            if (id < 0) return null
            return OrderModel(
                id = id,
                nama_pelanggan = name,
                jenis_layanan = service,
                berat_kg = intent.getFloatExtra(EXTRA_WEIGHT, 0f),
                total_harga = intent.getIntExtra(EXTRA_TOTAL, 0),
                status = intent.getStringExtra(EXTRA_STATUS).orEmpty()
            )
        }
    }
}
