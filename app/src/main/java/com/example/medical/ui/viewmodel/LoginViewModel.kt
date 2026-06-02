package com.example.medical.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medical.data.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loginResult = MutableLiveData<Result<String>>()
    val loginResult: LiveData<Result<String>> = _loginResult

    private val _resetResult = MutableLiveData<Result<Unit>>()
    val resetResult: LiveData<Result<Unit>> = _resetResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    // Iniciar sesión y obtener el rol
    fun login(email: String, pass: String) {
        if (email.isEmpty() || pass.isEmpty()) {
            _loginResult.value = Result.failure(Exception("Campos obligatorios"))
            return
        }
        
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.login(email, pass)
            _loginResult.value = result // Emite el Result con el rol (String)
            _isLoading.value = false
        }
    }

    fun resetPassword(email: String) {
        if (email.isEmpty()) {
            _resetResult.value = Result.failure(Exception("Ingresa tu correo"))
            return
        }

        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.resetPassword(email)
            _resetResult.value = result
            _isLoading.value = false
        }
    }
}
