package com.example.hastashilpa.ui.marketplace

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.database.DesignEntity
import com.example.hastashilpa.data.Product
import com.example.hastashilpa.databinding.FragmentMarketplaceBinding
import com.example.hastashilpa.viewmodel.MarketplaceViewModel

class MarketplaceFragment : Fragment() {

    private var _binding: FragmentMarketplaceBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MarketplaceViewModel by viewModels {
        (requireActivity().application as HastaShilpaApp).defaultViewModelFactory()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMarketplaceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = MarketplaceProductAdapter { product ->
            Log.d("ITEM_DEBUG", "Clicked: ${product.name} (id=${product.id})")
            findNavController().navigate(
                R.id.action_marketplaceFragment_to_marketplaceDetailFragment,
                bundleOf("designId" to product.id),
            )
        }

        binding.recyclerProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerProducts.adapter = adapter
        binding.recyclerProducts.isNestedScrollingEnabled = false

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_marketplaceFragment_to_marketplaceAddFragment)
        }

        val searchItem = binding.toolbar.menu.findItem(R.id.action_search)
        val searchView = (searchItem?.actionView as? SearchView)
        var fullList: List<Product> = emptyList()
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterMarketplace(fullList, query.orEmpty(), adapter)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterMarketplace(fullList, newText.orEmpty(), adapter)
                return true
            }
        })

        viewModel.products.observe(viewLifecycleOwner) { list ->
            val ctx = requireContext()
            val items = list?.map { it.toUiProduct(ctx) } ?: emptyList()
            Log.d("JSON_DEBUG", "Marketplace products received = ${items.size}")
            fullList = items
            filterMarketplace(fullList, searchView?.query?.toString().orEmpty(), adapter)
        }
    }

    private fun DesignEntity.toUiProduct(context: Context): Product = Product(
        id = id,
        name = title,
        description = description,
        priceText = context.getString(R.string.market_price_format, suggestedPrice),
        artisanName = "HastaShilpa Artisan Collective",
        category = category,
        material = material,
        imageUrl = imageUrl,
    )

    private fun filterMarketplace(
        source: List<Product>,
        rawQuery: String,
        adapter: MarketplaceProductAdapter,
    ) {
        val q = rawQuery.trim().lowercase()
        if (q.isBlank()) {
            adapter.submitList(source)
            return
        }
        adapter.submitList(
            source.filter {
                it.name.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.material.lowercase().contains(q)
            },
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
