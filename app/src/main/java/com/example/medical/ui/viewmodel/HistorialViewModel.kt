package com.example.medical.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medical.data.model.Cita
import com.example.medical.data.model.HistorialMedico
import com.example.medical.data.repository.HistorialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistorialViewModel : ViewModel() {

    private val repository = HistorialRepository()

    private val _citasCompletadas = MutableStateFlow<List<Cita>>(emptyList())
    val citasCompletadas: StateFlow<List<Cita>> = _citasCompletadas.asStateFlow()

    private val _historialPaciente = MutableStateFlow<List<HistorialMedico>>(emptyList())
    val historialPaciente: StateFlow<List<HistorialMedico>> = _historialPaciente.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _operationSuccess = MutableStateFlow(false)
    val operationSuccess: StateFlow<Boolean> = _operationSuccess.asStateFlow()

    fun getCitasCompletadasMedico(medicoId: String) {
        viewModelScope.launch {
            _loading.value = true
            repository.getCitasCompletadasMedico(medicoId).collect {
                _citasCompletadas.value = it
                _loading.value = false
            }
        }
    }

    fun getHistorialPaciente(pacienteId: String) {
        viewModelScope.launch {
            _loading.value = true
            repository.getHistorialPacienteRealtime(pacienteId).collect {
                _historialPaciente.value = it
                _loading.value = false
            }
        }
    }

    fun saveHistorial(historial: HistorialMedico) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.saveHistorial(historial)
            if (result.isSuccess) {
                _operationSuccess.value = true
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Error al guardar el historial"
            }
            _loading.value = false
        }
    }

    suspend fun getHistorialPorCita(citaId: String): HistorialMedico? {
        return repository.getHistorialPorCita(citaId)
    }

    suspend fun getPacienteFotoUrl(pacienteId: String): String {
        return repository.getPaciente(pacienteId)?.fotoUrl ?: ""
    }

    fun resetStatus() {
        _operationSuccess.value = false
        _error.value = null
    }
}
