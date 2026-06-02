package com.example.medical.ui.fragments

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.medical.data.model.Cita
import com.example.medical.data.model.Medico
import com.example.medical.data.model.Paciente
import com.example.medical.databinding.FragmentCitaFormBinding
import com.example.medical.ui.viewmodel.CitaViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class CitaFormFragment : Fragment() {

    private var _binding: FragmentCitaFormBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CitaViewModel by viewModels()

    private var selectedMedico: Medico? = null
    private var selectedPaciente: Paciente? = null
    private var citaId: String? = null

    // Argumentos desde AgendarCitaFragment (Paciente)
    private var argMedicoId: String? = null
    private var argMedicoNombre: String? = null
    private var argEspecialidad: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        citaId = arguments?.getString("citaId")
        argMedicoId = arguments?.getString("medicoId")
        argMedicoNombre = arguments?.getString("medicoNombre")
        argEspecialidad = arguments?.getString("especialidad")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCitaFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupPickers()
        setupListeners()
        observeViewModel()
        viewModel.loadFormResources()

        checkFlowType()
    }

    private fun checkFlowType() {
        if (argMedicoId != null) {
            // Flujo de Paciente agendando
            binding.tvTitle.text = "Confirmar Cita"
            binding.actvMedico.setText(argMedicoNombre)
            binding.tilMedico.isEnabled = false
            binding.etEspecialidad.setText(argEspecialidad)
            
            // Auto-seleccionar al paciente logueado
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            FirebaseFirestore.getInstance().collection("pacientes").document(uid ?: "").get()
                .addOnSuccessListener { doc ->
                    selectedPaciente = doc.toObject(Paciente::class.java)
                    binding.actvPaciente.setText(selectedPaciente?.nombre)
                    binding.tilPaciente.isEnabled = false
                }
            
            // Creamos un objeto Medico temporal para la validación
            selectedMedico = Medico(uid = argMedicoId!!, nombre = argMedicoNombre!!, especialidad = argEspecialidad!!)
        } else if (citaId != null) {
            binding.tvTitle.text = "Editar Cita"
            // Cargar datos de la cita (se simplifica esperando a que el VM cargue las citas)
        }
    }

    private fun setupPickers() {
        val calendar = Calendar.getInstance()

        binding.etFecha.setOnClickListener {
            val dpd = DatePickerDialog(requireContext(), { _, year, month, day ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(year, month, day)
                binding.etFecha.setText(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate.time))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            dpd.datePicker.minDate = System.currentTimeMillis() - 1000
            dpd.show()
        }

        binding.etHora.setOnClickListener {
            TimePickerDialog(requireContext(), { _, hour, minute ->
                binding.etHora.setText(String.format(Locale.getDefault(), "%02d:%02d", hour, minute))
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            validateAndSave()
        }
    }

    private fun validateAndSave() {
        val fecha = binding.etFecha.text.toString()
        val hora = binding.etHora.text.toString()
        val obs = binding.etObservaciones.text.toString()

        if (selectedMedico == null || selectedPaciente == null || fecha.isEmpty() || hora.isEmpty()) {
            Snackbar.make(binding.root, "Completa todos los campos obligatorios", Snackbar.LENGTH_SHORT).show()
            return
        }

        val cita = Cita(
            id = citaId ?: "",
            medicoId = selectedMedico!!.uid,
            medicoNombre = selectedMedico!!.nombre,
            especialidad = selectedMedico!!.especialidad,
            pacienteId = selectedPaciente!!.uid,
            pacienteNombre = selectedPaciente!!.nombre,
            fecha = fecha,
            hora = hora,
            observaciones = obs,
            estado = "PROGRAMADA"
        )

        viewModel.saveCita(cita)
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.medicosActivos.collect { medicos ->
                if (argMedicoId == null) {
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, medicos.map { it.nombre })
                    binding.actvMedico.setAdapter(adapter)
                    binding.actvMedico.setOnItemClickListener { _, _, position, _ ->
                        selectedMedico = medicos[position]
                        binding.etEspecialidad.setText(selectedMedico?.especialidad)
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.pacientes.collect { pacientes ->
                if (argMedicoId == null) {
                    val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, pacientes.map { it.nombre })
                    binding.actvPaciente.setAdapter(adapter)
                    binding.actvPaciente.setOnItemClickListener { _, _, position, _ ->
                        selectedPaciente = pacientes[position]
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.loading.collect {
                binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
                binding.btnSave.isEnabled = !it
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.operationSuccess.collect {
                if (it) {
                    Snackbar.make(binding.root, "Cita guardada con éxito", Snackbar.LENGTH_SHORT).show()
                    viewModel.resetStatus()
                    findNavController().navigateUp()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
