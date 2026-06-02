package com.example.medical.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medical.databinding.FragmentMedicosPorEspecialidadBinding
import com.example.medical.ui.adapter.MedicoAdapter
import com.example.medical.ui.viewmodel.MedicoViewModel

class MedicosPorEspecialidadFragment : Fragment() {

    private var _binding: FragmentMedicosPorEspecialidadBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MedicoViewModel by viewModels()
    private lateinit var adapter: MedicoAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicosPorEspecialidadBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val especialidad = arguments?.getString("especialidad") ?: ""
        setupToolbar(especialidad)
        setupRecyclerView()
        observeViewModel(especialidad)
    }

    private fun setupToolbar(especialidad: String) {
        binding.toolbar.title = especialidad
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        adapter = MedicoAdapter { medico ->
            // Al ser una vista de consulta, opcionalmente podríamos ver detalle,
            // pero el requerimiento solo pide mostrar la lista con datos.
        }
        binding.rvMedicos.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = this@MedicosPorEspecialidadFragment.adapter
        }
    }

    private fun observeViewModel(especialidad: String) {
        viewModel.getMedicosPorEspecialidad(especialidad).observe(viewLifecycleOwner) { medicos ->
            adapter.submitList(medicos)
            binding.tvEmpty.visibility = if (medicos.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
