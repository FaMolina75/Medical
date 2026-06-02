package com.example.medical.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.medical.data.repository.HomeRepository
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = HomeRepository()

    // --- General ---
    fun logout() = repository.logout()
    fun getCurrentUid() = repository.getCurrentUid()

    // --- ADMIN ---
    val totalMedicos = repository.getTotalMedicos().asLiveData()
    val totalPacientes = repository.getTotalPacientes().asLiveData()
    val citasHoyTotal = repository.getCitasHoy().asLiveData()
    val proximasCitasTotal = repository.getProximasCitas().asLiveData()

    // --- MANTENIMIENTO ADMIN ---
    private val _adminExists = MutableLiveData<Boolean>()
    val adminExists: LiveData<Boolean> = _adminExists

    private val _createAdminResult = MutableLiveData<Result<Unit>>()
    val createAdminResult: LiveData<Result<Unit>> = _createAdminResult

    fun checkAdminExists() {
        viewModelScope.launch {
            _adminExists.value = repository.checkAdminExists()
        }
    }

    fun createInitialAdmin() {
        viewModelScope.launch {
            _createAdminResult.value = repository.createInitialAdmin()
        }
    }

    // --- MÉDICO ---
    fun getMedicoData(uid: String) = repository.getMedicoData(uid).asLiveData()
    fun getUserData(uid: String) = repository.getUserData(uid).asLiveData()
    fun updateDisponibilidad(uid: String, activo: Boolean) = repository.updateDisponibilidad(uid, activo)
    fun getCitasHoyMedico(uid: String) = repository.getCitasHoyMedico(uid).asLiveData()

    // --- PACIENTE ---
    fun getPacienteData(uid: String) = repository.getPacienteData(uid).asLiveData()
    fun getProximaCitaPaciente(uid: String) = repository.getProximaCitaPaciente(uid).asLiveData()
    fun getUltimaConsultaPaciente(uid: String) = repository.getUltimaConsultaPaciente(uid).asLiveData()
}
