package com.example.tallerap.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(navController: NavController) {
    var expandedFaq by remember { mutableStateOf<Int?>(null) }
    val faqs = listOf(
        FAQ(
            "¿Cómo puedo solicitar un servicio?",
            "Para solicitar un servicio, ve a la sección 'Servicios', selecciona el servicio que necesitas y haz clic en 'Solicitar servicio'. Luego, elige la fecha y hora que te convenga."
        ),
        FAQ(
            "¿Cómo puedo agregar un vehículo?",
            "Para agregar un vehículo, ve a la sección 'Vehículos' y haz clic en el botón '+' en la esquina superior derecha. Completa el formulario con los datos de tu vehículo."
        ),
        FAQ(
            "¿Cómo puedo cancelar una cita?",
            "Para cancelar una cita, ve a la sección 'Servicios', encuentra la cita que deseas cancelar y haz clic en 'Cancelar cita'."
        ),
        FAQ(
            "¿Qué métodos de pago aceptan?",
            "Aceptamos tarjetas de crédito/débito, PayPal y transferencia bancaria. Los pagos se realizan al momento de la prestación del servicio."
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ayuda") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Preguntas frecuentes
            Text(
                text = "Preguntas frecuentes",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))

            faqs.forEachIndexed { index, faq ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = faq.question,
                                style = MaterialTheme.typography.titleMedium
                            )
                            IconButton(
                                onClick = {
                                    expandedFaq = if (expandedFaq == index) null else index
                                }
                            ) {
                                Icon(
                                    if (expandedFaq == index) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = if (expandedFaq == index) "Contraer" else "Expandir"
                                )
                            }
                        }
                        if (expandedFaq == index) {
                            Text(
                                text = faq.answer,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ContactOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

data class FAQ(
    val question: String,
    val answer: String
) 