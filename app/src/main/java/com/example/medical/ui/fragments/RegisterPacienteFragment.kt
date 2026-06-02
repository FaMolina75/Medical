package com.example.medical.ui.fragments

import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.medical.R
import com.example.medical.data.model.Paciente
import com.example.medical.databinding.FragmentRegisterPacienteBinding
import com.example.medical.shared.utils.ImagePickerHelper
import com.example.medical.ui.viewmodel.RegisterViewModel
import com.google.android.material.snackbar.Snackbar

class RegisterPacienteFragment : Fragment() {

    private var _binding: FragmentRegisterPacienteBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RegisterViewModel by viewModels()
    
    private var imageUri: Uri? = null
    private val imagePickerHelper = ImagePickerHelper(this) { uri ->
        imageUri = uri
        binding.ivProfile.setImageURI(uri)
        validateForm()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterPacienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSexoSpinner()
        setupListeners()
        setupObservers()
    }

    private fun setupSexoSpinner() {
        val options = arrayOf("Masculino", "Femenino", "Prefiero no decir")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, options)
        binding.actvSexo.setAdapter(adapter)
    }

    private fun setupListeners() {
        // Abrir selector de imagen (Cámara/Galería)
        binding.ivProfile.setOnClickListener {
            imagePickerHelper.showImagePickerDialog()
        }
        binding.fabCamera.setOnClickListener {
            imagePickerHelper.showImagePickerDialog()
        }

        // Validador de cambios en texto
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateForm()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        }

        binding.etNombre.addTextChangedListener(watcher)
        binding.etNss.addTextChangedListener(watcher)
        binding.etEdad.addTextChangedListener(watcher)
        binding.etTelefono.addTextChangedListener(watcher)
        binding.etDireccion.addTextChangedListener(watcher)
        binding.etEmail.addTextChangedListener(watcher)
        binding.etPassword.addTextChangedListener(watcher)
        binding.etConfirmPassword.addTextChangedListener(watcher)
        binding.actvSexo.setOnItemClickListener { _, _, _, _ -> validateForm() }

        // Botón Crear Cuenta
        binding.btnCrearCuenta.setOnClickListener {
            performRegistration()
        }
    }

    private fun validateForm() {
        val nombre = binding.etNombre.text.toString().trim()
        val nss = binding.etNss.text.toString().trim()
        val edad = binding.etEdad.text.toString().trim()
        val sexo = binding.actvSexo.text.toString().trim()
        val telefono = binding.etTelefono.text.toString().trim()
        val direccion = binding.etDireccion.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()
        val confirmPass = binding.etConfirmPassword.text.toString().trim()

        val isValid = nombre.isNotEmpty() && nss.isNotEmpty() && 
                      edad.isNotEmpty() && sexo.isNotEmpty() &&
                      telefono.isNotEmpty() && direccion.isNotEmpty() &&
                      email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches() &&
                      pass.length >= 6 && pass == confirmPass && imageUri != null

        binding.btnCrearCuenta.isEnabled = isValid
    }

    private fun performRegistration() {
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()
        
        if (imageUri == null) {
            Snackbar.make(binding.root, "Por favor selecciona una foto", Snackbar.LENGTH_SHORT).show()
            return
        }

        val paciente = Paciente(
            nombre = binding.etNombre.text.toString().trim(),
            nss = binding.etNss.text.toString().trim(),
            edad = binding.etEdad.text.toString().toIntOrNull() ?: 0,
            sexo = binding.actvSexo.text.toString().trim(),
            telefono = binding.etTelefono.text.toString().trim(),
            direccion = binding.etDireccion.text.toString().trim(),
            correo = email
        )

        viewModel.registerPaciente(paciente, pass, imageUri!!)
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnCrearCuenta.isEnabled = !isLoading
        }

        viewModel.registerResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Snackbar.make(binding.root, "Cuenta creada exitosamente", Snackbar.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_registerPacienteFragment_to_pacienteHomeFragment)
            }.onFailure { e ->
                Snackbar.make(binding.root, "Error: ${e.message}", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
