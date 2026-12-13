package com.example.myfirebaseapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.myfirebaseapp.ui.AuthScreen
import com.example.myfirebaseapp.ui.PersonasScreen
import com.example.myfirebaseapp.ui.theme.MyFirebaseAppTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.crashlytics.FirebaseCrashlytics

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyFirebaseAppTheme {
                val auth = remember { FirebaseAuth.getInstance() }
                var usuario by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }

                // Reacciona a inicio / cierre de sesión
                DisposableEffect(auth) {
                    val listener = FirebaseAuth.AuthStateListener { a ->
                        usuario = a.currentUser
                        // Asocia los reportes de Crashlytics al usuario (sin datos personales)
                        FirebaseCrashlytics.getInstance().setUserId(a.currentUser?.uid ?: "")
                    }
                    auth.addAuthStateListener(listener)
                    onDispose { auth.removeAuthStateListener(listener) }
                }

                Surface {
                    if (usuario == null) AuthScreen() else PersonasScreen()
                }
            }
        }
    }
}
