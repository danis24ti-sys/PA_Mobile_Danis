package com.example.projeklaundry_danis

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projeklaundry_danis.databinding.ItemPickupDateBinding

data class PickupDate(val value: String, val label: String)

class PickupDateAdapter(
    private val onSelected: (PickupDate) -> Unit
) : RecyclerView.Adapter<PickupDateAdapter.DateViewHolder>() {
    private var dates = emptyList<PickupDate>()
    private var selectedDate: String? = null

    fun submit(dates: List<PickupDate>, selectedDate: String?) {
        this.dates = dates
        this.selectedDate = selectedDate
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = DateViewHolder(
        ItemPickupDateBinding.inflate(LayoutInflater.from(parent.context), parent, false),
        ::select
    )

    override fun onBindViewHolder(holder: DateViewHolder, position: Int) =
        holder.bind(dates[position], selectedDate)

    override fun getItemCount() = dates.size

    private fun select(date: PickupDate) {
        selectedDate = date.value
        onSelected(date)
        notifyDataSetChanged()
    }

    class DateViewHolder(
        private val binding: ItemPickupDateBinding,
        private val onSelected: (PickupDate) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(date: PickupDate, selectedDate: String?) {
            binding.dateText.text = date.label
            binding.dateCard.isChecked = date.value == selectedDate
            binding.dateCard.setOnClickListener { onSelected(date) }
        }
    }
}
