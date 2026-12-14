package com.example.projeklaundry_danis

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.projeklaundry_danis.databinding.ItemSavedAddressBinding

class AddressAdapter(
    private val onSelected: (SavedAddress) -> Unit
) : RecyclerView.Adapter<AddressAdapter.AddressViewHolder>() {
    private var addresses = emptyList<SavedAddress>()
    private var selectedLabel: String? = null

    fun submit(addresses: List<SavedAddress>, selectedLabel: String?) {
        this.addresses = addresses
        this.selectedLabel = selectedLabel
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = AddressViewHolder(
        ItemSavedAddressBinding.inflate(LayoutInflater.from(parent.context), parent, false),
        ::select
    )

    override fun onBindViewHolder(holder: AddressViewHolder, position: Int) =
        holder.bind(addresses[position], selectedLabel)

    override fun getItemCount() = addresses.size

    private fun select(address: SavedAddress) {
        selectedLabel = address.label
        onSelected(address)
        notifyDataSetChanged()
    }

    class AddressViewHolder(
        private val binding: ItemSavedAddressBinding,
        private val onSelected: (SavedAddress) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(address: SavedAddress, selectedLabel: String?) {
            binding.addressLabel.text = address.label + if (address.isPrimary) " • Utama" else ""
            binding.addressRecipient.text = "${address.recipientName} • ${address.phone.ifBlank { "Nomor belum diisi" }}"
            binding.addressDetails.text = address.formattedAddress
            binding.addressRadio.isChecked = address.label == selectedLabel
            binding.root.setOnClickListener { onSelected(address) }
            binding.addressRadio.setOnClickListener { onSelected(address) }
        }
    }
}
