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
import com.example.medical.databinding.FragmentPacienteHomeBinding
import com.example.medical.ui.viewmodel.HomeViewModel

class PacienteHomeFragment : Fragment() {

    private var _binding: FragmentPacienteHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPacienteHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val uid = viewModel.getCurrentUid() ?: return

        setupObservers(uid)
        setupListeners()
    }

    private fun setupObservers(uid: String) {
        // Datos del paciente
        viewModel.getPacienteData(uid).observe(viewLifecycleOwner) { paciente ->
            paciente?.let {
                binding.tvNombre.text = it.nombre
                binding.toolbar.title = "Hola, ${it.nombre.split(" ")[0]}"
                
                if (it.fotoUrl.isNotEmpty()) {
                    Glide.with(this)
                        .load(it.fotoUrl)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .circleCrop()
                        .into(binding.ivPerfil)
                }
            }
        }

        // Próxima cita
        viewModel.getProximaCitaPaciente(uid).observe(viewLifecycleOwner) { cita ->
            if (cita != null) {
                binding.tvProximaCitaInfo.text = "${cita.fecha} ${cita.hora}\nDr. ${cita.medicoNombre}"
            } else {
                binding.tvProximaCitaInfo.text = "Sin citas programadas"
            }
        }

        // Última consulta
        viewModel.getUltimaConsultaPaciente(uid).observe(viewLifecycleOwner) { cita ->
            if (cita != null) {
                binding.tvUltimaConsultaInfo.text = "Fecha: ${cita.fecha}"
            } else {
                binding.tvUltimaConsultaInfo.text = "Sin consultas"
            }
        }
    }

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            findNavController().navigate(R.id.action_global_welcomeFragment)
        }

        binding.btnAgendarCita.setOnClickListener {
            findNavController().navigate(R.id.action_pacienteHomeFragment_to_agendarCitaFragment)
        }

        binding.btnVerMisCitas.setOnClickListener {
            findNavController().navigate(R.id.action_pacienteHomeFragment_to_pacienteCitasFragment)
        }

        binding.btnVerHistorial.setOnClickListener {
            findNavController().navigate(R.id.action_pacienteHomeFragment_to_historialPacienteFragment)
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
