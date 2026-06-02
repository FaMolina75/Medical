package com.example.medical.ui.fragments

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.medical.R
import com.example.medical.data.model.Medico
import com.example.medical.databinding.FragmentMedicoEditBinding
import com.example.medical.shared.utils.ImagePickerHelper
import com.example.medical.ui.viewmodel.MedicoViewModel
import com.google.android.material.snackbar.Snackbar

class MedicoEditFragment : Fragment() {

    private var _binding: FragmentMedicoEditBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MedicoViewModel by activityViewModels()

    private var selectedImageUri: Uri? = null
    private val imagePickerHelper = ImagePickerHelper(this) { uri ->
        selectedImageUri = uri
        binding.ivEditFoto.setImageURI(uri)
    }

    private val specialties = arrayOf(
        "Medicina General", "Pediatría", "Cardiología", 
        "Ginecología", "Dermatología", "Oftalmología", 
        "Oncología", "Psiquiatría", "Neurología", "Traumatología"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicoEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSpinner()
        setupObservers()
        setupListeners()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, specialties)
        binding.spinnerEspecialidad.setAdapter(adapter)
    }

    private fun setupObservers() {
        viewModel.selectedMedico.observe(viewLifecycleOwner) { medico ->
            medico?.let { populateFields(it) }
        }

        viewModel.status.observe(viewLifecycleOwner) { result ->
            result?.let {
                if (it.isSuccess) {
                    Snackbar.make(binding.root, "Médico actualizado correctamente", Snackbar.LENGTH_SHORT).show()
                    viewModel.clearStatus()
                    findNavController().navigateUp()
                } else {
                    Snackbar.make(binding.root, "Error: ${it.exceptionOrNull()?.message}", Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun populateFields(medico: Medico) {
        binding.etNombre.setText(medico.nombre)
        binding.spinnerEspecialidad.setText(medico.especialidad, false)
        binding.etCedula.setText(medico.cedula)
        binding.etTelefono.setText(medico.telefono)
        binding.etCorreo.setText(medico.correo)

        if (selectedImageUri == null) {
            Glide.with(this)
                .load(medico.fotoUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .circleCrop()
                .into(binding.ivEditFoto)
        }
    }

    private fun setupListeners() {
        // Abrir selector de imagen (Cámara/Galería) al tocar foto o texto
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
        val especialidad = binding.spinnerEspecialidad.text.toString().trim()
        val cedula = binding.etCedula.text.toString().trim()
        val telefono = binding.etTelefono.text.toString().trim()

        if (nombre.isEmpty() || especialidad.isEmpty() || cedula.isEmpty() || telefono.isEmpty()) {
            Snackbar.make(binding.root, "Por favor, completa todos los campos", Snackbar.LENGTH_SHORT).show()
            return
        }

        val currentMedico = viewModel.selectedMedico.value ?: return
        val updatedMedico = currentMedico.copy(
            nombre = nombre,
            especialidad = especialidad,
            cedula = cedula,
            telefono = telefono
        )

        viewModel.updateMedico(updatedMedico, selectedImageUri)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
