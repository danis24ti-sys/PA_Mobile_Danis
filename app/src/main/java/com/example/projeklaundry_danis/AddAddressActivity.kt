package com.example.projeklaundry_danis

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projeklaundry_danis.databinding.ActivityAddAddressBinding

class AddAddressActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddAddressBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)
        CheckoutUi.setActiveStep(binding.root, 1)
        binding.recipientNameInput.setText(SessionManager.name(this))
        binding.recipientPhoneInput.setText(SessionManager.phone(this))
        binding.saveAddressButton.setOnClickListener {
            val label = binding.addressLabelInput.text?.toString()?.trim().orEmpty()
            val recipient = binding.recipientNameInput.text?.toString()?.trim().orEmpty()
            val phone = binding.recipientPhoneInput.text?.toString()?.trim().orEmpty()
            val fullAddress = binding.fullAddressInput.text?.toString()?.trim().orEmpty()
            val province = binding.provinceInput.text?.toString()?.trim().orEmpty()
            val city = binding.cityInput.text?.toString()?.trim().orEmpty()
            val district = binding.districtInput.text?.toString()?.trim().orEmpty()
            val postalCode = binding.postalCodeInput.text?.toString()?.trim().orEmpty()
            val landmark = binding.landmarkInput.text?.toString()?.trim().orEmpty()
            if (listOf(label, recipient, phone, fullAddress, province, city, district, postalCode)
                    .any(String::isBlank)
            ) {
                Toast.makeText(this, "Lengkapi label, penerima, kontak, dan alamat", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val address = SavedAddress(
                label = label,
                recipientName = recipient,
                phone = phone,
                fullAddress = fullAddress,
                province = province,
                city = city,
                district = district,
                postalCode = postalCode,
                landmark = landmark,
                isPrimary = binding.primaryAddressSwitch.isChecked
            )
            AddressManager.addAddress(this, address)
            OrderDraftManager.addressLabel = address.label
            OrderDraftManager.address = address.formattedAddress
            OrderDraftManager.recipientName = address.recipientName
            OrderDraftManager.recipientPhone = address.phone
            finish()
        }
    }
}
