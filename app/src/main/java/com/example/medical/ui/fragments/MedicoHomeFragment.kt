package com.example.medical.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.medical.R
import com.example.medical.databinding.FragmentMedicoHomeBinding
import com.example.medical.ui.viewmodel.HomeViewModel
import com.google.android.material.snackbar.Snackbar

class MedicoHomeFragment : Fragment() {

    private var _binding: FragmentMedicoHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicoHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val uid = viewModel.getCurrentUid() ?: return

        setupObservers(uid)
        setupListeners(uid)
    }

    private fun setupObservers(uid: String) {
        // Datos del médico
        viewModel.getMedicoData(uid).observe(viewLifecycleOwner) { medico ->
            medico?.let {
                binding.tvNombre.text = "Dr. ${it.nombre}"
                binding.toolbar.title = "Hola, Dr. ${it.nombre.split(" ")[0]}"
                binding.tvEspecialidad.text = it.especialidad
                
                if (it.fotoUrl.isNotEmpty()) {
                    Glide.with(this)
                        .load(it.fotoUrl)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .circleCrop()
                        .into(binding.ivPerfil)
                }
            }
        }

        // Estado de disponibilidad
        viewModel.getUserData(uid).observe(viewLifecycleOwner) { user ->
            user?.let {
                binding.switchDisponible.isChecked = it.activo
            }
        }

        // Estadísticas
        viewModel.getCitasHoyMedico(uid).observe(viewLifecycleOwner) {
            binding.tvCitasHoy.text = it.toString()
        }
    }

    private fun setupListeners(uid: String) {
        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            findNavController().navigate(R.id.action_global_welcomeFragment)
        }

        binding.switchDisponible.setOnCheckedChangeListener { _, isChecked ->
            viewModel.updateDisponibilidad(uid, isChecked)
            val msg = if (isChecked) "Ahora estás disponible" else "Ya no estás disponible"
            Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
        }

        binding.btnVerCitas.setOnClickListener {
            findNavController().navigate(R.id.action_medicoHomeFragment_to_medicoCitasFragment)
        }

        binding.btnVerHistorial.setOnClickListener {
            findNavController().navigate(R.id.action_medicoHomeFragment_to_medicoHistorialFragment)
        }

        binding.btnEspecialidades.setOnClickListener {
            findNavController().navigate(R.id.action_global_especialidadesFragment)
        }

        binding.btnAcercaDe.setOnClickListener {
            findNavController().navigate(R.id.action_global_acercaDeFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
