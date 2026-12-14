package com.example.unidad4.data

import com.google.firebase.firestore.DocumentSnapshot

/** Un registro (documento) de la colección de contactos en Cloud Firestore. */
data class Contacto(
    val id: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val telefono: String = "",
    val correo: String = "",
    val empresa: String = "",
    val estado: String = "",
    val ciudad: String = "",
    val direccion: String = "",
    val codigoPostal: String = ""
) {
    val nombreCompleto: String get() = "$nombre $apellido".trim()
    val iniciales: String get() = (nombre.take(1) + apellido.take(1)).uppercase()

    /** Datos que se guardan en Firestore, ligados al usuario autenticado (uid). */
    fun aMapa(uid: String): Map<String, Any> = mapOf(
        "uid" to uid,
        "nombre" to nombre.trim(),
        "apellido" to apellido.trim(),
        "telefono" to telefono.trim(),
        "correo" to correo.trim(),
        "empresa" to empresa.trim(),
        "estado" to estado.trim(),
        "ciudad" to ciudad.trim(),
        "direccion" to direccion.trim(),
        "codigoPostal" to codigoPostal.trim()
    )

    companion object {
        fun desde(doc: DocumentSnapshot) = Contacto(
            id = doc.id,
            nombre = doc.getString("nombre") ?: "",
            apellido = doc.getString("apellido") ?: "",
            telefono = doc.getString("telefono") ?: "",
            correo = doc.getString("correo") ?: "",
            empresa = doc.getString("empresa") ?: "",
            estado = doc.getString("estado") ?: "",
            ciudad = doc.getString("ciudad") ?: "",
            direccion = doc.getString("direccion") ?: "",
            codigoPostal = doc.getString("codigoPostal") ?: ""
        )
    }
}
