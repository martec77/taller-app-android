package com.example.tallerap

import android.app.Application
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.net.Uri
import android.preference.PreferenceManager
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import android.database.sqlite.SQLiteDatabase
import com.example.tallerap.data.AppDatabase
import android.os.Bundle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Toast

class TallerApplication : Application() {
    private val applicationScope = CoroutineScope(Dispatchers.IO)
    private var isAppClosing = false
    private var lastBackupTime = 0L
    private val MIN_BACKUP_INTERVAL = 5 * 60 * 1000 // 5 minutos en milisegundos
    private var database: AppDatabase? = null

    override fun onCreate() {
        super.onCreate()
        
        try {
            // Inicializar la base de datos
            database = AppDatabase.getDatabase(this)
            
            // Registrar el callback para cuando la app se cierra
            registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                    try {
                        // Asegurarse de que la base de datos esté inicializada
                        if (database == null) {
                            database = AppDatabase.getDatabase(activity.applicationContext)
                        }
                    } catch (e: Exception) {
                        Log.e("TallerApplication", "Error al inicializar la base de datos: ${e.message}", e)
                    }
                }
                
                override fun onActivityStarted(activity: Activity) {}
                override fun onActivityResumed(activity: Activity) {}
                override fun onActivityPaused(activity: Activity) {}
                override fun onActivityStopped(activity: Activity) {}
                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
                
                override fun onActivityDestroyed(activity: Activity) {
                    try {
                        // Solo realizar el respaldo si es la última actividad y no se ha realizado recientemente
                        if (isLastActivity() && !isAppClosing) {
                            val currentTime = System.currentTimeMillis()
                            if (currentTime - lastBackupTime > MIN_BACKUP_INTERVAL) {
                                isAppClosing = true
                                applicationScope.launch {
                                    realizarRespaldoAutomatico(applicationContext)
                                    lastBackupTime = currentTime
                                    isAppClosing = false
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("TallerApplication", "Error en onActivityDestroyed: ${e.message}", e)
                    }
                }
            })
        } catch (e: Exception) {
            Log.e("TallerApplication", "Error en onCreate: ${e.message}", e)
        }
    }

    override fun onTerminate() {
        try {
            database?.close()
        } catch (e: Exception) {
            Log.e("TallerApplication", "Error al cerrar la base de datos: ${e.message}", e)
        }
        super.onTerminate()
    }

    private fun isLastActivity(): Boolean {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val runningTasks = activityManager.getRunningTasks(1)
        return runningTasks[0].numActivities == 1
    }

    private suspend fun realizarRespaldoAutomatico(context: Context) = withContext(Dispatchers.IO) {
        try {
            // Obtener la URI de la carpeta de respaldo
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val backupFolderUri = prefs.getString("backup_folder_uri", null) ?: return@withContext

            val dbFile = context.getDatabasePath("taller_database")
            if (!dbFile.exists()) {
                Log.d("AutoBackup", "No hay base de datos para respaldar")
                return@withContext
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
                    Log.d("AutoBackup", "No hay datos para respaldar")
                    return@withContext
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
                    // Verificar que las tablas necesarias existen
                    val cursorTables = tempDb.rawQuery(
                        "SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'",
                        null
                    )
                    val tables = mutableListOf<String>()
                    while (cursorTables.moveToNext()) {
                        tables.add(cursorTables.getString(0))
                    }
                    cursorTables.close()

                    // Verificar si las tablas necesarias existen
                    val requiredTables = listOf("clientes", "servicios", "vehiculos", "taller_config")
                    val missingTables = requiredTables.filter { !tables.contains(it) }
                    
                    if (missingTables.isNotEmpty()) {
                        throw Exception("Faltan las siguientes tablas: ${missingTables.joinToString()}")
                    }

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

                    // Nombre fijo para el archivo de respaldo
                    val fileName = "taller_backup_auto.db"
                    
                    // Buscar y eliminar el archivo anterior si existe
                    val folderUri = Uri.parse(backupFolderUri)
                    val childrenUri = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(
                        folderUri,
                        android.provider.DocumentsContract.getTreeDocumentId(folderUri)
                    )
                    val cursor = context.contentResolver.query(
                        childrenUri,
                        arrayOf(
                            android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                            android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME
                        ),
                        null,
                        null,
                        null
                    )

                    try {
                        while (cursor?.moveToNext() == true) {
                            val docId = cursor.getString(0)
                            val displayName = cursor.getString(1)
                            if (displayName == fileName) {
                                // Eliminar el archivo anterior
                                android.provider.DocumentsContract.deleteDocument(
                                    context.contentResolver,
                                    android.provider.DocumentsContract.buildDocumentUriUsingTree(folderUri, docId)
                                )
                                break
                            }
                        }
                    } finally {
                        cursor?.close()
                    }

                    // Crear el nuevo archivo de respaldo
                    val backupDocUri = android.provider.DocumentsContract.createDocument(
                        context.contentResolver,
                        android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(
                            folderUri,
                            android.provider.DocumentsContract.getTreeDocumentId(folderUri)
                        ),
                        "application/octet-stream",
                        fileName
                    ) ?: throw Exception("No se pudo crear el archivo de respaldo automático")

                    // Escribir los datos en el archivo de respaldo
                    context.contentResolver.openOutputStream(backupDocUri)?.use { outputStream ->
                        FileInputStream(tempFile).use { input ->
                            input.copyTo(outputStream)
                        }
                    } ?: throw Exception("No se pudo escribir en el archivo de respaldo automático")

                    Log.d("AutoBackup", "Respaldo automático creado exitosamente: $fileName")
                    
                    // Mostrar mensaje de éxito
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            context,
                            "Respaldo automático creado exitosamente",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } finally {
                    tempDb.close()
                    tempFile.delete()
                }

            } catch (e: Exception) {
                Log.e("AutoBackup", "Error al realizar respaldo automático: ${e.message}")
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        "Error al realizar respaldo automático: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
                throw Exception("Error al realizar respaldo automático: ${e.message}")
            }

        } catch (e: Exception) {
            Log.e("AutoBackup", "Error en respaldo automático: ${e.message}")
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    "Error en respaldo automático: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
            throw Exception("Error en respaldo automático: ${e.message}")
        }
    }
} 