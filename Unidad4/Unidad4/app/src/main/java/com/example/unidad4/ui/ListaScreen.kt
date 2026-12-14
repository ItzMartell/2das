package com.example.unidad4.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.unidad4.data.Contacto

private val Verde = Color(0xFF2E7D32)
private val VerdeFondo = Color(0xFFE3F5E6)
private val Rojo = Color(0xFFC62828)
private val RojoFondo = Color(0xFFFFEBEE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(
    vm: ContactosViewModel,
    onNuevo: () -> Unit,
    onAbrir: (Contacto) -> Unit,
    onCerrarSesion: () -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm.mensaje) {
        vm.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensaje = null
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Contactos (Firestore)") },
                actions = {
                    AssistChip(onClick = {}, label = { Text("Auth OK") })
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevo, shape = CircleShape) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar contacto")
            }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = vm.busqueda,
                    onValueChange = { vm.busqueda = it },
                    placeholder = { Text("Buscar por nombre o empresa...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                BannerRealtime(vm.conteoRealtime)
                Spacer(Modifier.height(8.dp))

                val lista = vm.filtrados
                if (lista.isEmpty()) {
                    Text(
                        if (vm.busqueda.isBlank()) "Aún no hay registros. Toca + para agregar uno."
                        else "No hay resultados para la búsqueda.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 24.dp).align(Alignment.CenterHorizontally)
                    )
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(lista, key = { it.id }) { contacto ->
                        TarjetaContacto(contacto, onClick = { onAbrir(contacto) })
                    }
                }
            }

            // Botón de Crashlytics
            OutlinedButton(
                onClick = { throw RuntimeException("Test Crash (Unidad 4 Firebase)") },
                border = BorderStroke(1.dp, Rojo),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = RojoFondo,
                    contentColor = Rojo
                ),
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
            ) {
                Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Test Crashlytics")
            }
        }
    }
}

@Composable
private fun BannerRealtime(conteo: Int?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .background(VerdeFondo, RoundedCornerShape(8.dp))
            .border(1.dp, Verde, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Box(Modifier.size(8.dp).background(Verde, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(
            if (conteo != null) "Realtime DB: $conteo registros activos en vivo"
            else "Realtime DB: conectando...",
            color = Verde,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun Iniciales(texto: String, tamano: Int = 44) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(tamano.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
    ) {
        Text(
            texto,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = if (tamano > 60) MaterialTheme.typography.headlineSmall
            else MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
private fun TarjetaContacto(contacto: Contacto, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
            Iniciales(contacto.iniciales)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(contacto.nombreCompleto, style = MaterialTheme.typography.titleMedium)
                if (contacto.empresa.isNotBlank()) {
                    Text(
                        contacto.empresa,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(contacto.telefono, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
