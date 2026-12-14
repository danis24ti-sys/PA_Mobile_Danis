package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projeklaundry_danis.data.api.SupabaseApiClient
import com.example.projeklaundry_danis.data.model.ServiceModel
import com.example.projeklaundry_danis.databinding.FragmentServicesBinding
import com.google.gson.JsonParseException
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.io.IOException

class ServicesFragment : Fragment() {
    private var _binding: FragmentServicesBinding? = null
    private val binding get() = _binding!!
    private lateinit var servicesAdapter: ServicesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentServicesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        servicesAdapter = ServicesAdapter(
            onEdit = ::showServiceDialog,
            onDelete = ::confirmDeleteService,
            onSelect = ::openServiceDetail
        )
        binding.servicesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.servicesRecyclerView.adapter = servicesAdapter
        binding.addServiceButton.setOnClickListener { showServiceDialog(null) }
        updateEmptyState()
        loadServices()

        binding.searchServicesInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                servicesAdapter.filterServices(s?.toString().orEmpty())
                binding.emptyServicesMessage.text =
                    if (s.isNullOrBlank()) "Belum ada layanan" else "Layanan tidak ditemukan"
                updateEmptyState()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun openServiceDetail(service: ServiceModel) {
        startActivity(Intent(requireContext(), ServiceDetailActivity::class.java).apply {
            putExtra(ServiceDetailActivity.EXTRA_ID, service.id ?: -1)
            putExtra(ServiceDetailActivity.EXTRA_NAME, service.nama_layanan)
            putExtra(ServiceDetailActivity.EXTRA_PRICE, service.harga)
            putExtra(ServiceDetailActivity.EXTRA_ESTIMATE, service.estimasi)
        })
    }

    private fun updateEmptyState() {
        val isEmpty = servicesAdapter.itemCount == 0
        if (isEmpty && binding.emptyServicesMessage.text.isNullOrBlank()) {
            binding.emptyServicesMessage.text = "Belum ada layanan"
        }
        binding.emptyServicesMessage.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.servicesRecyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun loadServices() {
        binding.emptyServicesMessage.text = "Memuat layanan..."
        binding.emptyServicesMessage.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.service.getServices()
                if (response.isSuccessful) {
                    val services = response.body()
                    if (services == null) {
                        showError("Server tidak mengembalikan data layanan")
                        return@launch
                    }
                    servicesAdapter.updateServices(services)
                    binding.emptyServicesMessage.text = "Belum ada layanan"
                    updateEmptyState()
                } else {
                    showError("Gagal memuat layanan (${response.code()})")
                }
            } catch (error: IOException) {
                showError("Tidak dapat menghubungi server. Periksa koneksi internet.")
            } catch (error: JsonParseException) {
                showError("Format data layanan dari server tidak valid.")
            }
        }
    }

    private fun showServiceDialog(service: ServiceModel?) {
        val context = requireContext()
        val nameInput = EditText(context).apply {
            hint = "Nama layanan"
            setText(service?.nama_layanan.orEmpty())
        }
        val priceInput = EditText(context).apply {
            hint = "Harga"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(service?.harga?.toString().orEmpty())
        }
        val estimateInput = EditText(context).apply {
            hint = "Estimasi (contoh: 2 hari)"
            setText(service?.estimasi.orEmpty())
        }
        val fields = formContainer(nameInput, priceInput, estimateInput)
        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(if (service == null) "Tambah layanan" else "Edit layanan")
            .setView(fields)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = nameInput.text.toString().trim()
                val price = priceInput.text.toString().toIntOrNull()
                val estimate = estimateInput.text.toString().trim()
                if (name.isEmpty() || price == null || price <= 0 || estimate.isEmpty()) {
                    Toast.makeText(context, "Isi semua data dengan benar", Toast.LENGTH_SHORT).show()
                } else if (service != null && service.id == null) {
                    Toast.makeText(context, "ID layanan tidak tersedia", Toast.LENGTH_SHORT).show()
                } else {
                    saveService(
                        service?.id,
                        ServiceModel(nama_layanan = name, harga = price, estimasi = estimate)
                    )
                    dialog.dismiss()
                }
            }
        }
        dialog.show()
    }

    private fun confirmDeleteService(service: ServiceModel) {
        val id = service.id
        if (id == null) {
            Toast.makeText(requireContext(), "ID layanan tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus layanan?")
            .setMessage("Layanan ${service.nama_layanan} akan dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ -> deleteService(id) }
            .show()
    }

    private fun saveService(id: Int?, service: ServiceModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = if (id == null) {
                    SupabaseApiClient.service.createService(service)
                } else {
                    SupabaseApiClient.service.updateService("eq.$id", service)
                }
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Layanan berhasil disimpan", Toast.LENGTH_SHORT).show()
                    loadServices()
                } else {
                    showError("Gagal menyimpan layanan (${response.code()})")
                }
            } catch (error: IOException) {
                showError("Tidak dapat menghubungi server. Periksa koneksi internet.")
            } catch (error: JsonParseException) {
                showError("Format data layanan dari server tidak valid.")
            }
        }
    }

    private fun deleteService(id: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.service.deleteService("eq.$id")
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Layanan berhasil dihapus", Toast.LENGTH_SHORT).show()
                    loadServices()
                } else {
                    showError("Gagal menghapus layanan (${response.code()})")
                }
            } catch (error: IOException) {
                showError("Tidak dapat menghubungi server. Periksa koneksi internet.")
            } catch (error: JsonParseException) {
                showError("Format data layanan dari server tidak valid.")
            }
        }
    }

    private fun formContainer(vararg fields: EditText): LinearLayout =
        LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (20 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, 0)
            fields.forEach { addView(it) }
        }

    private fun showError(message: String) {
        binding.emptyServicesMessage.text = message
        binding.emptyServicesMessage.visibility = View.VISIBLE
        if (servicesAdapter.itemCount == 0) {
            binding.servicesRecyclerView.visibility = View.GONE
        }
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
