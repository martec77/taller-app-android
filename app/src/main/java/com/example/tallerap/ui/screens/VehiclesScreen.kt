@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.tallerap.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.VehiculoEntity
import com.example.tallerap.navigation.Screen
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import android.widget.Toast
import com.example.tallerap.ui.normalizarAcentos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiclesScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    
    var vehiculos by remember { mutableStateOf<List<VehiculoEntity>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var showEditDialog by remember { mutableStateOf<VehiculoEntity?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf<VehiculoEntity?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Cargar vehículos con búsqueda mejorada
    LaunchedEffect(searchQuery) {
        try {
            Log.d("VehiclesScreen", "Iniciando carga de vehículos con query: $searchQuery")
            if (searchQuery.isEmpty()) {
                database.vehiculoDao().getAll().collect { lista ->
                    Log.d("VehiclesScreen", "Vehículos cargados (collect): ${lista.size}")
                    vehiculos = lista
                }
            } else {
                // Primero intentar búsqueda normal por patente
                database.vehiculoDao().searchVehiculos(searchQuery).collect { lista ->
                    Log.d("VehiclesScreen", "Vehículos encontrados en búsqueda normal: ${lista.size}")
                    if (lista.isNotEmpty()) {
                        vehiculos = lista
                    } else {
                        // Si no hay resultados, hacer búsqueda sin acentos en marca y modelo
                        database.vehiculoDao().getAllForAccentSearch().collect { todosVehiculos ->
                            Log.d("VehiclesScreen", "Realizando búsqueda sin acentos en ${todosVehiculos.size} vehículos")
                            val queryNormalizada = normalizarAcentos(searchQuery)
                            val resultadosSinAcentos = todosVehiculos.filter { vehiculo ->
                                normalizarAcentos(vehiculo.patente).contains(queryNormalizada) ||
                                normalizarAcentos(vehiculo.marca).contains(queryNormalizada) ||
                                normalizarAcentos(vehiculo.modelo).contains(queryNormalizada)
                            }
                            Log.d("VehiclesScreen", "Resultados de búsqueda sin acentos: ${resultadosSinAcentos.size}")
                            vehiculos = resultadosSinAcentos
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("VehiclesScreen", "Error en LaunchedEffect vehículos: ${e.message}", e)
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                errorMessage = "Error al cargar vehículos: ${e.message}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vehículos") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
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
        ) {
            // Barra de búsqueda
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar vehículo...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            // Lista de vehículos
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(vehiculos) { vehiculo ->
                    var cantidadServicios by remember { mutableStateOf(0) }
                    LaunchedEffect(vehiculo.id) {
                        try {
                            database.servicioDao().getAllByVehiculo(vehiculo.id).collect { serviciosList ->
                                cantidadServicios = serviciosList.size
                            }
                        } catch (e: Exception) {
                            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) == true) {
                                // Ignorar el error de coroutine scope left the composition
                                return@LaunchedEffect
                            }
                            errorMessage = "Error al cargar servicios: ${e.message}"
                        }
                    }
                    VehiculoCard(
                        vehiculo = vehiculo,
                        cantidadServicios = cantidadServicios,
                        onAgregarServicio = {
                            navController.navigate(Screen.AddService.createRoute(vehiculo.id))
                        },
                        onEditar = { showEditDialog = vehiculo },
                        onBorrar = { showDeleteConfirmation = vehiculo },
                        onDetalle = { navController.navigate(Screen.VehicleDetail.createRoute(vehiculo.id)) }
                    )
                }
            }
        }

        // Diálogo de editar vehículo
        showEditDialog?.let { vehiculo ->
            EditVehiculoDialog(
                vehiculo = vehiculo,
                onDismiss = { 
                    Log.d("VehiclesScreen", "Diálogo de editar vehículo cerrado")
                    showEditDialog = null 
                },
                onSave = { patente, marca, modelo, anio, clienteId ->
                    Log.d("VehiclesScreen", "Intentando actualizar vehículo: $patente")
                    scope.launch {
                        try {
                            val vehiculoActualizado = vehiculo.copy(
                                patente = patente,
                                marca = marca,
                                modelo = modelo,
                                anio = anio,
                                clienteId = clienteId
                            )
                            Log.d("VehiclesScreen", "Actualizando vehículo en la base de datos")
                            database.vehiculoDao().update(vehiculoActualizado)
                            Log.d("VehiclesScreen", "Vehículo actualizado exitosamente")
                            showEditDialog = null
                        } catch (e: Exception) {
                            Log.e("VehiclesScreen", "Error al actualizar vehículo: ${e.message}", e)
                            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                                errorMessage = "Error al actualizar vehículo: ${e.message}"
                            }
                        }
                    }
                }
            )
        }

        // Diálogo de confirmación de eliminación
        showDeleteConfirmation?.let { vehiculo ->
            AlertDialog(
                onDismissRequest = { 
                    Log.d("VehiclesScreen", "Diálogo de confirmación de eliminación cerrado")
                    showDeleteConfirmation = null 
                },
                title = { Text("Eliminar Vehículo") },
                text = { Text("¿Está seguro de eliminar este vehículo?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            Log.d("VehiclesScreen", "Intentando eliminar vehículo: ${vehiculo.patente}")
                            scope.launch {
                                try {
                                    Log.d("VehiclesScreen", "Eliminando vehículo de la base de datos")
                                    database.vehiculoDao().delete(vehiculo)
                                    Log.d("VehiclesScreen", "Vehículo eliminado exitosamente")
                                    showDeleteConfirmation = null
                                } catch (e: Exception) {
                                    Log.e("VehiclesScreen", "Error al eliminar vehículo: ${e.message}", e)
                                    if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                                        errorMessage = "Error al eliminar vehículo: ${e.message}"
                                    }
                                }
                            }
                        }
                    ) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmation = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Mostrar mensaje de error si existe
        errorMessage?.let { mensaje ->
            AlertDialog(
                onDismissRequest = { errorMessage = null },
                title = { Text("Error") },
                text = { Text(mensaje) },
                confirmButton = {
                    TextButton(onClick = { errorMessage = null }) {
                        Text("Aceptar")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditVehiculoDialog(
    vehiculo: VehiculoEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var patente by remember { mutableStateOf(vehiculo.patente) }
    var marca by remember { mutableStateOf(vehiculo.marca) }
    var modelo by remember { mutableStateOf(vehiculo.modelo) }
    var anio by remember { mutableStateOf(vehiculo.anio) }
    var clienteId by remember { mutableStateOf(vehiculo.clienteId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Vehículo") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = patente,
                    onValueChange = { patente = it },
                    label = { Text("Patente") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = marca,
                    onValueChange = { marca = it },
                    label = { Text("Marca") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = modelo,
                    onValueChange = { modelo = it },
                    label = { Text("Modelo") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = anio,
                    onValueChange = { anio = it },
                    label = { Text("Año") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = clienteId,
                    onValueChange = { clienteId = it },
                    label = { Text("ID del Cliente") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        patente,
                        marca,
                        modelo,
                        anio,
                        clienteId
                    )
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun VehiculoCard(
    vehiculo: VehiculoEntity,
    cantidadServicios: Int,
    onAgregarServicio: () -> Unit,
    onEditar: () -> Unit,
    onBorrar: () -> Unit,
    onDetalle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetalle() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${vehiculo.marca} ${vehiculo.modelo}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Patente: ${vehiculo.patente}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (cantidadServicios > 0) {
                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                        Text("Con servicios", color = MaterialTheme.colorScheme.onPrimary)
                    }
                } else {
                    Button(
                        onClick = onAgregarServicio,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Agregar servicio")
                    }
                }
                IconButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar vehículo", tint = Color.Blue)
                }
                IconButton(onClick = onBorrar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar vehículo", tint = Color.Red)
                }
            }
        }
    }
} 