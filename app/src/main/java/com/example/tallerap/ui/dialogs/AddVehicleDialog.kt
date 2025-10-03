package com.example.tallerap.ui.dialogs

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVehicleDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var patente by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    fun validarCampos(): Boolean {
        try {
            if (marca.isEmpty() || modelo.isEmpty() || patente.isEmpty() || anio.isEmpty()) {
                showError = true
                errorMessage = "Por favor complete todos los campos"
                return false
            }

            if (anio.toIntOrNull() == null) {
                showError = true
                errorMessage = "El año debe ser un número válido"
                return false
            }

            val anioNum = anio.toInt()
            val anioActual = Calendar.getInstance().get(Calendar.YEAR)
            if (anioNum < 1900 || anioNum > anioActual) {
                showError = true
                errorMessage = "El año debe estar entre 1900 y $anioActual"
                return false
            }

            if (patente.length < 5 || patente.length > 8) {
                showError = true
                errorMessage = "La patente debe tener entre 5 y 8 caracteres"
                return false
            }

            return true
        } catch (e: Exception) {
            Log.e("AddVehicleDialog", "Error en validación", e)
            showError = true
            errorMessage = "Error en la validación: ${e.message}"
            return false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar Vehículo") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = marca,
                    onValueChange = { 
                        marca = it.uppercase()
                        showError = false
                    },
                    label = { Text("Marca") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && marca.isEmpty(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = modelo,
                    onValueChange = { 
                        modelo = it.uppercase()
                        showError = false
                    },
                    label = { Text("Modelo") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && modelo.isEmpty(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = patente,
                    onValueChange = { 
                        patente = it.uppercase()
                        showError = false
                    },
                    label = { Text("Patente") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = showError && patente.isEmpty(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = anio,
                    onValueChange = { 
                        anio = it
                        showError = false
                    },
                    label = { Text("Año") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = showError && anio.isEmpty(),
                    singleLine = true
                )
                if (showError) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    try {
                        if (validarCampos()) {
                            onAdd(marca, modelo, patente, anio)
                        }
                    } catch (e: Exception) {
                        Log.e("AddVehicleDialog", "Error al confirmar", e)
                        showError = true
                        errorMessage = "Error al procesar: ${e.message}"
                    }
                }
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