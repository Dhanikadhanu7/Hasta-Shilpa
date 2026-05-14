package com.example.hastashilpa.ui.marketplace

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.databinding.FragmentMarketplaceDetailBinding
import com.example.hastashilpa.ui.util.DrawableResolver
import com.example.hastashilpa.viewmodel.MarketplaceDetailViewModel

class MarketplaceDetailFragment : Fragment() {

    private var _binding: FragmentMarketplaceDetailBinding? = null
    private val binding get() = _binding!!

    private val designId: String by lazy {
        requireArguments().getString("designId")
            ?: throw IllegalArgumentException("designId is required")
    }

    private val viewModel: MarketplaceDetailViewModel by viewModels {
        val app = requireActivity().application as HastaShilpaApp
        MarketplaceDetailViewModel.Factory(designId, app.bambooRepository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMarketplaceDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.navigationIcon?.setTint(
            ContextCompat.getColor(requireContext(), R.color.text_primary),
        )
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        viewModel.product.observe(viewLifecycleOwner) { item ->
            if (item == null) {
                binding.toolbar.title = getString(R.string.title_listing_detail)
                return@observe
            }
            Log.d("ITEM_DEBUG", "Loaded: ${item.title} (id=${item.id})")
            binding.toolbar.title = item.title
            val source: Any = if (item.imageUrl.startsWith("http")) {
                item.imageUrl
            } else {
                DrawableResolver.drawableResId(requireContext(), item.imageUrl)
            }
            Glide.with(binding.imageProduct)
                .load(source)
                .placeholder(R.drawable.design_artisan_placeholder)
                .centerCrop()
                .into(binding.imageProduct)
            binding.textTitle.text = item.title
            binding.textCategory.text = item.category
            binding.textPrice.text = getString(R.string.market_price_format, item.suggestedPrice)
            binding.textArtisan.text = getString(R.string.marketplace_artisan_collective)
            binding.textDescription.text = item.description
            binding.textMeta.text = getString(
                R.string.marketplace_meta,
                item.material,
                item.laborHours,
                item.dimensions,
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
