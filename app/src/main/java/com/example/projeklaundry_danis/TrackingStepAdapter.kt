package com.example.projeklaundry_danis

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projeklaundry_danis.databinding.ItemTrackingStepBinding

class TrackingStepAdapter : RecyclerView.Adapter<TrackingStepAdapter.StepViewHolder>() {
    private val labels = listOf(
        "Pesanan dikonfirmasi",
        "Cucian dijemput",
        "Sedang dicuci",
        "Dikeringkan & disetrika",
        "Siap diantar",
        "Selesai"
    )
    private var activeStep = -1

    fun setActiveStep(step: Int) {
        activeStep = step
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = StepViewHolder(
        ItemTrackingStepBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: StepViewHolder, position: Int) =
        holder.bind(labels[position], position, activeStep)

    override fun getItemCount() = labels.size

    class StepViewHolder(private val binding: ItemTrackingStepBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(label: String, position: Int, activeStep: Int) {
            val reached = position <= activeStep
            binding.stepIndicator.text = if (reached) "●" else "○"
            binding.stepIndicator.setTextColor(
                if (reached) Color.rgb(37, 99, 235) else Color.GRAY
            )
            binding.stepLabel.text = label
            binding.stepLabel.setTypeface(
                binding.stepLabel.typeface,
                if (position == activeStep) android.graphics.Typeface.BOLD
                else android.graphics.Typeface.NORMAL
            )
        }
    }
}
