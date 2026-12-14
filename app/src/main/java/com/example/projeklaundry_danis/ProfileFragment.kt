package com.example.projeklaundry_danis

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.projeklaundry_danis.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userPreferences = requireActivity().getSharedPreferences("UserPref", Context.MODE_PRIVATE)
        binding.switchDarkMode.isChecked = userPreferences.getBoolean("dark_mode", false)
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            userPreferences.edit().putBoolean("dark_mode", isChecked).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        val name = SessionManager.name(requireContext())
        binding.profileName.text = name
        binding.profilePhone.text = SessionManager.phone(requireContext())
            .ifBlank { SessionManager.email(requireContext()) }
        binding.profileInitials.text = name.split(Regex("\\s+"))
            .filter(String::isNotBlank)
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
            .ifBlank { "B" }

        binding.savedAddressMenu.setOnClickListener {
            startActivity(Intent(requireContext(), SelectAddressActivity::class.java))
        }
        binding.accountSecurityMenu.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Keamanan akun")
                .setMessage("Akun terdaftar dengan ${SessionManager.email(requireContext()).ifBlank { "nomor ponsel yang tersimpan" }}.")
                .setPositiveButton("Mengerti", null)
                .show()
        }
        binding.notificationSettingsMenu.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }
        binding.helpCenterMenu.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Pusat bantuan")
                .setMessage("Hubungi tim bersih. melalui menu Hubungi Bersih jika kamu membutuhkan bantuan.")
                .setPositiveButton("Tutup", null)
                .show()
        }
        binding.contactMenu.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Hubungi Bersih")
                .setMessage("Silakan hubungi outlet Bersih tempat pesananmu dibuat untuk bantuan langsung.")
                .setPositiveButton("Mengerti", null)
                .show()
        }
        binding.termsMenu.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Syarat & Ketentuan")
                .setMessage("Pesanan diproses sesuai layanan dan jadwal yang dipilih. Harga akhir dapat mengikuti berat aktual cucian.")
                .setPositiveButton("Tutup", null)
                .show()
        }

        binding.tvDevProfileMenu.setOnClickListener {
            val intent = Intent(requireContext(), DeveloperActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin logout?")
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .setPositiveButton("Ya") { _, _ ->
                    SessionManager.clear(requireContext())

                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                }
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
