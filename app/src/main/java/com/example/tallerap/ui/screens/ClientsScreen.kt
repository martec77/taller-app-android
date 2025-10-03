package com.example.tallerap.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.ClienteEntity
import com.example.tallerap.navigation.Screen
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import com.example.tallerap.ui.normalizarAcentos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    var clientes by remember { mutableStateOf<List<ClienteEntity>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var vehiculos by remember { mutableStateOf<List<com.example.tallerap.data.entities.VehiculoEntity>>(emptyList()) }
    var showEditDialog by remember { mutableStateOf<ClienteEntity?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf<ClienteEntity?>(null) }

    // Efecto para cargar vehículos de forma global y reactiva
    LaunchedEffect(Unit) {
        try {
            Log.d("ClientsScreen", "Iniciando carga de vehículos")
            database.vehiculoDao().getAll().collectLatest { vehs ->
                Log.d("ClientsScreen", "Vehículos cargados: ${vehs.size}")
                vehiculos = vehs
            }
        } catch (e: Exception) {
            Log.e("ClientsScreen", "Error en LaunchedEffect vehículos: ${e.message}", e)
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                Log.w("ClientsScreen", "Error al cargar vehículos globalmente: ${e.message}")
            }
        }
    }

    // Efecto para cargar clientes según búsqueda con manejo de acentos
    LaunchedEffect(searchQuery) {
        try {
            Log.d("ClientsScreen", "Iniciando carga de clientes con query: $searchQuery")
            if (searchQuery.isEmpty()) {
                database.clienteDao().getAll().collectLatest { lista ->
                    Log.d("ClientsScreen", "Clientes cargados: ${lista.size}")
                    clientes = lista
                }
            } else {
                // Primero intentar búsqueda normal
                database.clienteDao().searchClientes(searchQuery).collectLatest { resultados ->
                    Log.d("ClientsScreen", "Resultados de búsqueda normal: ${resultados.size}")
                    if (resultados.isNotEmpty()) {
                        clientes = resultados
                    } else {
                        // Si no hay resultados, intentar búsqueda por patente
                        database.clienteDao().searchClientesPorPatente(searchQuery).collectLatest { porPatente ->
                            Log.d("ClientsScreen", "Resultados por patente: ${porPatente.size}")
                            if (porPatente.isNotEmpty()) {
                                clientes = porPatente
                            } else {
                                // Si no hay resultados por patente, hacer búsqueda sin acentos
                                database.clienteDao().getAllForAccentSearch().collectLatest { todosClientes ->
                                    Log.d("ClientsScreen", "Realizando búsqueda sin acentos en ${todosClientes.size} clientes")
                                    val queryNormalizada = normalizarAcentos(searchQuery)
                                    val resultadosSinAcentos = todosClientes.filter { cliente ->
                                        normalizarAcentos(cliente.nombre).contains(queryNormalizada) ||
                                        normalizarAcentos(cliente.nombreEmpresa).contains(queryNormalizada) ||
                                        normalizarAcentos(cliente.rut).contains(queryNormalizada)
                                    }
                                    Log.d("ClientsScreen", "Resultados de búsqueda sin acentos: ${resultadosSinAcentos.size}")
                                    clientes = resultadosSinAcentos
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ClientsScreen", "Error en LaunchedEffect clientes: ${e.message}", e)
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                if (clientes.isEmpty() && vehiculos.isEmpty()) {
                    errorMessage = "Error al cargar clientes o vehículos: ${e.message}"
                    showErrorDialog = true
                } else {
                    Log.w("ClientsScreen", "Error menor al cargar datos: ${e.message}")
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Clientes") },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Buscar cliente...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                    singleLine = true
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar cliente")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(clientes) { cliente ->
                    val cantidadVehiculos = vehiculos.count { it.clienteId == cliente.id }
                    ClienteCard(
                        cliente = cliente,
                        cantidadVehiculos = cantidadVehiculos,
                        onDetalle = { navController.navigate(Screen.ClientDetail.createRoute(cliente.id)) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddClienteDialog(
            onDismiss = { 
                Log.d("ClientsScreen", "Diálogo de agregar cliente cerrado")
                showAddDialog = false 
            },
            onAdd = { nombre, correo, telefono, nombreEmpresa, rut ->
                Log.d("ClientsScreen", "Intentando agregar cliente: $nombre")
                scope.launch {
                    try {
                        if (nombre.isBlank()) {
                            Log.w("ClientsScreen", "Intento de agregar cliente sin nombre")
                            errorMessage = "El campo nombre es obligatorio."
                            showErrorDialog = true
                            return@launch
                        }
                        val cliente = ClienteEntity(
                            nombre = nombre,
                            correo = correo,
                            telefono = telefono,
                            nombreEmpresa = nombreEmpresa,
                            rut = rut,
                            fechaRegistro = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        )
                        Log.d("ClientsScreen", "Insertando cliente en la base de datos")
                        database.clienteDao().insert(cliente)
                        Log.d("ClientsScreen", "Cliente insertado exitosamente")
                        showAddDialog = false
                    } catch (e: Exception) {
                        Log.e("ClientsScreen", "Error al agregar cliente: ${e.message}", e)
                        if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                            errorMessage = "Error al agregar cliente: ${e.message}"
                            showErrorDialog = true
                        }
                    }
                }
            }
        )
    }

    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            title = { Text("Error") },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) {
                    Text("Aceptar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClienteCard(
    cliente: ClienteEntity,
    cantidadVehiculos: Int,
    onDetalle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetalle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = com.example.tallerap.ui.formatearNombre(cliente.nombre),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = cliente.nombreEmpresa.uppercase(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = com.example.tallerap.ui.formatearRut(cliente.rut),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (cantidadVehiculos > 0) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ) {
                        Text("+${cantidadVehiculos} vehículos")
                    }
                } else {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ) {
                        Text("Sin vehículos")
                    }
                }
            }
        }
    }
} 