package com.example.hastashilpa.ui.marketplace

import android.view.LayoutInflater
import android.view.ViewGroup
import android.util.Log
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.hastashilpa.R
import com.example.hastashilpa.data.Product
import com.example.hastashilpa.databinding.ItemMarketplaceProductBinding
import com.example.hastashilpa.ui.util.DrawableResolver

class MarketplaceProductAdapter(
    private val onItemClick: (Product) -> Unit,
) : ListAdapter<Product, MarketplaceProductAdapter.Vh>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        val binding = ItemMarketplaceProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return Vh(binding)
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.bind(getItem(position))
    }

    inner class Vh(
        private val binding: ItemMarketplaceProductBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Product) {
            val source: Any = if (item.imageUrl.startsWith("http")) {
                item.imageUrl
            } else {
                DrawableResolver.drawableResId(binding.root.context, item.imageUrl)
            }
            Glide.with(binding.imageProduct)
                .load(source)
                .placeholder(R.drawable.design_artisan_placeholder)
                .centerCrop()
                .into(binding.imageProduct)
            binding.textTitle.text = item.name
            binding.textPrice.text = item.priceText
            binding.textArtisan.text = item.description
            binding.textCategory.text = item.category
            binding.root.setOnClickListener {
                Log.d("ITEM_DEBUG", "Clicked: ${item.name} (id=${item.id})")
                onItemClick(item)
            }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Product>() {
            override fun areItemsTheSame(oldItem: Product, newItem: Product) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Product, newItem: Product) =
                oldItem == newItem
        }
    }
}
