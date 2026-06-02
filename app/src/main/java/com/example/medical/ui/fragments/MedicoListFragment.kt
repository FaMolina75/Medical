package com.example.medical.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medical.R
import com.example.medical.data.model.Medico
import com.example.medical.databinding.FragmentMedicoListBinding
import com.example.medical.ui.adapter.MedicoAdapter
import com.example.medical.ui.viewmodel.MedicoViewModel

class MedicoListFragment : Fragment() {

    private var _binding: FragmentMedicoListBinding? = null
    private val binding get() = _binding!!
    
    // Usamos activityViewModels para compartir el médico seleccionado entre fragmentos
    private val viewModel: MedicoViewModel by activityViewModels()
    private lateinit var medicoAdapter: MedicoAdapter
    private var allMedicos: List<Medico> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMedicoListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupRecyclerView()
        setupListeners()
        setupObservers()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        medicoAdapter = MedicoAdapter { medico ->
            viewModel.selectMedico(medico)
            findNavController().navigate(R.id.action_medicoListFragment_to_medicoDetailFragment)
        }
        binding.rvMedicos.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = medicoAdapter
        }
    }

    private fun setupListeners() {
        binding.fabAddMedico.setOnClickListener {
            findNavController().navigate(R.id.action_medicoListFragment_to_registerMedicoFragment)
        }

        binding.searchEditText.addTextChangedListener { text ->
            filterMedicos(text.toString())
        }
    }

    private fun setupObservers() {
        viewModel.medicos.observe(viewLifecycleOwner) { medicos ->
            allMedicos = medicos
            filterMedicos(binding.searchEditText.text.toString())
            
            binding.tvEmpty.visibility = if (medicos.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun filterMedicos(query: String) {
        val filteredList = if (query.isEmpty()) {
            allMedicos
        } else {
            allMedicos.filter { 
                it.nombre.contains(query, ignoreCase = true) || 
                it.especialidad.contains(query, ignoreCase = true)
            }
        }
        medicoAdapter.submitList(filteredList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
