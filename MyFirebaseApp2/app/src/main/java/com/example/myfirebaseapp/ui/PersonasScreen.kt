package com.example.myfirebaseapp.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirebaseapp.R
import com.example.myfirebaseapp.data.FirestoreRepository
import com.example.myfirebaseapp.data.PersonasRepository
import com.example.myfirebaseapp.data.RealtimeRepository
import com.example.myfirebaseapp.model.Persona
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.FirebaseCrashlytics
import java.util.UUID

private val ColorBarra = Color(0xFF3B3E4B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonasScreen() {
    val context = LocalContext.current
    val repos = remember { listOf<PersonasRepository>(RealtimeRepository(), FirestoreRepository()) }
    var pestana by remember { mutableStateOf(0) }
    val repo = repos[pestana]

    var nombre by remember { mutableStateOf("") }
    var apellido by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    val personas = remember { mutableStateListOf<Persona>() }
    var personaSeleccionada by remember { mutableStateOf<Persona?>(null) }
    var campoConError by remember { mutableStateOf<String?>(null) }

    fun mensaje(texto: String) = Toast.makeText(context, texto, Toast.LENGTH_LONG).show()

    fun limpiarCajas() {
        nombre = ""; apellido = ""; correo = ""
        personaSeleccionada = null
        campoConError = null
    }

    // Se vuelve a suscribir cada vez que cambias de pestaña (Realtime DB <-> Firestore)
    DisposableEffect(repo) {
        personas.clear()
        limpiarCajas()
        val detener = repo.escuchar(
            onDatos = { lista -> personas.clear(); personas.addAll(lista) },
            onError = { mensaje("Error al listar (${repo.nombre}): $it") }
        )
        onDispose { detener() }
    }

    fun seleccionar(p: Persona) {
        personaSeleccionada = p
        nombre = p.nombre; apellido = p.apellido; correo = p.correo
        campoConError = null
    }

    fun validacion() {
        campoConError = when {
            nombre.isBlank() -> "Nombre"
            apellido.isBlank() -> "Apellido"
            correo.isBlank() -> "Correo"
            else -> null
        }
    }

    fun agregar() {
        validacion()
        if (campoConError != null) return
        val p = Persona(UUID.randomUUID().toString(), nombre.trim(), apellido.trim(), correo.trim())
        repo.guardar(p) { mensaje("Error al agregar: $it") }
        mensaje("Agregado en ${repo.nombre}")
        limpiarCajas()
    }

    fun actualizar() {
        val sel = personaSeleccionada ?: return mensaje("Selecciona una persona de la lista")
        validacion()
        if (campoConError != null) return
        val p = Persona(sel.uid, nombre.trim(), apellido.trim(), correo.trim())
        repo.guardar(p) { mensaje("Error al actualizar: $it") }
        mensaje("Actualizado")
        limpiarCajas()
    }

    fun eliminar() {
        val sel = personaSeleccionada ?: return mensaje("Selecciona una persona de la lista")
        repo.eliminar(sel.uid) { mensaje("Error al eliminar: $it") }
        mensaje("Eliminado")
        limpiarCajas()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ColorBarra,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(onClick = { agregar() }) {
                        Icon(painterResource(R.drawable.ic_add), contentDescription = "Agregar")
                    }
                    IconButton(onClick = { actualizar() }) {
                        Icon(painterResource(R.drawable.ic_save), contentDescription = "Guardar")
                    }
                    IconButton(onClick = { eliminar() }) {
                        Icon(painterResource(R.drawable.ic_delete), contentDescription = "Eliminar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TabRow(selectedTabIndex = pestana) {
                repos.forEachIndexed { i, r ->
                    Tab(selected = pestana == i, onClick = { pestana = i }, text = { Text(r.nombre) })
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { FirebaseAuth.getInstance().signOut() }) { Text("Cerrar sesión") }
                // Provoca un cierre inesperado prueba Crashlytics
                TextButton(onClick = {
                    FirebaseCrashlytics.getInstance().log("Prueba de Crashlytics desde el botón")
                    throw RuntimeException("Crash de prueba - Crashlytics")
                }) { Text("Probar Crashlytics") }
            }

            CampoTexto("Nombre", nombre, { nombre = it; campoConError = null }, error = campoConError == "Nombre")
            CampoTexto("Apellido", apellido, { apellido = it; campoConError = null }, error = campoConError == "Apellido")
            CampoTexto("Correo", correo, { correo = it; campoConError = null }, KeyboardType.Email, error = campoConError == "Correo")

            Text(
                text = "Lista de Personas",
                fontSize = 28.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(8.dp)
            )

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(personas, key = { it.uid }) { persona ->
                    val seleccionada = persona.uid == personaSeleccionada?.uid
                    Text(
                        persona.toString(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (seleccionada) Color(0x333B3E4B) else Color.Transparent)
                            .clickable { seleccionar(persona) }
                            .padding(12.dp)
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun CampoTexto(
    etiqueta: String,
    valor: String,
    alCambiar: (String) -> Unit,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    error: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = error,
        supportingText = if (error) {
            { Text("Obligatorio") }
        } else null,
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        modifier = Modifier.fillMaxWidth()
    )
}
