package com.example.projeklaundry_danis

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projeklaundry_danis.data.api.SupabaseApiClient
import com.example.projeklaundry_danis.data.model.OrderModel
import com.example.projeklaundry_danis.databinding.FragmentOrdersBinding
import com.example.projeklaundry_danis.utils.QrCodeHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.JsonParseException
import com.google.zxing.WriterException
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.NumberFormat
import java.util.Locale

class OrdersFragment : Fragment() {
    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!
    private lateinit var ordersAdapter: OrdersAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ordersAdapter = OrdersAdapter(
            onEdit = ::showOrderDialog,
            onDelete = ::confirmDeleteOrder,
            onQrCode = ::showQrCodeDialog
        )
        binding.ordersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.ordersRecyclerView.adapter = ordersAdapter
        binding.addOrderButton.setOnClickListener { showOrderDialog(null) }
        loadOrders()
    }

    private fun showQrCodeDialog(order: OrderModel) {
        val context = requireContext()
        val qrContent =
            "LAUNDRY-ORDER | ID: ${order.id} | Nama: ${order.nama_pelanggan} | " +
                "Layanan: ${order.jenis_layanan} | Total: Rp${order.total_harga} | " +
                "Status: ${order.status}"
        val qrCode = try {
            QrCodeHelper.generateQrCode(qrContent)
        } catch (error: WriterException) {
            Toast.makeText(context, "Gagal membuat QR Code pesanan", Toast.LENGTH_SHORT).show()
            return
        }

        val density = resources.displayMetrics.density
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER_HORIZONTAL
            val horizontalPadding = (20 * density).toInt()
            setPadding(horizontalPadding, (8 * density).toInt(), horizontalPadding, 0)
        }
        val qrImage = ImageView(context).apply {
            setImageBitmap(qrCode)
            contentDescription = "QR Code pesanan ${order.id ?: "-"}"
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        content.addView(
            qrImage,
            LinearLayout.LayoutParams((240 * density).toInt(), (240 * density).toInt())
        )
        val totalFormatted =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(order.total_harga)
        content.addView(
            TextView(context).apply {
                text = "ID Pesanan: ${order.id ?: "-"}\n" +
                    "Nama Pelanggan: ${order.nama_pelanggan}\n" +
                    "Jenis Layanan: ${order.jenis_layanan}\n" +
                    "Total Harga: $totalFormatted\n" +
                    "Status: ${order.status}"
                textSize = 14f
                setPadding(0, (12 * density).toInt(), 0, (8 * density).toInt())
            }
        )

        MaterialAlertDialogBuilder(context)
            .setTitle("QR Code Pesanan")
            .setView(content)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun loadOrders() {
        binding.ordersMessage.text = "Memuat pesanan..."
        binding.ordersMessage.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.service.getOrders()
                if (response.isSuccessful) {
                    val orders = response.body()
                    if (orders == null) {
                        showError("Server tidak mengembalikan data pesanan")
                        return@launch
                    }
                    ordersAdapter.updateOrders(orders)
                    binding.ordersMessage.text = "Belum ada pesanan"
                    updateEmptyState()
                } else {
                    showError("Gagal memuat pesanan (${response.code()})")
                }
            } catch (error: IOException) {
                showError("Tidak dapat menghubungi server. Periksa koneksi internet.")
            } catch (error: JsonParseException) {
                showError("Format data pesanan dari server tidak valid.")
            }
        }
    }

    private fun showOrderDialog(order: OrderModel?) {
        val context = requireContext()
        val customerInput = EditText(context).apply {
            hint = "Nama pelanggan"
            setText(order?.nama_pelanggan.orEmpty())
        }
        val serviceInput = EditText(context).apply {
            hint = "Jenis layanan"
            setText(order?.jenis_layanan.orEmpty())
        }
        val weightInput = EditText(context).apply {
            hint = "Berat (kg)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(order?.berat_kg?.toString().orEmpty())
        }
        val totalInput = EditText(context).apply {
            hint = "Total harga"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(order?.total_harga?.toString().orEmpty())
        }
        val statusInput = EditText(context).apply {
            hint = "Status"
            setText(order?.status.orEmpty())
        }
        val form = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (20 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, 0)
            addView(customerInput)
            addView(serviceInput)
            addView(weightInput)
            addView(totalInput)
            addView(statusInput)
        }
        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(if (order == null) "Tambah pesanan" else "Edit pesanan")
            .setView(form)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val customer = customerInput.text.toString().trim()
                val serviceType = serviceInput.text.toString().trim()
                val weight = weightInput.text.toString().toFloatOrNull()
                val total = totalInput.text.toString().toIntOrNull()
                val status = statusInput.text.toString().trim()
                if (
                    customer.isEmpty() || serviceType.isEmpty() || weight == null ||
                    !weight.isFinite() || weight <= 0f || total == null || total <= 0 ||
                    status.isEmpty()
                ) {
                    Toast.makeText(context, "Isi semua data dengan benar", Toast.LENGTH_SHORT).show()
                } else if (order != null && order.id == null) {
                    Toast.makeText(context, "ID pesanan tidak tersedia", Toast.LENGTH_SHORT).show()
                } else {
                    saveOrder(
                        order?.id,
                        OrderModel(
                            nama_pelanggan = customer,
                            jenis_layanan = serviceType,
                            berat_kg = weight,
                            total_harga = total,
                            status = status
                        )
                    )
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun confirmDeleteOrder(order: OrderModel) {
        val id = order.id
        if (id == null) {
            Toast.makeText(requireContext(), "ID pesanan tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus pesanan?")
            .setMessage("Pesanan ${order.nama_pelanggan} akan dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ -> deleteOrder(id) }
            .show()
    }

    private fun saveOrder(id: Int?, order: OrderModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = if (id == null) {
                    SupabaseApiClient.service.createOrder(order)
                } else {
                    SupabaseApiClient.service.updateOrder("eq.$id", order)
                }
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Pesanan berhasil disimpan", Toast.LENGTH_SHORT).show()
                    loadOrders()
                } else {
                    showError("Gagal menyimpan pesanan (${response.code()})")
                }
            } catch (error: IOException) {
                showError("Tidak dapat menghubungi server. Periksa koneksi internet.")
            } catch (error: JsonParseException) {
                showError("Format data pesanan dari server tidak valid.")
            }
        }
    }

    private fun deleteOrder(id: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.service.deleteOrder("eq.$id")
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Pesanan berhasil dihapus", Toast.LENGTH_SHORT).show()
                    loadOrders()
                } else {
                    showError("Gagal menghapus pesanan (${response.code()})")
                }
            } catch (error: IOException) {
                showError("Tidak dapat menghubungi server. Periksa koneksi internet.")
            } catch (error: JsonParseException) {
                showError("Format data pesanan dari server tidak valid.")
            }
        }
    }

    private fun updateEmptyState() {
        val isEmpty = ordersAdapter.itemCount == 0
        binding.ordersMessage.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.ordersRecyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun showError(message: String) {
        binding.ordersMessage.text = message
        binding.ordersMessage.visibility = View.VISIBLE
        if (ordersAdapter.itemCount == 0) {
            binding.ordersRecyclerView.visibility = View.GONE
        }
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
