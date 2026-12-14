package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.projeklaundry_danis.databinding.ActivityHomeBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inisialisasi View Binding
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        if (savedInstanceState == null) {
            val openOrders = intent.getBooleanExtra("open_orders", false)
            val destination = when {
                openOrders -> R.id.nav_orders
                intent.getBooleanExtra("open_home", false) -> R.id.nav_home
                else -> R.id.nav_home
            }
            showFragment(if (destination == R.id.nav_orders) OrdersFragment() else HomeFragment())
            binding.bottomNav.selectedItemId = destination
        }
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> showFragment(HomeFragment())
                R.id.nav_services -> showFragment(ServicesFragment())
                R.id.nav_orders -> showFragment(OrdersFragment())
                R.id.nav_profile -> showFragment(ProfileFragment())
                else -> return@setOnItemSelectedListener false
            }
            true
        }
    }

    fun openServices() {
        binding.bottomNav.selectedItemId = R.id.nav_services
    }

    fun openOrders() {
        binding.bottomNav.selectedItemId = R.id.nav_orders
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("open_orders", false)) openOrders()
        if (intent.getBooleanExtra("open_home", false)) {
            binding.bottomNav.selectedItemId = R.id.nav_home
        }
    }

    private fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
