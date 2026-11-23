package com.example.projeklaundry_danis.pertemuan_11

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.projeklaundry_danis.R
import com.example.projeklaundry_danis.databinding.ItemProductBinding

class ProductAdapter(
    private val products: List<ProductModel>,
    private val onItemClick: (ProductModel) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ProductViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position])
    }

    override fun getItemCount(): Int = products.size

    class ProductViewHolder(
        private val binding: ItemProductBinding,
        private val onItemClick: (ProductModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: ProductModel) {
            binding.productName.text = product.name
            binding.productPrice.text = product.price
            binding.productImage.load(product.imageUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_product_placeholder)
                error(R.drawable.ic_product_placeholder)
            }
            binding.root.setOnClickListener { onItemClick(product) }
        }
    }
}
