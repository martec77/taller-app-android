package com.example.tallerap.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppFunctionsHelpScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Funcionalidades de la Aplicación") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Bienvenido a la guía de funcionalidades de la aplicación del taller. Aquí te explicamos cómo puedes utilizar las diferentes secciones:",
                style = MaterialTheme.typography.bodyLarge
            )

            FunctionalityCard(
                title = "Inicio (Home)",
                description = "La pantalla principal donde puedes ver un resumen rápido de la actividad del taller y acceder a las principales secciones."
            )
            FunctionalityCard(
                title = "Clientes",
                description = "Gestiona la información de tus clientes. Puedes agregar nuevos clientes, ver sus detalles, editar su información y buscar clientes existentes. Desde aquí puedes acceder al detalle del cliente para ver sus vehículos."
            )
            FunctionalityCard(
                title = "Vehículos",
                description = "Administra los vehículos registrados. Puedes añadir nuevos vehículos, ver sus detalles y asociarlos a un cliente. Desde aquí puedes acceder al detalle del vehículo para ver sus servicios."
            )
            FunctionalityCard(
                title = "Servicios",
                description = "Registra y gestiona los servicios realizados a los vehículos. Puedes añadir nuevos servicios a un vehículo específico, ver el historial de servicios, editar detalles y registrar costos."
            )
            FunctionalityCard(
                title = "Historial de Servicios",
                description = "Consulta un historial completo de todos los servicios realizados. Desde aquí puedes filtrar, buscar y ver detalles de cada servicio."
            )
            FunctionalityCard(
                title = "Recordatorios de Servicios",
                description = "Gestiona y envía recordatorios automáticos, especialmente para el cambio de aceite. La aplicación te ayudará a mantener a tus clientes informados sobre el próximo mantenimiento de sus vehículos."
            )
            FunctionalityCard(
                title = "Compartir por WhatsApp",
                description = "Envía fácilmente el registro de un servicio completado a tus clientes a través de WhatsApp. Esta función permite compartir los detalles relevantes de un servicio de forma rápida y profesional."
            )
            FunctionalityCard(
                title = "Técnicos",
                description = "Gestiona la información de los técnicos que trabajan en el taller. Puedes añadir, editar y eliminar técnicos."
            )
            FunctionalityCard(
                title = "Configuración",
                description = "Personaliza la información de tu taller (nombre, dirección, contacto). También puedes cargar datos de prueba para experimentar con la aplicación."
            )
            FunctionalityCard(
                title = "Respaldo y Restauración de Base de Datos",
                description = "Gestiona tus datos. Puedes crear copias de seguridad de la base de datos y restaurarla desde un archivo de respaldo. ¡Es crucial para proteger tu información!"
            )
            FunctionalityCard(
                title = "Acerca de",
                description = "Encuentra información sobre la aplicación, su versión, derechos de autor y datos de contacto de soporte."
            )
            FunctionalityCard(
                title = "Ayuda",
                description = "La pantalla actual donde puedes encontrar Preguntas Frecuentes y opciones de contacto."
            )
        }
    }
}

@Composable
fun FunctionalityCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
} 