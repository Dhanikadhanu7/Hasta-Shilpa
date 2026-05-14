package com.example.hastashilpa.ui.marketplace

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.databinding.FragmentMarketplaceAddBinding
import com.example.hastashilpa.viewmodel.MarketplaceAddViewModel

class MarketplaceAddFragment : Fragment() {

    private var _binding: FragmentMarketplaceAddBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MarketplaceAddViewModel by viewModels {
        (requireActivity().application as HastaShilpaApp).defaultViewModelFactory()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMarketplaceAddBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.navigationIcon?.setTint(
            ContextCompat.getColor(requireContext(), R.color.text_primary),
        )
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        binding.buttonSave.setOnClickListener {
            binding.textError.visibility = View.GONE
            val title = binding.inputTitle.text?.toString().orEmpty()
            val price = binding.inputPrice.text?.toString()?.toDoubleOrNull()
            val artisan = binding.inputArtisan.text?.toString().orEmpty()
            val description = binding.inputDescription.text?.toString().orEmpty()
            if (price == null) {
                binding.textError.text = "Enter a valid numeric price."
                binding.textError.visibility = View.VISIBLE
                return@setOnClickListener
            }
            viewModel.submit(title, price, description, artisan)
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                MarketplaceAddViewModel.UiState.Idle -> binding.progress.visibility = View.GONE
                MarketplaceAddViewModel.UiState.Loading -> binding.progress.visibility = View.VISIBLE
                MarketplaceAddViewModel.UiState.Success -> {
                    binding.progress.visibility = View.GONE
                    findNavController().navigateUp()
                    viewModel.consumeState()
                }
                is MarketplaceAddViewModel.UiState.Error -> {
                    binding.progress.visibility = View.GONE
                    binding.textError.text = state.message
                    binding.textError.visibility = View.VISIBLE
                    viewModel.consumeState()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
