package com.example.medical.data.repository

import com.example.medical.data.model.Cita
import com.example.medical.data.model.HistorialMedico
import com.example.medical.data.model.Paciente
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class HistorialRepository {
    private val db = FirebaseFirestore.getInstance()

    // Obtener citas completadas de un médico para el historial
    fun getCitasCompletadasMedico(medicoId: String): Flow<List<Cita>> = callbackFlow {
        val subscription = db.collection("citas")
            .whereEqualTo("medicoId", medicoId)
            .whereEqualTo("estado", "COMPLETADA")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val citas = snapshot?.documents?.mapNotNull { it.toObject(Cita::class.java)?.copy(id = it.id) } ?: emptyList()
                trySend(citas)
            }
        awaitClose { subscription.remove() }
    }

    // Obtener historial de un paciente (tiempo real)
    fun getHistorialPacienteRealtime(pacienteId: String): Flow<List<HistorialMedico>> = callbackFlow {
        val subscription = db.collection("historialMedico")
            .whereEqualTo("pacienteId", pacienteId)
            .orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val historial = snapshot?.documents?.mapNotNull { it.toObject(HistorialMedico::class.java)?.copy(id = it.id) } ?: emptyList()
                trySend(historial)
            }
        awaitClose { subscription.remove() }
    }

    // Obtener registro de historial por citaId
    suspend fun getHistorialPorCita(citaId: String): HistorialMedico? {
        val snapshot = db.collection("historialMedico")
            .whereEqualTo("citaId", citaId)
            .limit(1)
            .get()
            .await()
        return snapshot.documents.firstOrNull()?.toObject(HistorialMedico::class.java)?.copy(id = snapshot.documents.first().id)
    }

    // Guardar o actualizar registro de historial
    suspend fun saveHistorial(historial: HistorialMedico): Result<Unit> {
        return try {
            if (historial.id.isEmpty()) {
                db.collection("historialMedico").add(historial).await()
            } else {
                db.collection("historialMedico").document(historial.id).set(historial).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Obtener datos del paciente (para la foto en la vista del médico)
    suspend fun getPaciente(pacienteId: String): Paciente? {
        return try {
            val doc = db.collection("pacientes").document(pacienteId).get().await()
            doc.toObject(Paciente::class.java)
        } catch (e: Exception) {
            null
        }
    }
}
