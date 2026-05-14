package com.example.hastashilpa.ui.design

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.hastashilpa.R
import com.example.hastashilpa.database.DesignEntity
import com.example.hastashilpa.databinding.ItemDesignCardBinding
import com.example.hastashilpa.ui.util.DrawableResolver

/**
 * Grid card for the Design Library — binds offline drawable names with graceful fallback.
 */
class DesignCatalogAdapter(
    private val onOpen: (DesignEntity) -> Unit,
    private val onFavoriteToggle: (DesignEntity, Boolean) -> Unit,
) : RecyclerView.Adapter<DesignCatalogAdapter.VH>() {

    private val items = mutableListOf<DesignEntity>()
    private var favoriteIds: Set<String> = emptySet()

    fun submitData(designs: List<DesignEntity>, favorites: Set<String>) {
        items.clear()
        items.addAll(designs)
        favoriteIds = favorites
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemDesignCardBinding.inflate(inflater, parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position], favoriteIds.contains(items[position].id))
    }

    override fun getItemCount(): Int = items.size

    inner class VH(
        private val binding: ItemDesignCardBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(design: DesignEntity, favorite: Boolean) {
            val source: Any = if (design.imageUrl.startsWith("http")) {
                design.imageUrl
            } else {
                DrawableResolver.drawableResId(binding.root.context, design.imageUrl)
            }
            Glide.with(binding.imageDesign)
                .load(source)
                .placeholder(R.drawable.design_artisan_placeholder)
                .centerCrop()
                .into(binding.imageDesign)

            binding.textTitle.text = design.title
            binding.textCategory.text = design.category

            binding.buttonFavorite.setImageResource(
                if (favorite) com.example.hastashilpa.R.drawable.ic_favorite_filled
                else com.example.hastashilpa.R.drawable.ic_favorite_border,
            )

            binding.root.setOnClickListener { onOpen(design) }
            binding.buttonFavorite.setOnClickListener {
                onFavoriteToggle(design, !favorite)
            }
        }
    }
}
