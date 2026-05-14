package com.example.hastashilpa.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.NavOptions
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.data.SettingsPreferences
import com.example.hastashilpa.databinding.FragmentSettingsBinding
import com.example.hastashilpa.viewmodel.SettingsViewModel
import com.google.firebase.auth.FirebaseAuth

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels {
        (requireActivity().application as HastaShilpaApp).defaultViewModelFactory()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        val settingsPrefs = requireContext().getSharedPreferences("settings_ui", android.content.Context.MODE_PRIVATE)
        binding.switchNotifications.isChecked = settingsPrefs.getBoolean("notifications_enabled", true)
        binding.switchNotifications.setOnCheckedChangeListener { _, checked ->
            settingsPrefs.edit().putBoolean("notifications_enabled", checked).apply()
        }

        viewModel.roomUser.observe(viewLifecycleOwner) { user ->
            binding.textProfileName.text = user?.displayName?.takeIf { it.isNotBlank() }
                ?: getString(R.string.settings_profile)
            binding.textProfileEmail.text = user?.email.orEmpty()
        }

        when (viewModel.themeMode) {
            SettingsPreferences.VALUE_LIGHT -> binding.radioLight.isChecked = true
            SettingsPreferences.VALUE_DARK -> binding.radioDark.isChecked = true
            else -> binding.radioSystem.isChecked = true
        }

        binding.groupTheme.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                R.id.radioLight -> SettingsPreferences.VALUE_LIGHT
                R.id.radioDark -> SettingsPreferences.VALUE_DARK
                else -> SettingsPreferences.VALUE_SYSTEM
            }
            viewModel.setThemeMode(mode)
            requireActivity().recreate()
        }

        val languages = listOf(
            getString(R.string.language_en) to "en",
            getString(R.string.language_hi) to "hi",
        )
        val labels = languages.map { it.first }
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, labels)
        binding.spinnerLanguage.adapter = spinnerAdapter

        val initialIndex = languages.indexOfFirst { it.second == viewModel.languageCode }.takeIf { it >= 0 } ?: 0
        binding.spinnerLanguage.setSelection(initialIndex)

        var spinnerQuiet = true
        binding.spinnerLanguage.post { spinnerQuiet = false }

        binding.spinnerLanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, itemView: View?, position: Int, id: Long) {
                if (spinnerQuiet) return
                val code = languages[position].second
                if (code != viewModel.languageCode) {
                    viewModel.setLanguage(code)
                    requireActivity().recreate()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        binding.buttonLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            findNavController().navigate(
                R.id.loginFragment,
                null,
                NavOptions.Builder()
                    .setPopUpTo(R.id.nav_graph, true)
                    .build(),
            )
        }

        binding.buttonClearData.setOnClickListener {
            requireContext().getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()
            Toast.makeText(requireContext(), "Local preferences cleared", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
