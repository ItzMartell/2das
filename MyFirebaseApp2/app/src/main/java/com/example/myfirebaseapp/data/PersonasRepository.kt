package com.example.myfirebaseapp.data

import com.example.myfirebaseapp.model.Persona
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore

/** Operaciones CRUD que implementan tanto Realtime Database como Firestore. */
interface PersonasRepository {
    val nombre: String

    /** Escucha cambios en tiempo real. Devuelve una función para dejar de escuchar. */
    fun escuchar(onDatos: (List<Persona>) -> Unit, onError: (String) -> Unit): () -> Unit

    fun guardar(persona: Persona, onError: (String) -> Unit)
    fun eliminar(uid: String, onError: (String) -> Unit)
}

class RealtimeRepository : PersonasRepository {
    override val nombre = "Realtime DB"
    private val nodo = FirebaseDatabase.getInstance().reference.child("Persona")

    override fun escuchar(onDatos: (List<Persona>) -> Unit, onError: (String) -> Unit): () -> Unit {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                onDatos(snapshot.children.mapNotNull { it.getValue(Persona::class.java) })
            }

            override fun onCancelled(error: DatabaseError) = onError(error.message)
        }
        nodo.addValueEventListener(listener)
        return { nodo.removeEventListener(listener) }
    }

    override fun guardar(persona: Persona, onError: (String) -> Unit) {
        nodo.child(persona.uid).setValue(persona)
            .addOnFailureListener { onError(it.message ?: "Error desconocido") }
    }

    override fun eliminar(uid: String, onError: (String) -> Unit) {
        nodo.child(uid).removeValue()
            .addOnFailureListener { onError(it.message ?: "Error desconocido") }
    }
}

class FirestoreRepository : PersonasRepository {
    override val nombre = "Firestore"
    private val coleccion = FirebaseFirestore.getInstance().collection("Persona")

    override fun escuchar(onDatos: (List<Persona>) -> Unit, onError: (String) -> Unit): () -> Unit {
        val registro = coleccion.addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError(error.message ?: "Error desconocido")
                return@addSnapshotListener
            }
            onDatos(snapshot?.toObjects(Persona::class.java).orEmpty())
        }
        return { registro.remove() }
    }

    override fun guardar(persona: Persona, onError: (String) -> Unit) {
        coleccion.document(persona.uid).set(persona)
            .addOnFailureListener { onError(it.message ?: "Error desconocido") }
    }

    override fun eliminar(uid: String, onError: (String) -> Unit) {
        coleccion.document(uid).delete()
            .addOnFailureListener { onError(it.message ?: "Error desconocido") }
    }
}
