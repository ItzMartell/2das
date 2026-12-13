package com.example.myfirebaseapp.model

/**
 * Modelo de datos de una persona.
 * Los valores por defecto crean el constructor vacío que Realtime Database y Firestore necesitan.
 *
 * Ya NO se guarda la contraseña: ahora la maneja Firebase Authentication (de forma segura).
 */
data class Persona(
    var uid: String = "",
    var nombre: String = "",
    var apellido: String = "",
    var correo: String = ""
) {
    override fun toString(): String = nombre
}
