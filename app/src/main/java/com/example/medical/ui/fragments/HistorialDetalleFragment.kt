package com.example.medical.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.medical.data.model.HistorialMedico
import com.example.medical.databinding.FragmentHistorialDetalleBinding
import com.example.medical.ui.viewmodel.HistorialViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class HistorialDetalleFragment : Fragment() {

    private var _binding: FragmentHistorialDetalleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistorialViewModel by viewModels()

    private var citaId: String? = null
    private var pacienteId: String? = null
    private var currentHistorial: HistorialMedico? = null
    private var userRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        citaId = arguments?.getString("citaId")
        pacienteId = arguments?.getString("pacienteId")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHistorialDetalleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchUserRole()
        loadData()
        setupListeners()
        observeViewModel()
    }

    private fun fetchUserRole() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                userRole = doc.getString("rol") ?: ""
                updateUiByRole()
            }
    }

    private fun updateUiByRole() {
        val isDoctor = userRole == "MEDICO"
        binding.btnGuardar.visibility = if (isDoctor) View.VISIBLE else View.GONE
        binding.etDiagnostico.isEnabled = isDoctor
        binding.etTratamiento.isEnabled = isDoctor
        binding.etMedicamentos.isEnabled = isDoctor
        binding.etNotas.isEnabled = isDoctor
    }

    private fun loadData() {
        viewLifecycleOwner.lifecycleScope.launch {
            citaId?.let { id ->
                currentHistorial = viewModel.getHistorialPorCita(id)
                currentHistorial?.let { bindData(it) } ?: run {
                    // Si no existe y es médico, pre-llenamos con datos de la navegación
                    if (userRole == "MEDICO") {
                        binding.tvNombrePaciente.text = arguments?.getString("pacienteNombre")
                        binding.tvFecha.text = "Consulta del ${arguments?.getString("fecha")}"
                        pacienteId?.let { pid ->
                            val fotoUrl = viewModel.getPacienteFotoUrl(pid)
                            Glide.with(this@HistorialDetalleFragment).load(fotoUrl).circleCrop().into(binding.ivPaciente)
                        }
                    }
                }
            }
        }
    }

    private fun bindData(h: HistorialMedico) {
        binding.tvNombrePaciente.text = h.pacienteNombre
        binding.tvFecha.text = "Consulta del ${h.fecha}"
        binding.etDiagnostico.setText(h.diagnostico)
        binding.etTratamiento.setText(h.tratamiento)
        binding.etMedicamentos.setText(h.medicamentos)
        binding.etNotas.setText(h.notas)

        viewLifecycleOwner.lifecycleScope.launch {
            val fotoUrl = viewModel.getPacienteFotoUrl(h.pacienteId)
            Glide.with(this@HistorialDetalleFragment).load(fotoUrl).circleCrop().into(binding.ivPaciente)
        }
    }

    private fun setupListeners() {
        binding.btnGuardar.setOnClickListener {
            val h = currentHistorial ?: HistorialMedico(
                citaId = citaId ?: "",
                pacienteId = pacienteId ?: "",
                pacienteNombre = arguments?.getString("pacienteNombre") ?: "",
                medicoId = FirebaseAuth.getInstance().currentUser?.uid ?: "",
                medicoNombre = "", // Se podría obtener del perfil
                especialidad = arguments?.getString("especialidad") ?: "",
                fecha = arguments?.getString("fecha") ?: ""
            )

            val updatedH = h.copy(
                diagnostico = binding.etDiagnostico.text.toString(),
                tratamiento = binding.etTratamiento.text.toString(),
                medicamentos = binding.etMedicamentos.text.toString(),
                notas = binding.etNotas.text.toString()
            )
            viewModel.saveHistorial(updatedH)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.operationSuccess.collect {
                if (it) {
                    Snackbar.make(binding.root, "Historial guardado", Snackbar.LENGTH_SHORT).show()
                    viewModel.resetStatus()
                    findNavController().navigateUp()
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.error.collect { err ->
                err?.let { Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show() }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
