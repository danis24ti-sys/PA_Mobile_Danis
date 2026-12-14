package com.example.projeklaundry_danis

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import com.example.projeklaundry_danis.data.model.OrderModel
import com.example.projeklaundry_danis.databinding.ItemOrderBinding
import java.text.NumberFormat
import java.util.Locale

class OrdersAdapter(
    private val onEdit: (OrderModel) -> Unit,
    private val onDelete: (OrderModel) -> Unit,
    private val onQrCode: (OrderModel) -> Unit,
    private val onOpen: (OrderModel) -> Unit,
    private val onReorder: (OrderModel) -> Unit
) : RecyclerView.Adapter<OrdersAdapter.OrderViewHolder>() {
    private var orders = emptyList<OrderModel>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding, onEdit, onDelete, onQrCode, onOpen, onReorder)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    fun updateOrders(newOrders: List<OrderModel>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    class OrderViewHolder(
        private val binding: ItemOrderBinding,
        private val onEdit: (OrderModel) -> Unit,
        private val onDelete: (OrderModel) -> Unit,
        private val onQrCode: (OrderModel) -> Unit,
        private val onOpen: (OrderModel) -> Unit,
        private val onReorder: (OrderModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: OrderModel) {
            binding.orderCustomer.text = order.nama_pelanggan
            binding.orderService.text = "${order.jenis_layanan} • ${order.berat_kg} kg"
            binding.orderTotal.text =
                NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(order.total_harga)
            binding.orderStatus.text = "Status: ${order.status}"
            val completed = isOrderCompleted(order.status)
            binding.orderStatus.apply {
                val density = resources.displayMetrics.density
                setPadding((10 * density).toInt(), (4 * density).toInt(), (10 * density).toInt(), (4 * density).toInt())
                setTextColor(if (completed) Color.rgb(22, 101, 52) else Color.rgb(30, 64, 175))
                background = GradientDrawable().apply {
                    cornerRadius = 16 * density
                    setColor(if (completed) Color.rgb(220, 252, 231) else Color.rgb(219, 234, 254))
                }
            }
            binding.editOrderButton.setOnClickListener { onEdit(order) }
            binding.deleteOrderButton.setOnClickListener { onDelete(order) }
            binding.qrCodeOrderButton.setOnClickListener { onQrCode(order) }
            val isCompleted = completed
            binding.reorderButton.visibility = if (isCompleted) android.view.View.VISIBLE else android.view.View.GONE
            binding.reorderButton.setOnClickListener { onReorder(order) }
            binding.root.setOnClickListener { onOpen(order) }
        }
    }

    companion object {
        fun isOrderCompleted(status: String): Boolean {
            val normalized = status.lowercase()
            return listOf("selesai", "complete", "completed", "delivered", "diambil").any(normalized::contains)
        }
    }
}
