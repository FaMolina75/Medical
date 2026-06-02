package com.example.medical.ui.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.medical.R
import com.example.medical.databinding.FragmentRegisterRoleBinding

class RegisterRoleFragment : Fragment() {

    private var _binding: FragmentRegisterRoleBinding? = null
    private val binding get() = _binding!!
    private var selectedRole: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterRoleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Selección de Médico
        binding.cardMedico.setOnClickListener {
            selectedRole = "MEDICO"
            updateUI()
        }

        // Selección de Paciente
        binding.cardPaciente.setOnClickListener {
            selectedRole = "PACIENTE"
            updateUI()
        }

        // Botón Continuar
        binding.btnContinuar.setOnClickListener {
            when (selectedRole) {
                "MEDICO" -> findNavController().navigate(R.id.action_registerRoleFragment_to_registerMedicoFragment)
                "PACIENTE" -> findNavController().navigate(R.id.action_registerRoleFragment_to_registerPacienteFragment)
            }
        }
    }

    private fun updateUI() {
        // Resaltar la tarjeta seleccionada
        val blue = Color.parseColor("#007AFF")
        val white = resources.getColor(android.R.color.white, null)

        binding.cardMedico.strokeWidth = if (selectedRole == "MEDICO") 4 else 0
        binding.cardPaciente.strokeWidth = if (selectedRole == "PACIENTE") 4 else 0
        
        binding.btnContinuar.isEnabled = selectedRole != null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
