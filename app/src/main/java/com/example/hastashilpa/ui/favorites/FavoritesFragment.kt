package com.example.hastashilpa.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import androidx.recyclerview.widget.GridLayoutManager
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.database.DesignEntity
import com.example.hastashilpa.databinding.FragmentFavoritesBinding
import com.example.hastashilpa.ui.design.DesignCatalogAdapter
import com.example.hastashilpa.viewmodel.DesignLibraryViewModel
import com.example.hastashilpa.viewmodel.FavoritesViewModel
import com.google.android.material.snackbar.Snackbar

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private lateinit var favoritesViewModel: FavoritesViewModel

    private lateinit var togglerViewModel: DesignLibraryViewModel

    private val adapter = DesignCatalogAdapter(
        onOpen = { openBlueprint(it) },
        onFavoriteToggle = { design, nowFavorite ->
            togglerViewModel.toggleFavorite(design.id, nowFavorite)
        },
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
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
        favoritesViewModel = ViewModelProvider(this, FavoritesViewModel.Factory(app, uid))[FavoritesViewModel::class.java]
        togglerViewModel = ViewModelProvider(this, DesignLibraryViewModel.Factory(app, uid))[DesignLibraryViewModel::class.java]

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        binding.recyclerFavorites.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerFavorites.adapter = adapter

        favoritesViewModel.favorites.observe(viewLifecycleOwner) { list ->
            val favorites = list.orEmpty()
            if (favorites.isEmpty()) {
                binding.textEmpty.visibility = View.VISIBLE
                binding.recyclerFavorites.visibility = View.GONE
            } else {
                binding.textEmpty.visibility = View.GONE
                binding.recyclerFavorites.visibility = View.VISIBLE
                val ids = favorites.map { it.id }.toSet()
                adapter.submitData(favorites, ids)
            }
        }
    }

    private fun openBlueprint(design: DesignEntity) {
        val bundle = bundleOf("designId" to design.id)
        findNavController().navigate(R.id.action_favoritesFragment_to_blueprintViewerFragment, bundle)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
