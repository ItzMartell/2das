package com.example.unidad4.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import com.example.unidad4.data.Contacto
import com.example.unidad4.data.ContactosRepository

class ContactosViewModel : ViewModel() {

    private val repo = ContactosRepository()
    private val trabajos = mutableListOf<Job>()

    var contactos by mutableStateOf<List<Contacto>>(emptyList())
        private set
    var conteoRealtime by mutableStateOf<Int?>(null)
        private set
    var guardando by mutableStateOf(false)
        private set
    var busqueda by mutableStateOf("")
    var mensaje by mutableStateOf<String?>(null)

    /** Contactos filtrados por nombre o empresa. */
    val filtrados: List<Contacto>
        get() {
            val q = busqueda.trim().lowercase()
            if (q.isEmpty()) return contactos
            return contactos.filter {
                it.nombreCompleto.lowercase().contains(q) || it.empresa.lowercase().contains(q)
            }
        }

    fun buscar(id: String): Contacto? = contactos.find { it.id == id }

    /** Se llama cuando el usuario inicia sesión. */
    fun iniciar() {
        detener()
        trabajos += viewModelScope.launch {
            repo.escucharContactos()
                .catch { mensaje = "Firestore: ${it.message}" }
                .collect { lista ->
                    contactos = lista
                    repo.publicarConteo(lista.size)
                }
        }
        trabajos += viewModelScope.launch {
            repo.escucharConteo()
                .catch { conteoRealtime = null }
                .collect { conteoRealtime = it }
        }
    }

    /** Se llama al cerrar sesión. */
    fun detener() {
        trabajos.forEach { it.cancel() }
        trabajos.clear()
        contactos = emptyList()
        conteoRealtime = null
        busqueda = ""
    }

    fun guardar(contacto: Contacto, alTerminar: () -> Unit) {
        viewModelScope.launch {
            guardando = true
            try {
                if (contacto.id.isEmpty()) repo.agregar(contacto) else repo.actualizar(contacto)
                mensaje = "Registro guardado en Cloud Firestore"
                alTerminar()
            } catch (e: Exception) {
                mensaje = "No se pudo guardar: ${e.message}"
            } finally {
                guardando = false
            }
        }
    }

    fun eliminar(id: String, alTerminar: () -> Unit) {
        viewModelScope.launch {
            guardando = true
            try {
                repo.eliminar(id)
                mensaje = "Registro eliminado"
                alTerminar()
            } catch (e: Exception) {
                mensaje = "No se pudo eliminar: ${e.message}"
            } finally {
                guardando = false
            }
        }
    }
}
