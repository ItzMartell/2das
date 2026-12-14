package com.example.unidad4.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/** Maneja el inicio de sesión, registro y cierre de sesión con Firebase Authentication. */
class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    var usuario by mutableStateOf<FirebaseUser?>(auth.currentUser)
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private val listener = FirebaseAuth.AuthStateListener { usuario = it.currentUser }

    init {
        auth.addAuthStateListener(listener)
    }

    override fun onCleared() {
        auth.removeAuthStateListener(listener)
    }

    fun iniciarSesion(correo: String, contrasena: String) =
        ejecutar(correo, contrasena) { c, p -> auth.signInWithEmailAndPassword(c, p).await() }

    fun registrar(correo: String, contrasena: String) =
        ejecutar(correo, contrasena) { c, p -> auth.createUserWithEmailAndPassword(c, p).await() }

    fun cerrarSesion() {
        auth.signOut()
    }

    private fun ejecutar(correo: String, contrasena: String, accion: suspend (String, String) -> Unit) {
        if (correo.isBlank() || contrasena.isBlank()) {
            error = "Escribe tu correo y contraseña"
            return
        }
        viewModelScope.launch {
            cargando = true
            error = null
            try {
                accion(correo.trim(), contrasena)
            } catch (e: Exception) {
                error = traducir(e)
            } finally {
                cargando = false
            }
        }
    }

    private fun traducir(e: Exception): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "La contraseña debe tener al menos 6 caracteres"
        is FirebaseAuthUserCollisionException -> "Ese correo ya está registrado"
        is FirebaseAuthInvalidUserException -> "No existe una cuenta con ese correo"
        is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos"
        else -> e.message ?: "Ocurrió un error"
    }
}
