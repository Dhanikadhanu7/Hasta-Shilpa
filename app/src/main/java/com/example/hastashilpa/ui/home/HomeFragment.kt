package com.example.hastashilpa.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.util.Log
import androidx.core.os.bundleOf
import androidx.core.view.MenuItemCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.appcompat.widget.SearchView
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.databinding.FragmentHomeBinding
import com.example.hastashilpa.viewmodel.HomeViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        (requireActivity().application as HastaShilpaApp).defaultViewModelFactory()
    }
    private val adapter = HomePinAdapter(
        onOpen = { item ->
            val navController = findNavController()
            if (navController.currentDestination?.id == R.id.homeFragment) {
                navController.navigate(
                    R.id.action_homeFragment_to_blueprintViewerFragment,
                    bundleOf("designId" to item.id),
                )
            }
        },
        onFavoriteToggle = { item, shouldFavorite ->
            viewModel.toggleFavorite(item.id, shouldFavorite)
        },
    )
    private var fullList: List<HomeViewModel.HomeCardUi> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.toolbar.title = getString(R.string.title_home)
        binding.recyclerHome.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerHome.adapter = adapter
        binding.recyclerHome.isNestedScrollingEnabled = false

        val searchItem = binding.toolbar.menu.findItem(R.id.action_search)
        searchItem?.icon?.setTint(requireContext().getColor(R.color.text_primary))
        val searchView = (searchItem?.actionView as? SearchView)
        searchView?.queryHint = getString(R.string.action_search)
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                applyFilter(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                applyFilter(newText.orEmpty())
                return true
            }
        })

        viewModel.homeCards.observe(viewLifecycleOwner) { cards ->
            Log.d("JSON_DEBUG", "Home cards received = ${cards.size}")
            cards.take(5).forEach { Log.d("JSON_DEBUG", "HOME: ${it.title} (${it.category})") }
            fullList = cards
            applyFilter(searchView?.query?.toString().orEmpty())
        }
    }

    private fun applyFilter(rawQuery: String) {
        val q = rawQuery.trim().lowercase()
        if (q.isBlank()) {
            adapter.submitList(fullList)
            return
        }
        val filtered = fullList.filter { item ->
            item.title.lowercase().contains(q) || item.category.lowercase().contains(q)
        }
        adapter.submitList(filtered)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
