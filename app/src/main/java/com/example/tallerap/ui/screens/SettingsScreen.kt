package com.example.tallerap.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.tallerap.data.entities.TallerConfigEntity
import kotlinx.coroutines.launch
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import com.example.tallerap.data.entities.ClienteEntity
import com.example.tallerap.data.entities.VehiculoEntity
import com.example.tallerap.data.entities.ServicioEntity
import com.example.tallerap.model.TipoServicio
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.first
import kotlin.random.Random
import com.example.tallerap.data.entities.TecnicoEntity
import android.util.Log
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    
    var nombreTaller by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var paginaWeb by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var horarioAtencion by remember { mutableStateOf("") }
    var carpetaAutoguardado by remember { mutableStateOf("") }
    var showSaveConfirmation by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Efecto para cargar configuración
    LaunchedEffect(Unit) {
        try {
            database.tallerConfigDao().getConfig().collect { config ->
                config?.let {
                    nombreTaller = it.nombreTaller ?: ""
                    direccion = it.direccion ?: ""
                    telefono = it.telefono ?: ""
                    paginaWeb = it.paginaWeb ?: ""
                    email = it.email ?: ""
                    horarioAtencion = it.horarioAtencion ?: ""
                    carpetaAutoguardado = it.carpetaAutoguardado ?: ""
                }
            }
        } catch (e: Exception) {
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                errorMessage = "Error al cargar configuración: ${e.message}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración del Taller", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                val config = TallerConfigEntity(
                                    nombreTaller = nombreTaller,
                                    direccion = direccion,
                                    telefono = telefono,
                                    paginaWeb = paginaWeb,
                                    email = email,
                                    horarioAtencion = horarioAtencion,
                                    carpetaAutoguardado = carpetaAutoguardado
                                )
                                database.tallerConfigDao().insert(config)
                                showSaveConfirmation = true
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Guardar", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Información del Taller",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    
                    OutlinedTextField(
                        value = nombreTaller,
                        onValueChange = { nombreTaller = it },
                        label = { Text("Nombre del Taller") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Build, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = direccion,
                        onValueChange = { direccion = it },
                        label = { Text("Dirección") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        label = { Text("Teléfono") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Contacto Online",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )

                    OutlinedTextField(
                        value = paginaWeb,
                        onValueChange = { paginaWeb = it },
                        label = { Text("Página Web") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correo Electrónico") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Horarios",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )

                    OutlinedTextField(
                        value = horarioAtencion,
                        onValueChange = { horarioAtencion = it },
                        label = { Text("Horario de Atención") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) }
                    )
                }
            }

            // Botón para cargar datos de prueba
            var showClaveDialog by remember { mutableStateOf(false) }
            var claveIngresada by remember { mutableStateOf("") }
            var showErrorClave by remember { mutableStateOf(false) }

            Button(
                onClick = { showClaveDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cargar Datos de Prueba")
            }

            if (showClaveDialog) {
                AlertDialog(
                    onDismissRequest = { 
                        showClaveDialog = false
                        claveIngresada = ""
                    },
                    title = { Text("Ingrese Clave de Acceso") },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = claveIngresada,
                                onValueChange = { claveIngresada = it },
                                label = { Text("Clave") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            if (showErrorClave) {
                                Text(
                                    "Clave incorrecta",
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                if (claveIngresada == "1404") {
                                    
                                    showClaveDialog = false
                                    showErrorClave = false
                                    scope.launch {
                                        loadSampleData(database)
                                    }
                                } else {
                                    showErrorClave = true
                                }
                            }
                        ) {
                            Text("Aceptar")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { 
                                showClaveDialog = false
                                claveIngresada = ""
                                showErrorClave = false
                            }
                        ) {
                            Text("Cancelar")
                        }
                    }
                )
            }
        }

        if (showSaveConfirmation) {
            AlertDialog(
                onDismissRequest = { showSaveConfirmation = false },
                title = { Text("Configuración Guardada") },
                text = { Text("Los cambios han sido guardados exitosamente.") },
                confirmButton = {
                    TextButton(onClick = { showSaveConfirmation = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }

        errorMessage?.let { mensaje ->
            AlertDialog(
                onDismissRequest = { errorMessage = null },
                title = { Text("Mensaje") },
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

suspend fun loadSampleData(database: AppDatabase) {
    try {
        Log.d("SettingsScreen", "Iniciando carga de datos de prueba")
        val clienteDao = database.clienteDao()
        val vehiculoDao = database.vehiculoDao()
        val servicioDao = database.servicioDao()
        val tecnicoDao = database.tecnicoDao()

        // Verificar clave de acceso
        val claveAcceso = "1404"
        Log.d("SettingsScreen", "Verificando clave de acceso: $claveAcceso")

        // Asegurarse de que haya al menos un técnico
        var tecnicos = tecnicoDao.getAll().first()
        Log.d("SettingsScreen", "Técnicos existentes: ${tecnicos.size}")

        if (tecnicos.isEmpty()) {
            Log.d("SettingsScreen", "Creando técnico por defecto")
            val defaultTecnico = TecnicoEntity(id = UUID.randomUUID().toString(), nombre = "Técnico Default")
            tecnicoDao.insert(defaultTecnico)
            tecnicos = listOf(defaultTecnico)
        }
        val tecnicoId = tecnicos.first().id

        val nombres = listOf("Juan", "María", "Pedro", "Ana", "Luis", "Laura", "Carlos", "Sofía", "Miguel", "Elena")
        val apellidos = listOf("Pérez", "Gómez", "Rodríguez", "López", "Martínez", "González", "Fernández", "Díaz", "Ruiz", "Torres")
        val marcas = listOf("Toyota", "Ford", "Chevrolet", "Kia", "Hyundai", "Nissan", "Volkswagen", "BMW", "Audi", "Mercedes-Benz")
        val modelos = listOf("Corolla", "Focus", "Cruze", "Sportage", "Tucson", "Sentra", "Golf", "X5", "A4", "C-Class")
        val tiposServicio = TipoServicio.values()

        Log.d("SettingsScreen", "Generando datos de prueba estándar")
        // Reduzco la cantidad de clientes/vehiculos para enfocarme en la distribución de servicios
        for (i in 1..10) {
            val clienteId = UUID.randomUUID().toString()
            val nombreCliente = "${nombres.random()} ${apellidos.random()}"
            val rutCliente = "${(10_000_000..20_000_000).random()}-${(0..9).random()}"
            val telefonoCliente = "+569${(10000000..99999999).random()}"
            val correoCliente = "${nombreCliente.replace(" ", ".").lowercase()}@email.com"

            val cliente = ClienteEntity(
                id = clienteId,
                nombre = nombreCliente,
                rut = rutCliente,
                telefono = telefonoCliente,
                correo = correoCliente,
                // Generar fecha de registro en los últimos 18 meses
                fechaRegistro = LocalDate.now().minusDays(Random.nextLong(0, 18 * 30L)).format(DateTimeFormatter.ISO_DATE)
            )
            clienteDao.insert(cliente)
            Log.d("SettingsScreen", "Cliente de prueba estándar creado: $nombreCliente")

            val vehiculoId = UUID.randomUUID().toString()
            val marcaVehiculo = marcas.random()
            val modeloVehiculo = modelos.random()
            // Patente más variada
            val patenteVehiculo = "${('A'..'Z').random()}${('A'..'Z').random()}${("0123456789").random()}${("0123456789").random()}.${('A'..'Z').random()}${("0123456789").random()}"
            val anioVehiculo = (2010..2023).random().toString() // Rango de años más amplio

            val vehiculo = VehiculoEntity(
                id = vehiculoId,
                clienteId = clienteId,
                patente = patenteVehiculo,
                marca = marcaVehiculo,
                modelo = modeloVehiculo,
                anio = anioVehiculo
            )
            vehiculoDao.insert(vehiculo)
            Log.d("SettingsScreen", "Vehículo de prueba estándar creado: $marcaVehiculo $modeloVehiculo (${patenteVehiculo})")

            var kilometrajeBase = (50000..200000).random()
            val numberOfServices = Random.nextInt(1, 6) // Número aleatorio de servicios por vehículo (entre 1 y 5)

            // Generar servicios distribuidos aleatoriamente en los últimos 12 meses
            for (k in 1..numberOfServices) {
                 val servicioId = UUID.randomUUID().toString()
                 val tipoServicioAleatorio = tiposServicio.random()
                 // Generar fecha de servicio aleatoria dentro de los últimos 12 meses
                 val fechaServicioAleatorio = LocalDate.now().minusDays(Random.nextLong(0, 365)).format(DateTimeFormatter.ISO_DATE)
                 val kilometrajeServicioAleatorio = kilometrajeBase + (k * Random.nextInt(1000, 15000)) // Kilometraje incremental y aleatorio
                 val costoServicioAleatorio = (10000..150000).random().toDouble() // Rango de costo más amplio
                 val observacionesServicioAleatorio = if (Random.nextBoolean()) "Observaciones genéricas para ${tipoServicioAleatorio.name}." else ""

                 val detallesServicioAleatorio = JSONObject().apply {
                     put("servicio_aleatorio_general", true)
                     put("tipo_generado", tipoServicioAleatorio.name)
                     if (tipoServicioAleatorio == TipoServicio.ACEITE) {
                         put("tipoAceite", listOf("10W-40", "5W-30", "20W-50").random())
                         put("marcaAceite", listOf("Mobil", "Castrol", "Shell", "Total").random())
                     }
                 }.toString()

                 val servicioAleatorio = ServicioEntity(
                     id = servicioId,
                     vehiculoId = vehiculoId,
                     tipo = tipoServicioAleatorio.name,
                     fecha = fechaServicioAleatorio,
                     fechaDate = LocalDate.parse(fechaServicioAleatorio),
                     kilometraje = kilometrajeServicioAleatorio.toString(),
                     proximoCambio = if (tipoServicioAleatorio == TipoServicio.ACEITE) (kilometrajeServicioAleatorio + 10000).toString() else "0",
                     detalles = detallesServicioAleatorio,
                     observaciones = observacionesServicioAleatorio,
                     tecnicoId = tecnicoId,
                     costo = costoServicioAleatorio.toString()
                 )
                 servicioDao.insert(servicioAleatorio)
                 Log.d("SettingsScreen", "Servicio aleatorio creado: ${tipoServicioAleatorio.name} para ${vehiculo.patente} en $fechaServicioAleatorio")
                 kilometrajeBase = kilometrajeServicioAleatorio // Actualizar kilometraje base para el siguiente servicio del mismo vehículo
            }
        }

        // Elimino la generación específica de 10 servicios vencidos para simplificar y confiar en la distribución aleatoria general.
        Log.d("SettingsScreen", "Eliminada la generación específica de servicios de aceite vencidos.")

        Log.d("SettingsScreen", "Carga de datos de prueba completada exitosamente con fechas distribuidas.")
    } catch (e: Exception) {
        Log.e("SettingsScreen", "ERROR - ${e.message}", e)
        throw e
    }
} 