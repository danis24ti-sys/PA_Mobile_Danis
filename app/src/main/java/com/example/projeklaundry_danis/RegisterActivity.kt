package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.projeklaundry_danis.data.api.SupabaseApiClient
import com.example.projeklaundry_danis.data.model.UserModel
import com.example.projeklaundry_danis.databinding.ActivityRegisterBinding
import com.google.gson.JsonParseException
import kotlinx.coroutines.launch
import java.io.IOException

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inisialisasi View Binding
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle edge-to-edge window insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Setup Toolbar & Back Navigation -> kembali ke LoginActivity
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Aksi Tombol Buat Akun
        binding.btnRegister.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val username = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (fullName.isEmpty() || phone.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
            } else if (!binding.cbTerms.isChecked) {
                Toast.makeText(this, "Anda harus menyetujui Syarat & Ketentuan", Toast.LENGTH_SHORT).show()
            } else {
                binding.btnRegister.isEnabled = false
                lifecycleScope.launch {
                    try {
                        val response = SupabaseApiClient.service.registerUser(
                            UserModel(
                                nama = fullName,
                                email = email,
                                password = password,
                                no_hp = phone
                            )
                        )
                        if (response.isSuccessful) {
                            val createdUser = response.body()?.firstOrNull()
                                ?: UserModel(
                                    nama = fullName,
                                    email = email,
                                    password = password,
                                    no_hp = phone
                                )
                            SessionManager.save(this@RegisterActivity, createdUser)
                            val intent = Intent(this@RegisterActivity, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            }
                            startActivity(intent)
                            finish()
                        } else {
                            val details = response.errorBody()?.string()?.takeIf(String::isNotBlank)
                            Toast.makeText(
                                this@RegisterActivity,
                                details ?: "Registrasi gagal (${response.code()})",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } catch (error: IOException) {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Tidak dapat menghubungi server. Periksa koneksi internet.",
                            Toast.LENGTH_LONG
                        ).show()
                    } catch (error: JsonParseException) {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Format data dari server tidak valid.",
                            Toast.LENGTH_LONG
                        ).show()
                    } finally {
                        binding.btnRegister.isEnabled = true
                    }
                }
            }
        }

        // Aksi Tautan Sudah punya akun? Masuk
        binding.tvLoginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
