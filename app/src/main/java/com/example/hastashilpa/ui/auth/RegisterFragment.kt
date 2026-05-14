package com.example.hastashilpa.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.core.content.getSystemService
import androidx.navigation.fragment.findNavController
import com.example.hastashilpa.HastaShilpaApp
import com.example.hastashilpa.R
import com.example.hastashilpa.data.AuthPrefs
import com.example.hastashilpa.databinding.FragmentRegisterBinding
import com.example.hastashilpa.viewmodel.RegisterViewModel

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RegisterViewModel by viewModels {
        (requireActivity().application as HastaShilpaApp).defaultViewModelFactory()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
        val savedEmail = AuthPrefs.getLastEmail(requireContext())
        if (savedEmail.isNotBlank()) {
            binding.inputEmail.setText(savedEmail)
            binding.inputEmail.setSelection(savedEmail.length)
        }
        setupKeyboardForField(binding.inputDisplayName)
        setupKeyboardForField(binding.inputEmail)
        setupKeyboardForField(binding.inputPassword)
        binding.inputDisplayName.requestFocus()
        showKeyboard(binding.inputDisplayName)
        binding.inputDisplayName.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                binding.inputEmail.requestFocus()
                showKeyboard(binding.inputEmail)
                true
            } else {
                false
            }
        }
        binding.inputEmail.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                binding.inputPassword.requestFocus()
                showKeyboard(binding.inputPassword)
                true
            } else {
                false
            }
        }
        binding.inputPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                binding.buttonRegister.performClick()
                true
            } else {
                false
            }
        }

        binding.buttonRegister.setOnClickListener {
            binding.textError.visibility = View.GONE
            val name = binding.inputDisplayName.text?.toString().orEmpty()
            val email = binding.inputEmail.text?.toString().orEmpty()
            val password = binding.inputPassword.text?.toString().orEmpty()
            viewModel.register(name, email, password)
        }

        binding.buttonGoLogin.setOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                RegisterViewModel.UiState.Idle -> binding.progress.visibility = View.GONE
                RegisterViewModel.UiState.Loading -> binding.progress.visibility = View.VISIBLE
                RegisterViewModel.UiState.Success -> {
                    binding.progress.visibility = View.GONE
                    val email = binding.inputEmail.text?.toString().orEmpty()
                    AuthPrefs.saveLastEmail(requireContext(), email)
                    Toast.makeText(requireContext(), "Registration successful", Toast.LENGTH_SHORT).show()
                    navigateToLogin()
                    viewModel.consumeState()
                }
                is RegisterViewModel.UiState.Error -> {
                    binding.progress.visibility = View.GONE
                    binding.textError.text = state.message
                    binding.textError.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                    viewModel.consumeState()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupKeyboardForField(editText: EditText) {
        editText.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) showKeyboard(v)
        }
        editText.setOnClickListener { v ->
            v.requestFocus()
            showKeyboard(v)
        }
    }

    private fun showKeyboard(view: View) {
        view.post {
            val imm = context?.getSystemService<InputMethodManager>() ?: return@post
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun navigateToLogin() {
        val navController = findNavController()
        if (navController.currentDestination?.id != R.id.registerFragment) return
        if (!navController.popBackStack()) {
            navController.navigate(R.id.loginFragment)
        }
    }
}
