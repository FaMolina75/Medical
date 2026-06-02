package com.example.medical.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.medical.R
import com.example.medical.data.model.Especialidad
import com.example.medical.databinding.FragmentEspecialidadesBinding
import com.example.medical.ui.adapter.EspecialidadGridAdapter

class EspecialidadesFragment : Fragment() {

    private var _binding: FragmentEspecialidadesBinding? = null
    private val binding get() = _binding!!

    private val especialidades = listOf(
        Especialidad("Cardiología", R.drawable.ic_heart),
        Especialidad("Pediatría", R.drawable.ic_baby),
        Especialidad("Neurología", R.drawable.ic_brain),
        Especialidad("Dermatología", R.drawable.ic_star),
        Especialidad("Ginecología", R.drawable.ic_female),
        Especialidad("Traumatología", R.drawable.ic_bone),
        Especialidad("Oftalmología", R.drawable.ic_eye),
        Especialidad("Psicología", R.drawable.ic_psychology),
        Especialidad("Nutrición", R.drawable.ic_apple),
        Especialidad("Medicina General", R.drawable.ic_medical_cross)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEspecialidadesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupRecyclerView()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        val adapter = EspecialidadGridAdapter(especialidades) { especialidad ->
            val bundle = Bundle().apply {
                putString("especialidad", especialidad.nombre)
            }
            findNavController().navigate(
                R.id.action_especialidadesFragment_to_medicosPorEspecialidadFragment,
                bundle
            )
        }
        binding.rvEspecialidades.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            this.adapter = adapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
