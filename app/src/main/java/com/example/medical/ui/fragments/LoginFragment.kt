package com.example.medical.ui.fragments

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.medical.R
import com.example.medical.databinding.FragmentLoginBinding
import com.example.medical.ui.viewmodel.LoginViewModel
import com.google.android.material.snackbar.Snackbar

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()

        // Botón Iniciar Sesión
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()

            if (validateFields(email, pass)) {
                viewModel.login(email, pass)
            }
        }

        // ¿Olvidaste tu contraseña?
        binding.tvForgotPassword.setOnClickListener {
            showResetPasswordDialog()
        }

        // Ir a Registro
        binding.tvRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerRoleFragment)
        }
    }

    private fun setupObservers() {
        // Observar estado de carga
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = !isLoading
        }

        // Observar resultado del login
        viewModel.loginResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { rol ->
                // Navegar según el rol y limpiar el back stack
                when (rol) {
                    "ADMIN" -> findNavController().navigate(R.id.action_loginFragment_to_adminHomeFragment)
                    "MEDICO" -> findNavController().navigate(R.id.action_loginFragment_to_medicoHomeFragment)
                    "PACIENTE" -> findNavController().navigate(R.id.action_loginFragment_to_pacienteHomeFragment)
                    else -> Snackbar.make(binding.root, "Rol desconocido: $rol", Snackbar.LENGTH_SHORT).show()
                }
            }.onFailure { e ->
                Snackbar.make(binding.root, "Error: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }

        // Observar resultado de recuperación de contraseña
        viewModel.resetResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Snackbar.make(binding.root, "Correo de recuperación enviado", Snackbar.LENGTH_SHORT).show()
            }.onFailure { e ->
                Snackbar.make(binding.root, "Error: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun validateFields(email: String, pass: String): Boolean {
        if (email.isEmpty()) {
            Snackbar.make(binding.root, "El correo no puede estar vacío", Snackbar.LENGTH_SHORT).show()
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Snackbar.make(binding.root, "Formato de correo inválido", Snackbar.LENGTH_SHORT).show()
            return false
        }
        if (pass.isEmpty()) {
            Snackbar.make(binding.root, "La contraseña no puede estar vacía", Snackbar.LENGTH_SHORT).show()
            return false
        }
        if (pass.length < 6) {
            Snackbar.make(binding.root, "La contraseña debe tener al menos 6 caracteres", Snackbar.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun showResetPasswordDialog() {
        val editText = EditText(requireContext())
        editText.hint = "Correo electrónico"
        
        AlertDialog.Builder(requireContext())
            .setTitle("Recuperar contraseña")
            .setMessage("Ingresa tu correo para enviarte un enlace de recuperación")
            .setView(editText)
            .setPositiveButton("Enviar") { _, _ ->
                val email = editText.text.toString().trim()
                viewModel.resetPassword(email)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
