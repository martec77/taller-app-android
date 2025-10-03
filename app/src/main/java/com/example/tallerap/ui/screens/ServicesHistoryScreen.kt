package com.example.tallerap.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.ServicioEntity
import com.example.tallerap.data.entities.VehiculoEntity
import com.example.tallerap.data.entities.ClienteEntity
import com.example.tallerap.data.entities.TecnicoEntity
import kotlinx.coroutines.launch
import android.content.Intent
import android.content.Context
import org.json.JSONObject
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder
import androidx.compose.foundation.clickable
import java.text.NumberFormat
import java.util.Locale
import com.example.tallerap.model.TipoServicio
import com.example.tallerap.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesHistoryScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }

    var servicios by remember { mutableStateOf<List<ServicioEntity>>(emptyList()) }
    var vehiculos by remember { mutableStateOf<List<VehiculoEntity>>(emptyList()) }
    var clientes by remember { mutableStateOf<List<ClienteEntity>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf<ServicioEntity?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    var tecnicos by remember { mutableStateOf<List<TecnicoEntity>>(emptyList()) }
    var showOnlyReminders by remember { mutableStateOf(false) }

    // Cargar servicios, vehículos y clientes
    LaunchedEffect(Unit) {
        try {
            database.servicioDao().getAll().collect { lista ->
                servicios = lista
            }
        } catch (e: Exception) {
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                errorMessage = "Error al cargar servicios: ${e.message}"
                showErrorDialog = true
            }
        }
    }
    LaunchedEffect(Unit) {
        try {
            database.vehiculoDao().getAll().collect { lista ->
                vehiculos = lista
            }
        } catch (e: Exception) {
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                errorMessage = "Error al cargar vehículos: ${e.message}"
                showErrorDialog = true
            }
        }
    }
    LaunchedEffect(Unit) {
        try {
            database.clienteDao().getAll().collect { lista ->
                clientes = lista
            }
        } catch (e: Exception) {
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                errorMessage = "Error al cargar clientes: ${e.message}"
                showErrorDialog = true
            }
        }
    }
    LaunchedEffect(Unit) {
        try {
            database.tecnicoDao().getAll().collect { lista ->
                tecnicos = lista
            }
        } catch (e: Exception) {
            // Manejo de error
        }
    }

    val serviciosFiltrados = if (searchQuery.isBlank()) {
        servicios
    } else {
        val vehiculosFiltrados = vehiculos.filter { vehiculo ->
            vehiculo.patente.contains(searchQuery, ignoreCase = true) ||
            clientes.find { it.id == vehiculo.clienteId }?.let { cliente ->
                cliente.nombre.contains(searchQuery, ignoreCase = true) ||
                cliente.rut.contains(searchQuery, ignoreCase = true)
            } == true
        }.map { it.id }
        servicios.filter { it.vehiculoId in vehiculosFiltrados }
    }

    // Lógica de filtrado por recordatorio
    val serviciosParaRecordar = servicios.filter { servicio ->
        val isOilChange = servicio.tipo == TipoServicio.ACEITE.name
        val serviceDate = try { LocalDate.parse(servicio.fecha) } catch (e: Exception) { null }
        val monthsSinceService = serviceDate?.let { java.time.temporal.ChronoUnit.MONTHS.between(it, LocalDate.now()) } ?: 0
        isOilChange && monthsSinceService >= 6 && !servicio.recordatorioEnviado
    }

    // Determinar la lista final a mostrar
    val listaFinalServicios = remember(serviciosFiltrados, serviciosParaRecordar, showOnlyReminders) {
        if (showOnlyReminders) {
            serviciosParaRecordar
        } else {
            serviciosFiltrados
        }
    }

    // Función para formatear el costo
    fun formatearCosto(costo: String): String {
        return try {
            val numero = costo.toDoubleOrNull() ?: 0.0
            val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
            formato.maximumFractionDigits = 0  // No mostrar decimales
            formato.format(numero)
        } catch (e: Exception) {
            "$0"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial de Servicios") },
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
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Buscar por patente, cliente o RUT") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Botón para filtrar servicios para recordar
            Button(
                onClick = { showOnlyReminders = !showOnlyReminders },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (showOnlyReminders) Icons.Filled.List else Icons.Default.Refresh,
                    contentDescription = if (showOnlyReminders) "Mostrar todos los servicios" else "Mostrar servicios para recordar",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (showOnlyReminders) "Mostrar Todos" else "Servicios para Recordar")
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(listaFinalServicios) { servicio ->
                    val vehiculo = vehiculos.find { it.id == servicio.vehiculoId }
                    val cliente = clientes.find { it.id == vehiculo?.clienteId }
                    var expanded by remember { mutableStateOf(false) }
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { expanded = !expanded },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                                    Text(
                                        text = when(servicio.tipo) {
                                            "ACEITE" -> "Cambio de Aceite"
                                            "FRENOS" -> "Servicio de Frenos"
                                            "PARABRISAS" -> "Servicio de Parabrisas"
                                            "TALLER" -> "Servicio de Taller"
                                            else -> servicio.tipo
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                            Text(text = "Fecha: ${LocalDate.parse(servicio.fecha, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                                            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                            Text(text = "Kilometraje: ${servicio.kilometraje} km", style = MaterialTheme.typography.bodyMedium)

                            // Lógica y UI para recordatorio de cambio de aceite
                            val isOilChange = servicio.tipo == TipoServicio.ACEITE.name
                            val serviceDate = try { LocalDate.parse(servicio.fecha) } catch (e: Exception) { null }
                            val monthsSinceService = serviceDate?.let { java.time.temporal.ChronoUnit.MONTHS.between(it, LocalDate.now()) } ?: 0
                            val showReminder = isOilChange && monthsSinceService >= 6

                            if (showReminder) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Recordatorio de cambio de aceite",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Recordatorio: próximo cambio recomendado",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            if (expanded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Divider()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Patente: ${vehiculo?.patente ?: "-"}")
                                Text("Cliente: ${cliente?.nombre ?: "-"}")
                                Text(text = "RUT: ${cliente?.rut ?: "-"}", style = MaterialTheme.typography.bodyMedium)
                                if (servicio.observaciones.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Observaciones: ${servicio.observaciones}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Botón de recordatorio de WhatsApp (solo para cambios de aceite que necesitan recordatorio)
                                if (showReminder) {
                                     IconButton(onClick = {
                                        sendOilChangeReminder(context, servicio, vehiculo, cliente)
                                     },
                                     modifier = Modifier.size(24.dp)
                                     ) {
                                         Icon(Icons.Default.Send, contentDescription = "Enviar recordatorio por WhatsApp", tint = Color.Green)
                                     }
                                } else {
                                    // Mostrar los otros iconos solo si NO es un recordatorio
                                    IconButton(onClick = {
                                        // Navegar a la pantalla de edición de servicio, pasando el ID del servicio
                                        navController.navigate(Screen.EditService.createRoute(servicio.id))
                                    },
                                    modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.Blue)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp)) // Espacio entre Editar y Compartir
                                    IconButton(onClick = {
                                        compartirServicio(context, servicio, vehiculo, cliente)
                                    },
                                    modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Compartir servicio", tint = Color.Green)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp)) // Espacio entre Compartir y Eliminar
                                    IconButton(onClick = { showDeleteDialog = servicio },
                                    modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar servicio", tint = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo de eliminación
            showDeleteDialog?.let { servicio ->
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = null },
                    title = { Text("Eliminar Servicio") },
                    text = { Text("¿Está seguro que desea eliminar este servicio?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                // Eliminar servicio
                                scope.launch {
                                    try {
                                        val db = AppDatabase.getDatabase(context)
                                        db.servicioDao().delete(servicio)
                                        showDeleteDialog = null
                                        showSuccessDialog = true
                                    } catch (e: Exception) {
                                        errorMessage = "Error al eliminar servicio: ${e.message}"
                                        showDeleteDialog = null
                                    }
                                }
                            }
                        ) { Text("Eliminar") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = null }) { Text("Cancelar") }
                    }
                )
            }

            // Diálogo de éxito
            if (showSuccessDialog) {
                AlertDialog(
                    onDismissRequest = { showSuccessDialog = false },
                    title = { Text("Éxito") },
                    text = { Text("Servicio eliminado correctamente") },
                    confirmButton = {
                        TextButton(onClick = { showSuccessDialog = false }) { Text("Aceptar") }
                    }
                )
            }

            // Diálogo de error
            if (errorMessage.isNotEmpty()) {
                AlertDialog(
                    onDismissRequest = { errorMessage = "" },
                    title = { Text("Error") },
                    text = { Text(errorMessage) },
                    confirmButton = {
                        TextButton(onClick = { errorMessage = "" }) { Text("Aceptar") }
                    }
                )
    }
}

fun compartirServicio(context: Context, servicio: ServicioEntity, vehiculo: VehiculoEntity?, cliente: ClienteEntity?) {
    if (cliente?.telefono.isNullOrEmpty()) {
        Toast.makeText(context, "El cliente no tiene número de teléfono registrado", Toast.LENGTH_SHORT).show()
        return
    }

    // Validar que el número tenga el formato correcto
    if (!cliente!!.telefono.startsWith("+56") || cliente.telefono.length != 12) {
        Toast.makeText(context, "El número de teléfono no tiene el formato correcto", Toast.LENGTH_SHORT).show()
        return
    }

    val config = AppDatabase.getDatabase(context).tallerConfigDao().getConfig()
    var nombreTaller = ""
    var telefonoTaller = ""
    runBlocking {
        val conf = config.first()
        if (conf != null) {
            nombreTaller = conf.nombreTaller ?: ""
            telefonoTaller = conf.telefono ?: ""
        }
    }
    val detalles = try { JSONObject(servicio.detalles) } catch (e: Exception) { JSONObject() }
    val mensaje = buildString {
        append("🏢 *$nombreTaller*\n")
        if (telefonoTaller.isNotEmpty()) append("📞 Teléfono: $telefonoTaller\n")
        append("\n")
        append("*Detalles del Servicio:*\n")
        append("📅 Fecha: ${servicio.fecha}\n")
        append("🔧 Tipo: ${servicio.tipo}\n")
        append("🚗 Vehículo: ${vehiculo?.marca ?: "-"} ${vehiculo?.modelo ?: "-"}\n")
        append("🔖 Patente: ${vehiculo?.patente ?: "-"}\n")
        append("👤 Cliente: ${cliente?.nombre ?: "-"}\n")
        append("🆔 RUT: ${cliente?.rut ?: "-"}\n")
        append("🛣️ Kilometraje: ${servicio.kilometraje} km\n")
        append("💰 Costo: $${servicio.costo}\n")
        
        // Mostrar próximo cambio solo para servicios de aceite
        if (servicio.tipo == TipoServicio.ACEITE.name && servicio.proximoCambio.isNotEmpty() && servicio.proximoCambio != "0") {
            append("⏭️ Próximo cambio: ${servicio.proximoCambio} km\n")
        }
        
        when (servicio.tipo) {
            "ACEITE" -> {
                append("🛢️ Tipo de Aceite: ${detalles.optString("tipoAceite") }\n")
                append("📏 Cantidad: ${detalles.optString("cantidadAceite")}\n")
                append("🏭 Marca: ${detalles.optString("marcaAceite")}\n")
                append("🔍 Filtro de Aceite: ${detalles.optString("filtroAceite")}\n")
                append("🌬️ Filtro de Aire: ${detalles.optString("filtroAire")}\n")
                append("🌺 Filtro de Polen: ${detalles.optString("filtroPolen")}\n")
            }
            "FRENOS" -> {
                append("🛠️ Tipo de Frenos: ${detalles.optString("tipoFrenos")}\n")
                append("🛑 Pastillas: ${detalles.optString("pastillasFrenos")}\n")
                append("💿 Discos: ${detalles.optString("discosFrenos")}\n")
                append("💧 Líquido: ${detalles.optString("liquidoFrenos")}\n")
                append("🔧 Balatas: ${detalles.optBoolean("balatas", false)}\n")
                append("🔧 Rectificado: ${detalles.optBoolean("rectificado", false)}\n")
                append("🔧 Gomas: ${detalles.optBoolean("gomas", false)}\n")
                append("🔧 Alineación: ${detalles.optBoolean("alineacion", false)}\n")
                append("🔧 Balanceo: ${detalles.optBoolean("balanceo", false)}\n")
                append("🔧 Amortiguación: ${detalles.optBoolean("amortiguacion", false)}\n")
                append("🔧 Regulación: ${detalles.optBoolean("regulacion", false)}\n")
                append("🔧 Mantención: ${detalles.optBoolean("mantencion", false)}\n")
            }
            "PARABRISAS" -> {
                append("🪟 Tipo: ${detalles.optString("tipoParabrisas")}\n")
                append("🔢 Modelo: ${detalles.optString("modeloParabrisas")}\n")
                append("📝 Descripción: ${detalles.optString("descripcionParabrisas")}\n")
                append("💰 Costo: $${detalles.optString("costo", "")}\n")
            }
            "TALLER" -> {
                append("🔧 Descripción: ${detalles.optString("descripcionServicio")}\n")
                append("💰 Costo: $${detalles.optString("costo", "")}\n")
            }
        }
        if (servicio.observaciones.isNotEmpty()) {
            append("\n📝 *Observaciones:*\n")
            append(servicio.observaciones)
        }
        append("\n\n🙏 *¡Gracias por confiar en $nombreTaller!*\n")
        append("Estamos a su disposición para cualquier consulta o servicio adicional que necesite.\n")
        append("Su satisfacción es nuestra prioridad.")
    }

    try {
        // Método directo usando URI con flags adicionales
        val mensajeEncoded = URLEncoder.encode(mensaje, "UTF-8")
        val numeroTelefono = cliente.telefono.replace("+", "") // Removemos el + si existe
        val uri = Uri.parse("whatsapp://send?phone=$numeroTelefono&text=$mensajeEncoded")
        val whatsappIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(whatsappIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Error al abrir WhatsApp: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

// Función para enviar por WhatsApp Web
fun enviarPorWhatsAppWeb(context: Context, numero: String, mensaje: String) {
    try {
        val mensajeEncoded = java.net.URLEncoder.encode(mensaje, "UTF-8")
        val uri = Uri.parse("https://api.whatsapp.com/send/?phone=$numero&text=$mensajeEncoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Error al abrir WhatsApp Web: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

// Función para enviar por SMS
fun enviarPorSMS(context: Context, numero: String, mensaje: String) {
    try {
        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$numero")
            putExtra("sms_body", mensaje)
        }
        context.startActivity(smsIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Error al abrir SMS: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

// Función para copiar mensaje al portapapeles
fun copiarMensajeAlPortapapeles(context: Context, mensaje: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clip = android.content.ClipData.newPlainText("Mensaje de servicio", mensaje)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Mensaje copiado al portapapeles", Toast.LENGTH_SHORT).show()
}

fun sendOilChangeReminder(context: Context, servicio: ServicioEntity, vehiculo: VehiculoEntity?, cliente: ClienteEntity?) {
    if (cliente?.telefono.isNullOrEmpty()) {
        Toast.makeText(context, "El cliente no tiene número de teléfono registrado", Toast.LENGTH_SHORT).show()
        return
    }

    // Validar que el número tenga el formato correcto
    if (!cliente!!.telefono.startsWith("+56") || cliente.telefono.length != 12) {
        Toast.makeText(context, "El número de teléfono no tiene el formato correcto", Toast.LENGTH_SHORT).show()
        return
    }

    val config = AppDatabase.getDatabase(context).tallerConfigDao().getConfig()
    var nombreTaller = ""
    var telefonoTaller = ""
    runBlocking {
        val conf = config.first()
        if (conf != null) {
            nombreTaller = conf.nombreTaller ?: ""
            telefonoTaller = conf.telefono ?: ""
        }
    }
    val detalles = try { JSONObject(servicio.detalles) } catch (e: Exception) { JSONObject() }
    val mensaje = buildString {
        append("🏢 *$nombreTaller*\n\n")
        append("Estimado/a ${cliente?.nombre ?: "Cliente"},\n\n")
        append("Le recordamos que su vehículo ${vehiculo?.marca ?: ""} ${vehiculo?.modelo ?: ""} (${vehiculo?.patente ?: ""}) ")
        append("requiere un cambio de aceite.\n\n")
        append("📅 *Último cambio:* ${servicio.fecha}\n")
        append("🛣️ *Kilometraje actual:* ${servicio.kilometraje} km\n")
        append("⏭️ *Próximo cambio:* ${servicio.proximoCambio} km\n\n")
        append("Para agendar su servicio, puede contactarnos al ${telefonoTaller}\n\n")
        append("🙏 *¡Gracias por confiar en $nombreTaller!*\n")
        append("Su satisfacción es nuestra prioridad.")
    }

    try {
        // Método directo usando URI con flags adicionales
        val mensajeEncoded = URLEncoder.encode(mensaje, "UTF-8")
        val numeroTelefono = cliente.telefono.replace("+", "") // Removemos el + si existe
        val uri = Uri.parse("whatsapp://send?phone=$numeroTelefono&text=$mensajeEncoded")
        val whatsappIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(whatsappIntent)
        
        // Actualizar el estado del recordatorio en la base de datos
        runBlocking {
            try {
                val db = AppDatabase.getDatabase(context)
                db.servicioDao().actualizarEstadoRecordatorio(servicio.id, true)
                Toast.makeText(context, "Recordatorio enviado correctamente", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Error al actualizar el estado del recordatorio: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Error al abrir WhatsApp: ${e.message}", Toast.LENGTH_SHORT).show()
    }
} 