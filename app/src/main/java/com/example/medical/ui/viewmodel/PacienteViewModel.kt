package com.example.medical.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medical.data.model.Paciente
import com.example.medical.data.repository.PacienteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PacienteViewModel : ViewModel() {

    private val repository = PacienteRepository()

    private val _pacientes = MutableStateFlow<List<Paciente>>(emptyList())
    val pacientes: StateFlow<List<Paciente>> = _pacientes.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _operationSuccess = MutableStateFlow(false)
    val operationSuccess: StateFlow<Boolean> = _operationSuccess.asStateFlow()

    init {
        getPacientes()
    }

    private fun getPacientes() {
        viewModelScope.launch {
            _loading.value = true
            repository.getPacientesRealtime().collect { lista ->
                _pacientes.value = lista
                _loading.value = false
            }
        }
    }

    fun updatePaciente(paciente: Paciente, newImageUri: Uri?) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.updatePaciente(paciente, newImageUri)
            if (result.isSuccess) {
                _operationSuccess.value = true
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Error al actualizar paciente"
            }
            _loading.value = false
        }
    }

    fun deletePaciente(uid: String) {
        viewModelScope.launch {
            _loading.value = true
            val result = repository.deletePaciente(uid)
            if (result.isSuccess) {
                _operationSuccess.value = true
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Error al eliminar paciente"
            }
            _loading.value = false
        }
    }

    fun resetOperationStatus() {
        _operationSuccess.value = false
        _error.value = null
    }
}
