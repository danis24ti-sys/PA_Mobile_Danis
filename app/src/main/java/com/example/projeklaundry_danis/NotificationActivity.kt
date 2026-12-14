package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projeklaundry_danis.data.api.SupabaseApiClient
import com.example.projeklaundry_danis.data.model.OrderModel
import com.example.projeklaundry_danis.databinding.ActivityNotificationBinding
import com.google.gson.JsonParseException
import kotlinx.coroutines.launch
import java.io.IOException

class NotificationActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNotificationBinding
    private lateinit var todayAdapter: NotificationAdapter
    private lateinit var previousAdapter: NotificationAdapter
    private var orders = emptyList<OrderModel>()
    private var selectedFilter = Filter.ALL

    private enum class Filter { ALL, ORDERS, PROMOS }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        todayAdapter = NotificationAdapter(::openOrder)
        previousAdapter = NotificationAdapter(::openOrder)
        binding.todayNotificationsList.layoutManager = LinearLayoutManager(this)
        binding.todayNotificationsList.adapter = todayAdapter
        binding.previousNotificationsList.layoutManager = LinearLayoutManager(this)
        binding.previousNotificationsList.adapter = previousAdapter
        binding.notificationFilterGroup.check(binding.allNotificationsFilter.id)
        binding.notificationFilterGroup.addOnButtonCheckedListener { _, id, checked ->
            if (checked) {
                selectedFilter = when (id) {
                    binding.orderNotificationsFilter.id -> Filter.ORDERS
                    binding.promoNotificationsFilter.id -> Filter.PROMOS
                    else -> Filter.ALL
                }
                render()
            }
        }
        loadOrders()
    }

    private fun loadOrders() {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.service.getOrders()
                if (!response.isSuccessful) {
                    showError("Gagal memuat notifikasi (${response.code()}).")
                    return@launch
                }
                orders = response.body().orEmpty().sortedByDescending { it.id ?: -1 }
                render()
            } catch (error: IOException) {
                showError("Notifikasi tidak dapat dimuat. Periksa koneksi internet.")
            } catch (error: JsonParseException) {
                showError("Format notifikasi dari server tidak valid.")
            }
        }
    }

    private fun render() {
        val orderItems = if (selectedFilter == Filter.PROMOS) emptyList() else orders.map {
            NotificationItem(
                title = "Pesanan #${it.id ?: "-"}",
                message = "${it.jenis_layanan} • ${it.status}",
                order = it
            )
        }
        val promoItems = if (selectedFilter == Filter.ORDERS) emptyList() else listOf(
            NotificationItem(
                title = "Promo bersih.",
                message = "Cucian beres, hemat 20% untuk layanan pilihan."
            )
        )
        val todayItems = (orderItems.take(1) + promoItems)
        val previousItems = orderItems.drop(1)
        todayAdapter.submit(todayItems)
        previousAdapter.submit(previousItems)
        binding.todayNotificationsHeader.visibility = if (todayItems.isEmpty()) View.GONE else View.VISIBLE
        binding.previousNotificationsHeader.visibility =
            if (previousItems.isEmpty()) View.GONE else View.VISIBLE
        binding.previousNotificationsList.visibility =
            if (previousItems.isEmpty()) View.GONE else View.VISIBLE
        binding.notificationEmptyText.visibility =
            if (todayItems.isEmpty() && previousItems.isEmpty()) View.VISIBLE else View.GONE
        binding.todayNotificationsList.visibility = if (todayItems.isEmpty()) View.GONE else View.VISIBLE
        binding.previousNotificationsList.visibility =
            if (previousItems.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun openOrder(order: OrderModel) {
        val id = order.id
        if (id == null) {
            Toast.makeText(this, "ID pesanan tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        startActivity(
            Intent(this, OrderTrackingActivity::class.java)
                .putExtra(OrderTrackingActivity.EXTRA_ORDER_ID, id)
        )
    }

    private fun showError(message: String) {
        binding.notificationEmptyText.text = message
        binding.notificationEmptyText.visibility = View.VISIBLE
    }
}
