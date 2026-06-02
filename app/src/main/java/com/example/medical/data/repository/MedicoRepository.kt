package com.example.medical.data.repository

import android.net.Uri
import com.example.medical.data.model.Medico
import com.example.medical.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class MedicoRepository {

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // Obtener médicos en tiempo real
    fun getMedicosRealtime(): Flow<List<Medico>> = callbackFlow {
        val subscription = db.collection("medicos")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val medicos = snapshot?.documents?.mapNotNull { it.toObject(Medico::class.java) } ?: emptyList()
                trySend(medicos)
            }
        awaitClose { subscription.remove() }
    }

    // Obtener médicos activos por especialidad en tiempo real
    fun getMedicosPorEspecialidadRealtime(especialidad: String): Flow<List<Medico>> = callbackFlow {
        val subscription = db.collection("medicos")
            .whereEqualTo("especialidad", especialidad)
            .whereEqualTo("activo", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val medicos = snapshot?.documents?.mapNotNull { it.toObject(Medico::class.java) } ?: emptyList()
                trySend(medicos)
            }
        awaitClose { subscription.remove() }
    }

    // Actualizar médico
    suspend fun updateMedico(medico: Medico, newImageUri: Uri?): Result<Unit> {
        return try {
            var updatedMedico = medico
            if (newImageUri != null) {
                val storageRef = storage.reference.child("fotos/medicos/${medico.uid}.jpg")
                storageRef.putFile(newImageUri).await()
                val downloadUrl = storageRef.downloadUrl.await().toString()
                updatedMedico = medico.copy(fotoUrl = downloadUrl)
            }
            db.collection("medicos").document(medico.uid).set(updatedMedico).await()
            db.collection("users").document(medico.uid).update("nombre", medico.nombre).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Eliminar médico
    suspend fun deleteMedico(uid: String): Result<Unit> {
        return try {
            db.collection("medicos").document(uid).delete().await()
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Cambiar estado (Activo/Inactivo)
    suspend fun toggleMedicoStatus(uid: String, currentStatus: Boolean): Result<Unit> {
        return try {
            val newStatus = !currentStatus
            db.collection("medicos").document(uid).update("activo", newStatus).await()
            db.collection("users").document(uid).update("activo", newStatus).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
