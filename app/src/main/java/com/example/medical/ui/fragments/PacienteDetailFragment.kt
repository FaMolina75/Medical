package com.example.medical.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.medical.R
import com.example.medical.data.model.Paciente
import com.example.medical.databinding.FragmentPacienteDetailBinding
import com.example.medical.ui.viewmodel.PacienteViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class PacienteDetailFragment : Fragment() {

    private var _binding: FragmentPacienteDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PacienteViewModel by viewModels()
    private var pacienteId: String? = null
    private var currentPaciente: Paciente? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pacienteId = arguments?.getString("pacienteId")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPacienteDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnEdit.setOnClickListener {
            currentPaciente?.let { paciente ->
                val bundle = Bundle().apply {
                    putString("pacienteId", paciente.uid)
                }
                findNavController().navigate(R.id.action_pacienteDetailFragment_to_pacienteEditFragment, bundle)
            }
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }

        binding.btnVerHistorial.setOnClickListener {
            pacienteId?.let { id ->
                val bundle = Bundle().apply {
                    putString("pacienteId", id)
                }
                findNavController().navigate(R.id.action_pacienteDetailFragment_to_historialAdminFragment, bundle)
            }
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Paciente")
            .setMessage("¿Estás seguro de que deseas eliminar a este paciente? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                pacienteId?.let { viewModel.deletePaciente(it) }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.pacientes.collect { pacientes ->
                currentPaciente = pacientes.find { it.uid == pacienteId }
                currentPaciente?.let { bindPacienteData(it) }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.operationSuccess.collect { success ->
                if (success) {
                    Snackbar.make(binding.root, "Operación exitosa", Snackbar.LENGTH_SHORT).show()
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
        binding.tvDetailNombre.text = paciente.nombre
        binding.tvDetailNSS.text = paciente.nss
        binding.tvDetailEdadSexo.text = "${paciente.edad} años • ${paciente.sexo}"
        binding.tvDetailTelefono.text = paciente.telefono
        binding.tvDetailCorreo.text = paciente.correo
        binding.tvDetailDireccion.text = paciente.direccion

        Glide.with(this)
            .load(paciente.fotoUrl)
            .placeholder(android.R.drawable.progress_horizontal)
            .error(android.R.drawable.ic_menu_report_image)
            .circleCrop()
            .into(binding.ivDetailFoto)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
