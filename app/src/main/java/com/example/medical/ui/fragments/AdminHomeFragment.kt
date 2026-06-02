package com.example.medical.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.medical.R
import com.example.medical.databinding.FragmentAdminHomeBinding
import com.example.medical.ui.viewmodel.HomeViewModel

class AdminHomeFragment : Fragment() {

    private var _binding: FragmentAdminHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupListeners()
    }

    private fun setupObservers() {
        viewModel.totalMedicos.observe(viewLifecycleOwner) {
            binding.tvTotalMedicos.text = it.toString()
        }
        viewModel.totalPacientes.observe(viewLifecycleOwner) {
            binding.tvTotalPacientes.text = it.toString()
        }
        viewModel.citasHoyTotal.observe(viewLifecycleOwner) {
            binding.tvCitasHoy.text = it.toString()
        }
        viewModel.proximasCitasTotal.observe(viewLifecycleOwner) {
            binding.tvProximasCitas.text = it.toString()
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            findNavController().navigate(R.id.action_global_welcomeFragment)
        }

        binding.btnGestionarMedicos.setOnClickListener {
            findNavController().navigate(R.id.action_adminHomeFragment_to_medicoListFragment)
        }

        binding.btnGestionarPacientes.setOnClickListener {
            findNavController().navigate(R.id.action_adminHomeFragment_to_pacienteListFragment)
        }

        binding.btnVerCitas.setOnClickListener {
            findNavController().navigate(R.id.action_adminHomeFragment_to_citasFragment)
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
