package com.example.medical.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medical.data.model.Cita
import com.example.medical.data.model.Medico
import com.example.medical.data.model.Paciente
import com.example.medical.data.model.SolicitudPostposicion
import com.example.medical.data.repository.CitaRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CitaViewModel : ViewModel() {

    private val repository = CitaRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _citas = MutableStateFlow<List<Cita>>(emptyList())
    val citas: StateFlow<List<Cita>> = _citas.asStateFlow()

    private val _solicitudes = MutableStateFlow<List<SolicitudPostposicion>>(emptyList())
    val solicitudes: StateFlow<List<SolicitudPostposicion>> = _solicitudes.asStateFlow()

    private val _medicosActivos = MutableStateFlow<List<Medico>>(emptyList())
    val medicosActivos: StateFlow<List<Medico>> = _medicosActivos.asStateFlow()

    private val _pacientes = MutableStateFlow<List<Paciente>>(emptyList())
    val pacientes: StateFlow<List<Paciente>> = _pacientes.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _operationSuccess = MutableStateFlow(false)
    val operationSuccess: StateFlow<Boolean> = _operationSuccess.asStateFlow()

    fun getCitasAdmin() {
        viewModelScope.launch {
            repository.getCitasRealtime().collect { _citas.value = it }
        }
    }

    fun getCitasMedico(medicoId: String) {
        viewModelScope.launch {
            repository.getCitasMedicoRealtime(medicoId).collect { _citas.value = it }
        }
    }

    fun getCitasPaciente(pacienteId: String) {
        viewModelScope.launch {
            repository.getCitasPacienteRealtime(pacienteId).collect { _citas.value = it }
        }
    }

    fun getSolicitudesPorCita(citaId: String) {
        viewModelScope.launch {
            repository.getSolicitudesPorCitaRealtime(citaId).collect { _solicitudes.value = it }
        }
    }

    fun loadFormResources() {
        viewModelScope.launch {
            _medicosActivos.value = repository.getMedicosActivos()
            _pacientes.value = repository.getPacientes()
        }
    }

    fun saveCita(cita: Cita) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.saveCita(cita)
            if (result.isSuccess) _operationSuccess.value = true
            else _error.value = result.exceptionOrNull()?.message
            _loading.value = false
        }
    }

    fun updateEstado(citaId: String, estado: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.updateCitaEstado(citaId, estado)
            if (result.isSuccess) _operationSuccess.value = true
            else _error.value = result.exceptionOrNull()?.message
            _loading.value = false
        }
    }

    fun solicitarPostposicion(solicitud: SolicitudPostposicion) {
        viewModelScope.launch {
            _loading.value = true
            // Verificar si ya hay una pendiente
            if (repository.checkSolicitudPendiente(solicitud.citaId)) {
                _error.value = "Ya tienes una solicitud pendiente"
                _loading.value = false
                return@launch
            }
            val result = repository.solicitarPostposicion(solicitud)
            if (result.isSuccess) _operationSuccess.value = true
            else _error.value = result.exceptionOrNull()?.message
            _loading.value = false
        }
    }

    fun responderSolicitud(solicitud: SolicitudPostposicion, aprobada: Boolean) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.responderSolicitud(solicitud, aprobada)
            if (result.isSuccess) _operationSuccess.value = true
            else _error.value = result.exceptionOrNull()?.message
            _loading.value = false
        }
    }

    fun resetStatus() {
        _operationSuccess.value = false
        _error.value = null
    }

    fun getCurrentUserId() = auth.currentUser?.uid ?: ""
}
