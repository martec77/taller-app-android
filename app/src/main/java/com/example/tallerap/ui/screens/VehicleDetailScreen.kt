package com.example.tallerap.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.model.Servicio
import com.example.tallerap.model.TipoServicio
import com.example.tallerap.model.DetallesServicio
import com.example.tallerap.model.Vehiculo
import com.example.tallerap.navigation.Screen
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.VehiculoEntity
import com.example.tallerap.data.entities.ServicioEntity
import com.example.tallerap.data.entities.ClienteEntity
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailScreen(
    navController: NavController,
    vehicleId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    
    var vehiculo by remember { mutableStateOf<VehiculoEntity?>(null) }
    var servicios by remember { mutableStateOf<List<ServicioEntity>>(emptyList()) }
    var cliente by remember { mutableStateOf<ClienteEntity?>(null) }
    var showWhatsAppDialog by remember { mutableStateOf(false) }
    var showWhatsAppOptionsDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showDeleteServiceDialog by remember { mutableStateOf(false) }
    var servicioAEliminar by remember { mutableStateOf<ServicioEntity?>(null) }
    var mensajeParaEnviar by remember { mutableStateOf("") }
    var numeroParaEnviar by remember { mutableStateOf("") }
    var clienteParaEnviar by remember { mutableStateOf<ClienteEntity?>(null) }

    // Efecto para cargar los datos iniciales
    LaunchedEffect(vehicleId) {
        try {
            withContext(Dispatchers.IO) {
                vehiculo = database.vehiculoDao().getById(vehicleId)
                vehiculo?.let { veh ->
                    cliente = database.clienteDao().getById(veh.clienteId)
                }
            }
        } catch (e: Exception) {
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                errorMessage = "Error al cargar datos: ${e.message}"
                showErrorDialog = true
            }
        }
        database.servicioDao().getAllByVehiculo(vehicleId).collect { serviciosList ->
            servicios = serviciosList
        }
    }

    // Efecto para observar cambios en el vehículo
    LaunchedEffect(Unit) {
        try {
            database.vehiculoDao().getByIdFlow(vehicleId).collect { veh ->
                if (veh != null) {
                    vehiculo = veh
                    cliente = database.clienteDao().getById(veh.clienteId)
                }
            }
        } catch (e: Exception) {
            errorMessage = "Error al observar cambios: ${e.message}"
            showErrorDialog = true
        }
    }

    // Función para formatear el historial de servicios
    fun formatearHistorial(): String {
        val mensaje = StringBuilder()
        
        // Información del taller (si está disponible)
        var nombreTaller = ""
        var telefonoTaller = ""
        runBlocking {
            database.tallerConfigDao().getConfig().collect { config ->
                if (config != null) {
                    nombreTaller = config.nombreTaller ?: ""
                    telefonoTaller = config.telefono ?: ""
                }
            }
        }
        
        mensaje.append("*${nombreTaller}*\n")
        if (telefonoTaller.isNotEmpty()) {
            mensaje.append("Tel: $telefonoTaller\n")
        }
        mensaje.append("\n")

        // Información del vehículo
        vehiculo?.let { veh ->
            mensaje.append("*Historial de Servicios*\n")
            mensaje.append("Vehículo: ${veh.marca} ${veh.modelo}\n")
            mensaje.append("Patente: ${veh.patente}\n\n")
        }

        // Lista de servicios
        servicios.forEach { servicio ->
            val kilometrajeFormateado = "%,d".format(servicio.kilometraje).replace(",", ".")
            mensaje.append("📅 *${servicio.fecha}*\n")
            mensaje.append("Tipo: ${
                when(servicio.tipo) {
                    "ACEITE" -> "Cambio de Aceite"
                    "FRENOS" -> "Servicio de Frenos"
                    "PARABRISAS" -> "Servicio de Parabrisas"
                    "TALLER" -> "Servicio de Taller"
                    else -> "Servicio"
                }
            }\n")
            mensaje.append("Kilometraje: $kilometrajeFormateado km\n")
            if (servicio.tipo == "ACEITE") {
                val proximoCambioFormateado = "%,d".format(servicio.proximoCambio).replace(",", ".")
            mensaje.append("Próximo servicio: $proximoCambioFormateado km\n")
            }

            try {
                val detalles = JSONObject(servicio.detalles)
                when (servicio.tipo) {
                    "ACEITE" -> {
                        mensaje.append("Tipo de aceite: ${detalles.optString("tipoAceite", "")}\n")
                        mensaje.append("Cantidad: ${detalles.optString("cantidadAceite", "")} litros\n")
                        mensaje.append("Marca: ${detalles.optString("marcaAceite", "")}\n")
                        mensaje.append("Filtro de aceite: ${detalles.optString("filtroAceite", "")}\n")
                        mensaje.append("Filtro de aire: ${detalles.optString("filtroAire", "")}\n")
                    }
                    "FRENOS" -> {
                        mensaje.append("Tipo: ${detalles.optString("tipoFrenos", "")}\n")
                        mensaje.append("Pastillas: ${detalles.optString("pastillasFrenos", "")}\n")
                        mensaje.append("Discos: ${detalles.optString("discosFrenos", "")}\n")
                        mensaje.append("Restificado: ${detalles.optString("restificadoFrenos", "")}\n")
                        mensaje.append("Valatas: ${detalles.optString("valatasFrenos", "")}\n")
                        mensaje.append("Filtro de aire: ${detalles.optString("filtroAireFrenos", "")}\n")
                    }
                    "PARABRISAS" -> {
                        mensaje.append("Tipo: ${detalles.optString("tipoParabrisas", "")}\n")
                        mensaje.append("Modelo: ${detalles.optString("modeloParabrisas", "")}\n")
                        mensaje.append("Descripción: ${detalles.optString("descripcionParabrisas", "")}\n")
                        mensaje.append("Costo: $${detalles.optString("costoServicio", "")}\n")
                    }
                    "TALLER" -> {
                        mensaje.append("Descripción: ${detalles.optString("descripcionServicio", "")}\n")
                        mensaje.append("Costo: $${detalles.optString("costoServicio", "")}\n")
                    }
                    else -> {
                        mensaje.append("Detalles no disponibles\n")
                    }
                }
            } catch (e: Exception) {
                mensaje.append("Error al cargar detalles\n")
            }

            if (servicio.observaciones.isNotEmpty()) {
                mensaje.append("Observaciones: ${servicio.observaciones}\n")
            }
            mensaje.append("\n")
        }

        return mensaje.toString()
    }

    // Función para enviar el historial por WhatsApp
    fun enviarHistorialWhatsApp() {
        cliente?.let { cli ->
            if (cli.telefono.isEmpty()) {
                errorMessage = "El cliente no tiene un número de teléfono registrado"
                showErrorDialog = true
                return
            }
            
            // Validar que el número tenga el formato correcto
            if (!cli.telefono.startsWith("+56") || cli.telefono.length != 12) {
                errorMessage = "El número de teléfono no tiene el formato correcto"
                showErrorDialog = true
                return
            }
            
            val mensaje = formatearHistorial()
            val numeroTelefono = cli.telefono.replace("+", "") // Removemos el + si existe
            
            // Mostrar diálogo de opciones
            showWhatsAppOptionsDialog = true
            mensajeParaEnviar = mensaje
            numeroParaEnviar = numeroTelefono
            clienteParaEnviar = cli
        }
    }

    // Función para compartir por WhatsApp
    fun compartirPorWhatsApp(servicio: ServicioEntity) {
        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val vehiculo = database.vehiculoDao().getById(servicio.vehiculoId)
                    if (vehiculo == null) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "No se pudo obtener información del vehículo", Toast.LENGTH_SHORT).show()
                        }
                        return@withContext
                    }

                    val cliente = database.clienteDao().getById(vehiculo.clienteId)
                    if (cliente == null) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "No se pudo obtener información del cliente", Toast.LENGTH_SHORT).show()
                        }
                        return@withContext
                    }

                    if (cliente.telefono.isEmpty()) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "El cliente no tiene número de teléfono registrado", Toast.LENGTH_SHORT).show()
                        }
                        return@withContext
                    }

                    val config = database.tallerConfigDao().getConfig().first()
                    val nombreTaller = config?.nombreTaller ?: ""
                    val telefonoTaller = config?.telefono ?: ""

                    val detalles = org.json.JSONObject(servicio.detalles)
                    val mensaje = StringBuilder().apply {
                        append("🏢 *${nombreTaller}*\n")
                        if (telefonoTaller.isNotEmpty()) {
                            append("📞 Teléfono: $telefonoTaller\n")
                        }
                        append("\n")
                        append("*Detalles del Servicio:*\n")
                        append("📅 Fecha: ${servicio.fecha}\n")
                        append("🔧 Tipo: ${servicio.tipo}\n")
                        append("🛣️ Kilometraje: ${servicio.kilometraje} km\n")
                        append("💰 Costo: $${servicio.costo}\n")
                        
                        // Mostrar próximo cambio solo para servicios de aceite
                        if (servicio.tipo == TipoServicio.ACEITE.name && servicio.proximoCambio.isNotEmpty() && servicio.proximoCambio != "0") {
                            append("⏭️ Próximo cambio: ${servicio.proximoCambio} km\n")
                        }
                        
                        when (servicio.tipo) {
                            "ACEITE" -> {
                                append("🛢️ Tipo de Aceite: ${detalles.optString("tipoAceite")}\n")
                                append("📏 Cantidad: ${detalles.optString("cantidadAceite")}\n")
                                append("🏭 Marca: ${detalles.optString("marcaAceite")}\n")
                                append("🔍 Filtro de Aceite: ${detalles.optString("filtroAceite")}\n")
                                append("🌬️ Filtro de Aire: ${detalles.optString("filtroAire")}\n")
                                append("🌺 Filtro de Polen: ${detalles.optString("filtroPolen")}\n")
                            }
                            "FRENOS" -> {
                                append("🛑 Tipo de Servicio: ${detalles.optString("tipoFrenos")}\n")
                                append("🔧 Pastillas: ${detalles.optString("pastillasFrenos")}\n")
                                append("⭕ Discos: ${detalles.optString("discosFrenos")}\n")
                                append("💧 Líquido de Frenos: ${detalles.optString("liquidoFrenos")}\n")
                                if (detalles.optBoolean("balatas")) append("✅ Balatas\n")
                                if (detalles.optBoolean("rectificado")) append("✅ Rectificado\n")
                                if (detalles.optBoolean("gomas")) append("✅ Gomas\n")
                                if (detalles.optBoolean("alineacion")) append("✅ Alineación\n")
                                if (detalles.optBoolean("balanceo")) append("✅ Balanceo\n")
                                if (detalles.optBoolean("amortiguacion")) append("✅ Amortiguación\n")
                                if (detalles.optBoolean("regulacion")) append("✅ Regulación\n")
                                if (detalles.optBoolean("mantencion")) append("✅ Mantención\n")
                            }
                            "PARABRISAS" -> {
                                append("🚗 Modelo: ${detalles.optString("modeloParabrisas")}\n")
                                append("📝 Descripción: ${detalles.optString("descripcionParabrisas")}\n")
                                if (detalles.optBoolean("parabrisa")) append("✅ Parabrisa\n")
                                if (detalles.optBoolean("luneta")) append("✅ Luneta\n")
                                if (detalles.optBoolean("piloto")) append("✅ Piloto\n")
                                if (detalles.optBoolean("copiloto")) append("✅ Copiloto\n")
                                if (detalles.optBoolean("pTraseraIzquierda")) append("✅ P. Trasera Izquierdo\n")
                                if (detalles.optBoolean("pTraseraDerecha")) append("✅ P. Trasera Derecha\n")
                                if (detalles.optBoolean("aletaTraseroIzquierdo")) append("✅ Aleta Trasero Izquierdo\n")
                                if (detalles.optBoolean("aletaTraseroDerecho")) append("✅ Aleta Trasero Derecho\n")
                                if (detalles.optBoolean("lateralTraseroIzquierdo")) append("✅ Lateral Trasero Izquierdo\n")
                                if (detalles.optBoolean("lateralTraseroDerecho")) append("✅ Lateral Trasero Derecho\n")
                                if (detalles.optBoolean("aletaDelanteroDerecho")) append("✅ Aleta Delantero Derecho\n")
                                if (detalles.optBoolean("aletaDelanteroIzquierdo")) append("✅ Aleta Delantero Izquierdo\n")
                                if (detalles.optBoolean("sunroof")) {
                                    append("✅ Sunroof\n")
                                    append("🌞 Tipo de Sunroof: ${detalles.optString("tipoSunroof")}\n")
                                }
                            }
                            "TALLER" -> {
                                append("🔧 Descripción: ${detalles.optString("descripcionServicio")}\n")
                            }
                        }
                        
                        if (servicio.observaciones.isNotEmpty()) {
                            append("\n📝 *Observaciones:*\n")
                            append(servicio.observaciones)
                        }

                        append("\n\n")
                        append("🙏 *¡Gracias por confiar en ${nombreTaller}!*\n")
                        append("Estamos a su disposición para cualquier consulta o servicio adicional que necesite.\n")
                        append("Su satisfacción es nuestra prioridad.")
                    }.toString()

                    val numeroTelefono = if (cliente.telefono.startsWith("+56")) {
                        cliente.telefono.substring(1)
                    } else if (cliente.telefono.startsWith("56")) {
                        cliente.telefono
                    } else {
                        "56${cliente.telefono}"
                    }

                    val mensajeEncoded = java.net.URLEncoder.encode(mensaje, "UTF-8")
                    val uri = android.net.Uri.parse("whatsapp://send?phone=$numeroTelefono&text=$mensajeEncoded")
                    val whatsappIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri).apply {
                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        addFlags(android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }

                    withContext(Dispatchers.Main) {
                        try {
                            context.startActivity(whatsappIntent)
                        } catch (e: Exception) {
                            try {
                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                    data = android.net.Uri.parse("https://wa.me/$numeroTelefono?text=" + android.net.Uri.encode(mensaje))
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    addFlags(android.content.Intent.FLAG_ACTIVITY_SINGLE_TOP)
                                }
                                context.startActivity(intent)
                            } catch (e2: Exception) {
                                Toast.makeText(context, "Error al abrir WhatsApp: ${e2.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) == true) {
                    // No hacer nada, la pantalla ya no existe
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Error al compartir: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // Función para enviar por WhatsApp Web
    fun enviarPorWhatsAppWeb(numero: String, mensaje: String) {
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
    fun enviarPorSMS(numero: String, mensaje: String) {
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
    fun copiarMensajeAlPortapapeles(mensaje: String) {
        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("Mensaje de servicio", mensaje)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Mensaje copiado al portapapeles", Toast.LENGTH_SHORT).show()
    }

    // Función para detectar si WhatsApp está instalado
    fun isWhatsAppInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.whatsapp", 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalles del Vehículo") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Screen.AddService.createRoute(vehicleId))
                },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Servicio")
                    Icon(Icons.Default.Add, contentDescription = "Agregar Servicio")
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
            // Información del vehículo
            vehiculo?.let { veh ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Información del Vehículo",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Marca: ${veh.marca}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Modelo: ${veh.modelo}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Año: ${veh.anio}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Patente: ${veh.patente}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de servicios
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
                    Text(
                        text = "Historial de Servicios",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            if (servicios.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No hay servicios registrados",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Toca el botón + para agregar uno",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(servicios) { servicio ->
                        var expanded by remember { mutableStateOf(false) }
                        
                        // Procesar los datos fuera de las funciones composables
                        val detallesProcesados = remember(servicio.detalles) {
                            try {
                                JSONObject(servicio.detalles)
                            } catch (e: Exception) {
                                JSONObject()
                            }
                        }
                        
                        val tipoServicioProcesado = remember(servicio.tipo) {
                            try {
                                TipoServicio.valueOf(servicio.tipo)
                            } catch (e: Exception) {
                                TipoServicio.TALLER
                            }
                        }
                        
                        val tipoServicioTexto = when(tipoServicioProcesado) {
                            TipoServicio.ACEITE -> "Cambio de Aceite"
                            TipoServicio.FRENOS -> "Servicio de Frenos"
                            TipoServicio.PARABRISAS -> "Servicio de Parabrisas"
                            TipoServicio.TALLER -> "Servicio de Taller"
                        }
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize()
                                .clickable { expanded = !expanded },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                                    Column {
                                        Text(
                                            text = tipoServicioTexto,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Fecha: ${LocalDate.parse(servicio.fecha, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Kilometraje: ${servicio.kilometraje} km",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Costo: $${servicio.costo}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        
                                        // Mostrar próximo cambio solo para servicios de aceite
                                        if (servicio.tipo == TipoServicio.ACEITE.name && servicio.proximoCambio.isNotEmpty() && servicio.proximoCambio != "0") {
                                            Text("Próximo cambio: ${servicio.proximoCambio} km")
                                        }
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                navController.navigate(Screen.EditService.createRoute(servicio.id))
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Editar servicio",
                                                tint = Color.Blue
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                compartirPorWhatsApp(servicio)
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = "Compartir servicio",
                                                tint = Color.Green
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                servicioAEliminar = servicio
                                                showDeleteServiceDialog = true
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Eliminar servicio",
                                                tint = Color.Red
                                            )
                                        }
                                    }
                                }

                                if (expanded) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Divider()
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    // Detalles específicos según el tipo de servicio
                                    when(tipoServicioProcesado) {
                                        TipoServicio.ACEITE -> {
                                            Text("Tipo de aceite: ${detallesProcesados.optString("tipoAceite", "")}")
                                            Text("Cantidad: ${detallesProcesados.optString("cantidadAceite", "")} litros")
                                            Text("Marca: ${detallesProcesados.optString("marcaAceite", "")}")
                                            Text("Filtro de aceite: ${detallesProcesados.optString("filtroAceite", "")}")
                                            Text("Filtro de aire: ${detallesProcesados.optString("filtroAire", "")}")
                                            if (servicio.proximoCambio.isNotEmpty() && servicio.proximoCambio != "0") {
                                                Text("Próximo cambio: ${servicio.proximoCambio} km")
                                            }
                                        }
                                        TipoServicio.FRENOS -> {
                                            Text("Tipo de frenos: ${detallesProcesados.optString("tipoFrenos", "")}")
                                            Text("Marca: ${detallesProcesados.optString("marcaFrenos", "")}")
                                            Text("Modelo: ${detallesProcesados.optString("modeloFrenos", "")}")
                                            Text("Descripción: ${detallesProcesados.optString("descripcionFrenos", "")}")
                                        }
                                        TipoServicio.PARABRISAS -> {
                                            Text("Tipo: ${detallesProcesados.optString("tipoParabrisas", "")}")
                                            Text("Modelo: ${detallesProcesados.optString("modeloParabrisas", "")}")
                                            Text("Descripción: ${detallesProcesados.optString("descripcionParabrisas", "")}")
                                        }
                                        TipoServicio.TALLER -> {
                                            Text("Descripción: ${detallesProcesados.optString("descripcionServicio", "")}")
                                        }
                                    }

                                    if (servicio.observaciones.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "Observaciones:",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = servicio.observaciones,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showWhatsAppDialog) {
            AlertDialog(
                onDismissRequest = { showWhatsAppDialog = false },
                title = { Text("Enviar por WhatsApp") },
                text = { 
                    Column {
                        if (cliente != null) {
                            Text("Cliente: ${cliente?.nombre}")
                            Text("Teléfono: ${cliente?.telefono}")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("¿Deseas enviar el historial de servicios?")
                        } else {
                            Text("Cargando información del cliente...")
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showWhatsAppDialog = false
                            try {
                                enviarHistorialWhatsApp()
                            } catch (e: Exception) {
                                errorMessage = "Error al enviar el mensaje: ${e.message}"
                                showErrorDialog = true
                            }
                        },
                        enabled = cliente != null && cliente?.telefono?.isNotEmpty() == true
                    ) {
                        Text("Enviar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWhatsAppDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        if (showWhatsAppOptionsDialog) {
            AlertDialog(
                onDismissRequest = { showWhatsAppOptionsDialog = false },
                title = { Text("Opciones de Envío") },
                text = { 
                    Column {
                        clienteParaEnviar?.let { cli ->
                            Text("📱 Cliente: ${cli.nombre}")
                            Text("📞 Teléfono: ${cli.telefono}")
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Seleccione una opción de envío:")
                        } ?: Text("Cargando información del cliente...")
                    }
                },
                confirmButton = {
                    Column {
                        TextButton(
                            onClick = {
                                showWhatsAppOptionsDialog = false
                                enviarPorWhatsAppWeb(numeroParaEnviar, mensajeParaEnviar)
                            },
                            enabled = clienteParaEnviar != null
                        ) {
                            Text("🌐 WhatsApp Web")
                        }
                        if (isWhatsAppInstalled()) {
                            TextButton(
                                onClick = {
                                    showWhatsAppOptionsDialog = false
                                    try {
                                        val mensajeEncoded = java.net.URLEncoder.encode(mensajeParaEnviar, "UTF-8")
                                        val uri = Uri.parse("whatsapp://send?phone=$numeroParaEnviar&text=$mensajeEncoded")
                                        val whatsappIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                        }
                                        context.startActivity(whatsappIntent)
                                    } catch (e: Exception) {
                                        errorMessage = "Error al abrir WhatsApp: ${e.message}"
                                        showErrorDialog = true
                                    }
                                },
                                enabled = clienteParaEnviar != null
                            ) {
                                Text("📱 WhatsApp App")
                            }
                        }
                        TextButton(
                            onClick = {
                                showWhatsAppOptionsDialog = false
                                enviarPorSMS(numeroParaEnviar, mensajeParaEnviar)
                            },
                            enabled = clienteParaEnviar != null
                        ) {
                            Text("📨 SMS")
                        }
                        TextButton(
                            onClick = {
                                showWhatsAppOptionsDialog = false
                                copiarMensajeAlPortapapeles(mensajeParaEnviar)
                            }
                        ) {
                            Text("📋 Copiar Mensaje")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWhatsAppOptionsDialog = false }) {
                        Text("Cancelar")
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

        if (showDeleteServiceDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteServiceDialog = false },
                title = { Text("Eliminar Servicio") },
                text = { Text("¿Está seguro que desea eliminar este servicio?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                try {
                                    servicioAEliminar?.let {
                                        database.servicioDao().delete(it)
                                        showDeleteServiceDialog = false
                                        servicioAEliminar = null
                                    }
                                } catch (e: Exception) {
                                    if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) == true) {
                                        // No hacer nada, la pantalla ya no existe
                                    } else {
                                        errorMessage = "Error al eliminar el servicio: ${e.message}"
                                        showErrorDialog = true
                                    }
                                }
                            }
                        }
                    ) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteServiceDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
} 