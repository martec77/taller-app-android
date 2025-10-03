package com.example.tallerap.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.R
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import android.content.SharedPreferences
import android.preference.PreferenceManager
import android.content.Intent
import com.example.tallerap.data.AppDatabase
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.flow.first
import android.util.Log
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportExportDBScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var showImportConfirmationDialog by remember { mutableStateOf(false) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }

    // SharedPreferences para guardar el URI de la carpeta de respaldo
    val prefs = PreferenceManager.getDefaultSharedPreferences(context)
    var backupFolderUri by remember { mutableStateOf(prefs.getString("backup_folder_uri", "")) }

    // Launcher para seleccionar archivo de importación
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            // Crear un archivo temporal para leer el contenido
            val tempFile = File(context.cacheDir, "temp_import.db")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }

            // Obtener el resumen del respaldo en un coroutineScope
            scope.launch {
                try {
                    val (clientes, servicios) = getBackupSummary(context, tempFile)
                    if (clientes == 0 && servicios == 0) {
                        errorMessage = "El archivo seleccionado no contiene datos de clientes o servicios"
                    } else {
                        successMessage = "El archivo contiene $clientes clientes y $servicios servicios. ¿Desea continuar con la importación?"
                        showImportConfirmationDialog = true
                        pendingImportUri = uri
                    }
                } catch (e: Exception) {
                    if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                        errorMessage = "Error al verificar el archivo: ${e.message}"
                    }
                } finally {
                    tempFile.delete()
                }
            }
        }
    }

    // Launcher para seleccionar ubicación de exportación
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                try {
                    exportDatabase(context, it)
                    successMessage = "Base de datos exportada correctamente"
                    showSuccessDialog = true
                } catch (e: Exception) {
                    if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                        errorMessage = "Error al exportar la base de datos: ${e.message}"
                    }
                    showErrorDialog = true
                }
            }
        }
    }

    // Launcher para seleccionar carpeta de respaldo automático
    val backupFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri: Uri? ->
        uri?.let {
            // Solicitar permiso persistente
            context.contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            prefs.edit().putString("backup_folder_uri", it.toString()).apply()
            backupFolderUri = it.toString()
            successMessage = "Carpeta de respaldo automático seleccionada correctamente."
            showSuccessDialog = true
        }
    }

    // Efecto para cargar datos de respaldo
    LaunchedEffect(Unit) {
        try {
            // ... código de carga ...
        } catch (e: Exception) {
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                errorMessage = "Error al cargar datos: ${e.message}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Importar/Exportar Base de Datos", color = MaterialTheme.colorScheme.onPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onPrimary)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Gestión de Respaldos",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botón de Exportar
            Button(
                onClick = {
                    val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                    exportLauncher.launch("taller_backup_\${timestamp}.db")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(id = com.example.tallerap.R.drawable.ic_export),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Exportar Base de Datos")
            }

            // Botón de Importar
            Button(
                onClick = { importLauncher.launch("application/octet-stream") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(id = com.example.tallerap.R.drawable.ic_import),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Importar Base de Datos")
            }

            // Botón de Seleccionar carpeta de respaldo automático
            Button(
                onClick = { backupFolderLauncher.launch(null) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(id = com.example.tallerap.R.drawable.ic_export),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Seleccionar carpeta de respaldo automático")
            }

            if (!backupFolderUri.isNullOrEmpty()) {
                Text(
                    text = "Carpeta seleccionada: $backupFolderUri",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Nota: La importación reemplazará todos los datos actuales. Asegúrate de hacer una copia de seguridad antes de importar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Diálogo de confirmación de importación
        if (showImportConfirmationDialog) {
            AlertDialog(
                onDismissRequest = { showImportConfirmationDialog = false },
                title = { Text("Confirmar Importación") },
                text = { Text(successMessage) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showImportConfirmationDialog = false
                            pendingImportUri?.let { uri ->
                                scope.launch {
                                    try {
                                        importDatabase(context, uri)
                                        successMessage = "Base de datos importada correctamente. Reinicia la aplicación para ver los cambios."
                                        showSuccessDialog = true
                                    } catch (e: Exception) {
                                        if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                                            errorMessage = "Error al importar la base de datos: ${e.message}"
                                        }
                                        showErrorDialog = true
                                    }
                                }
                            }
                        }
                    ) {
                        Text("Importar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showImportConfirmationDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Diálogo de éxito
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                title = { Text("¡Éxito!") },
                text = { Text(successMessage) },
                confirmButton = {
                    TextButton(onClick = { showSuccessDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }

        // Diálogo de error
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
}

private suspend fun exportDatabase(context: Context, uri: Uri) {
    val dbFile = context.getDatabasePath("taller_database")
    if (!dbFile.exists()) {
        throw Exception("La base de datos no existe. Asegúrate de haber agregado datos antes de exportar.")
    }

    // Obtener la instancia de Room
    val database = AppDatabase.getDatabase(context)
    
    try {
        // Verificar si hay datos usando Room
        val numClientes = database.clienteDao().getAll().first().size
        val numServicios = database.servicioDao().getAll().first().size
        val numVehiculos = database.vehiculoDao().getAll().first().size

        Log.d("ExportDB", "Datos encontrados - Clientes: $numClientes, Servicios: $numServicios, Vehículos: $numVehiculos")

        if (numClientes == 0 && numServicios == 0 && numVehiculos == 0) {
            throw Exception("No hay datos para respaldar. Agrega clientes, servicios o vehículos antes de exportar.")
        }

        // Cerrar la base de datos de Room antes de copiar
        database.close()

        // Crear una copia temporal para verificar
        val tempFile = File(context.cacheDir, "temp_export.db")
        FileInputStream(dbFile).use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }

        // Verificar que la copia temporal es válida
        val tempDb = SQLiteDatabase.openDatabase(tempFile.path, null, SQLiteDatabase.OPEN_READONLY)
        try {
            val tempCursorClientes = tempDb.rawQuery("SELECT COUNT(*) FROM clientes", null)
            val tempCursorServicios = tempDb.rawQuery("SELECT COUNT(*) FROM servicios", null)
            val tempCursorVehiculos = tempDb.rawQuery("SELECT COUNT(*) FROM vehiculos", null)
            
            val tempNumClientes = if (tempCursorClientes.moveToFirst()) tempCursorClientes.getInt(0) else 0
            val tempNumServicios = if (tempCursorServicios.moveToFirst()) tempCursorServicios.getInt(0) else 0
            val tempNumVehiculos = if (tempCursorVehiculos.moveToFirst()) tempCursorVehiculos.getInt(0) else 0
            
            tempCursorClientes.close()
            tempCursorServicios.close()
            tempCursorVehiculos.close()

            Log.d("ExportDB", "Verificación temporal - Clientes: $tempNumClientes, Servicios: $tempNumServicios, Vehículos: $tempNumVehiculos")

            if (tempNumClientes != numClientes || tempNumServicios != numServicios || tempNumVehiculos != numVehiculos) {
                throw Exception("Error al verificar la copia de seguridad. Los datos no coinciden.")
            }

            // Exportar la base de datos
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                FileInputStream(tempFile).use { input ->
            input.copyTo(outputStream)
                }
            } ?: throw Exception("No se pudo crear el archivo de respaldo")

        } finally {
            tempDb.close()
            tempFile.delete()
        }

    } catch (e: Exception) {
        Log.e("ExportDB", "Error al exportar: ${e.message}")
        throw Exception("Error al exportar la base de datos: ${e.message}")
    }
}

private fun importDatabase(context: Context, uri: Uri) {
    val dbFile = context.getDatabasePath("taller_database")
    
    // Cerrar la base de datos antes de sobrescribir
    try {
        val db = AppDatabase.getDatabase(context)
        db.close()
        // Limpiar la instancia de la base de datos
        AppDatabase.clearDatabase(context)
    } catch (e: Exception) {
        throw IllegalArgumentException("Error al cerrar la base de datos actual: ${e.message}")
    }

    try {
    // Crear una copia temporal del archivo importado
    val tempFile = File(context.cacheDir, "temp_import.db")
    context.contentResolver.openInputStream(uri)?.use { inputStream ->
        FileOutputStream(tempFile).use { output ->
            inputStream.copyTo(output)
        }
        } ?: throw IllegalArgumentException("No se pudo leer el archivo de respaldo")

        // Abrir la base de datos de respaldo
        val backupDb = SQLiteDatabase.openDatabase(tempFile.path, null, SQLiteDatabase.OPEN_READONLY)
        
        try {
            // Obtener lista de todas las tablas
            val cursorTables = backupDb.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'",
                null
            )
            val tables = mutableListOf<String>()
            while (cursorTables.moveToNext()) {
                tables.add(cursorTables.getString(0))
            }
            cursorTables.close()

            Log.d("ImportDB", "Tablas encontradas: ${tables.joinToString()}")

            if (tables.isEmpty()) {
                throw IllegalArgumentException("La base de datos no contiene tablas.")
            }

            // Verificar si las tablas necesarias existen
            val requiredTables = listOf("clientes", "servicios", "vehiculos", "taller_config")
            val missingTables = requiredTables.filter { !tables.contains(it) }
            
            if (missingTables.isNotEmpty()) {
                throw IllegalArgumentException("Faltan las siguientes tablas en la base de datos: ${missingTables.joinToString()}. Tablas encontradas: ${tables.joinToString()}")
            }

            // Verificar datos en las tablas
            var clientes = 0
            var servicios = 0
            var vehiculos = 0

            try {
                // Verificar la estructura de la tabla clientes
                val cursorClientes = backupDb.rawQuery("PRAGMA table_info(clientes)", null)
                val columnasClientes = mutableListOf<String>()
                while (cursorClientes.moveToNext()) {
                    columnasClientes.add(cursorClientes.getString(1))
                }
                cursorClientes.close()

                Log.d("ImportDB", "Columnas de clientes: ${columnasClientes.joinToString()}")

                // Contar registros en clientes
                val cursorCountClientes = backupDb.rawQuery("SELECT COUNT(*) FROM clientes", null)
                if (cursorCountClientes.moveToFirst()) {
                    clientes = cursorCountClientes.getInt(0)
                }
                cursorCountClientes.close()

                Log.d("ImportDB", "Número de clientes: $clientes")

                // Verificar algunos registros de clientes
                val cursorSampleClientes = backupDb.rawQuery("SELECT * FROM clientes LIMIT 1", null)
                val tieneClientes = cursorSampleClientes.moveToFirst()
                if (tieneClientes) {
                    val columnNames = cursorSampleClientes.columnNames
                    Log.d("ImportDB", "Columnas en primer cliente: ${columnNames.joinToString()}")
                }
                cursorSampleClientes.close()

                if (!tieneClientes) {
                    throw IllegalArgumentException("La tabla 'clientes' existe pero no contiene registros.")
                }
            } catch (e: Exception) {
                throw IllegalArgumentException("Error al acceder a la tabla 'clientes': ${e.message}")
            }

            try {
                // Verificar la estructura de la tabla servicios
                val cursorServicios = backupDb.rawQuery("PRAGMA table_info(servicios)", null)
                val columnasServicios = mutableListOf<String>()
                while (cursorServicios.moveToNext()) {
                    columnasServicios.add(cursorServicios.getString(1))
                }
                cursorServicios.close()

                Log.d("ImportDB", "Columnas de servicios: ${columnasServicios.joinToString()}")

                // Contar registros en servicios
                val cursorCountServicios = backupDb.rawQuery("SELECT COUNT(*) FROM servicios", null)
                if (cursorCountServicios.moveToFirst()) {
                    servicios = cursorCountServicios.getInt(0)
                }
                cursorCountServicios.close()

                Log.d("ImportDB", "Número de servicios: $servicios")

                // Verificar algunos registros de servicios
                val cursorSampleServicios = backupDb.rawQuery("SELECT * FROM servicios LIMIT 1", null)
                val tieneServicios = cursorSampleServicios.moveToFirst()
                if (tieneServicios) {
                    val columnNames = cursorSampleServicios.columnNames
                    Log.d("ImportDB", "Columnas en primer servicio: ${columnNames.joinToString()}")
                }
                cursorSampleServicios.close()

                if (!tieneServicios) {
                    throw IllegalArgumentException("La tabla 'servicios' existe pero no contiene registros.")
                }
            } catch (e: Exception) {
                throw IllegalArgumentException("Error al acceder a la tabla 'servicios': ${e.message}")
            }

            try {
                // Verificar la estructura de la tabla vehiculos
                val cursorVehiculos = backupDb.rawQuery("PRAGMA table_info(vehiculos)", null)
                val columnasVehiculos = mutableListOf<String>()
                while (cursorVehiculos.moveToNext()) {
                    columnasVehiculos.add(cursorVehiculos.getString(1))
                }
                cursorVehiculos.close()

                Log.d("ImportDB", "Columnas de vehículos: ${columnasVehiculos.joinToString()}")

                // Contar registros en vehiculos
                val cursorCountVehiculos = backupDb.rawQuery("SELECT COUNT(*) FROM vehiculos", null)
                if (cursorCountVehiculos.moveToFirst()) {
                    vehiculos = cursorCountVehiculos.getInt(0)
                }
                cursorCountVehiculos.close()

                Log.d("ImportDB", "Número de vehículos: $vehiculos")
            } catch (e: Exception) {
                throw IllegalArgumentException("Error al acceder a la tabla 'vehiculos': ${e.message}")
            }

            if (clientes == 0 && servicios == 0 && vehiculos == 0) {
                throw IllegalArgumentException("Las tablas existen pero no contienen datos. Clientes: $clientes, Servicios: $servicios, Vehículos: $vehiculos")
            }

            // Si llegamos aquí, la base de datos es válida y tiene datos
    FileInputStream(tempFile).use { input ->
        FileOutputStream(dbFile).use { output ->
            input.copyTo(output)
        }
    }

            // Forzar la recreación de la instancia de la base de datos
            AppDatabase.getDatabase(context)

        } finally {
            backupDb.close()
    tempFile.delete()
        }

    } catch (e: Exception) {
        Log.e("ImportDB", "Error al importar: ${e.message}")
        throw IllegalArgumentException("Error al procesar la base de datos: ${e.message}")
    }
}

private fun isValidDatabase(file: File): Boolean {
    return try {
        // Verificar el header de SQLite
        FileInputStream(file).use { input ->
            val header = ByteArray(16)
            input.read(header)
            val headerStr = String(header)
            headerStr.startsWith("SQLite format")
        }
    } catch (e: Exception) {
        throw IllegalArgumentException("Error al verificar la base de datos: ${e.message}")
    }
}

// Función para contar clientes y servicios en un archivo de respaldo
private suspend fun getBackupSummary(context: Context, dbFile: File): Pair<Int, Int> {
    var numClientes = 0
    var numServicios = 0
    
    try {
        val db = SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY)
        try {
            // Verificar que las tablas necesarias existen
            val cursorTables = db.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'",
                null
            )
            val tables = mutableListOf<String>()
            while (cursorTables.moveToNext()) {
                tables.add(cursorTables.getString(0))
            }
            cursorTables.close()

            Log.d("ImportDB", "Tablas encontradas: ${tables.joinToString()}")

            // Verificar si las tablas necesarias existen
            val requiredTables = listOf("clientes", "servicios", "vehiculos", "taller_config")
            val missingTables = requiredTables.filter { !tables.contains(it) }
            
            if (missingTables.isNotEmpty()) {
                Log.e("ImportDB", "Faltan las siguientes tablas: ${missingTables.joinToString()}")
                return Pair(0, 0)
            }

            // Verificar datos en las tablas
            // Verificar clientes
        val cursorClientes = db.rawQuery("SELECT COUNT(*) FROM clientes", null)
        if (cursorClientes.moveToFirst()) {
                numClientes = cursorClientes.getInt(0)
        }
        cursorClientes.close()

            // Verificar servicios
        val cursorServicios = db.rawQuery("SELECT COUNT(*) FROM servicios", null)
        if (cursorServicios.moveToFirst()) {
                numServicios = cursorServicios.getInt(0)
        }
        cursorServicios.close()

            Log.d("ImportDB", "Resumen del respaldo - Clientes: $numClientes, Servicios: $numServicios")

        } finally {
        db.close()
        }
    } catch (e: Exception) {
        Log.e("ImportDB", "Error al verificar el respaldo: ${e.message}")
    }
    
    return Pair(numClientes, numServicios)
}

// Función para realizar respaldo automático
private suspend fun realizarRespaldoAutomatico(context: Context, folderUri: Uri) = withContext(Dispatchers.IO) {
    try {
        val dbFile = context.getDatabasePath("taller_database")
        if (!dbFile.exists()) {
            throw Exception("La base de datos no existe. Asegúrate de haber agregado datos antes de exportar.")
        }

        // Obtener la instancia de Room
        val database = AppDatabase.getDatabase(context)
        
        try {
            // Verificar si hay datos usando Room
            val numClientes = database.clienteDao().getAll().first().size
            val numServicios = database.servicioDao().getAll().first().size
            val numVehiculos = database.vehiculoDao().getAll().first().size

            Log.d("AutoBackup", "Datos encontrados - Clientes: $numClientes, Servicios: $numServicios, Vehículos: $numVehiculos")

            if (numClientes == 0 && numServicios == 0 && numVehiculos == 0) {
                throw Exception("No hay datos para respaldar. Agrega clientes, servicios o vehículos antes de exportar.")
            }

            // Cerrar la base de datos de Room antes de copiar
            database.close()

            // Crear una copia temporal para verificar
            val tempFile = File(context.cacheDir, "temp_auto_backup.db")
            FileInputStream(dbFile).use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }

            // Verificar que la copia temporal es válida
            val tempDb = SQLiteDatabase.openDatabase(tempFile.path, null, SQLiteDatabase.OPEN_READONLY)
            try {
                val tempCursorClientes = tempDb.rawQuery("SELECT COUNT(*) FROM clientes", null)
                val tempCursorServicios = tempDb.rawQuery("SELECT COUNT(*) FROM servicios", null)
                val tempCursorVehiculos = tempDb.rawQuery("SELECT COUNT(*) FROM vehiculos", null)
                
                val tempNumClientes = if (tempCursorClientes.moveToFirst()) tempCursorClientes.getInt(0) else 0
                val tempNumServicios = if (tempCursorServicios.moveToFirst()) tempCursorServicios.getInt(0) else 0
                val tempNumVehiculos = if (tempCursorVehiculos.moveToFirst()) tempCursorVehiculos.getInt(0) else 0
                
                tempCursorClientes.close()
                tempCursorServicios.close()
                tempCursorVehiculos.close()

                Log.d("AutoBackup", "Verificación temporal - Clientes: $tempNumClientes, Servicios: $tempNumServicios, Vehículos: $tempNumVehiculos")

                if (tempNumClientes != numClientes || tempNumServicios != numServicios || tempNumVehiculos != numVehiculos) {
                    throw Exception("Error al verificar la copia de seguridad. Los datos no coinciden.")
                }

                // Crear el archivo de respaldo automático
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                val backupFileName = "taller_backup_auto_${timestamp}.db"
                
                // Obtener el ID del documento de la carpeta
                val folderDocId = android.provider.DocumentsContract.getTreeDocumentId(folderUri)
                
                // Crear el documento en la carpeta seleccionada
                val backupDocUri = android.provider.DocumentsContract.createDocument(
                    context.contentResolver,
                    android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(folderUri, folderDocId),
                    "application/octet-stream",
                    backupFileName
                ) ?: throw Exception("No se pudo crear el archivo de respaldo automático")

                Log.d("AutoBackup", "Creando archivo de respaldo: $backupFileName")

                // Escribir los datos en el archivo de respaldo
                context.contentResolver.openOutputStream(backupDocUri)?.use { outputStream ->
                    FileInputStream(tempFile).use { input ->
                        input.copyTo(outputStream)
                    }
                } ?: throw Exception("No se pudo escribir en el archivo de respaldo automático")

                Log.d("AutoBackup", "Respaldo automático creado exitosamente: $backupFileName")

            } finally {
                tempDb.close()
                tempFile.delete()
            }

        } catch (e: Exception) {
            Log.e("AutoBackup", "Error al realizar respaldo automático: ${e.message}")
            throw Exception("Error al realizar respaldo automático: ${e.message}")
        }

    } catch (e: Exception) {
        Log.e("AutoBackup", "Error en respaldo automático: ${e.message}")
        throw Exception("Error en respaldo automático: ${e.message}")
    }
} 