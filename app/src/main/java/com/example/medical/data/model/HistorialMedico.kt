package com.example.medical.data.model

import com.google.firebase.Timestamp

data class HistorialMedico(
    val id: String = "",
    val citaId: String = "",
    val medicoId: String = "",
    val pacienteId: String = "",
    val pacienteNombre: String = "",
    val medicoNombre: String = "",
    val especialidad: String = "",
    val fecha: String = "",
    val diagnostico: String = "",
    val tratamiento: String = "",
    val medicamentos: String = "",
    val notas: String = "",
    val fechaRegistro: Timestamp = Timestamp.now(),
    // Campo auxiliar para la vista del médico (no se guarda en la subcolección de historial necesariamente)
    val pacienteFotoUrl: String = ""
)
