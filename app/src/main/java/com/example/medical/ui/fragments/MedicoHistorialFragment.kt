package com.example.medical.ui.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import com.example.medical.databinding.FragmentMedicoHistorialBinding
import com.example.medical.ui.adapter.HistorialAdapter
import com.example.medical.ui.viewmodel.HistorialViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class MedicoHistorialFragment : Fragment() {

    private var _binding: FragmentMedicoHistorialBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistorialViewModel by viewModels()
    private lateinit var adapter: HistorialAdapter
    
    private var listaOriginal = listOf<HistorialMedico>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMedicoHistorialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupToolbar()
        setupRecyclerView()
        setupSearch()
        observeViewModel()
        
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        viewModel.getCitasCompletadasMedico(uid)
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
    }

    private fun setupRecyclerView() {
        adapter = HistorialAdapter(isDoctorView = true) { item ->
            val bundle = Bundle().apply {
                putString("citaId", item.citaId)
                putString("pacienteId", item.pacienteId)
                putString("pacienteNombre", item.pacienteNombre)
                putString("medicoNombre", item.medicoNombre)
                putString("fecha", item.fecha)
                putString("especialidad", item.especialidad)
            }
            findNavController().navigate(R.id.action_medicoHistorialFragment_to_historialDetalleFragment, bundle)
        }
        binding.rvHistorial.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@MedicoHistorialFragment.adapter
        }
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val filter = s.toString().lowercase()
                val filtrada = if (filter.isEmpty()) listaOriginal else {
                    listaOriginal.filter { it.pacienteNombre.lowercase().contains(filter) }
                }
                adapter.submitList(filtrada)
                binding.tvEmpty.visibility = if (filtrada.isEmpty()) View.VISIBLE else View.GONE
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.citasCompletadas.collect { citas ->
                val historialItems = citas.map { cita ->
                    HistorialMedico(
                        citaId = cita.id,
                        pacienteId = cita.pacienteId,
                        pacienteNombre = cita.pacienteNombre,
                        fecha = cita.fecha,
                        medicoId = cita.medicoId,
                        medicoNombre = cita.medicoNombre,
                        especialidad = cita.especialidad,
                        pacienteFotoUrl = viewModel.getPacienteFotoUrl(cita.pacienteId)
                    )
                }
                listaOriginal = historialItems
                adapter.submitList(historialItems)
                binding.tvEmpty.visibility = if (historialItems.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
