package com.example.medical.ui.fragments

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.medical.R
import com.example.medical.data.model.Cita
import com.example.medical.data.model.SolicitudPostposicion
import com.example.medical.databinding.FragmentCitaDetailBinding
import com.example.medical.ui.adapter.SolicitudAdapter
import com.example.medical.ui.viewmodel.CitaViewModel
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CitaDetailFragment : Fragment() {

    private var _binding: FragmentCitaDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CitaViewModel by viewModels()
    private var citaId: String? = null
    private var currentCita: Cita? = null
    private var userRole: String = ""
    private lateinit var solicitudAdapter: SolicitudAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        citaId = arguments?.getString("citaId")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCitaDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchUserRole()
        setupSolicitudesRecyclerView()
        observeViewModel()
        citaId?.let { viewModel.getSolicitudesPorCita(it) }
    }

    private fun fetchUserRole() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                userRole = doc.getString("rol") ?: ""
                setupRoleActions()
            }
    }

    private fun setupSolicitudesRecyclerView() {
        solicitudAdapter = SolicitudAdapter(
            onAprobar = { solicitud -> viewModel.responderSolicitud(solicitud, true) },
            onRechazar = { solicitud -> viewModel.responderSolicitud(solicitud, false) }
        )
        binding.rvSolicitudes.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = solicitudAdapter
        }
    }

    private fun setupRoleActions() {
        when (userRole) {
            "ADMIN" -> {
                binding.layoutAccionesAdminMedico.visibility = View.VISIBLE
                binding.btnEditar.visibility = View.VISIBLE
                binding.layoutAccionesPaciente.visibility = View.GONE
                binding.layoutSolicitudes.visibility = View.GONE
            }
            "MEDICO" -> {
                binding.layoutAccionesAdminMedico.visibility = View.VISIBLE
                binding.btnEditar.visibility = View.GONE
                binding.layoutAccionesPaciente.visibility = View.GONE
                binding.layoutSolicitudes.visibility = View.VISIBLE
            }
            "PACIENTE" -> {
                binding.layoutAccionesAdminMedico.visibility = View.GONE
                binding.layoutAccionesPaciente.visibility = View.VISIBLE
                binding.layoutSolicitudes.visibility = View.GONE
            }
        }

        binding.btnCompletar.setOnClickListener {
            citaId?.let { viewModel.updateEstado(it, "COMPLETADA") }
        }
        binding.btnCancelar.setOnClickListener {
            showCancelConfirmation()
        }
        binding.btnEditar.setOnClickListener {
            val bundle = Bundle().apply { putString("citaId", citaId) }
            findNavController().navigate(R.id.action_citaDetailFragment_to_citaFormFragment, bundle)
        }
        binding.btnSolicitarPostposicion.setOnClickListener {
            if (currentCita?.estado == "PROGRAMADA") {
                showPostposeDialog()
            } else {
                Snackbar.make(binding.root, "Solo puedes posponer citas programadas", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCancelConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Cancelar Cita")
            .setMessage("¿Estás seguro de que deseas cancelar esta cita?")
            .setPositiveButton("Sí, cancelar") { _, _ ->
                citaId?.let { viewModel.updateEstado(it, "CANCELADA") }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showPostposeDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_postposicion, null)
        val etFecha = dialogView.findViewById<EditText>(R.id.etFechaPropuesta)
        val etMotivo = dialogView.findViewById<EditText>(R.id.etMotivo)

        etFecha.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Seleccionar nueva fecha")
                .build()
            datePicker.addOnPositiveButtonClickListener { selection ->
                val date = Date(selection)
                etFecha.setText(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date))
            }
            datePicker.show(childFragmentManager, "DATE_PICKER")
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Solicitar Postposición")
            .setView(dialogView)
            .setPositiveButton("Enviar") { _, _ ->
                val fecha = etFecha.text.toString()
                val motivo = etMotivo.text.toString()
                if (fecha.isNotEmpty() && motivo.isNotEmpty() && currentCita != null) {
                    val solicitud = SolicitudPostposicion(
                        citaId = currentCita!!.id,
                        pacienteId = currentCita!!.pacienteId,
                        medicoId = currentCita!!.medicoId,
                        fechaPropuesta = fecha,
                        motivo = motivo
                    )
                    viewModel.solicitarPostposicion(solicitud)
                } else {
                    Snackbar.make(binding.root, "El motivo es obligatorio", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.getCitasAdmin()
            viewModel.citas.collect { lista ->
                currentCita = lista.find { it.id == citaId }
                currentCita?.let { bindCita(it) }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.solicitudes.collect { lista ->
                val pendientes = lista.filter { it.estado == "PENDIENTE" }
                solicitudAdapter.submitList(pendientes)
                if (userRole == "MEDICO") {
                    binding.layoutSolicitudes.visibility = if (pendientes.isNotEmpty()) View.VISIBLE else View.GONE
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.operationSuccess.collect {
                if (it) {
                    Snackbar.make(binding.root, "Operación exitosa", Snackbar.LENGTH_SHORT).show()
                    viewModel.resetStatus()
                    findNavController().navigateUp()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.error.collect { err ->
                err?.let {
                    Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
                    viewModel.resetStatus()
                }
            }
        }
    }

    private fun bindCita(cita: Cita) {
        binding.tvDetailFechaHora.text = String.format("%s - %s", cita.fecha, cita.hora)
        binding.tvDetailMedico.text = cita.medicoNombre
        binding.tvDetailEspecialidad.text = cita.especialidad
        binding.tvDetailPaciente.text = cita.pacienteNombre
        binding.tvDetailObservaciones.text = if (cita.observaciones.isEmpty()) "Sin observaciones" else cita.observaciones
        binding.tvDetailEstado.text = cita.estado

        val colorStr = when (cita.estado) {
            "PROGRAMADA" -> "#007AFF"
            "COMPLETADA" -> "#34C759"
            "CANCELADA" -> "#FF3B30"
            "POSPUESTA" -> "#FF9500"
            else -> "#8E8E93"
        }
        binding.tvDetailEstado.backgroundTintList = ColorStateList.valueOf(Color.parseColor(colorStr))
        
        // Deshabilitar acciones si ya no está programada o pospuesta
        if (cita.estado == "COMPLETADA" || cita.estado == "CANCELADA") {
            binding.layoutAccionesAdminMedico.visibility = View.GONE
            binding.layoutAccionesPaciente.visibility = View.GONE
            binding.layoutSolicitudes.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
