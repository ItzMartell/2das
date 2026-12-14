package com.example.unidad4.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Acceso a datos.
 * Firestore:      usuarios/{uid}/contactos/{idContacto}
 * Realtime DB:    usuarios/{uid}/registrosActivos  (número de registros, se actualiza en vivo)
 */
class ContactosRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val uid: String
        get() = auth.currentUser?.uid ?: throw IllegalStateException("No hay sesión activa")

    private fun coleccion() =
        firestore.collection("usuarios").document(uid).collection("contactos")

    // ---------- CRUD en Cloud Firestore ----------

    /** Leer: escucha la colección en tiempo real. */
    fun escucharContactos(): Flow<List<Contacto>> = callbackFlow {
        val registro = coleccion().orderBy("nombre").addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            trySend(snapshot?.documents?.map { Contacto.desde(it) } ?: emptyList())
        }
        awaitClose { registro.remove() }
    }

    /** Crear */
    suspend fun agregar(contacto: Contacto) {
        val datos = contacto.aMapa(uid) + ("creado" to FieldValue.serverTimestamp())
        coleccion().add(datos).await()
    }

    /** Actualizar */
    suspend fun actualizar(contacto: Contacto) {
        val datos = contacto.aMapa(uid) + ("actualizado" to FieldValue.serverTimestamp())
        coleccion().document(contacto.id).set(datos, SetOptions.merge()).await()
    }

    /** Borrar */
    suspend fun eliminar(id: String) {
        coleccion().document(id).delete().await()
    }

    // ---------- Realtime Database ----------

    private fun refConteo() =
        FirebaseDatabase.getInstance().getReference("usuarios").child(uid).child("registrosActivos")

    fun publicarConteo(total: Int) {
        runCatching { refConteo().setValue(total) }
    }

    fun escucharConteo(): Flow<Int> = callbackFlow {
        val ref = try {
            refConteo()
        } catch (e: Exception) {
            close(e) // por ejemplo, si no se creó la Realtime Database
            return@callbackFlow
        }
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend((snapshot.value as? Long)?.toInt() ?: 0)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }
}
