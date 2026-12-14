package com.example.projeklaundry_danis

import com.example.projeklaundry_danis.data.model.ServiceModel

object OrderDraftManager {
    var selectedService: ServiceModel? = null
        private set
    var weightKg: Float = 1f
    var notes: String = ""
    var address: String = "Kos Melati, Jl. Puncak Sari No. 12, Rumbai"
    var addressLabel: String = "Kos Melati"
    var recipientName: String = ""
    var recipientPhone: String = ""
    var pickupDate: String = ""
    var pickupSlot: String = ""
    var deliveryMethod: String = "Antar ke alamat saya"
    var paymentMethod: String = "BCA Virtual Account"
    var createdOrderId: Int? = null

    val serviceCost: Int
        get() = ((selectedService?.harga ?: 0) * weightKg).toInt()

    val pickupFee: Int
        get() = 0

    val deliveryFee: Int
        get() = if (deliveryMethod == "Antar ke alamat saya") 5_000 else 0

    val totalCost: Int
        get() = serviceCost + pickupFee + deliveryFee

    fun selectService(service: ServiceModel) {
        selectedService = service
    }

    fun clear() {
        selectedService = null
        weightKg = 1f
        notes = ""
        address = "Kos Melati, Jl. Puncak Sari No. 12, Rumbai"
        addressLabel = "Kos Melati"
        recipientName = ""
        recipientPhone = ""
        pickupDate = ""
        pickupSlot = ""
        deliveryMethod = "Antar ke alamat saya"
        paymentMethod = "BCA Virtual Account"
        createdOrderId = null
    }
}
