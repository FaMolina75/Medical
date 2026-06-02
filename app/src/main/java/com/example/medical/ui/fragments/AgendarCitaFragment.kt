package com.example.medical.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medical.R
import com.example.medical.data.model.Medico
import com.example.medical.databinding.FragmentAgendarCitaBinding
import com.example.medical.ui.adapter.EspecialidadAdapter
import com.example.medical.ui.adapter.MedicoAdapter
import com.example.medical.ui.viewmodel.CitaViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class AgendarCitaFragment : Fragment() {

    private var _binding: FragmentAgendarCitaBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CitaViewModel by viewModels()

    private val especialidades = listOf(
        "Cardiología", "Pediatría", "Dermatología", "Ginecología",
        "Oftalmología", "Otorrinolaringología", "Traumatología",
        "Urología", "Neurología", "Psiquiatría"
    )

    private var selectedEspecialidad: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAgendarCitaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        showStep1()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            if (binding.step2Medicos.visibility == View.VISIBLE) {
                showStep1()
            } else {
                findNavController().navigateUp()
            }
        }
    }

    private fun showStep1() {
        binding.step1Especialidades.visibility = View.VISIBLE
        binding.step2Medicos.visibility = View.GONE
        binding.toolbar.title = "Seleccionar Especialidad"

        val adapter = EspecialidadAdapter(especialidades) { esp ->
            selectedEspecialidad = esp
            showStep2(esp)
        }
        binding.rvEspecialidades.layoutManager = LinearLayoutManager(context)
        binding.rvEspecialidades.adapter = adapter
    }

    private fun showStep2(especialidad: String) {
        binding.step1Especialidades.visibility = View.GONE
        binding.step2Medicos.visibility = View.VISIBLE
        binding.toolbar.title = "Médicos: $especialidad"

        viewModel.loadFormResources() // Carga médicos

        val medicoAdapter = MedicoAdapter { medico ->
            val bundle = Bundle().apply {
                putString("medicoId", medico.uid)
                putString("medicoNombre", medico.nombre)
                putString("especialidad", medico.especialidad)
                // El pacienteId lo tomará el formulario del usuario logueado
            }
            findNavController().navigate(R.id.action_agendarCitaFragment_to_citaFormFragment, bundle)
        }

        binding.rvMedicos.layoutManager = LinearLayoutManager(context)
        binding.rvMedicos.adapter = medicoAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.medicosActivos.collect { lista ->
                val filtrados = lista.filter { it.especialidad == especialidad }
                medicoAdapter.submitList(filtrados)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
