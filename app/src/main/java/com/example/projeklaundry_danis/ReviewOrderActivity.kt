package com.example.projeklaundry_danis

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projeklaundry_danis.databinding.ActivityReviewOrderBinding

class ReviewOrderActivity : AppCompatActivity() {
    private lateinit var binding: ActivityReviewOrderBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReviewOrderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val service = intent.getStringExtra(EXTRA_SERVICE).orEmpty().ifBlank { "Layanan laundry" }
        val weight = intent.getFloatExtra(EXTRA_WEIGHT, 0f)
        binding.reviewServiceText.text =
            "$service${if (weight > 0) " • $weight kg" else ""}"
        binding.sendReviewButton.setOnClickListener {
            Toast.makeText(this, "Terima kasih atas ulasanmu!", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("open_home", true)
            })
            finish()
        }
    }

    companion object {
        const val EXTRA_ORDER_ID = "review_order_id"
        const val EXTRA_SERVICE = "review_service"
        const val EXTRA_WEIGHT = "review_weight"
    }
}
