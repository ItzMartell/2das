package com.example.myfirebaseapp.ui

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics

/** Pantalla de inicio de sesión / registro con correo y contraseña (Firebase Authentication). */
@Composable
fun AuthScreen() {
    val auth = remember { FirebaseAuth.getInstance() }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun validar(): Boolean {
        error = when {
            !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() -> "Correo no válido"
            password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            else -> null
        }
        return error == null
    }

    // Tras iniciar sesión, MainActivity detecta el cambio con un AuthStateListener.
    fun ingresar(registrar: Boolean) {
        if (!validar()) return
        cargando = true
        val tarea = if (registrar) {
            auth.createUserWithEmailAndPassword(correo.trim(), password)
        } else {
            auth.signInWithEmailAndPassword(correo.trim(), password)
        }
        tarea.addOnCompleteListener { resultado ->
            cargando = false
            if (!resultado.isSuccessful) {
                error = resultado.exception?.localizedMessage ?: "No se pudo autenticar"
                resultado.exception?.let { FirebaseCrashlytics.getInstance().recordException(it) }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text("Bienvenido", fontSize = 32.sp, modifier = Modifier.align(Alignment.CenterHorizontally))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it; error = null },
            label = { Text("Correo") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = null },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (cargando) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            Button(onClick = { ingresar(registrar = false) }, modifier = Modifier.fillMaxWidth()) {
                Text("Iniciar sesión")
            }
            OutlinedButton(onClick = { ingresar(registrar = true) }, modifier = Modifier.fillMaxWidth()) {
                Text("Crear cuenta")
            }
        }
    }
}
