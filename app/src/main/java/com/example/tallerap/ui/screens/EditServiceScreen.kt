package com.example.tallerap.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.model.TipoServicio
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.ServicioEntity
import com.example.tallerap.data.entities.TecnicoEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.*
import java.text.SimpleDateFormat
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditServiceScreen(
    navController: NavController,
    serviceId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    val formatoPesos = remember { NumberFormat.getCurrencyInstance(Locale("es", "CL")) }
    
    var selectedTipoServicio by remember { mutableStateOf(TipoServicio.TALLER) }
    var fecha by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))) }
    var fechaDate by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }
    var kilometraje by remember { mutableStateOf("") }
    var proximoCambio by remember { mutableStateOf("") }
    var observaciones by remember { mutableStateOf("") }
    var selectedTecnicoId by remember { mutableStateOf<String?>(null) }
    var tecnicos by remember { mutableStateOf<List<TecnicoEntity>>(emptyList()) }
    
    // Campos para servicio de aceite
    var tipoAceite by remember { mutableStateOf("") }
    var cantidadAceite by remember { mutableStateOf("") }
    var marcaAceite by remember { mutableStateOf("") }
    var filtroAceite by remember { mutableStateOf("") }
    var filtroAire by remember { mutableStateOf("") }
    var filtroPolen by remember { mutableStateOf("") }
    var observacionesAceite by remember { mutableStateOf("") }
    var costoServicioAceite by remember { mutableStateOf("") }
    
    // Campos para servicio de frenos
    var tipoFrenos by remember { mutableStateOf("") }
    var pastillasFrenos by remember { mutableStateOf("") }
    var discosFrenos by remember { mutableStateOf("") }
    var liquidoFrenos by remember { mutableStateOf("") }
    var balatas by remember { mutableStateOf(false) }
    var rectificado by remember { mutableStateOf(false) }
    var gomas by remember { mutableStateOf(false) }
    var alineacion by remember { mutableStateOf(false) }
    var balanceo by remember { mutableStateOf(false) }
    var amortiguacion by remember { mutableStateOf(false) }
    var regulacion by remember { mutableStateOf(false) }
    var mantencion by remember { mutableStateOf(false) }
    var observacionesFrenos by remember { mutableStateOf("") }
    var costoServicioFrenos by remember { mutableStateOf("") }
    
    // Campos para servicio de parabrisas
    var tipoParabrisas by remember { mutableStateOf("") }
    var modeloParabrisas by remember { mutableStateOf("") }
    var descripcionParabrisas by remember { mutableStateOf("") }
    var parabrisa by remember { mutableStateOf(false) }
    var luneta by remember { mutableStateOf(false) }
    var piloto by remember { mutableStateOf(false) }
    var copiloto by remember { mutableStateOf(false) }
    var pTraseraIzquierda by remember { mutableStateOf(false) }
    var pTraseraDerecha by remember { mutableStateOf(false) }
    var aletaTraseroIzquierdo by remember { mutableStateOf(false) }
    var aletaTraseroDerecho by remember { mutableStateOf(false) }
    var lateralTraseroIzquierdo by remember { mutableStateOf(false) }
    var lateralTraseroDerecho by remember { mutableStateOf(false) }
    var aletaDelanteroDerecho by remember { mutableStateOf(false) }
    var aletaDelanteroIzquierdo by remember { mutableStateOf(false) }
    var sunroof by remember { mutableStateOf(false) }
    var tipoSunroof by remember { mutableStateOf("") }
    var observacionesParabrisas by remember { mutableStateOf("") }
    var costoServicioParabrisas by remember { mutableStateOf("") }
    
    // Campos para servicio de taller
    var descripcionServicio by remember { mutableStateOf("") }
    var observacionesTaller by remember { mutableStateOf("") }
    var costoServicioTaller by remember { mutableStateOf("") }
    
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var servicio by remember { mutableStateOf<ServicioEntity?>(null) }

    // Lista de modelos de parabrisas
    val modelosParabrisas = listOf(
        "Parabrisa",
        "Luneta",
        "Piloto",
        "Copiloto",
        "P. Trasera Izquierda",
        "P. Trasera Derecha",
        "Aleta Trasero Izquierdo",
        "Aleta Trasero Derecho",
        "Lateral Trasero Izquierdo",
        "Lateral Trasero Derecho",
        "Aleta Delantero Derecho",
        "Aleta Delantero Izquierdo",
        "Sunroof"
    )
    var modeloSeleccionado by remember { mutableStateOf(modelosParabrisas[0]) }
    var expanded by remember { mutableStateOf(false) }

    // Cargar lista de técnicos
    LaunchedEffect(Unit) {
        database.tecnicoDao().getAll().collect { listaTecnicos ->
            tecnicos = listaTecnicos
        }
    }

    LaunchedEffect(serviceId) {
        val servicioEncontrado = database.servicioDao().getById(serviceId)
        servicio = servicioEncontrado
        servicioEncontrado?.let { s ->
            selectedTipoServicio = TipoServicio.valueOf(s.tipo)
            fecha = s.fecha
            fechaDate = s.fechaDate
            kilometraje = s.kilometraje.toString()
            proximoCambio = s.proximoCambio.toString()
            observaciones = s.observaciones
            costoServicioAceite = s.costo.toString()
            
            val detalles = JSONObject(s.detalles)
            
            when (selectedTipoServicio) {
                TipoServicio.ACEITE -> {
                    tipoAceite = detalles.optString("tipoAceite", "")
                    cantidadAceite = detalles.optString("cantidadAceite", "")
                    marcaAceite = detalles.optString("marcaAceite", "")
                    filtroAceite = detalles.optString("filtroAceite", "")
                    filtroAire = detalles.optString("filtroAire", "")
                    filtroPolen = detalles.optString("filtroPolen", "")
                }
                TipoServicio.FRENOS -> {
                    tipoFrenos = detalles.optString("tipoFrenos", "")
                    pastillasFrenos = detalles.optString("pastillasFrenos", "")
                    discosFrenos = detalles.optString("discosFrenos", "")
                    liquidoFrenos = detalles.optString("liquidoFrenos", "")
                    balatas = detalles.optBoolean("balatas", false)
                    rectificado = detalles.optBoolean("rectificado", false)
                    gomas = detalles.optBoolean("gomas", false)
                    alineacion = detalles.optBoolean("alineacion", false)
                    balanceo = detalles.optBoolean("balanceo", false)
                    amortiguacion = detalles.optBoolean("amortiguacion", false)
                    regulacion = detalles.optBoolean("regulacion", false)
                    mantencion = detalles.optBoolean("mantencion", false)
                }
                TipoServicio.PARABRISAS -> {
                    tipoParabrisas = detalles.optString("tipoParabrisas", "")
                    modeloParabrisas = detalles.optString("modeloParabrisas", "")
                    descripcionParabrisas = detalles.optString("descripcionParabrisas", "")
                    parabrisa = detalles.optBoolean("parabrisa", false)
                    luneta = detalles.optBoolean("luneta", false)
                    piloto = detalles.optBoolean("piloto", false)
                    copiloto = detalles.optBoolean("copiloto", false)
                    pTraseraIzquierda = detalles.optBoolean("pTraseraIzquierda", false)
                    pTraseraDerecha = detalles.optBoolean("pTraseraDerecha", false)
                    aletaTraseroIzquierdo = detalles.optBoolean("aletaTraseroIzquierdo", false)
                    aletaTraseroDerecho = detalles.optBoolean("aletaTraseroDerecho", false)
                    lateralTraseroIzquierdo = detalles.optBoolean("lateralTraseroIzquierdo", false)
                    lateralTraseroDerecho = detalles.optBoolean("lateralTraseroDerecho", false)
                    aletaDelanteroDerecho = detalles.optBoolean("aletaDelanteroDerecho", false)
                    aletaDelanteroIzquierdo = detalles.optBoolean("aletaDelanteroIzquierdo", false)
                    sunroof = detalles.optBoolean("sunroof", false)
                    tipoSunroof = detalles.optString("tipoSunroof", "")
                }
                TipoServicio.TALLER -> {
                    descripcionServicio = detalles.optString("descripcionServicio", "")
                }
            }
        }
    }

    // Función para validar el formulario
    fun validarFormulario(): Boolean {
        if (kilometraje.isBlank()) {
            errorMessage = "El kilometraje es obligatorio"
            showErrorDialog = true
            return false
        }
        
        if (kilometraje.toIntOrNull() == null) {
            errorMessage = "El kilometraje debe ser un número válido"
            showErrorDialog = true
            return false
        }
        
        if (selectedTecnicoId == null) {
            errorMessage = "Debe seleccionar un técnico"
            showErrorDialog = true
            return false
        }
        
        // Si se ingresa un costo, validar que sea un número válido
        if (costoServicioAceite.isNotBlank() && costoServicioAceite.toDoubleOrNull() == null) {
            errorMessage = "El costo debe ser un número válido"
            showErrorDialog = true
            return false
        }
        
        return true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Servicio") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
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
                .verticalScroll(rememberScrollState())
        ) {
            // Tipo de Servicio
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

            // Selector de Técnico
            Text(
                text = "Técnico Asignado",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            
            var expandedTecnico by remember { mutableStateOf(false) }
            val tecnicoSeleccionado = tecnicos.find { it.id == selectedTecnicoId }
            
            Box {
                OutlinedTextField(
                    value = tecnicoSeleccionado?.nombre ?: "Seleccionar técnico",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = { expandedTecnico = true }) {
                            Icon(Icons.Default.ArrowDropDown, "Mostrar técnicos")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                
                DropdownMenu(
                    expanded = expandedTecnico,
                    onDismissRequest = { expandedTecnico = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    tecnicos.forEach { tecnico ->
                        DropdownMenuItem(
                            text = { Text(tecnico.nombre) },
                            onClick = {
                                selectedTecnicoId = tecnico.id
                                expandedTecnico = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Campos comunes
            OutlinedTextField(
                value = kilometraje,
                onValueChange = { kilometraje = it },
                label = { Text("Kilometraje") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Campos específicos según el tipo de servicio
            when (selectedTipoServicio) {
                TipoServicio.ACEITE -> {
                    OutlinedTextField(
                        value = proximoCambio,
                        onValueChange = { proximoCambio = it },
                        label = { Text("Próximo Cambio (km)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = tipoAceite,
                        onValueChange = { tipoAceite = it },
                        label = { Text("Tipo de Aceite") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = cantidadAceite,
                        onValueChange = { cantidadAceite = it },
                        label = { Text("Cantidad de Aceite") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = marcaAceite,
                        onValueChange = { marcaAceite = it },
                        label = { Text("Marca de Aceite") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = filtroAceite,
                        onValueChange = { filtroAceite = it },
                        label = { Text("Filtro de Aceite") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = filtroAire,
                        onValueChange = { filtroAire = it },
                        label = { Text("Filtro de Aire") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = filtroPolen,
                        onValueChange = { filtroPolen = it },
                        label = { Text("Filtro de Polen") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                TipoServicio.FRENOS -> {
                    OutlinedTextField(
                        value = tipoFrenos,
                        onValueChange = { tipoFrenos = it },
                        label = { Text("Tipo de servicio de frenos") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = pastillasFrenos,
                        onValueChange = { pastillasFrenos = it },
                        label = { Text("Pastillas de freno") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = discosFrenos,
                        onValueChange = { discosFrenos = it },
                        label = { Text("Discos de freno") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = liquidoFrenos,
                        onValueChange = { liquidoFrenos = it },
                        label = { Text("Líquido de frenos") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Servicios Adicionales",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column {
                            Row {
                                Checkbox(
                                    checked = balatas,
                                    onCheckedChange = { balatas = it }
                                )
                                Text("Balatas")
                            }
                            Row {
                                Checkbox(
                                    checked = rectificado,
                                    onCheckedChange = { rectificado = it }
                                )
                                Text("Rectificado")
                            }
                            Row {
                                Checkbox(
                                    checked = gomas,
                                    onCheckedChange = { gomas = it }
                                )
                                Text("Gomas")
                            }
                            Row {
                                Checkbox(
                                    checked = alineacion,
                                    onCheckedChange = { alineacion = it }
                                )
                                Text("Alineación")
                            }
                        }
                        Column {
                            Row {
                                Checkbox(
                                    checked = balanceo,
                                    onCheckedChange = { balanceo = it }
                                )
                                Text("Balanceo")
                            }
                            Row {
                                Checkbox(
                                    checked = amortiguacion,
                                    onCheckedChange = { amortiguacion = it }
                                )
                                Text("Amortiguación")
                            }
                            Row {
                                Checkbox(
                                    checked = regulacion,
                                    onCheckedChange = { regulacion = it }
                                )
                                Text("Regulación")
                            }
                            Row {
                                Checkbox(
                                    checked = mantencion,
                                    onCheckedChange = { mantencion = it }
                                )
                                Text("Mantención")
                            }
                        }
                    }
                }
                TipoServicio.PARABRISAS -> {
                    Box {
                        OutlinedTextField(
                            value = modeloSeleccionado,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Modelo de Parabrisas") },
                            trailingIcon = {
                                IconButton(onClick = { expanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, "Mostrar opciones")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            modelosParabrisas.forEach { modelo ->
                                DropdownMenuItem(
                                    text = { Text(modelo) },
                                    onClick = {
                                        modeloSeleccionado = modelo
                                        expanded = false
                                        when (modelo) {
                                            "Parabrisa" -> parabrisa = true
                                            "Luneta" -> luneta = true
                                            "Piloto" -> piloto = true
                                            "Copiloto" -> copiloto = true
                                            "P. Trasera Izquierda" -> pTraseraIzquierda = true
                                            "P. Trasera Derecha" -> pTraseraDerecha = true
                                            "Aleta Trasero Izquierdo" -> aletaTraseroIzquierdo = true
                                            "Aleta Trasero Derecho" -> aletaTraseroDerecho = true
                                            "Lateral Trasero Izquierdo" -> lateralTraseroIzquierdo = true
                                            "Lateral Trasero Derecho" -> lateralTraseroDerecho = true
                                            "Aleta Delantero Derecho" -> aletaDelanteroDerecho = true
                                            "Aleta Delantero Izquierdo" -> aletaDelanteroIzquierdo = true
                                            "Sunroof" -> sunroof = true
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = descripcionParabrisas,
                        onValueChange = { descripcionParabrisas = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (sunroof) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = tipoSunroof,
                            onValueChange = { tipoSunroof = it },
                            label = { Text("Tipo de Sunroof") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                TipoServicio.TALLER -> {
                    OutlinedTextField(
                        value = descripcionServicio,
                        onValueChange = { descripcionServicio = it },
                        label = { Text("Descripción del Servicio") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    scope.launch {
                        try {
                            val detalles = JSONObject().apply {
                                when (selectedTipoServicio) {
                                    TipoServicio.ACEITE -> {
                                        put("tipoAceite", tipoAceite)
                                        put("cantidadAceite", cantidadAceite)
                                        put("marcaAceite", marcaAceite)
                                        put("filtroAceite", filtroAceite)
                                        put("filtroAire", filtroAire)
                                        put("filtroPolen", filtroPolen)
                                    }
                                    TipoServicio.FRENOS -> {
                                        put("tipoFrenos", tipoFrenos)
                                        put("pastillasFrenos", pastillasFrenos)
                                        put("discosFrenos", discosFrenos)
                                        put("liquidoFrenos", liquidoFrenos)
                                        put("balatas", balatas)
                                        put("rectificado", rectificado)
                                        put("gomas", gomas)
                                        put("alineacion", alineacion)
                                        put("balanceo", balanceo)
                                        put("amortiguacion", amortiguacion)
                                        put("regulacion", regulacion)
                                        put("mantencion", mantencion)
                                    }
                                    TipoServicio.PARABRISAS -> {
                                        put("tipoParabrisas", tipoParabrisas)
                                        put("modeloParabrisas", modeloParabrisas)
                                        put("descripcionParabrisas", descripcionParabrisas)
                                    }
                                    TipoServicio.TALLER -> {
                                        put("descripcionServicio", descripcionServicio)
                                    }
                                }
                            }

                            // Formatear la fecha para la base de datos
                            val fechaISO = try {
                                LocalDate.parse(fecha, DateTimeFormatter.ofPattern("dd/MM/yyyy")).format(DateTimeFormatter.ISO_DATE)
                            } catch (e: Exception) {
                                LocalDate.now().format(DateTimeFormatter.ISO_DATE)
                            }
                            val servicioActualizado = ServicioEntity(
                                id = serviceId,
                                vehiculoId = servicio?.vehiculoId ?: "",
                                tipo = selectedTipoServicio.name,
                                fecha = fechaISO,
                                fechaDate = LocalDate.parse(fechaISO),
                                kilometraje = kilometraje,
                                proximoCambio = proximoCambio,
                                detalles = detalles.toString(),
                                observaciones = when (selectedTipoServicio) {
                                    TipoServicio.ACEITE -> observacionesAceite
                                    TipoServicio.FRENOS -> observacionesFrenos
                                    TipoServicio.PARABRISAS -> observacionesParabrisas
                                    TipoServicio.TALLER -> observacionesTaller
                                },
                                tecnicoId = selectedTecnicoId,
                                costo = when (selectedTipoServicio) {
                                    TipoServicio.ACEITE -> costoServicioAceite
                                    TipoServicio.FRENOS -> costoServicioFrenos
                                    TipoServicio.PARABRISAS -> costoServicioParabrisas
                                    TipoServicio.TALLER -> costoServicioTaller
                                }
                            )

                            database.servicioDao().update(servicioActualizado)
                            showSuccessDialog = true
                        } catch (e: Exception) {
                            errorMessage = "Error al actualizar el servicio: ${e.message}"
                            showErrorDialog = true
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Cambios")
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Éxito") },
            text = { Text("Servicio actualizado correctamente") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSuccessDialog = false
                        navController.navigateUp()
                    }
                ) {
                    Text("Aceptar")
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

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar Servicio") },
            text = { Text("¿Está seguro que desea eliminar este servicio?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            servicio?.let {
                                database.servicioDao().delete(it)
                                showDeleteDialog = false
                                navController.navigateUp()
                            }
                        }
                    }
                ) {
                    Text("Eliminar")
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