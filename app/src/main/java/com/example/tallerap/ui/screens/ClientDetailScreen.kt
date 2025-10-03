package com.example.tallerap.ui.screens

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
import com.example.tallerap.data.entities.VehiculoEntity
import com.example.tallerap.navigation.Screen
import com.example.tallerap.ui.dialogs.AddVehicleDialog
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.collect
import android.util.Log
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import kotlinx.coroutines.flow.collectLatest
import com.example.tallerap.data.entities.VehiculoConServiciosCount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailScreen(
    navController: NavController,
    clientId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    
    var cliente by remember { mutableStateOf<ClienteEntity?>(null) }
    var vehiculosConConteo by remember { mutableStateOf<List<VehiculoConServiciosCount>>(emptyList()) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showAddVehicleDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var vehiculoAEditar by remember { mutableStateOf<VehiculoEntity?>(null) }
    var vehiculoAEliminar by remember { mutableStateOf<VehiculoEntity?>(null) }
    var showEditVehicleDialog by remember { mutableStateOf(false) }
    var showDeleteVehicleDialog by remember { mutableStateOf(false) }
    var isDeletingClient by remember { mutableStateOf(false) }

    // Efecto para cargar los datos iniciales del cliente
    LaunchedEffect(clientId) {
        try {
            withContext(Dispatchers.IO) {
                database.clienteDao().getByIdFlow(clientId).collect { cli ->
                    if (cli != null) {
                        Log.d("ClientDetailScreen", "Cliente encontrado: $cli")
                        cliente = cli
                    } else {
                        if (!isDeletingClient) {
                            Log.e("ClientDetailScreen", "Cliente no encontrado para clientId=$clientId")
                            errorMessage = "No se encontró el cliente seleccionado."
                            showErrorDialog = true
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ClientDetailScreen", "Error al cargar datos del cliente", e)
            errorMessage = "Error al cargar datos del cliente: ${e.message}\nStackTrace: ${e.stackTraceToString()}"
            showErrorDialog = true
        }
    }

    // Efecto para observar cambios en los vehículos con conteo de servicios
    LaunchedEffect(clientId) {
        try {
            withContext(Dispatchers.IO) {
                database.vehiculoDao().getVehiculosConServiciosCountByClienteId(clientId).collectLatest { vehiculosList ->
                    vehiculosConConteo = vehiculosList
                }
            }
        } catch (e: Exception) {
            errorMessage = "Error al cargar vehículos con conteo: ${e.message}"
            showErrorDialog = true
        }
    }

    fun llamarCliente() {
        cliente?.let { cli ->
            try {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:${cli.telefono}")
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                errorMessage = "No se pudo realizar la llamada: ${e.message}"
                showErrorDialog = true
            }
        }
    }

    fun enviarEmail() {
        cliente?.let { cli ->
            try {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:${cli.correo}")
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                errorMessage = "No se pudo abrir el correo: ${e.message}"
                showErrorDialog = true
            }
        }
    }

    fun eliminarCliente() {
        scope.launch {
            try {
                isDeletingClient = true
                cliente?.let { cli ->
                    database.clienteDao().delete(cli)
                    navController.navigateUp()
                }
            } catch (e: Exception) {
                errorMessage = "Error al eliminar el cliente: ${e.message}"
                showErrorDialog = true
                isDeletingClient = false
            }
        }
    }

    // Función para formatear el nombre (primera letra de cada palabra en mayúscula)
    fun formatearNombre(nombre: String): String =
        nombre.lowercase().split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

    // Función para formatear el RUT chileno xx.xxx.xxx-x
    fun formatearRut(rut: String): String {
        val limpio = rut.replace(".", "").replace("-", "")
        if (limpio.length < 2) return rut
        val cuerpo = limpio.dropLast(1)
        val dv = limpio.takeLast(1)
        val cuerpoFormateado = cuerpo.reversed().chunked(3).joinToString(".").reversed()
        return "$cuerpoFormateado-$dv"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cliente?.nombre ?: "Detalles del Cliente", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar cliente", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar cliente", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddVehicleDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar vehículo")
                    Text("Agregar Vehículo", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Información del cliente
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Información del Cliente",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            if (cliente == null) {
                                Text(
                                    text = "No se pudo cargar la información del cliente.",
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                            cliente?.let { cli ->
                                        Text(
                                        text = "Nombre: ${cli.nombre}",
                                        style = MaterialTheme.typography.bodyMedium
                                        )
                                            Text(
                                        text = "Empresa: ${cli.nombreEmpresa}",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            Text(
                                        text = "RUT: ${cli.rut}",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        Text(
                                        text = "Teléfono: ${cli.telefono}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                        text = "Correo: ${cli.correo}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    Row {
                                        IconButton(onClick = { llamarCliente() }) {
                                            Icon(Icons.Default.Phone, contentDescription = "Llamar")
                                        }
                                        IconButton(onClick = { enviarEmail() }) {
                                            Icon(Icons.Default.Email, contentDescription = "Enviar correo")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Lista de vehículos
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Vehículos",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ) {
                                    Text("${vehiculosConConteo.size} vehículos")
                                }
                            }
                        }
                    }
                }

                items(vehiculosConConteo) { vehiculoConConteo ->
                    VehiculoCard(
                        vehiculo = vehiculoConConteo.vehiculo,
                        cantidadServicios = vehiculoConConteo.servicioCount,
                        onAgregarServicio = {
                            navController.navigate(Screen.AddService.createRoute(vehiculoConConteo.vehiculo.id))
                        },
                        onEditar = {
                            vehiculoAEditar = vehiculoConConteo.vehiculo
                            showEditVehicleDialog = true
                        },
                        onBorrar = {
                            vehiculoAEliminar = vehiculoConConteo.vehiculo
                            showDeleteVehicleDialog = true
                        },
                        onDetalle = {
                            navController.navigate(Screen.VehicleDetail.createRoute(vehiculoConConteo.vehiculo.id))
                        }
                    )
                }
            }
        }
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

    if (showAddVehicleDialog) {
        AddVehicleDialog(
            onDismiss = { showAddVehicleDialog = false },
            onAdd = { marca, modelo, patente, anioStr ->
                scope.launch {
                    try {
                        Log.d("ClientDetailScreen", "Intentando agregar vehículo: marca=$marca, modelo=$modelo, patente=$patente, año=$anioStr, clienteId=$clientId")
                        
                        val nuevoVehiculo = VehiculoEntity(
                            marca = marca.uppercase(),
                            modelo = modelo.uppercase(),
                            patente = patente.uppercase(),
                            clienteId = clientId,
                            anio = anioStr
                        )
                        
                        Log.d("ClientDetailScreen", "Objeto VehiculoEntity creado: $nuevoVehiculo")
                        
                        database.vehiculoDao().insert(nuevoVehiculo)
                        Log.d("ClientDetailScreen", "Vehículo insertado exitosamente en la base de datos")
                        
                        showAddVehicleDialog = false
                    } catch (e: Exception) {
                        Log.e("ClientDetailScreen", "Error al agregar vehículo", e)
                        errorMessage = "Error al agregar el vehículo: ${e.message}"
                        showErrorDialog = true
                    }
                }
            }
        )
    }

    if (showEditVehicleDialog && vehiculoAEditar != null) {
        var marca by remember { mutableStateOf(vehiculoAEditar!!.marca) }
        var modelo by remember { mutableStateOf(vehiculoAEditar!!.modelo) }
        var patente by remember { mutableStateOf(vehiculoAEditar!!.patente) }
        var anio by remember { mutableStateOf(vehiculoAEditar!!.anio) }
        AlertDialog(
            onDismissRequest = { showEditVehicleDialog = false },
            title = { Text("Editar Vehículo") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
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
                        value = patente,
                        onValueChange = { patente = it },
                        label = { Text("Patente") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = anio,
                        onValueChange = { anio = it },
                        label = { Text("Año") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            try {
                                vehiculoAEditar?.let { vehiculo ->
                                    val vehiculoActualizado = vehiculo.copy(
                                        marca = marca.uppercase(),
                                        modelo = modelo.uppercase(),
                                        patente = patente.uppercase(),
                                        anio = anio
                                    )
                                    database.vehiculoDao().update(vehiculoActualizado)
                                    showEditVehicleDialog = false
                                    vehiculoAEditar = null
                                }
                            } catch (e: Exception) {
                                errorMessage = "Error al actualizar el vehículo: ${e.message}"
                                showErrorDialog = true
                            }
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditVehicleDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showDeleteVehicleDialog && vehiculoAEliminar != null) {
        AlertDialog(
            onDismissRequest = { showDeleteVehicleDialog = false },
            title = { Text("Eliminar Vehículo") },
            text = { Text("¿Estás seguro de que deseas eliminar este vehículo?") },
            confirmButton = {
                TextButton(
                    onClick = {
                    scope.launch {
                        try {
                            database.vehiculoDao().delete(vehiculoAEliminar!!)
                            showDeleteVehicleDialog = false
                            vehiculoAEliminar = null
                        } catch (e: Exception) {
                            errorMessage = "Error al eliminar el vehículo: ${e.message}"
                            showErrorDialog = true
                        }
                    }
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteVehicleDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showEditDialog && cliente != null) {
        var nombre by remember { mutableStateOf(cliente!!.nombre) }
        var correo by remember { mutableStateOf(cliente!!.correo) }
        var telefono by remember { 
            mutableStateOf(
                if (cliente!!.telefono.startsWith("+56")) cliente!!.telefono.substring(3) else cliente!!.telefono
            )
        }
        var nombreEmpresa by remember { mutableStateOf(cliente!!.nombreEmpresa) }
        var rut by remember { mutableStateOf(cliente!!.rut) }

        fun formatearTelefono(numero: String): String {
            return numero.replace(Regex("[^0-9]"), "")
        }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Editar Cliente") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        label = { Text("Correo") },
                        modifier = Modifier.fillMaxWidth()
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
                            label = { Text("Teléfono") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )
                    }
                    OutlinedTextField(
                        value = nombreEmpresa,
                        onValueChange = { nombreEmpresa = it },
                        label = { Text("Nombre de Empresa") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rut,
                        onValueChange = { rut = it },
                        label = { Text("RUT") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            try {
                                cliente?.let { cli ->
                                    val clienteActualizado = cli.copy(
                                        nombre = nombre,
                                        correo = correo,
                                        telefono = "+56$telefono",
                                        nombreEmpresa = nombreEmpresa,
                                        rut = rut
                                    )
                                    database.clienteDao().update(clienteActualizado)
                                    showEditDialog = false
                                }
                            } catch (e: Exception) {
                                errorMessage = "Error al actualizar el cliente: ${e.message}"
                                showErrorDialog = true
                            }
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Cliente") },
            text = { Text("¿Estás seguro de que deseas eliminar este cliente? Esta acción también eliminará todos sus vehículos y servicios asociados.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        eliminarCliente()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
} 