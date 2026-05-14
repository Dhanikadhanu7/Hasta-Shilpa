package com.example.hastashilpa.ui.cost

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.databinding.FragmentCostCalculatorBinding
import com.example.hastashilpa.viewmodel.CostCalculatorViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class CostCalculatorFragment : Fragment() {

    private var _binding: FragmentCostCalculatorBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CostCalculatorViewModel by viewModels {
        (requireActivity().application as HastaShilpaApp).defaultViewModelFactory()
    }
    private val designId: String by lazy { requireArguments().getString("designId").orEmpty() }
    private var requiredBambooPoles: Int = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCostCalculatorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.navigationIcon?.setTint(
            ContextCompat.getColor(requireContext(), R.color.text_primary),
        )
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        val recalc = {
            val material = binding.inputMaterial.text?.toString()?.toDoubleOrNull() ?: 0.0
            val laborHours = binding.inputLaborCost.text?.toString()?.toDoubleOrNull() ?: 0.0
            val hourlyWage = binding.inputTransportCost.text?.toString()?.toDoubleOrNull() ?: 0.0
            val margin = binding.inputProfitMargin.text?.toString()?.toDoubleOrNull() ?: 0.0
            viewModel.calculate(material, laborHours, hourlyWage, margin)
            updateMaterialTracker()
        }

        binding.inputMaterial.doAfterTextChanged { recalc() }
        binding.inputLaborCost.doAfterTextChanged { recalc() }
        binding.inputTransportCost.doAfterTextChanged { recalc() }
        binding.inputMiscCost.doAfterTextChanged { updateMaterialTracker() }
        binding.inputProfitMargin.doAfterTextChanged { recalc() }

        binding.buttonCalculate.setOnClickListener {
            recalc()
        }

        viewModel.result.observe(viewLifecycleOwner) { calc ->
            if (calc == null) {
                binding.cardResult.visibility = View.GONE
                return@observe
            }
            binding.cardResult.visibility = View.VISIBLE
            binding.textTotalCost.text = getString(R.string.cost_result_labor, calc.laborCost)
            binding.textFinalPrice.text = getString(R.string.cost_result_final, calc.finalPrice)
            binding.textProfit.text = getString(R.string.cost_result_profit, calc.suggestedProfit)
        }

        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (message.isNullOrBlank()) return@observe
            Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
            viewModel.consumeError()
        }

        if (designId.isNotBlank()) {
            loadDesignDefaults()
        }
    }

    private fun loadDesignDefaults() {
        val app = requireActivity().application as HastaShilpaApp
        viewLifecycleOwner.lifecycleScope.launch {
            val design = app.bambooRepository.getById(designId) ?: return@launch
            Log.d("ITEM_DEBUG", "Loaded: ${design.title} (id=${design.id})")
            requiredBambooPoles = design.bambooPoles
            binding.layoutMaterialTracker.visibility = View.VISIBLE
            binding.textMaterialTracker.visibility = View.VISIBLE
            binding.inputMaterial.setText(design.localMaterialCost.toString())
            binding.inputLaborCost.setText(design.laborHours.toString())
            binding.inputProfitMargin.setText("20")
            updateMaterialTracker()
        }
    }

    private fun updateMaterialTracker() {
        if (requiredBambooPoles <= 0) return
        val available = binding.inputMiscCost.text?.toString()?.toIntOrNull() ?: 0
        val remaining = available - requiredBambooPoles
        binding.textMaterialTracker.text = getString(
            R.string.material_tracker_status,
            requiredBambooPoles,
            available,
            remaining,
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
