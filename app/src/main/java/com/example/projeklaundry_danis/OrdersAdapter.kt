package com.example.projeklaundry_danis

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projeklaundry_danis.data.model.OrderModel
import com.example.projeklaundry_danis.databinding.ItemOrderBinding
import java.text.NumberFormat
import java.util.Locale

class OrdersAdapter(
    private val onEdit: (OrderModel) -> Unit,
    private val onDelete: (OrderModel) -> Unit,
    private val onQrCode: (OrderModel) -> Unit
) : RecyclerView.Adapter<OrdersAdapter.OrderViewHolder>() {
    private var orders = emptyList<OrderModel>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OrderViewHolder(binding, onEdit, onDelete, onQrCode)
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
        private val onQrCode: (OrderModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: OrderModel) {
            binding.orderCustomer.text = order.nama_pelanggan
            binding.orderService.text = "${order.jenis_layanan} • ${order.berat_kg} kg"
            binding.orderTotal.text =
                NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(order.total_harga)
            binding.orderStatus.text = "Status: ${order.status}"
            binding.editOrderButton.setOnClickListener { onEdit(order) }
            binding.deleteOrderButton.setOnClickListener { onDelete(order) }
            binding.qrCodeOrderButton.setOnClickListener { onQrCode(order) }
        }
    }
}
