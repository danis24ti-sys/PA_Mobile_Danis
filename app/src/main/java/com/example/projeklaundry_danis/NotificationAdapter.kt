package com.example.projeklaundry_danis

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projeklaundry_danis.data.model.OrderModel
import com.example.projeklaundry_danis.databinding.ItemNotificationBinding

data class NotificationItem(
    val title: String,
    val message: String,
    val order: OrderModel? = null
)

class NotificationAdapter(
    private val onOrderClick: (OrderModel) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {
    private var items = emptyList<NotificationItem>()

    fun submit(items: List<NotificationItem>) {
        this.items = items
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = NotificationViewHolder(
        ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false),
        onOrderClick
    )

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) =
        holder.bind(items[position])

    override fun getItemCount() = items.size

    class NotificationViewHolder(
        private val binding: ItemNotificationBinding,
        private val onOrderClick: (OrderModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: NotificationItem) {
            binding.notificationTitle.text = item.title
            binding.notificationMessage.text = item.message
            binding.notificationCard.isClickable = item.order != null
            binding.notificationCard.setOnClickListener {
                item.order?.let(onOrderClick)
            }
        }
    }
}
