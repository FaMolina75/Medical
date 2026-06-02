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
import com.example.medical.data.model.Paciente
import com.example.medical.databinding.FragmentPacienteListBinding
import com.example.medical.ui.adapter.PacienteAdapter
import com.example.medical.ui.viewmodel.PacienteViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class PacienteListFragment : Fragment() {

    private var _binding: FragmentPacienteListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PacienteViewModel by viewModels()
    private lateinit var adapter: PacienteAdapter
    private var listaPacientesCompleta = listOf<Paciente>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPacienteListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        adapter = PacienteAdapter { paciente ->
            val bundle = Bundle().apply {
                putString("pacienteId", paciente.uid)
                // Se podrían pasar más datos o el objeto completo si fuera Parcelable
            }
            // Navegar al detalle (pasando el paciente)
            // Para simplificar, pasamos el ID y que el detalle lo busque o pase el objeto si es Parcelable.
            // Dado que Paciente no es Parcelable en el código visto, buscaremos por ID o pasaremos por JSON/Args.
            // Por simplicidad en este ejemplo, usaremos un truco de compartir el VM o pasar datos individuales.
            findNavController().navigate(R.id.action_pacienteListFragment_to_pacienteDetailFragment, bundle)
        }
        binding.rvPacientes.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@PacienteListFragment.adapter
        }
    }

    private fun setupListeners() {
        binding.fabAddPaciente.setOnClickListener {
            findNavController().navigate(R.id.action_pacienteListFragment_to_registerPacienteFragment)
        }

        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filter(text: String) {
        val filteredList = if (text.isEmpty()) {
            listaPacientesCompleta
        } else {
            listaPacientesCompleta.filter {
                it.nombre.contains(text, ignoreCase = true) || it.nss.contains(text)
            }
        }
        adapter.submitList(filteredList)
        binding.tvEmpty.visibility = if (filteredList.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.pacientes.collect { pacientes ->
                listaPacientesCompleta = pacientes
                adapter.submitList(pacientes)
                binding.tvEmpty.visibility = if (pacientes.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.loading.collect { isLoading ->
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
