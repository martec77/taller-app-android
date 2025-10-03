package com.example.tallerap.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.tallerap.data.AppDatabase
import com.example.tallerap.data.entities.TecnicoEntity
import kotlinx.coroutines.launch
import java.util.UUID
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TecnicosScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val database = remember { AppDatabase.getDatabase(context) }
    
    var tecnicos by remember { mutableStateOf<List<TecnicoEntity>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<TecnicoEntity?>(null) }
    var showDeleteConfirmation by remember { mutableStateOf<TecnicoEntity?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Efecto para cargar técnicos
    LaunchedEffect(Unit) {
        try {
            database.tecnicoDao().getAll().collect { lista ->
                tecnicos = lista
            }
        } catch (e: Exception) {
            if (e.message?.contains("coroutine scope left the composition", ignoreCase = true) != true) {
                errorMessage = "Error al cargar técnicos: ${e.message}"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Técnicos") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar Técnico")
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
            // Lista de técnicos
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tecnicos) { tecnico ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showEditDialog = tecnico }
                    ) {
                        ListItem(
                            headlineContent = { Text(tecnico.nombre) },
                            leadingContent = {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            },
                            trailingContent = {
                                IconButton(onClick = { showDeleteConfirmation = tecnico }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = Color.Red
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }

        // Diálogo de agregar técnico
        if (showAddDialog) {
            AddTecnicoDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { nombre ->
                    scope.launch {
                        try {
                            val tecnico = TecnicoEntity(
                                id = UUID.randomUUID().toString(),
                                nombre = nombre
                            )
                            database.tecnicoDao().insert(tecnico)
                            showAddDialog = false
                        } catch (e: Exception) {
                            errorMessage = "Error al agregar técnico: ${e.message}"
                        }
                    }
                }
            )
        }

        // Diálogo de editar técnico
        showEditDialog?.let { tecnico ->
            EditTecnicoDialog(
                tecnico = tecnico,
                onDismiss = { showEditDialog = null },
                onSave = { nombre ->
                    scope.launch {
                        try {
                            val tecnicoActualizado = tecnico.copy(nombre = nombre)
                            database.tecnicoDao().update(tecnicoActualizado)
                            showEditDialog = null
                        } catch (e: Exception) {
                            errorMessage = "Error al actualizar técnico: ${e.message}"
                        }
                    }
                }
            )
        }

        // Diálogo de confirmación de eliminación
        showDeleteConfirmation?.let { tecnico ->
            AlertDialog(
                onDismissRequest = { showDeleteConfirmation = null },
                title = { Text("Eliminar Técnico") },
                text = { Text("¿Está seguro de eliminar este técnico?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            scope.launch {
                                try {
                                    database.tecnicoDao().delete(tecnico)
                                    showDeleteConfirmation = null
                                } catch (e: Exception) {
                                    errorMessage = "Error al eliminar técnico: ${e.message}"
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
fun AddTecnicoDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar Técnico") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(nombre)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTecnicoDialog(
    tecnico: TecnicoEntity,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var nombre by remember { mutableStateOf(tecnico.nombre) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar Técnico") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(nombre)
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