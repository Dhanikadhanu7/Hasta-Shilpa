package com.example.hastashilpa.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import android.util.Log
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.hastashilpa.R
import com.example.hastashilpa.databinding.ItemHomePinBinding
import com.example.hastashilpa.ui.util.DrawableResolver
import com.example.hastashilpa.viewmodel.HomeViewModel

class HomePinAdapter(
    private val onOpen: (HomeViewModel.HomeCardUi) -> Unit,
    private val onFavoriteToggle: (HomeViewModel.HomeCardUi, Boolean) -> Unit,
) : RecyclerView.Adapter<HomePinAdapter.VH>() {

    private val items = mutableListOf<HomeViewModel.HomeCardUi>()

    fun submitList(newItems: List<HomeViewModel.HomeCardUi>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHomePinBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class VH(
        private val binding: ItemHomePinBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: HomeViewModel.HomeCardUi) {
            val source: Any = if (item.imageUrl.startsWith("http")) {
                item.imageUrl
            } else {
                DrawableResolver.drawableResId(binding.root.context, item.imageUrl)
            }
            Glide.with(binding.imageDesign)
                .load(source)
                .placeholder(R.drawable.design_artisan_placeholder)
                .centerCrop()
                .into(binding.imageDesign)
            binding.textTitle.text = item.title
            binding.textCategory.text = item.category
            binding.buttonFavorite.setImageResource(
                if (item.isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border,
            )

            binding.root.setOnClickListener {
                Log.d("ITEM_DEBUG", "Clicked: ${item.title} (id=${item.id})")
                onOpen(item)
            }
            binding.buttonFavorite.setOnClickListener {
                onFavoriteToggle(item, !item.isFavorite)
            }
        }
    }
}
