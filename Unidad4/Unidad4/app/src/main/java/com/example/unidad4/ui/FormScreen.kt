package com.example.unidad4.ui

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.unidad4.data.Contacto

/** Una clave del documento con su ícono representativo. */
private data class Campo(
    val etiqueta: String,
    val icono: ImageVector,
    val teclado: KeyboardType,
    val leer: (Contacto) -> String,
    val escribir: (Contacto, String) -> Contacto
)

private val CAMPOS = listOf(
    Campo("Nombre", Icons.Filled.Person, KeyboardType.Text, { it.nombre }, { c, v -> c.copy(nombre = v) }),
    Campo("Apellido", Icons.Filled.Badge, KeyboardType.Text, { it.apellido }, { c, v -> c.copy(apellido = v) }),
    Campo("Teléfono", Icons.Filled.Phone, KeyboardType.Phone, { it.telefono }, { c, v -> c.copy(telefono = v) }),
    Campo("Correo electrónico", Icons.Filled.Email, KeyboardType.Email, { it.correo }, { c, v -> c.copy(correo = v) }),
    Campo("Empresa", Icons.Filled.Business, KeyboardType.Text, { it.empresa }, { c, v -> c.copy(empresa = v) }),
    Campo("Estado", Icons.Filled.Map, KeyboardType.Text, { it.estado }, { c, v -> c.copy(estado = v) }),
    Campo("Ciudad", Icons.Filled.LocationCity, KeyboardType.Text, { it.ciudad }, { c, v -> c.copy(ciudad = v) }),
    Campo("Dirección", Icons.Filled.Home, KeyboardType.Text, { it.direccion }, { c, v -> c.copy(direccion = v) }),
    Campo("Código postal", Icons.Filled.MarkunreadMailbox, KeyboardType.Number, { it.codigoPostal }, { c, v -> c.copy(codigoPostal = v) })
)

private fun validar(c: Contacto): String? = when {
    c.nombre.isBlank() -> "El nombre es obligatorio"
    c.apellido.isBlank() -> "El apellido es obligatorio"
    c.telefono.isBlank() -> "El teléfono es obligatorio"
    c.correo.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(c.correo.trim()).matches() ->
        "El correo no es válido"
    else -> null
}

/**
 * Sirve para:
 *  - Alta de registro (contactoInicial = null)          -> Figura 2
 *  - Consulta / edición de un registro existente        -> Figura 3
 *  - Eliminación con diálogo de confirmación            -> Figura 4
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    vm: ContactosViewModel,
    contactoInicial: Contacto?,
    onVolver: () -> Unit
) {
    val esNuevo = contactoInicial == null
    var editando by rememberSaveable { mutableStateOf(esNuevo) }
    var borrador by remember(contactoInicial) { mutableStateOf(contactoInicial ?: Contacto()) }
    var errorTexto by remember { mutableStateOf<String?>(null) }
    var confirmarBorrado by remember { mutableStateOf(false) }

    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(vm.mensaje) {
        vm.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensaje = null
        }
    }

    fun guardar() {
        errorTexto = validar(borrador)
        if (errorTexto == null) {
            vm.guardar(borrador) { if (esNuevo) onVolver() else editando = false }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        when {
                            esNuevo -> "Nuevo contacto"
                            editando -> "Editar contacto"
                            else -> "Detalle de contacto"
                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (editando && !esNuevo) {
                            editando = false
                            borrador = contactoInicial!!
                            errorTexto = null
                        } else {
                            onVolver()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (editando) {
                        IconButton(onClick = { guardar() }, enabled = !vm.guardando) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "Guardar",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        IconButton(onClick = { editando = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { confirmarBorrado = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar",
                                tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (vm.guardando) LinearProgressIndicator(Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))

            // Encabezado con avatar
            if (esNuevo) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(88.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                ) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    )
                }
            } else {
                Iniciales(borrador.iniciales.ifEmpty { "?" }, tamano = 88)
                Spacer(Modifier.height(8.dp))
                Text(borrador.nombreCompleto, style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(16.dp))

            errorTexto?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }

            CAMPOS.forEach { campo ->
                if (editando) {
                    OutlinedTextField(
                        value = campo.leer(borrador),
                        onValueChange = { borrador = campo.escribir(borrador, it) },
                        label = { Text(campo.etiqueta) },
                        leadingIcon = {
                            Icon(campo.icono, contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = campo.teclado),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                } else {
                    CampoSoloLectura(campo.icono, campo.etiqueta, campo.leer(borrador))
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (confirmarBorrado && contactoInicial != null) {
        DialogoEliminar(
            nombre = contactoInicial.nombreCompleto,
            onCancelar = { confirmarBorrado = false },
            onConfirmar = {
                confirmarBorrado = false
                vm.eliminar(contactoInicial.id) { onVolver() }
            }
        )
    }
}

@Composable
private fun CampoSoloLectura(icono: ImageVector, etiqueta: String, valor: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color.White, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text(
                valor.ifBlank { "—" },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun DialogoEliminar(nombre: String, onCancelar: () -> Unit, onConfirmar: () -> Unit) {
    val rojo = Color(0xFFC62828)
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(48.dp).background(Color(0xFFFFEBEE), CircleShape)
            ) {
                Icon(Icons.Filled.PriorityHigh, contentDescription = null, tint = rojo)
            }
        },
        title = { Text("Eliminar registro") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("¿Deseas eliminar a $nombre de Cloud Firestore?", textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Esta acción actualizará Realtime DB.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = rojo)
            ) { Text("Eliminar") }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
