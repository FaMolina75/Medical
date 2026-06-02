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
import com.example.medical.databinding.FragmentHistorialPacienteBinding
import com.example.medical.ui.adapter.HistorialAdapter
import com.example.medical.ui.viewmodel.HistorialViewModel
import kotlinx.coroutines.launch

class HistorialAdminFragment : Fragment() {

    private var _binding: FragmentHistorialPacienteBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistorialViewModel by viewModels()
    private lateinit var adapter: HistorialAdapter
    
    private var pacienteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pacienteId = arguments?.getString("pacienteId")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistorialPacienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupToolbar()
        setupRecyclerView()
        
        // El admin no usa filtros de periodo, los ocultamos
        binding.layoutFilters.visibility = View.GONE
        
        observeViewModel()
        
        pacienteId?.let { viewModel.getHistorialPaciente(it) }
    }

    private fun setupToolbar() {
        binding.toolbar.title = "Historial del Paciente"
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
    }

    private fun setupRecyclerView() {
        adapter = HistorialAdapter(isDoctorView = false) { item ->
            val bundle = Bundle().apply {
                putString("citaId", item.citaId)
                putString("pacienteId", item.pacienteId)
            }
            findNavController().navigate(R.id.action_historialAdminFragment_to_historialDetalleFragment, bundle)
        }
        binding.rvHistorial.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@HistorialAdminFragment.adapter
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.historialPaciente.collect { historial ->
                adapter.submitList(historial)
                binding.tvEmpty.visibility = if (historial.isEmpty()) View.VISIBLE else View.GONE
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.loading.collect { isLoading ->
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
