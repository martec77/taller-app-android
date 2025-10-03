package com.example.tallerap.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.example.tallerap.utils.DateUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddServiceScreen(
    navController: NavController,
    vehicleId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    
    var selectedTipoServicio by remember { mutableStateOf(TipoServicio.TALLER) }
    var fecha by remember { mutableStateOf(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))) }
    var kilometraje by remember { mutableStateOf("") }
    var proximoCambio by remember { mutableStateOf("") }
    var selectedTecnicoId by remember { mutableStateOf<String?>(null) }
    var tecnicos by remember { mutableStateOf<List<TecnicoEntity>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var costoServicio by remember { mutableStateOf("") }
    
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
    var expandedModeloParabrisas by remember { mutableStateOf(false) }
    
    // Validar vehicleId
    LaunchedEffect(Unit) {
        if (vehicleId.isBlank()) {
            errorMessage = "ID de vehículo inválido"
            showErrorDialog = true
            return@LaunchedEffect
        }
        
        try {
            // Verificar si el vehículo existe
            val vehiculo = database.vehiculoDao().getById(vehicleId)
            if (vehiculo == null) {
                errorMessage = "Vehículo no encontrado"
                showErrorDialog = true
                return@LaunchedEffect
            }
            
            // Cargar técnicos
            database.tecnicoDao().getAll().collect { listaTecnicos ->
                tecnicos = listaTecnicos
                if (listaTecnicos.isNotEmpty()) {
                    selectedTecnicoId = listaTecnicos.first().id
                }
            }
        } catch (e: Exception) {
            errorMessage = "Error al cargar datos: ${e.message}"
            showErrorDialog = true
        }
    }

    // Función para validar el formulario
    fun validarFormulario(): Boolean {
        if (kilometraje.isBlank()) {
            errorMessage = "El kilometraje es obligatorio"
            showErrorDialog = true
            return false
        }
        
        // Validar que el kilometraje solo contenga números y puntos
        if (!kilometraje.all { it.isDigit() || it == '.' }) {
            errorMessage = "El kilometraje debe contener solo números y puntos"
            showErrorDialog = true
            return false
        }
        
        if (selectedTecnicoId == null) {
            errorMessage = "Debe seleccionar un técnico"
            showErrorDialog = true
            return false
        }
        
        // Validar que el costo solo contenga números y puntos
        if (costoServicio.isNotBlank() && !costoServicio.all { it.isDigit() || it == '.' }) {
            errorMessage = "El costo debe contener solo números y puntos"
            showErrorDialog = true
            return false
        }
        
        return true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Servicio") },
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

            // Campos específicos según el tipo de servicio
            when (selectedTipoServicio) {
                TipoServicio.ACEITE -> {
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
                                IconButton(onClick = { expandedModeloParabrisas = true }) {
                                    Icon(Icons.Default.ArrowDropDown, "Mostrar opciones")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = expandedModeloParabrisas,
                            onDismissRequest = { expandedModeloParabrisas = false }
                        ) {
                            modelosParabrisas.forEach { modelo ->
                                DropdownMenuItem(
                                    text = { Text(modelo) },
                                    onClick = {
                                        modeloSeleccionado = modelo
                                        expandedModeloParabrisas = false
                                        // Set corresponding boolean state
                                        parabrisa = (modelo == "Parabrisa")
                                        luneta = (modelo == "Luneta")
                                        piloto = (modelo == "Piloto")
                                        copiloto = (modelo == "Copiloto")
                                        pTraseraIzquierda = (modelo == "P. Trasera Izquierda")
                                        pTraseraDerecha = (modelo == "P. Trasera Derecha")
                                        aletaTraseroIzquierdo = (modelo == "Aleta Trasero Izquierdo")
                                        aletaTraseroDerecho = (modelo == "Aleta Trasero Derecho")
                                        lateralTraseroIzquierdo = (modelo == "Lateral Trasero Izquierdo")
                                        lateralTraseroDerecho = (modelo == "Lateral Trasero Derecho")
                                        aletaDelanteroDerecho = (modelo == "Aleta Delantero Derecho")
                                        aletaDelanteroIzquierdo = (modelo == "Aleta Delantero Izquierdo")
                                        sunroof = (modelo == "Sunroof")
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

            // Costo
            Text(
                text = "Costo",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            OutlinedTextField(
                value = when (selectedTipoServicio) {
                    TipoServicio.ACEITE -> costoServicioAceite
                    TipoServicio.FRENOS -> costoServicioFrenos
                    TipoServicio.PARABRISAS -> costoServicioParabrisas
                    TipoServicio.TALLER -> costoServicioTaller
                },
                onValueChange = { input ->
                    // Permitir solo números y puntos
                    if (input.all { it.isDigit() || it == '.' }) {
                        when (selectedTipoServicio) {
                            TipoServicio.ACEITE -> costoServicioAceite = input
                            TipoServicio.FRENOS -> costoServicioFrenos = input
                            TipoServicio.PARABRISAS -> costoServicioParabrisas = input
                            TipoServicio.TALLER -> costoServicioTaller = input
                        }
                    }
                },
                label = { Text("Costo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = when (selectedTipoServicio) {
                    TipoServicio.ACEITE -> observacionesAceite
                    TipoServicio.FRENOS -> observacionesFrenos
                    TipoServicio.PARABRISAS -> observacionesParabrisas
                    TipoServicio.TALLER -> observacionesTaller
                },
                onValueChange = { input ->
                    when (selectedTipoServicio) {
                        TipoServicio.ACEITE -> observacionesAceite = input
                        TipoServicio.FRENOS -> observacionesFrenos = input
                        TipoServicio.PARABRISAS -> observacionesParabrisas = input
                        TipoServicio.TALLER -> observacionesTaller = input
                    }
                },
                label = { Text("Observaciones") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                minLines = 3,
                maxLines = 5,
                placeholder = { Text("Ingrese observaciones adicionales sobre el servicio...") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (validarFormulario()) {
                        scope.launch {
                            try {
                                val fechaISO = DateUtils.toIsoDate(fecha)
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
                                        TipoServicio.TALLER -> {
                                            put("descripcionServicio", descripcionServicio)
                                        }
                                        TipoServicio.PARABRISAS -> {
                                            put("modeloParabrisas", modeloParabrisas)
                                            put("descripcionParabrisas", descripcionParabrisas)
                                            put("parabrisa", parabrisa)
                                            put("luneta", luneta)
                                            put("piloto", piloto)
                                            put("copiloto", copiloto)
                                            put("pTraseraIzquierda", pTraseraIzquierda)
                                            put("pTraseraDerecha", pTraseraDerecha)
                                            put("aletaTraseroIzquierdo", aletaTraseroIzquierdo)
                                            put("aletaTraseroDerecho", aletaTraseroDerecho)
                                            put("lateralTraseroIzquierdo", lateralTraseroIzquierdo)
                                            put("lateralTraseroDerecho", lateralTraseroDerecho)
                                            put("aletaDelanteroDerecho", aletaDelanteroDerecho)
                                            put("aletaDelanteroIzquierdo", aletaDelanteroIzquierdo)
                                            put("sunroof", sunroof)
                                            if (sunroof) {
                                                put("tipoSunroof", tipoSunroof)
                                            }
                                        }
                                    }
                                }

                                val servicio = ServicioEntity(
                                    vehiculoId = vehicleId,
                                    fecha = fechaISO,
                                    fechaDate = LocalDate.now(),
                                    tipo = selectedTipoServicio.name,
                                    kilometraje = kilometraje,
                                    proximoCambio = proximoCambio,
                                    costo = when (selectedTipoServicio) {
                                        TipoServicio.ACEITE -> costoServicioAceite
                                        TipoServicio.FRENOS -> costoServicioFrenos
                                        TipoServicio.PARABRISAS -> costoServicioParabrisas
                                        TipoServicio.TALLER -> costoServicioTaller
                                    },
                                    observaciones = when (selectedTipoServicio) {
                                        TipoServicio.ACEITE -> observacionesAceite
                                        TipoServicio.FRENOS -> observacionesFrenos
                                        TipoServicio.PARABRISAS -> observacionesParabrisas
                                        TipoServicio.TALLER -> observacionesTaller
                                    },
                                    detalles = detalles.toString()
                                )

                                database.servicioDao().insert(servicio)
                                AppDatabase.notifyServiceUpdate()
                                showSuccessDialog = true
                            } catch (e: Exception) {
                                errorMessage = "Error al crear el servicio: ${e.message}"
                                showErrorDialog = true
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Servicio")
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Éxito") },
            text = { Text("Servicio creado correctamente") },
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
            onDismissRequest = { 
                showErrorDialog = false
                if (errorMessage?.contains("ID de vehículo inválido") == true ||
                    errorMessage?.contains("Vehículo no encontrado") == true) {
                    navController.navigateUp()
                }
            },
            title = { Text("Error") },
            text = { Text(errorMessage ?: "Error desconocido") },
            confirmButton = {
                TextButton(onClick = { 
                    showErrorDialog = false
                    if (errorMessage?.contains("ID de vehículo inválido") == true ||
                        errorMessage?.contains("Vehículo no encontrado") == true) {
                        navController.navigateUp()
                    }
                }) {
                    Text("Aceptar")
                }
            }
        )
    }
} 