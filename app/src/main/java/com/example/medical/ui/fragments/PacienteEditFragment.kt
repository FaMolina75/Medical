package com.example.medical.ui.fragments

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.medical.R
import com.example.medical.data.model.Paciente
import com.example.medical.databinding.FragmentPacienteEditBinding
import com.example.medical.shared.utils.ImagePickerHelper
import com.example.medical.ui.viewmodel.PacienteViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class PacienteEditFragment : Fragment() {

    private var _binding: FragmentPacienteEditBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PacienteViewModel by viewModels()
    private var pacienteId: String? = null
    private var currentPaciente: Paciente? = null
    private var newImageUri: Uri? = null

    private val imagePickerHelper = ImagePickerHelper(this) { uri ->
        newImageUri = uri
        binding.ivEditFoto.setImageURI(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pacienteId = arguments?.getString("pacienteId")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPacienteEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSexoSpinner()
        setupListeners()
        observeViewModel()
    }

    private fun setupSexoSpinner() {
        val options = arrayOf("Masculino", "Femenino", "Prefiero no decir")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, options)
        binding.actvSexo.setAdapter(adapter)
    }

    private fun setupListeners() {
        // Abrir selector de imagen (Cámara/Galería)
        binding.ivEditFoto.setOnClickListener {
            imagePickerHelper.showImagePickerDialog()
        }
        
        binding.tvChangePhoto.setOnClickListener {
            imagePickerHelper.showImagePickerDialog()
        }

        binding.btnSave.setOnClickListener {
            validateAndSave()
        }
    }

    private fun validateAndSave() {
        val nombre = binding.etNombre.text.toString().trim()
        val nss = binding.etNSS.text.toString().trim()
        val edadStr = binding.etEdad.text.toString().trim()
        val sexo = binding.actvSexo.text.toString().trim()
        val telefono = binding.etTelefono.text.toString().trim()
        val direccion = binding.etDireccion.text.toString().trim()

        if (nombre.isEmpty() || nss.isEmpty() || edadStr.isEmpty() || sexo.isEmpty() || 
            telefono.isEmpty() || direccion.isEmpty()) {
            Snackbar.make(binding.root, "Por favor, completa todos los campos obligatorios", Snackbar.LENGTH_SHORT).show()
            return
        }

        val edad = edadStr.toIntOrNull() ?: 0

        val updatedPaciente = currentPaciente?.copy(
            nombre = nombre,
            nss = nss,
            edad = edad,
            sexo = sexo,
            telefono = telefono,
            direccion = direccion
        )

        updatedPaciente?.let {
            viewModel.updatePaciente(it, newImageUri)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.pacientes.collect { pacientes ->
                if (currentPaciente == null) {
                    currentPaciente = pacientes.find { it.uid == pacienteId }
                    currentPaciente?.let { bindPacienteData(it) }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.loading.collect { isLoading ->
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                binding.btnSave.isEnabled = !isLoading
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.operationSuccess.collect { success ->
                if (success) {
                    Snackbar.make(binding.root, "Cambios guardados correctamente", Snackbar.LENGTH_SHORT).show()
                    viewModel.resetOperationStatus()
                    findNavController().navigateUp()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
                    viewModel.resetOperationStatus()
                }
            }
        }
    }

    private fun bindPacienteData(paciente: Paciente) {
        binding.etNombre.setText(paciente.nombre)
        binding.etNSS.setText(paciente.nss)
        binding.etEdad.setText(paciente.edad.toString())
        binding.actvSexo.setText(paciente.sexo, false)
        binding.etTelefono.setText(paciente.telefono)
        binding.etDireccion.setText(paciente.direccion)
        binding.etCorreo.setText(paciente.correo)

        if (newImageUri == null) {
            Glide.with(this)
                .load(paciente.fotoUrl)
                .placeholder(android.R.drawable.progress_horizontal)
                .error(android.R.drawable.ic_menu_report_image)
                .circleCrop()
                .into(binding.ivEditFoto)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
