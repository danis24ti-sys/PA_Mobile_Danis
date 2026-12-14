package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.projeklaundry_danis.data.api.SupabaseApiClient
import com.example.projeklaundry_danis.databinding.ActivityLoginBinding
import com.google.gson.JsonParseException
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.io.IOException

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnLogin.setOnClickListener {
            val usernameInput = binding.etPhone.text.toString().trim()
            val passwordInput = binding.etPassword.text.toString().trim()
            if (usernameInput.isBlank() || passwordInput.isBlank()) {
                Toast.makeText(this, "Masukkan email/nomor ponsel dan kata sandi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (usernameInput.equals("demo@bersih.app", true) && passwordInput == "bersih123") {
                SessionManager.saveDemo(this)
                openMain()
                return@setOnClickListener
            }
            binding.btnLogin.isEnabled = false
            lifecycleScope.launch {
                try {
                    val identifier = usernameInput.replace("\"", "\\\"")
                    val accountFilter = if (identifier.contains("@")) {
                        "email.eq.\"$identifier\""
                    } else {
                        "no_hp.eq.\"$identifier\""
                    }
                    val response = SupabaseApiClient.service.loginUser(
                        accountFilter = "($accountFilter)",
                        passwordFilter = "eq.\"${passwordInput.replace("\"", "\\\"")}\""
                    )
                    val user = response.body()?.firstOrNull()
                    if (response.isSuccessful && user != null) {
                        SessionManager.save(this@LoginActivity, user)
                        openMain()
                    } else if (response.isSuccessful || response.code() == 406) {
                        showLoginError()
                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            "Login gagal (${response.code()})",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (error: IOException) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Tidak dapat menghubungi server. Periksa koneksi internet.",
                        Toast.LENGTH_LONG
                    ).show()
                } catch (error: JsonParseException) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Format data pengguna dari server tidak valid.",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    binding.btnLogin.isEnabled = true
                }
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun showLoginError() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Login Gagal")
            .setMessage("Email/nomor ponsel atau kata sandi salah")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun openMain() {
        Toast.makeText(this, "Berhasil login!", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
