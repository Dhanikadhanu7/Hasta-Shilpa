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
import com.example.hastashilpa.databinding.FragmentLoginBinding
import com.example.hastashilpa.viewmodel.LoginViewModel

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LoginViewModel by viewModels {
        (requireActivity().application as HastaShilpaApp).defaultViewModelFactory()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.toolbar.title = getString(R.string.app_name)
        setupKeyboardForField(binding.inputEmail)
        setupKeyboardForField(binding.inputPassword)
        binding.inputEmail.requestFocus()
        showKeyboard(binding.inputEmail)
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
                binding.buttonLogin.performClick()
                true
            } else {
                false
            }
        }

        val savedEmail = AuthPrefs.getLastEmail(requireContext())
        if (savedEmail.isNotBlank()) {
            binding.inputEmail.setText(savedEmail)
            binding.inputEmail.setSelection(savedEmail.length)
        }

        binding.buttonLogin.setOnClickListener {
            binding.textError.visibility = View.GONE
            val email = binding.inputEmail.text?.toString().orEmpty()
            val password = binding.inputPassword.text?.toString().orEmpty()
            viewModel.login(email, password)
        }

        binding.buttonGoRegister.setOnClickListener {
            val navController = findNavController()
            if (navController.currentDestination?.id == R.id.loginFragment) {
                navController.navigate(R.id.action_loginFragment_to_registerFragment)
            }
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                LoginViewModel.UiState.Idle -> {
                    binding.progress.visibility = View.GONE
                }
                LoginViewModel.UiState.Loading -> {
                    binding.progress.visibility = View.VISIBLE
                }
                LoginViewModel.UiState.Success -> {
                    binding.progress.visibility = View.GONE
                    val email = binding.inputEmail.text?.toString().orEmpty()
                    AuthPrefs.saveLastEmail(requireContext(), email)
                    navigateToHomeIfPossible()
                    viewModel.consumeState()
                }
                is LoginViewModel.UiState.Error -> {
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

    private fun navigateToHomeIfPossible() {
        val navController = findNavController()
        if (navController.currentDestination?.id == R.id.loginFragment) {
            navController.navigate(R.id.action_loginFragment_to_homeFragment)
        }
    }
}
