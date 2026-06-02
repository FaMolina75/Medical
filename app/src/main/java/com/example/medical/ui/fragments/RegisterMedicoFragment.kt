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
import com.example.medical.data.model.Medico
import com.example.medical.databinding.FragmentRegisterMedicoBinding
import com.example.medical.shared.utils.ImagePickerHelper
import com.example.medical.ui.viewmodel.RegisterViewModel
import com.google.android.material.snackbar.Snackbar

class RegisterMedicoFragment : Fragment() {

    private var _binding: FragmentRegisterMedicoBinding? = null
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
        _binding = FragmentRegisterMedicoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSpecialtiesSpinner()
        setupListeners()
        setupObservers()
    }

    private fun setupSpecialtiesSpinner() {
        val specialties = arrayOf(
            "Cardiología", "Pediatría", "Neurología", "Dermatología", "Ginecología",
            "Traumatología", "Oftalmología", "Psicología", "Nutrición", "Medicina General"
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, specialties)
        binding.actvEspecialidad.setAdapter(adapter)
    }

    private fun setupListeners() {
        // Abrir selector de imagen (Cámara/Galería) al tocar el círculo o el FAB
        binding.ivProfile.setOnClickListener {
            imagePickerHelper.showImagePickerDialog()
        }
        binding.fabCamera.setOnClickListener {
            imagePickerHelper.showImagePickerDialog()
        }

        // Validar en tiempo real
        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateForm()
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        }

        binding.etNombre.addTextChangedListener(watcher)
        binding.etCedula.addTextChangedListener(watcher)
        binding.etTelefono.addTextChangedListener(watcher)
        binding.etEmail.addTextChangedListener(watcher)
        binding.etPassword.addTextChangedListener(watcher)
        binding.etConfirmPassword.addTextChangedListener(watcher)
        binding.actvEspecialidad.setOnItemClickListener { _, _, _, _ -> validateForm() }

        // Botón Crear Cuenta
        binding.btnCrearCuenta.setOnClickListener {
            performRegistration()
        }
    }

    private fun validateForm() {
        val nombre = binding.etNombre.text.toString().trim()
        val especialidad = binding.actvEspecialidad.text.toString().trim()
        val cedula = binding.etCedula.text.toString().trim()
        val telefono = binding.etTelefono.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()
        val confirmPass = binding.etConfirmPassword.text.toString().trim()

        val isValid = nombre.isNotEmpty() && especialidad.isNotEmpty() && 
                      cedula.isNotEmpty() && telefono.isNotEmpty() && 
                      email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches() &&
                      pass.length >= 6 && pass == confirmPass && imageUri != null

        binding.btnCrearCuenta.isEnabled = isValid
    }

    private fun performRegistration() {
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()
        
        // La imagen ya viene comprimida desde el ImagePickerHelper
        if (imageUri == null) {
            Snackbar.make(binding.root, "Por favor selecciona una foto", Snackbar.LENGTH_SHORT).show()
            return
        }

        val medico = Medico(
            nombre = binding.etNombre.text.toString().trim(),
            especialidad = binding.actvEspecialidad.text.toString().trim(),
            cedula = binding.etCedula.text.toString().trim(),
            telefono = binding.etTelefono.text.toString().trim(),
            correo = email
        )

        viewModel.registerMedico(medico, pass, imageUri!!)
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnCrearCuenta.isEnabled = !isLoading
        }

        viewModel.registerResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Snackbar.make(binding.root, "Cuenta creada exitosamente", Snackbar.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_registerMedicoFragment_to_medicoHomeFragment)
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
