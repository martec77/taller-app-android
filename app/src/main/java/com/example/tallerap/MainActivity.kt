package com.example.tallerap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.TallerConfigEntity
import com.example.tallerap.navigation.AppNavigation
import com.example.tallerap.ui.theme.TallerAPTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import android.content.SharedPreferences
import android.preference.PreferenceManager
import android.net.Uri
import java.io.FileInputStream
import java.io.OutputStream
import android.widget.Toast
import java.io.FileOutputStream
import android.content.Intent
import android.app.Activity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.activity.compose.rememberLauncherForActivityResult
import android.util.Log
import java.io.File
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color
import android.content.pm.ActivityInfo

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            // Configurar las barras del sistema
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
            
            // Establecer colores de las barras del sistema
            window.statusBarColor = Color(0xFF1E1E1E).hashCode()
            window.navigationBarColor = Color(0xFF1E1E1E).hashCode()

            // Inicializar la base de datos
            AppDatabase.getDatabase(applicationContext)

            setContent {
                TallerAPTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppNavigation()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error en onCreate: ${e.message}", e)
            Toast.makeText(this, "Error al iniciar la aplicación: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            // Asegurarse de que la base de datos esté inicializada
            CoroutineScope(Dispatchers.IO).launch {
                AppDatabase.getDatabase(applicationContext)
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error en onResume: ${e.message}", e)
        }
    }

    override fun onStop() {
        super.onStop()
        // Respaldo automático de la base de datos
        val prefs = PreferenceManager.getDefaultSharedPreferences(this)
        val backupFolderUri = prefs.getString("backup_folder_uri", null)
        if (!backupFolderUri.isNullOrEmpty()) {
            try {
                val dbFile = this.getDatabasePath("taller_database")
                val resolver = contentResolver
                val folderUri = Uri.parse(backupFolderUri)
                val fileName = "taller_backup_auto.db"
                
                // Buscar y eliminar el archivo anterior si existe
                val childrenUri = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(
                    folderUri, android.provider.DocumentsContract.getTreeDocumentId(folderUri)
                )
                val cursor = resolver.query(childrenUri, arrayOf(
                    android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME
                ), null, null, null)
                
                try {
                    while (cursor?.moveToNext() == true) {
                        val docId = cursor.getString(0)
                        val displayName = cursor.getString(1)
                        if (displayName == fileName) {
                            // Eliminar el archivo anterior
                            android.provider.DocumentsContract.deleteDocument(
                                resolver,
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
                    resolver,
                    android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(
                        folderUri,
                        android.provider.DocumentsContract.getTreeDocumentId(folderUri)
                    ),
                    "application/octet-stream",
                    fileName
                ) ?: return

                // Copiar la base de datos al archivo de respaldo
                resolver.openOutputStream(backupDocUri)?.use { outputStream ->
                    FileInputStream(dbFile).use { input ->
                        input.copyTo(outputStream)
                    }
                }

                // Mostrar mensaje de éxito
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Respaldo automático creado exitosamente",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("AutoBackup", "Error al realizar respaldo automático: ${e.message}")
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Error al realizar respaldo automático: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}