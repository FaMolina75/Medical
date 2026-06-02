package com.example.medical.data.repository

import android.net.Uri
import com.example.medical.data.model.Paciente
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class PacienteRepository {

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // Obtener pacientes en tiempo real de la colección "pacientes"
    fun getPacientesRealtime(): Flow<List<Paciente>> = callbackFlow {
        val subscription = db.collection("pacientes")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val pacientes = snapshot?.documents?.mapNotNull { it.toObject(Paciente::class.java) } ?: emptyList()
                trySend(pacientes)
            }
        awaitClose { subscription.remove() }
    }

    // Actualizar datos del paciente
    suspend fun updatePaciente(paciente: Paciente, newImageUri: Uri?): Result<Unit> {
        return try {
            var updatedPaciente = paciente
            if (newImageUri != null) {
                // Comprimir y subir imagen si es necesario
                val storageRef = storage.reference.child("fotos/pacientes/${paciente.uid}.jpg")
                storageRef.putFile(newImageUri).await()
                val downloadUrl = storageRef.downloadUrl.await().toString()
                updatedPaciente = paciente.copy(fotoUrl = downloadUrl)
            }
            // Actualizar en la colección "pacientes"
            db.collection("pacientes").document(paciente.uid).set(updatedPaciente).await()
            // Actualizar el nombre en la colección "users" para mantener consistencia
            db.collection("users").document(paciente.uid).update("nombre", paciente.nombre).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Eliminar paciente de ambas colecciones
    suspend fun deletePaciente(uid: String): Result<Unit> {
        return try {
            db.collection("pacientes").document(uid).delete().await()
            db.collection("users").document(uid).delete().await()
            // Nota: Se podría eliminar la foto en Storage también si existe
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
