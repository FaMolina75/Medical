package com.example.medical.data.repository

import com.example.medical.data.model.Cita
import com.example.medical.data.model.Medico
import com.example.medical.data.model.Paciente
import com.example.medical.data.model.SolicitudPostposicion
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class CitaRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Obtener todas las citas (Admin)
    fun getCitasRealtime(): Flow<List<Cita>> = callbackFlow {
        val subscription = db.collection("citas")
            .orderBy("fecha", Query.Direction.ASCENDING)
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

    // Obtener citas de un médico
    fun getCitasMedicoRealtime(medicoId: String): Flow<List<Cita>> = callbackFlow {
        val subscription = db.collection("citas")
            .whereEqualTo("medicoId", medicoId)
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

    // Obtener citas de un paciente
    fun getCitasPacienteRealtime(pacienteId: String): Flow<List<Cita>> = callbackFlow {
        val subscription = db.collection("citas")
            .whereEqualTo("pacienteId", pacienteId)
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

    suspend fun saveCita(cita: Cita): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: ""
            val finalCita = if (cita.id.isEmpty()) {
                cita.copy(creadaPor = uid)
            } else cita

            if (finalCita.id.isEmpty()) {
                db.collection("citas").add(finalCita).await()
            } else {
                db.collection("citas").document(finalCita.id).set(finalCita).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCitaEstado(citaId: String, nuevoEstado: String): Result<Unit> {
        return try {
            db.collection("citas").document(citaId).update("estado", nuevoEstado).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- SOLICITUDES DE POSTPOSICIÓN ---

    suspend fun checkSolicitudPendiente(citaId: String): Boolean {
        return try {
            val snapshot = db.collection("solicitudesPostposicion")
                .whereEqualTo("citaId", citaId)
                .whereEqualTo("estado", "PENDIENTE")
                .get()
                .await()
            !snapshot.isEmpty
        } catch (e: Exception) {
            false
        }
    }

    suspend fun solicitarPostposicion(solicitud: SolicitudPostposicion): Result<Unit> {
        return try {
            db.collection("solicitudesPostposicion").add(solicitud).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getSolicitudesPorCitaRealtime(citaId: String): Flow<List<SolicitudPostposicion>> = callbackFlow {
        val subscription = db.collection("solicitudesPostposicion")
            .whereEqualTo("citaId", citaId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val solicitudes = snapshot?.documents?.mapNotNull { it.toObject(SolicitudPostposicion::class.java)?.copy(id = it.id) } ?: emptyList()
                trySend(solicitudes)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun responderSolicitud(solicitud: SolicitudPostposicion, aprobada: Boolean): Result<Unit> {
        return try {
            val batch = db.batch()
            val solicitudRef = db.collection("solicitudesPostposicion").document(solicitud.id)
            val citaRef = db.collection("citas").document(solicitud.citaId)

            if (aprobada) {
                batch.update(solicitudRef, "estado", "APROBADA")
                batch.update(citaRef, "estado", "POSPUESTA", "fecha", solicitud.fechaPropuesta)
            } else {
                batch.update(solicitudRef, "estado", "RECHAZADA")
            }
            
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- HELPERS ---
    suspend fun getMedicosActivos(): List<Medico> {
        val snapshot = db.collection("medicos").whereEqualTo("activo", true).get().await()
        return snapshot.documents.mapNotNull { it.toObject(Medico::class.java) }
    }

    suspend fun getPacientes(): List<Paciente> {
        val snapshot = db.collection("pacientes").get().await()
        return snapshot.documents.mapNotNull { it.toObject(Paciente::class.java) }
    }
}
