package com.example.medical

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.medical.data.repository.AuthRepository
import com.example.medical.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Ejecutar verificación de admin inicial automáticamente al iniciar la app
        verificarYCrearAdminInicial()
    }

    private fun verificarYCrearAdminInicial() {
        // Se ejecuta en una corrutina en segundo plano sin bloquear el hilo principal
        lifecycleScope.launch {
            try {
                // 1. Buscar si existe algún admin en Firestore
                val existeAdmin = authRepository.checkAdminExists()
                
                // 2. Si NO existe ningún admin, se procede a crear el de fábrica
                if (!existeAdmin) {
                    val resultado = authRepository.createInitialAdmin()
                    resultado.onFailure { error ->
                        // 5. Registro en Log.e para debug si falla la creación
                        Log.e("MainActivity", "Error al crear el admin inicial: ${error.message}")
                    }
                }
            } catch (e: Exception) {
                // 5. Registro en Log.e para debug en caso de falla silenciosa
                Log.e("MainActivity", "Fallo silencioso en verificación de admin: ${e.message}")
            }
        }
    }
}
