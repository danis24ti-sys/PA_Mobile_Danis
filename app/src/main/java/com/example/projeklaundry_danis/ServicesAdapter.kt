package com.example.projeklaundry_danis

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projeklaundry_danis.data.model.ServiceModel
import com.example.projeklaundry_danis.databinding.ItemServiceBinding
import java.text.NumberFormat
import java.util.Locale

class ServicesAdapter(
    private val onEdit: (ServiceModel) -> Unit,
    private val onDelete: (ServiceModel) -> Unit,
    private val onSelect: (ServiceModel) -> Unit
) : RecyclerView.Adapter<ServicesAdapter.ServiceViewHolder>() {
    private var allServices = emptyList<ServiceModel>()
    private var visibleServices = emptyList<ServiceModel>()
    private var searchQuery = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServiceViewHolder {
        val binding = ItemServiceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ServiceViewHolder(binding, onEdit, onDelete, onSelect)
    }

    override fun onBindViewHolder(holder: ServiceViewHolder, position: Int) {
        holder.bind(visibleServices[position])
    }

    override fun getItemCount(): Int = visibleServices.size

    fun updateServices(services: List<ServiceModel>) {
        allServices = services
        filterServices(searchQuery)
    }

    fun filterServices(query: String) {
        searchQuery = query.trim()
        visibleServices = if (searchQuery.isEmpty()) {
            allServices
        } else {
            allServices.filter {
                it.nama_layanan.contains(searchQuery, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }

    class ServiceViewHolder(
        private val binding: ItemServiceBinding,
        private val onEdit: (ServiceModel) -> Unit,
        private val onDelete: (ServiceModel) -> Unit,
        private val onSelect: (ServiceModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(service: ServiceModel) {
            binding.root.isClickable = true
            binding.serviceName.text = service.nama_layanan
            binding.serviceDescription.text = "Estimasi ${service.estimasi}"
            binding.servicePrice.text =
                NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).format(service.harga)
            binding.editServiceButton.setOnClickListener { onEdit(service) }
            binding.deleteServiceButton.setOnClickListener { onDelete(service) }
            binding.root.setOnClickListener { onSelect(service) }
        }
    }
}
