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
import com.example.medical.data.model.Cita
import com.example.medical.databinding.FragmentCitasBinding
import com.example.medical.ui.adapter.CitaAdapter
import com.example.medical.ui.viewmodel.CitaViewModel
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CitasFragment : Fragment() {

    private var _binding: FragmentCitasBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CitaViewModel by viewModels()
    private lateinit var adapter: CitaAdapter
    private var listaCitas = listOf<Cita>()
    private var tabSeleccionada = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCitasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        observeViewModel()
        viewModel.getCitasAdmin()
    }

    private fun setupUI() {
        binding.toolbar.title = "Citas (Admin)"
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        
        binding.fabAddCita.setOnClickListener {
            findNavController().navigate(R.id.action_citasFragment_to_citaFormFragment)
        }

        adapter = CitaAdapter { cita ->
            val bundle = Bundle().apply { putString("citaId", cita.id) }
            findNavController().navigate(R.id.action_citasFragment_to_citaDetailFragment, bundle)
        }
        binding.rvCitas.layoutManager = LinearLayoutManager(context)
        binding.rvCitas.adapter = adapter

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tabSeleccionada = tab?.position ?: 0
                filtrarCitas()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { filtrarCitas() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun filtrarCitas() {
        val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val search = binding.searchEditText.text.toString().lowercase()

        var filtradas = when (tabSeleccionada) {
            0 -> listaCitas.filter { it.fecha == hoy }
            1 -> listaCitas.filter { it.fecha > hoy }
            else -> listaCitas.filter { it.fecha < hoy || it.estado == "CANCELADA" || it.estado == "COMPLETADA" }
        }

        if (search.isNotEmpty()) {
            filtradas = filtradas.filter { 
                it.medicoNombre.lowercase().contains(search) || 
                it.pacienteNombre.lowercase().contains(search) 
            }
        }

        adapter.submitList(filtradas)
        binding.tvEmpty.visibility = if (filtradas.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.citas.collect {
                listaCitas = it
                filtrarCitas()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
