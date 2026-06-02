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
import com.example.medical.data.model.HistorialMedico
import com.example.medical.databinding.FragmentHistorialPacienteBinding
import com.example.medical.ui.adapter.HistorialAdapter
import com.example.medical.ui.viewmodel.HistorialViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HistorialPacienteFragment : Fragment() {

    private var _binding: FragmentHistorialPacienteBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistorialViewModel by viewModels()
    private lateinit var adapter: HistorialAdapter
    
    private var listaOriginal = listOf<HistorialMedico>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistorialPacienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupToolbar()
        setupRecyclerView()
        setupFilters()
        observeViewModel()
        
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        viewModel.getHistorialPaciente(uid)
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
    }

    private fun setupRecyclerView() {
        adapter = HistorialAdapter(isDoctorView = false) { item ->
            val bundle = Bundle().apply {
                putString("citaId", item.citaId)
                putString("pacienteId", item.pacienteId)
            }
            findNavController().navigate(R.id.action_historialPacienteFragment_to_historialDetalleFragment, bundle)
        }
        binding.rvHistorial.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@HistorialPacienteFragment.adapter
        }
    }

    private fun setupFilters() {
        binding.btnMensual.setOnClickListener { filterByDays(30) }
        binding.btnSemestral.setOnClickListener { filterByDays(180) }
        binding.btnAnual.setOnClickListener { filterByDays(365) }
    }

    private fun filterByDays(days: Int) {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        val limitDate = calendar.time
        
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        val filtrada = listaOriginal.filter { item ->
            try {
                val itemDate = sdf.parse(item.fecha)
                itemDate?.after(limitDate) ?: false
            } catch (e: Exception) {
                false
            }
        }
        adapter.submitList(filtrada)
        binding.tvEmpty.visibility = if (filtrada.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.historialPaciente.collect { historial ->
                listaOriginal = historial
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
