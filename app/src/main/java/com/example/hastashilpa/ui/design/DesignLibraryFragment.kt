package com.example.hastashilpa.ui.design

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.recyclerview.widget.GridLayoutManager
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.database.DesignEntity
import com.example.hastashilpa.databinding.FragmentDesignLibraryBinding
import com.example.hastashilpa.viewmodel.DesignLibraryViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class DesignLibraryFragment : Fragment() {

    private var _binding: FragmentDesignLibraryBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: DesignLibraryViewModel

    private val adapter = DesignCatalogAdapter(
        onOpen = { openBlueprint(it) },
        onFavoriteToggle = { design, nowFavorite ->
            viewModel.toggleFavorite(design.id, nowFavorite)
        },
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDesignLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val app = requireActivity().application as HastaShilpaApp
        val uid = app.authRepository.currentFirebaseUser()?.uid
        if (uid.isNullOrBlank()) {
            Snackbar.make(binding.root, "Session expired. Please sign in again.", Snackbar.LENGTH_LONG).show()
            findNavController().navigate(
                R.id.loginFragment,
                null,
                navOptions {
                    launchSingleTop = true
                    popUpTo(R.id.nav_graph) { inclusive = true }
                },
            )
            return
        }
        viewModel = ViewModelProvider(this, DesignLibraryViewModel.Factory(app, uid))[DesignLibraryViewModel::class.java]

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.navigationIcon?.setTint(
            ContextCompat.getColor(requireContext(), R.color.text_primary),
        )
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        binding.recyclerDesigns.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerDesigns.adapter = adapter

        binding.inputSearch.doAfterTextChanged { editable ->
            viewModel.setQuery(editable?.toString().orEmpty())
        }

        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val category = when (checkedId) {
                R.id.chipAll -> null
                R.id.chipPottery -> getString(R.string.category_pottery)
                R.id.chipTextile -> getString(R.string.category_textile)
                R.id.chipMetal -> getString(R.string.category_metal)
                R.id.chipWood -> getString(R.string.category_wood)
                else -> null
            }
            viewModel.setCategory(category)
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.syncNow()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    combine(viewModel.designs, viewModel.favoriteIds) { designs, favorites ->
                        Pair(designs, favorites)
                    }.collect { (designs, favorites) ->
                        adapter.submitData(designs, favorites)
                    }
                }
            }
        }

        viewModel.syncState.observe(viewLifecycleOwner) { state ->
            when (state) {
                DesignLibraryViewModel.SyncUi.Idle -> binding.swipeRefresh.isRefreshing = false
                DesignLibraryViewModel.SyncUi.Loading -> binding.swipeRefresh.isRefreshing = true
                is DesignLibraryViewModel.SyncUi.Done -> {
                    binding.swipeRefresh.isRefreshing = false
                    Snackbar.make(
                        binding.root,
                        getString(R.string.sync_merged_count, state.inserted),
                        Snackbar.LENGTH_SHORT,
                    ).show()
                    viewModel.consumeSync()
                }
                is DesignLibraryViewModel.SyncUi.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                    viewModel.consumeSync()
                }
            }
        }
    }

    private fun openBlueprint(design: DesignEntity) {
        val bundle = bundleOf("designId" to design.id)
        findNavController().navigate(R.id.action_designLibraryFragment_to_blueprintViewerFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
