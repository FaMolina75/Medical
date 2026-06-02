package com.example.medical.data.model

import com.google.firebase.Timestamp
import java.util.Date

data class Cita(
    val id: String = "",
    val medicoId: String = "",
    val medicoNombre: String = "",
    val especialidad: String = "",
    val pacienteId: String = "",
    val pacienteNombre: String = "",
    val fecha: String = "", // Formato yyyy-MM-dd
    val hora: String = "",  // Formato HH:mm
    val observaciones: String = "",
    val estado: String = "PROGRAMADA", // PROGRAMADA, COMPLETADA, CANCELADA, POSPUESTA
    val creadaPor: String = "",
    val fechaCreacion: Timestamp = Timestamp.now()
)

data class SolicitudPostposicion(
    val id: String = "",
    val citaId: String = "",
    val pacienteId: String = "",
    val medicoId: String = "",
    val fechaPropuesta: String = "",
    val motivo: String = "",
    val estado: String = "PENDIENTE", // PENDIENTE, APROBADA, RECHAZADA
    val fechaSolicitud: Timestamp = Timestamp.now()
)
