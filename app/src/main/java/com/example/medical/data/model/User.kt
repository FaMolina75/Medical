package com.example.medical.data.model

import java.util.Date

// Modelo base de usuario para Firestore
data class User(
    val uid: String = "",
    val nombre: String = "",
    val correo: String = "",
    val rol: String = "", // ADMIN, MEDICO, PACIENTE
    val activo: Boolean = true,
    val fechaRegistro: Date = Date()
)

// Modelo para Médico
data class Medico(
    val uid: String = "",
    val nombre: String = "",
    val especialidad: String = "",
    val cedula: String = "",
    val telefono: String = "",
    val correo: String = "",
    val fotoUrl: String = "",
    val activo: Boolean = true
)

// Modelo para Paciente
data class Paciente(
    val uid: String = "",
    val nombre: String = "",
    val nss: String = "",
    val edad: Int = 0,
    val sexo: String = "",
    val telefono: String = "",
    val correo: String = "",
    val direccion: String = "",
    val fotoUrl: String = ""
)
