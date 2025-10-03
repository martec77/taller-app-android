package com.example.tallerap.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.model.TipoServicio
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.ServicioEntity
import com.example.tallerap.data.entities.TecnicoEntity
import com.example.tallerap.navigation.Screen
import com.example.tallerap.utils.DateUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale
import android.util.Log
import android.widget.Toast

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    navController: NavController,
    vehiculoId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    
    var selectedTipoServicio by remember { mutableStateOf(TipoServicio.TALLER) }
    var showEditDialog by remember { mutableStateOf<ServicioEntity?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf<ServicioEntity?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var servicios by remember { mutableStateOf<List<ServicioEntity>>(emptyList()) }
    var tecnicos by remember { mutableStateOf<List<TecnicoEntity>>(emptyList()) }
    var servicioEditado by remember { mutableStateOf(false) }
    var servicioEliminado by remember { mutableStateOf(false) }

    // Cargar servicios y técnicos
    LaunchedEffect(Unit) {
        try {
            database.servicioDao().getAll().collect { listaServicios ->
                servicios = listaServicios
                Log.d("ServicesScreen", "Servicios cargados: ${listaServicios.size}")
            }
            database.tecnicoDao().getAll().collect { listaTecnicos ->
                tecnicos = listaTecnicos
                Log.d("ServicesScreen", "Técnicos cargados: ${listaTecnicos.size}")
            }
        } catch (e: Exception) {
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                errorMessage = "Error al cargar datos: ${e.message}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Servicios") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        navController.navigate(Screen.AddService.createRoute(vehiculoId))
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar Servicio")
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
            // Filtros por tipo de servicio
            Text(
                text = "Tipo de Servicio",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TipoServicio.values().forEach { tipo ->
                    FilterChip(
                        selected = selectedTipoServicio == tipo,
                        onClick = { selectedTipoServicio = tipo },
                        label = { Text(tipo.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de servicios
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(servicios.filter { it.tipo == selectedTipoServicio.name }) { servicio ->
                    ServiceCard(
                        servicio = servicio,
                        tecnico = tecnicos.find { it.id == servicio.tecnicoId },
                        onEdit = { showEditDialog = servicio },
                        onDelete = { showDeleteConfirmation = servicio }
                    )
                }
            }
        }

        // Diálogo de editar servicio
        showEditDialog?.let { servicio ->
            EditServiceDialog(
                servicio = servicio,
                tecnicos = tecnicos,
                onDismiss = { showEditDialog = null },
                onSave = { servicioActualizado ->
                    scope.launch {
                        try {
                            database.servicioDao().update(servicioActualizado)
                            servicioEditado = true
                        } catch (e: Exception) {
                            errorMessage = "Error al actualizar servicio: ${e.message}"
                        }
                    }
                }
            )
        }
        LaunchedEffect(servicioEditado) {
            if (servicioEditado) {
                showEditDialog = null
                servicioEditado = false
            }
        }
        // Diálogo de confirmación de eliminación
        showDeleteConfirmation?.let { servicio ->
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = null },
                title = { Text("Eliminar Servicio") },
                text = { Text("¿Está seguro de eliminar este servicio?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                try {
                                    database.servicioDao().delete(servicio)
                                    servicioEliminado = true
                                } catch (e: Exception) {
                                    errorMessage = "Error al eliminar servicio: ${e.message}"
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
        LaunchedEffect(servicioEliminado) {
            if (servicioEliminado) {
                showDeleteConfirmation = null
                servicioEliminado = false
            }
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
fun ServiceCard(
    servicio: ServicioEntity,
    tecnico: TecnicoEntity?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val detalles = try {
        JSONObject(servicio.detalles)
    } catch (e: Exception) {
        JSONObject()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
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
                        text = when(servicio.tipo) {
                            "ACEITE" -> "Cambio de Aceite"
                            "FRENOS" -> "Servicio de Frenos"
                            "PARABRISAS" -> "Servicio de Parabrisas"
                            "TALLER" -> "Servicio de Taller"
                            else -> servicio.tipo
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = LocalDate.parse(servicio.fecha, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (expanded) {
                        tecnico?.let {
                            Text(
                                text = "Técnico: ${it.nombre}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Costo: $${servicio.costo}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.Blue)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                
                // Detalles específicos según el tipo de servicio
                when(servicio.tipo) {
                    "ACEITE" -> {
                        Text("Tipo de aceite: ${detalles.optString("tipoAceite", "")}")
                        Text("Cantidad: ${detalles.optString("cantidadAceite", "")} litros")
                        Text("Marca: ${detalles.optString("marcaAceite", "")}")
                        Text("Filtro de aceite: ${detalles.optString("filtroAceite", "")}")
                        Text("Filtro de aire: ${detalles.optString("filtroAire", "")}")
                    }
                    "FRENOS" -> {
                        Text("Tipo de frenos: ${detalles.optString("tipoFrenos", "")}")
                        Text("Marca: ${detalles.optString("marcaFrenos", "")}")
                        Text("Modelo: ${detalles.optString("modeloFrenos", "")}")
                        Text("Descripción: ${detalles.optString("descripcionFrenos", "")}")
                    }
                    "PARABRISAS" -> {
                        Text("Tipo: ${detalles.optString("tipoParabrisas", "")}")
                        Text("Modelo: ${detalles.optString("modeloParabrisas", "")}")
                        Text("Descripción: ${detalles.optString("descripcionParabrisas", "")}")
                    }
                    "TALLER" -> {
                        Text("Descripción: ${detalles.optString("descripcionServicio", "")}")
                    }
                }

                if (servicio.observaciones.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Observaciones: ${servicio.observaciones}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditServiceDialog(
    servicio: ServicioEntity,
    tecnicos: List<TecnicoEntity>,
    onDismiss: () -> Unit,
    onSave: (ServicioEntity) -> Unit
) {
    var selectedTipoServicio by remember { mutableStateOf(TipoServicio.valueOf(servicio.tipo)) }
    var kilometraje by remember { mutableStateOf(servicio.kilometraje) }
    var proximoCambio by remember { mutableStateOf(servicio.proximoCambio) }
    var observaciones by remember { mutableStateOf(servicio.observaciones) }
    var selectedTecnicoId by remember { mutableStateOf(servicio.tecnicoId) }
    var costoServicio by remember { mutableStateOf(servicio.costo) }
    var descripcionServicio by remember { mutableStateOf("") }

    // Cargar detalles del servicio
    val detallesExistentes = remember(servicio) {
        try {
            JSONObject(servicio.detalles)
        } catch (e: Exception) {
            JSONObject()
        }
    }

    LaunchedEffect(servicio) {
        try {
            when (servicio.tipo) {
                "TALLER" -> {
                    descripcionServicio = detallesExistentes.optString("descripcionServicio", "")
                }
            }
        } catch (e: Exception) {
            // Manejar error de parsing JSON
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Servicio") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = kilometraje,
                    onValueChange = { input ->
                        // Permitir solo números y puntos
                        if (input.all { it.isDigit() || it == '.' }) {
                            kilometraje = input
                        }
                    },
                    label = { Text("Kilometraje") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = proximoCambio,
                    onValueChange = { input ->
                        // Permitir solo números y puntos
                        if (input.all { it.isDigit() || it == '.' }) {
                            proximoCambio = input
                        }
                    },
                    label = { Text("Próximo Cambio (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = costoServicio,
                    onValueChange = { input ->
                        // Permitir solo números y puntos
                        if (input.all { it.isDigit() || it == '.' }) {
                            costoServicio = input
                        }
                    },
                    label = { Text("Costo") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = observaciones,
                    onValueChange = { observaciones = it },
                    label = { Text("Observaciones") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val detalles = JSONObject().apply {
                        when (selectedTipoServicio) {
                            TipoServicio.TALLER -> {
                                put("descripcionServicio", descripcionServicio)
                            }
                            TipoServicio.ACEITE -> {
                                put("tipoAceite", detallesExistentes.optString("tipoAceite", ""))
                                put("cantidadAceite", detallesExistentes.optString("cantidadAceite", ""))
                                put("marcaAceite", detallesExistentes.optString("marcaAceite", ""))
                                put("filtroAceite", detallesExistentes.optString("filtroAceite", ""))
                                put("filtroAire", detallesExistentes.optString("filtroAire", ""))
                                put("filtroPolen", detallesExistentes.optString("filtroPolen", ""))
                            }
                            TipoServicio.FRENOS -> {
                                put("tipoFrenos", detallesExistentes.optString("tipoFrenos", ""))
                                put("pastillasFrenos", detallesExistentes.optString("pastillasFrenos", ""))
                                put("discosFrenos", detallesExistentes.optString("discosFrenos", ""))
                                put("liquidoFrenos", detallesExistentes.optString("liquidoFrenos", ""))
                                put("balatas", detallesExistentes.optBoolean("balatas", false))
                                put("rectificado", detallesExistentes.optBoolean("rectificado", false))
                                put("gomas", detallesExistentes.optBoolean("gomas", false))
                                put("alineacion", detallesExistentes.optBoolean("alineacion", false))
                                put("balanceo", detallesExistentes.optBoolean("balanceo", false))
                                put("amortiguacion", detallesExistentes.optBoolean("amortiguacion", false))
                                put("regulacion", detallesExistentes.optBoolean("regulacion", false))
                                put("mantencion", detallesExistentes.optBoolean("mantencion", false))
                            }
                            TipoServicio.PARABRISAS -> {
                                put("tipoParabrisas", detallesExistentes.optString("tipoParabrisas", ""))
                                put("modeloParabrisas", detallesExistentes.optString("modeloParabrisas", ""))
                                put("descripcionParabrisas", detallesExistentes.optString("descripcionParabrisas", ""))
                                put("parabrisa", detallesExistentes.optBoolean("parabrisa", false))
                                put("luneta", detallesExistentes.optBoolean("luneta", false))
                                put("piloto", detallesExistentes.optBoolean("piloto", false))
                                put("copiloto", detallesExistentes.optBoolean("copiloto", false))
                                put("pTraseraIzquierda", detallesExistentes.optBoolean("pTraseraIzquierda", false))
                                put("pTraseraDerecha", detallesExistentes.optBoolean("pTraseraDerecha", false))
                                put("aletaTraseroIzquierdo", detallesExistentes.optBoolean("aletaTraseroIzquierdo", false))
                                put("aletaTraseroDerecho", detallesExistentes.optBoolean("aletaTraseroDerecho", false))
                                put("lateralTraseroIzquierdo", detallesExistentes.optBoolean("lateralTraseroIzquierdo", false))
                                put("lateralTraseroDerecho", detallesExistentes.optBoolean("lateralTraseroDerecho", false))
                                put("aletaDelanteroDerecho", detallesExistentes.optBoolean("aletaDelanteroDerecho", false))
                                put("aletaDelanteroIzquierdo", detallesExistentes.optBoolean("aletaDelanteroIzquierdo", false))
                                put("sunroof", detallesExistentes.optBoolean("sunroof", false))
                                put("tipoSunroof", detallesExistentes.optString("tipoSunroof", ""))
                            }
                        }
                    }

                    val servicioActualizado = ServicioEntity(
                        id = servicio.id,
                        tipo = selectedTipoServicio.name,
                        fecha = servicio.fecha,
                        fechaDate = servicio.fechaDate,
                        kilometraje = kilometraje,
                        proximoCambio = proximoCambio,
                        detalles = detalles.toString(),
                        observaciones = observaciones.trim(),
                        tecnicoId = selectedTecnicoId,
                        vehiculoId = servicio.vehiculoId,
                        costo = costoServicio
                    )
                    onSave(servicioActualizado)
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