package com.example.tallerap.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.ClienteEntity
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClientScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var nombreEmpresa by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    fun formatearTelefono(numero: String): String {
        return numero.replace(Regex("[^0-9]"), "")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Cliente") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (nombre.isBlank()) {
                                showError = true
                                errorMessage = "El nombre es obligatorio"
                                return@IconButton
                            }
                            if (telefono.isBlank()) {
                                showError = true
                                errorMessage = "El teléfono es obligatorio"
                                return@IconButton
                            }
                            scope.launch {
                                val cliente = ClienteEntity(
                                    nombre = nombre,
                                    correo = correo,
                                    telefono = "+56${formatearTelefono(telefono)}",
                                    nombreEmpresa = nombreEmpresa,
                                    rut = rut,
                                    fechaRegistro = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                                )
                                database.clienteDao().insert(cliente)
                                navController.navigateUp()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Guardar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre *") },
                modifier = Modifier.fillMaxWidth(),
                isError = showError && nombre.isBlank()
            )

            OutlinedTextField(
                value = rut,
                onValueChange = { rut = it },
                label = { Text("RUT") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = "+56",
                    onValueChange = { },
                    modifier = Modifier.width(60.dp),
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { 
                        if (it.length <= 9) {
                            telefono = formatearTelefono(it)
                        }
                    },
                    label = { Text("Teléfono *") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = showError && telefono.isBlank()
                )
            }

            OutlinedTextField(
                value = nombreEmpresa,
                onValueChange = { nombreEmpresa = it },
                label = { Text("Nombre de Empresa") },
                modifier = Modifier.fillMaxWidth()
            )

            if (showError) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
 