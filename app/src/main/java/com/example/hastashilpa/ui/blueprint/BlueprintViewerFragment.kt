package com.example.hastashilpa.ui.blueprint

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.databinding.FragmentBlueprintViewerBinding
import com.example.hastashilpa.ui.util.DrawableResolver
import com.example.hastashilpa.viewmodel.BlueprintViewModel
import com.google.android.material.snackbar.Snackbar

class BlueprintViewerFragment : Fragment() {

    private var _binding: FragmentBlueprintViewerBinding? = null
    private val binding get() = _binding!!

    private val designId: String by lazy {
        requireArguments().getString("designId")
            ?: throw IllegalArgumentException("designId is required")
    }

    private val viewModel: BlueprintViewModel by viewModels {
        val app = requireActivity().application as HastaShilpaApp
        BlueprintViewModel.Factory(designId, app.bambooRepository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBlueprintViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.navigationIcon?.setTint(
            ContextCompat.getColor(requireContext(), R.color.text_primary),
        )
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        viewModel.design.observe(viewLifecycleOwner) { entity ->
            if (entity == null) {
                binding.toolbar.title = getString(R.string.title_blueprint)
                binding.textBlueprintTitle.text = getString(R.string.title_blueprint)
                return@observe
            }
            Log.d("ITEM_DEBUG", "Loaded: ${entity.title} (id=${entity.id})")
            binding.toolbar.title = entity.title
            binding.textBlueprintTitle.text = entity.title
            binding.textCaption.text = entity.description
            binding.textMeasureWidth.text = getString(R.string.blueprint_dimensions, entity.dimensions)
            binding.textMeasureHeight.text = getString(R.string.blueprint_bamboo_poles, entity.bambooPoles)
            binding.textMaterial.text = getString(R.string.blueprint_material, entity.material)

            val source: Any = if (entity.blueprintImageUrl.startsWith("http")) {
                entity.blueprintImageUrl
            } else {
                DrawableResolver.drawableResId(requireContext(), entity.blueprintImageUrl)
            }
            Glide.with(binding.photoBlueprint)
                .load(source)
                .placeholder(R.drawable.design_artisan_placeholder)
                .fitCenter()
                .into(binding.photoBlueprint)

            binding.buttonDownloadImage.setOnClickListener {
                openUrl(entity.blueprintImageUrl)
            }
            binding.buttonDownloadPdf.setOnClickListener {
                openUrl(entity.blueprintPdfUrl)
            }
            binding.buttonEstimateCost.setOnClickListener {
                findNavController().navigate(
                    R.id.action_blueprintViewerFragment_to_costCalculatorFragment,
                    bundleOf("designId" to entity.id),
                )
            }
        }
    }

    private fun openUrl(url: String) {
        if (url.isBlank()) {
            Snackbar.make(binding.root, getString(R.string.error_blueprint_unavailable), Snackbar.LENGTH_SHORT).show()
            return
        }
        val uri = if (url.startsWith("assets://")) {
            Uri.parse("file:///android_asset/${url.removePrefix("assets://")}")
        } else if (!url.startsWith("http")) {
            val resId = DrawableResolver.drawableResId(requireContext(), url)
            Uri.parse("android.resource://${requireContext().packageName}/$resId")
        } else {
            Uri.parse(url)
        }
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
