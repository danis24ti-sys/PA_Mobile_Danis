package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projeklaundry_danis.databinding.ActivityPickupScheduleBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class PickupScheduleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPickupScheduleBinding
    private lateinit var dateAdapter: PickupDateAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPickupScheduleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        CheckoutUi.setActiveStep(binding.root, 2)

        val dates = (0..6).map { offset ->
            val date = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            PickupDate(
                value = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date.time),
                label = SimpleDateFormat("EEE\ndd MMM", Locale.forLanguageTag("id-ID")).format(date.time)
            )
        }
        val selectedDate = OrderDraftManager.pickupDate.takeIf { value ->
            dates.any { it.value == value }
        } ?: dates.first().value
        OrderDraftManager.pickupDate = selectedDate
        dateAdapter = PickupDateAdapter { OrderDraftManager.pickupDate = it.value }
        binding.pickupDateRecyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.pickupDateRecyclerView.adapter = dateAdapter
        dateAdapter.submit(dates, selectedDate)

        binding.pickupSlotGroup.check(
            when (OrderDraftManager.pickupSlot) {
                "13.00-15.00" -> binding.slotEarlyAfternoon.id
                "15.00-17.00" -> binding.slotLateAfternoon.id
                "17.00-19.00" -> binding.slotEvening.id
                else -> binding.slotMorning.id
            }
        )
        binding.pickupSlotGroup.setOnCheckedChangeListener { _, checkedId ->
            OrderDraftManager.pickupSlot = when (checkedId) {
                binding.slotEarlyAfternoon.id -> "13.00-15.00"
                binding.slotLateAfternoon.id -> "15.00-17.00"
                binding.slotEvening.id -> "17.00-19.00"
                else -> "09.00-11.00"
            }
        }
        binding.deliveryMethodGroup.check(
            if (OrderDraftManager.deliveryMethod == "Ambil di outlet") binding.pickupAtOutlet.id
            else binding.deliverToAddress.id
        )
        binding.deliveryMethodGroup.setOnCheckedChangeListener { _, checkedId ->
            OrderDraftManager.deliveryMethod =
                if (checkedId == binding.pickupAtOutlet.id) "Ambil di outlet"
                else "Antar ke alamat saya"
        }
        binding.summaryButton.setOnClickListener {
            if (OrderDraftManager.pickupDate.isBlank() || OrderDraftManager.pickupSlot.isBlank()) {
                Toast.makeText(this, "Pilih tanggal dan slot penjemputan", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(this, OrderSummaryActivity::class.java))
            }
        }
    }
}
