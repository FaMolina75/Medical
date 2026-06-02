package com.example.medical.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.medical.R
import com.example.medical.data.model.Medico
import com.example.medical.databinding.FragmentMedicoDetailBinding
import com.example.medical.ui.viewmodel.MedicoViewModel
import com.google.android.material.snackbar.Snackbar

class MedicoDetailFragment : Fragment() {

    private var _binding: FragmentMedicoDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MedicoViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicoDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.selectedMedico.observe(viewLifecycleOwner) { medico ->
            medico?.let { displayMedico(it) }
        }

        viewModel.status.observe(viewLifecycleOwner) { result ->
            result?.let {
                if (it.isSuccess) {
                    Snackbar.make(binding.root, "Operación exitosa", Snackbar.LENGTH_SHORT).show()
                    viewModel.clearStatus()
                } else {
                    Snackbar.make(binding.root, "Error: ${it.exceptionOrNull()?.message}", Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun displayMedico(medico: Medico) {
        binding.tvDetailNombre.text = medico.nombre
        binding.tvDetailEspecialidad.text = medico.especialidad
        binding.tvDetailCedula.text = medico.cedula
        binding.tvDetailTelefono.text = medico.telefono
        binding.tvDetailCorreo.text = medico.correo

        if (medico.activo) {
            binding.tvDetailStatus.text = "Activo"
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_status_active)
        } else {
            binding.tvDetailStatus.text = "Inactivo"
            binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_status_inactive)
        }

        Glide.with(this)
            .load(medico.fotoUrl)
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(binding.ivDetailFoto)
    }

    private fun setupListeners() {
        binding.btnEdit.setOnClickListener {
            findNavController().navigate(R.id.action_medicoDetailFragment_to_medicoEditFragment)
        }

        binding.btnToggleStatus.setOnClickListener {
            val medico = viewModel.selectedMedico.value ?: return@setOnClickListener
            viewModel.toggleMedicoStatus(medico.uid, medico.activo)
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Médico")
            .setMessage("¿Estás seguro de que deseas eliminar este médico? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                viewModel.selectedMedico.value?.uid?.let { uid ->
                    viewModel.deleteMedico(uid)
                    findNavController().navigateUp()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
