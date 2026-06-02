package com.example.medical.data.repository

import android.net.Uri
import com.example.medical.data.model.Medico
import com.example.medical.data.model.Paciente
import com.example.medical.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.*

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // Iniciar sesión
    suspend fun login(email: String, pass: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, pass).await()
            val uid = result.user?.uid ?: throw Exception("Error al obtener UID")
            
            // Obtener el rol del usuario desde Firestore
            val doc = db.collection("users").document(uid).get().await()
            val rol = doc.getString("rol") ?: throw Exception("Usuario sin rol asignado")
            
            Result.success(rol)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Enviar correo de recuperación de contraseña
    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Registro de Médico
    suspend fun registerMedico(medico: Medico, pass: String, imageUri: Uri): Result<Unit> {
        var uidCreated: String? = null
        return try {
            // 1. Crear usuario en Auth
            val authResult = auth.createUserWithEmailAndPassword(medico.correo, pass).await()
            val uid = authResult.user?.uid ?: throw Exception("Error al crear usuario")
            uidCreated = uid

            // 2. Subir foto a Storage
            val storageRef = storage.reference.child("fotos/medicos/$uid.jpg")
            storageRef.putFile(imageUri).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()

            // 3. Guardar en colección "users"
            val user = User(uid = uid, nombre = medico.nombre, correo = medico.correo, rol = "MEDICO")
            db.collection("users").document(uid).set(user).await()

            // 4. Guardar en colección "medicos"
            val finalMedico = medico.copy(uid = uid, fotoUrl = downloadUrl)
            db.collection("medicos").document(uid).set(finalMedico).await()

            Result.success(Unit)
        } catch (e: Exception) {
            // Eliminar usuario si algo falla para no dejar datos huérfanos
            uidCreated?.let { auth.currentUser?.delete()?.await() }
            Result.failure(e)
        }
    }

    // Registro de Paciente
    suspend fun registerPaciente(paciente: Paciente, pass: String, imageUri: Uri): Result<Unit> {
        var uidCreated: String? = null
        return try {
            // 1. Crear usuario en Auth
            val authResult = auth.createUserWithEmailAndPassword(paciente.correo, pass).await()
            val uid = authResult.user?.uid ?: throw Exception("Error al crear usuario")
            uidCreated = uid

            // 2. Subir foto a Storage
            val storageRef = storage.reference.child("fotos/pacientes/$uid.jpg")
            storageRef.putFile(imageUri).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()

            // 3. Guardar en colección "users"
            val user = User(uid = uid, nombre = paciente.nombre, correo = paciente.correo, rol = "PACIENTE")
            db.collection("users").document(uid).set(user).await()

            // 4. Guardar en colección "pacientes"
            val finalPaciente = paciente.copy(uid = uid, fotoUrl = downloadUrl)
            db.collection("pacientes").document(uid).set(finalPaciente).await()

            Result.success(Unit)
        } catch (e: Exception) {
            // Eliminar usuario si algo falla
            uidCreated?.let { auth.currentUser?.delete()?.await() }
            Result.failure(e)
        }
    }

    // --- ADMIN CREATION ---

    suspend fun checkAdminExists(): Boolean {
        return try {
            val result = db.collection("users")
                .whereEqualTo("rol", "ADMIN")
                .limit(1)
                .get()
                .await()
            !result.isEmpty
        } catch (e: Exception) {
            false
        }
    }

    suspend fun createInitialAdmin(): Result<Unit> {
        return try {
            val email = "codemaster@admin.com"
            val pass = "admin1234"
            
            // 1. Crear en Auth
            val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
            val uid = authResult.user?.uid ?: throw Exception("Error al crear admin")

            // 2. Guardar en Firestore
            val user = User(
                uid = uid,
                nombre = "Administrador",
                correo = email,
                rol = "ADMIN",
                activo = true,
                fechaRegistro = Date()
            )
            db.collection("users").document(uid).set(user).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
