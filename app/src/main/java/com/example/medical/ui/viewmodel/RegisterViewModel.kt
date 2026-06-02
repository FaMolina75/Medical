package com.example.medical.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medical.data.model.Medico
import com.example.medical.data.model.Paciente
import com.example.medical.data.repository.AuthRepository
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _registerResult = MutableLiveData<Result<Unit>>()
    val registerResult: LiveData<Result<Unit>> = _registerResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Registro de Médico
    fun registerMedico(medico: Medico, pass: String, imageUri: Uri) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.registerMedico(medico, pass, imageUri)
            _registerResult.value = result
            _isLoading.value = false
        }
    }

    // Registro de Paciente
    fun registerPaciente(paciente: Paciente, pass: String, imageUri: Uri) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.registerPaciente(paciente, pass, imageUri)
            _registerResult.value = result
            _isLoading.value = false
        }
    }
}
