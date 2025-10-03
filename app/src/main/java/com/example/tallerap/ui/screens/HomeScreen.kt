package com.example.tallerap.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.model.Cliente
import com.example.tallerap.model.Vehiculo
import com.example.tallerap.navigation.Screen
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.ClienteEntity
import com.example.tallerap.data.entities.ClienteConVehiculos
import com.example.tallerap.data.entities.VehiculoEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.tallerap.data.entities.ServicioEntity
import com.example.tallerap.ui.components.BarChart
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.utils.ColorTemplate
import kotlinx.coroutines.flow.collectLatest
import android.util.Log
import android.widget.Toast
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClienteDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var nombreEmpresa by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }

    fun formatearTelefono(numero: String): String {
        // Eliminar cualquier carácter que no sea número
        return numero.replace(Regex("[^0-9]"), "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar Cliente") },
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
                    value = rut,
                    onValueChange = { rut = it },
                    label = { Text("RUT") },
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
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
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(nombre, correo, "+56$telefono", nombreEmpresa, rut) }
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditClienteDialog(
    cliente: ClienteEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var nombre by remember { mutableStateOf(cliente.nombre) }
    var correo by remember { mutableStateOf(cliente.correo) }
    var telefono by remember { 
        mutableStateOf(
            if (cliente.telefono.startsWith("+56")) cliente.telefono.substring(3) else cliente.telefono
        )
    }
    var nombreEmpresa by remember { mutableStateOf(cliente.nombreEmpresa) }
    var rut by remember { mutableStateOf(cliente.rut) }

    fun formatearTelefono(numero: String): String {
        // Eliminar cualquier carácter que no sea número
        return numero.replace(Regex("[^0-9]"), "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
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
                    value = rut,
                    onValueChange = { rut = it },
                    label = { Text("RUT") },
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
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
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(nombre, correo, "+56$telefono", nombreEmpresa, rut) }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    
    Log.d("HomeScreen", "Iniciando composición")
    
    var serviciosRecientes by remember { mutableStateOf<List<ServicioEntity>>(emptyList()) }
    var estadisticasServicios by remember { mutableStateOf(List(12) { 0f }) }
    var nombresMeses by remember { mutableStateOf<List<String>>(emptyList()) }
    var nombreTaller by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lastUpdate by remember { mutableStateOf(System.currentTimeMillis()) }

    // Efecto para escuchar actualizaciones de servicios
    LaunchedEffect(Unit) {
        AppDatabase.serviceUpdateFlow.collect {
            lastUpdate = System.currentTimeMillis()
        }
    }

    // Efecto para cargar datos
    LaunchedEffect(lastUpdate) {
        Log.d("HomeScreen", "Iniciando LaunchedEffect")
        try {
            // Cargar nombre del taller
            launch { // Lanzar una corrutina separada para este Flow
                Log.d("HomeScreen", "Intentando cargar configuración del taller")
                database.tallerConfigDao().getConfig().collect { config ->
                    nombreTaller = config?.nombreTaller?.takeIf { !it.isNullOrBlank() } ?: ""
                    Log.d("HomeScreen", "Nombre del taller cargado: $nombreTaller")
                }
            }
            
            Log.d("HomeScreen", "Configuración del taller - lanzamiento completado.")

            // Cargar servicios recientes
            launch { // Lanzar una corrutina separada para este Flow
                Log.d("HomeScreen", "Intentando cargar servicios recientes")
                database.servicioDao().getServiciosRecientes().collect { servicios ->
                    serviciosRecientes = servicios
                    Log.d("HomeScreen", "Servicios recientes cargados: ${servicios.size}")
                }
            }
            
            Log.d("HomeScreen", "Servicios recientes - lanzamiento completado.")

            // Cargar estadísticas de servicios por mes
            launch { // Lanzar una corrutina separada para este Flow
                val endDate = LocalDate.now()
                val startDate = endDate.minusMonths(11) // Últimos 12 meses
                Log.d("HomeScreen", "Cargando estadísticas desde $startDate hasta $endDate")
                
                // Verificar servicios en la base de datos
                val todosLosServicios = database.servicioDao().getAll().first()
                Log.d("HomeScreen", "Total servicios en BD: ${todosLosServicios.size}")
                
                // Cargar estadísticas por mes
                database.servicioDao().getServiciosPorMes(startDate, endDate).collectLatest { serviciosPorMes ->
                    Log.d("HomeScreen", "Servicios por mes obtenidos del DAO: ${serviciosPorMes.size}")
                    serviciosPorMes.forEach { 
                        Log.d("HomeScreen", "Servicio del DAO: Mes: ${it.mes}, Año: ${it.anio}, Cantidad: ${it.cantidad}")
                    }
                    
                    // Actualizar nombres de meses y estadísticas
                    val hoy = LocalDate.now()
                    val mesesTemp = mutableListOf<String>()
                    
                    // Generar los últimos 12 meses desde hoy en orden cronológico (del más antiguo al más reciente)
                    val startMonthForChart = hoy.minusMonths(11).withDayOfMonth(1)
                    for (i in 0 until 12) {
                        val fecha = startMonthForChart.plusMonths(i.toLong())
                        mesesTemp.add(fecha.format(DateTimeFormatter.ofPattern("MMM")))
                    }
                    // Asegurarse de que nombresMeses se actualice con la lista correcta
                    nombresMeses = mesesTemp
                    
                    // Actualizar estadísticas
                    val estadisticasTemp = MutableList(12) { 0 } // Usar lista temporal para evitar modificar la lista final durante el bucle
                    serviciosPorMes.forEach { estadistica ->
                        val fechaServicio = LocalDate.of(estadistica.anio, estadistica.mes, 1)
                        // Calcular meses desde el mes de inicio de la ventana de 12 meses
                        val mesesDesdeInicioVentana = ChronoUnit.MONTHS.between(startMonthForChart, fechaServicio).toInt()
                        
                        if (mesesDesdeInicioVentana >= 0 && mesesDesdeInicioVentana < 12) { // Asegurarse de que esté en el rango correcto
                            estadisticasTemp[mesesDesdeInicioVentana] = estadistica.cantidad
                            Log.d("HomeScreen", "Mapeando servicio: Mes: ${fechaServicio.format(DateTimeFormatter.ofPattern("MMM yyyy"))}, Cantidad: ${estadistica.cantidad} en posición: $mesesDesdeInicioVentana")
                        }
                    }
                    
                    // Convertir a lista de floats
                    val nuevasEstadisticas = estadisticasTemp.map { it.toFloat() }
                    
                    Log.d("HomeScreen", "*** DEBUG GRÁFICO FINAL ***")
                    Log.d("HomeScreen", "Meses generados para gráfico: $nombresMeses")
                    Log.d("HomeScreen", "Estadísticas generadas para gráfico: $nuevasEstadisticas")
                    Log.d("HomeScreen", "*** FIN DEBUG GRÁFICO FINAL ***")

                    estadisticasServicios = nuevasEstadisticas
                    
                    val totalServicios = nuevasEstadisticas.sum()
                    Log.d("HomeScreen", "Total servicios en los últimos 12 meses: $totalServicios")
                }
            }
            Log.d("HomeScreen", "Estadísticas por mes - lanzamiento completado.")

        } catch (e: Exception) {
            // Esta excepción atraparía errores en el bloque principal del LaunchedEffect, no dentro de los launch {}.
            // Los errores dentro de los launch {} se manejarían individualmente o causarían un crash si no se manejan.
            Log.e("HomeScreen", "ERROR general en LaunchedEffect", e)
            errorMessage = "Error al cargar datos: ${e.message}"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (nombreTaller.isNotBlank()) nombreTaller else "Taller Mecánico") },
                actions = {
                    var menuExpanded by remember { mutableStateOf(false) }
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Configuración") },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(Screen.Settings.route)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Settings, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Técnicos") },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(Screen.Tecnicos.route)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Build, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Respaldo") },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(Screen.ImportExportDB.route)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Cloud, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Acerca de") },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(Screen.About.route)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Info, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Ayuda") },
                            onClick = {
                                menuExpanded = false
                                navController.navigate(Screen.AppFunctionsHelp.route)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Info, contentDescription = null)
                            }
                        )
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
            // Accesos rápidos
            Text(
                text = "Accesos Rápidos",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Acceso a Clientes
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { navController.navigate(Screen.Clients.route) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Clientes",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Clientes",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Acceso a Vehículos
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { navController.navigate(Screen.Vehicles.route) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.DirectionsCar,
                            contentDescription = "Vehículos",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Vehículos",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // En su lugar, agrego un botón horizontal para historial de servicios
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { navController.navigate(Screen.ServicesHistory.route) },
                        modifier = Modifier
                            .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.List, contentDescription = "Historial de Servicios")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Historial de Servicios", style = MaterialTheme.typography.titleMedium)
                        }
            Spacer(modifier = Modifier.height(8.dp))

            // Estadísticas
            Text(
                text = "Estadísticas de Servicios",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    BarChartView(
                        estadisticas = estadisticasServicios,
                        nombresMeses = nombresMeses
                    )
                }
            }
        }
    }
}

@Composable
private fun BarChartView(
    estadisticas: List<Float>,
    nombresMeses: List<String>
) {
    Log.d("BarChartView", "Actualizando gráfico con ${estadisticas.size} valores")
    Log.d("BarChartView", "Valores: $estadisticas")
    Log.d("BarChartView", "Meses: $nombresMeses")
    
    // No renderizar si no hay nombres de meses cargados aún
    if (nombresMeses.isEmpty()) {
        Log.d("BarChartView", "Nombres de meses vacíos, no renderizando gráfico.")
        return // Salir si no hay datos de meses
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            factory = { context ->
                BarChart(context).apply {
                    description.isEnabled = false
                    setDrawGridBackground(false)
                    setDrawBarShadow(false)
                    setDrawValueAboveBar(true)
                    
                    // Configuración del eje X
                    xAxis.apply {
                        position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
                        granularity = 1f
                        setDrawGridLines(false)
                        valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(nombresMeses)
                        textSize = 12f
                        textColor = AndroidColor.BLACK
                        labelRotationAngle = -45f
                    }
                    
                    // Configuración del eje Y izquierdo
                    axisLeft.apply {
                        setDrawGridLines(true)
                        axisMinimum = 0f
                        textSize = 12f
                        textColor = AndroidColor.BLACK
                        setDrawAxisLine(true)
                        setDrawLabels(true)
                        setDrawGridLines(true)
                        gridColor = AndroidColor.LTGRAY
                        gridLineWidth = 0.5f
                    }
                    
                    // Deshabilitar eje Y derecho
                    axisRight.isEnabled = false
                    
                    // Configuración de la leyenda
                    legend.isEnabled = true
                    legend.textSize = 12f
                    legend.textColor = AndroidColor.BLACK
                    
                    // Configuración de interacción
                    setTouchEnabled(true)
                    setScaleEnabled(true)
                    setPinchZoom(false)
                    
                    // Configuración de animación
                    animateY(1000)
                    
                    // Configuración de margen
                    setExtraOffsets(10f, 10f, 10f, 10f)
                    
                    // Forzar redibujado
                    invalidate()
                }
            },
            update = { chart ->
                try {
                    val entries = estadisticas.mapIndexed { index, value ->
                        BarEntry(index.toFloat(), value)
                    }
                    Log.d("BarChartView", "Creando entradas: $entries")
                    
                    val dataSet = BarDataSet(entries, "Servicios por Mes").apply {
                        colors = listOf(
                            AndroidColor.rgb(64, 89, 128),
                            AndroidColor.rgb(149, 165, 124),
                            AndroidColor.rgb(217, 184, 162),
                            AndroidColor.rgb(191, 134, 134),
                            AndroidColor.rgb(179, 48, 80),
                            AndroidColor.rgb(64, 89, 128),
                            AndroidColor.rgb(149, 165, 124),
                            AndroidColor.rgb(217, 184, 162),
                            AndroidColor.rgb(191, 134, 134),
                            AndroidColor.rgb(179, 48, 80),
                            AndroidColor.rgb(64, 89, 128),
                            AndroidColor.rgb(149, 165, 124)
                        )
                        setDrawValues(true)
                        valueTextSize = 12f
                        valueTextColor = AndroidColor.BLACK
                        valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                            override fun getFormattedValue(value: Float): String {
                                return value.toInt().toString()
                            }
                        }
                    }
                    
                    val data = BarData(dataSet).apply {
                        barWidth = 0.7f
                    }
                    
                    chart.data = data
                    // Actualizar el valueFormatter del eje X aquí también para asegurar que se use la lista más reciente
                    chart.xAxis.valueFormatter = com.github.mikephil.charting.formatter.IndexAxisValueFormatter(nombresMeses)
                    chart.invalidate()
                    Log.d("BarChartView", "Gráfico actualizado exitosamente")
                } catch (e: Exception) {
                    Log.e("BarChartView", "ERROR al actualizar gráfico", e)
                }
            }
        )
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