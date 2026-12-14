package com.example.projeklaundry_danis

import android.content.Context
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken

data class SavedAddress(
    val label: String,
    val recipientName: String,
    val phone: String,
    val fullAddress: String,
    val province: String,
    val city: String,
    val district: String,
    val postalCode: String,
    val landmark: String,
    val isPrimary: Boolean
) {
    val formattedAddress: String
        get() = listOf(fullAddress, district, city, province, postalCode)
            .filter(String::isNotBlank)
            .joinToString(", ")
}

object AddressManager {
    private const val PREFS = "LaundryAddresses"
    private const val ADDRESS_KEY = "saved_addresses"
    private val gson = Gson()

    fun getAddresses(context: Context): List<SavedAddress> {
        val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val encoded = preferences.getString(ADDRESS_KEY, null)
        if (encoded == null) {
            return defaultAddresses().also { saveAddresses(context, it) }
        }
        return try {
            val type = object : TypeToken<List<SavedAddress>>() {}.type
            gson.fromJson<List<SavedAddress>>(encoded, type).orEmpty()
        } catch (error: JsonParseException) {
            throw IllegalStateException("Data alamat tersimpan tidak dapat dibaca.", error)
        }
    }

    fun addAddress(context: Context, address: SavedAddress) {
        val addresses = getAddresses(context).toMutableList()
        val updated = if (address.isPrimary) {
            addresses.map { it.copy(isPrimary = false) }.toMutableList()
        } else {
            addresses
        }
        updated.add(if (address.isPrimary || updated.isEmpty()) address.copy(isPrimary = true) else address)
        saveAddresses(context, updated)
    }

    fun setPrimary(context: Context, selected: SavedAddress) {
        saveAddresses(
            context,
            getAddresses(context).map { it.copy(isPrimary = it == selected) }
        )
    }

    private fun saveAddresses(context: Context, addresses: List<SavedAddress>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            putString(ADDRESS_KEY, gson.toJson(addresses))
        }
    }

    private fun defaultAddresses() = listOf(
        SavedAddress(
            label = "Kos Melati",
            recipientName = "Pelanggan",
            phone = "",
            fullAddress = "Jl. Puncak Sari No. 12",
            province = "Riau",
            city = "Pekanbaru",
            district = "Rumbai",
            postalCode = "",
            landmark = "Dekat gerbang utama",
            isPrimary = true
        ),
        SavedAddress(
            label = "Rumah",
            recipientName = "Pelanggan",
            phone = "",
            fullAddress = "Jl. Sudirman",
            province = "Riau",
            city = "Pekanbaru",
            district = "Sukajadi",
            postalCode = "",
            landmark = "",
            isPrimary = false
        )
    )
}
