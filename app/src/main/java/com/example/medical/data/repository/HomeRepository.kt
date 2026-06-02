package com.example.medical.data.repository

import com.example.medical.data.model.Cita
import com.example.medical.data.model.Medico
import com.example.medical.data.model.Paciente
import com.example.medical.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.*

class HomeRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Cerrar sesión
    fun logout() {
        auth.signOut()
    }

    // Obtener UID actual
    fun getCurrentUid() = auth.currentUser?.uid

    // --- ADMIN ---

    fun getTotalMedicos() = callbackFlow {
        val listener = db.collection("medicos").addSnapshotListener { snapshot, _ ->
            trySend(snapshot?.size() ?: 0)
        }
        awaitClose { listener.remove() }
    }

    fun getTotalPacientes() = callbackFlow {
        val listener = db.collection("pacientes").addSnapshotListener { snapshot, _ ->
            trySend(snapshot?.size() ?: 0)
        }
        awaitClose { listener.remove() }
    }

    fun getCitasHoy() = callbackFlow {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        val start = calendar.time
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        val end = calendar.time

        val listener = db.collection("citas")
            .whereGreaterThanOrEqualTo("fecha", start)
            .whereLessThanOrEqualTo("fecha", end)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.size() ?: 0)
            }
        awaitClose { listener.remove() }
    }

    fun getProximasCitas() = callbackFlow {
        val today = Date()
        val listener = db.collection("citas")
            .whereGreaterThan("fecha", today)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.size() ?: 0)
            }
        awaitClose { listener.remove() }
    }

    // --- MANTENIMIENTO ADMIN ---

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

    // --- MÉDICO ---

    fun getMedicoData(uid: String) = callbackFlow<Medico?> {
        val listener = db.collection("medicos").document(uid).addSnapshotListener { snapshot, _ ->
            trySend(snapshot?.toObject(Medico::class.java))
        }
        awaitClose { listener.remove() }
    }

    fun getUserData(uid: String) = callbackFlow<User?> {
        val listener = db.collection("users").document(uid).addSnapshotListener { snapshot, _ ->
            trySend(snapshot?.toObject(User::class.java))
        }
        awaitClose { listener.remove() }
    }

    fun updateDisponibilidad(uid: String, activo: Boolean) {
        db.collection("users").document(uid).update("activo", activo)
    }

    fun getCitasHoyMedico(uid: String) = callbackFlow {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        val start = calendar.time
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        val end = calendar.time

        val listener = db.collection("citas")
            .whereEqualTo("idMedico", uid)
            .whereGreaterThanOrEqualTo("fecha", start)
            .whereLessThanOrEqualTo("fecha", end)
            .addSnapshotListener { snapshot, _ ->
                trySend(snapshot?.size() ?: 0)
            }
        awaitClose { listener.remove() }
    }

    // --- PACIENTE ---

    fun getPacienteData(uid: String) = callbackFlow<Paciente?> {
        val listener = db.collection("pacientes").document(uid).addSnapshotListener { snapshot, _ ->
            trySend(snapshot?.toObject(Paciente::class.java))
        }
        awaitClose { listener.remove() }
    }

    fun getProximaCitaPaciente(uid: String) = callbackFlow<Cita?> {
        val listener = db.collection("citas")
            .whereEqualTo("idPaciente", uid)
            .whereGreaterThan("fecha", Date())
            .orderBy("fecha", Query.Direction.ASCENDING)
            .limit(1)
            .addSnapshotListener { snapshot, _ ->
                val cita = snapshot?.documents?.firstOrNull()?.toObject(Cita::class.java)
                trySend(cita)
            }
        awaitClose { listener.remove() }
    }

    fun getUltimaConsultaPaciente(uid: String) = callbackFlow<Cita?> {
        val listener = db.collection("citas")
            .whereEqualTo("idPaciente", uid)
            .whereLessThanOrEqualTo("fecha", Date())
            .whereEqualTo("estado", "COMPLETADA")
            .orderBy("fecha", Query.Direction.DESCENDING)
            .limit(1)
            .addSnapshotListener { snapshot, _ ->
                val cita = snapshot?.documents?.firstOrNull()?.toObject(Cita::class.java)
                trySend(cita)
            }
        awaitClose { listener.remove() }
    }
}
