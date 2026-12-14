package com.example.unidad4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.example.unidad4.ui.AuthViewModel
import com.example.unidad4.ui.ContactosViewModel
import com.example.unidad4.ui.FormScreen
import com.example.unidad4.ui.ListaScreen
import com.example.unidad4.ui.LoginScreen
import com.example.unidad4.ui.theme.Unidad4Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Unidad4Theme { App() }
        }
    }
}

/** Pantallas de la app (navegación sencilla con estados). */
private sealed interface Pantalla {
    data object Lista : Pantalla
    data object Nuevo : Pantalla
    data class Detalle(val id: String) : Pantalla
}

@Composable
fun App(
    authVm: AuthViewModel = viewModel(),
    contactosVm: ContactosViewModel = viewModel()
) {
    val usuario = authVm.usuario

    // Cuando cambia el usuario se inician o detienen los listeners de las bases de datos
    LaunchedEffect(usuario?.uid) {
        if (usuario != null) {
            FirebaseCrashlytics.getInstance().setUserId(usuario.uid)
            contactosVm.iniciar()
        } else {
            contactosVm.detener()
        }
    }

    if (usuario == null) {
        // Solo usuarios autenticados pasan a las pantallas de gestión
        LoginScreen(authVm)
    } else {
        var pantalla by remember { mutableStateOf<Pantalla>(Pantalla.Lista) }
        BackHandler(enabled = pantalla != Pantalla.Lista) { pantalla = Pantalla.Lista }

        when (val p = pantalla) {
            Pantalla.Lista -> ListaScreen(
                vm = contactosVm,
                onNuevo = { pantalla = Pantalla.Nuevo },
                onAbrir = { pantalla = Pantalla.Detalle(it.id) },
                onCerrarSesion = {
                    contactosVm.detener()
                    authVm.cerrarSesion()
                }
            )
            Pantalla.Nuevo -> FormScreen(
                vm = contactosVm,
                contactoInicial = null,
                onVolver = { pantalla = Pantalla.Lista }
            )
            is Pantalla.Detalle -> {
                val contacto = contactosVm.buscar(p.id)
                if (contacto == null) {
                    // El registro ya no existe (por ejemplo, se eliminó)
                    LaunchedEffect(p.id) { pantalla = Pantalla.Lista }
                } else {
                    FormScreen(
                        vm = contactosVm,
                        contactoInicial = contacto,
                        onVolver = { pantalla = Pantalla.Lista }
                    )
                }
            }
        }
    }
}
