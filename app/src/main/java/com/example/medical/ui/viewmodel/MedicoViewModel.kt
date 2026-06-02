package com.example.medical.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.medical.data.model.Medico
import com.example.medical.data.repository.MedicoRepository
import kotlinx.coroutines.launch

class MedicoViewModel : ViewModel() {

    private val repository = MedicoRepository()

    // Médicos en tiempo real (todos)
    val medicos: LiveData<List<Medico>> = repository.getMedicosRealtime().asLiveData()

    private val _status = MutableLiveData<Result<Unit>?>()
    val status: LiveData<Result<Unit>?> = _status

    private val _selectedMedico = MutableLiveData<Medico?>()
    val selectedMedico: LiveData<Medico?> = _selectedMedico

    // Obtener médicos por especialidad (activos)
    fun getMedicosPorEspecialidad(especialidad: String): LiveData<List<Medico>> {
        return repository.getMedicosPorEspecialidadRealtime(especialidad).asLiveData()
    }

    fun selectMedico(medico: Medico) {
        _selectedMedico.value = medico
    }

    fun updateMedico(medico: Medico, newImageUri: Uri?) {
        viewModelScope.launch {
            val result = repository.updateMedico(medico, newImageUri)
            _status.value = result
        }
    }

    fun deleteMedico(uid: String) {
        viewModelScope.launch {
            val result = repository.deleteMedico(uid)
            _status.value = result
        }
    }

    fun toggleMedicoStatus(uid: String, currentStatus: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleMedicoStatus(uid, currentStatus)
            _status.value = result
            if (result.isSuccess && _selectedMedico.value?.uid == uid) {
                _selectedMedico.value = _selectedMedico.value?.copy(activo = !currentStatus)
            }
        }
    }

    fun clearStatus() {
        _status.value = null
    }
}
