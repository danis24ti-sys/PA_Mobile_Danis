package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projeklaundry_danis.databinding.ActivitySelectAddressBinding

class SelectAddressActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySelectAddressBinding
    private lateinit var adapter: AddressAdapter
    private var addresses = emptyList<SavedAddress>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        CheckoutUi.setActiveStep(binding.root, 1)
        adapter = AddressAdapter(::selectAddress)
        binding.addressRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.addressRecyclerView.adapter = adapter
        binding.addAddressButton.setOnClickListener {
            startActivity(Intent(this, AddAddressActivity::class.java))
        }
        binding.useAddressButton.setOnClickListener {
            val chosen = addresses.firstOrNull { it.label == OrderDraftManager.addressLabel }
            if (chosen == null) {
                Toast.makeText(this, "Pilih alamat penjemputan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            selectAddress(chosen)
            startActivity(Intent(this, PickupScheduleActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        addresses = AddressManager.getAddresses(this)
        val selected = addresses.firstOrNull { it.label == OrderDraftManager.addressLabel }
            ?: addresses.firstOrNull { it.isPrimary }
            ?: addresses.firstOrNull()
        adapter.submit(addresses, selected?.label)
        selected?.let(::selectAddress)
    }

    private fun selectAddress(address: SavedAddress) {
        OrderDraftManager.addressLabel = address.label
        OrderDraftManager.address = address.formattedAddress
        OrderDraftManager.recipientName = address.recipientName
            .takeUnless { it == "Pelanggan" }
            ?: SessionManager.name(this)
        OrderDraftManager.recipientPhone = address.phone
        adapter.submit(addresses, address.label)
    }
}
