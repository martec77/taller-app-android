# Registro de Cambios

## [1.5] - 2024-12-19

### Añadido
- **WhatsApp Web**: Nueva opción para enviar mensajes usando WhatsApp Web en el navegador
- **Múltiples opciones de envío**: WhatsApp Web, WhatsApp App, SMS y copiar mensaje
- **Envío sin invitación**: WhatsApp Web permite enviar a números no registrados sin diálogo de invitación
- **SMS como alternativa**: Opción de envío por mensaje de texto
- **Copiar al portapapeles**: Función para copiar mensaje y enviarlo manualmente

### Mejorado
- **Diálogo de opciones**: Interfaz mejorada con múltiples opciones de envío
- **Detección automática**: Solo muestra opciones disponibles según apps instaladas
- **Manejo de errores**: Mejor gestión de errores en envío de mensajes

### Técnico
- Agregadas funciones `enviarPorWhatsAppWeb()`, `enviarPorSMS()`, `copiarMensajeAlPortapapeles()`
- Agregada función `isWhatsAppInstalled()` para detección de apps
- Nuevos permisos de SMS en AndroidManifest.xml
- Variables de estado adicionales para manejo de diálogos

## [1.4] - 2024-12-19

### Mejorado
- **Búsqueda sin acentos**: Implementada búsqueda que ignora acentos en nombres de clientes y vehículos
- **Búsqueda mejorada de clientes**: Ahora encuentra clientes aunque se busque sin acentos (ej: "Maria" encuentra "María")
- **Búsqueda mejorada de vehículos**: Búsqueda sin acentos en marca y modelo de vehículos
- **Función de normalización**: Agregada función `normalizarAcentos()` para manejo consistente de acentos

### Técnico
- Agregada función `normalizarAcentos()` en `Utils.kt`
- Modificado `ClienteDao.kt` con nueva función `getAllForAccentSearch()`
- Modificado `VehiculoDao.kt` con nueva función `getAllForAccentSearch()`
- Actualizada lógica de búsqueda en `ClientsScreen.kt` y `VehiclesScreen.kt`

## [1.3] - 2024-03-19

### Mejorado
- Implementado gráfico de estadísticas que muestra los últimos 12 meses desde el mes actual
- Añadido formato de fecha que incluye mes y año en el gráfico
- Mejorada la visualización de datos estadísticos

### Corregido
- Corregido el cálculo de meses para mostrar el período correcto
- Ajustada la lógica de ordenamiento de meses en el gráfico
- Resuelto problema de tipos en el cálculo de fechas

## [1.2] - 2024-03-18

### Añadido
- Implementado sistema de recordatorios para cambio de aceite
- Añadido campo recordatorio_enviado en la base de datos
- Integrado envío de mensajes de WhatsApp para recordatorios

### Mejorado
- Optimizada la interfaz de usuario para mostrar recordatorios
- Mejorado el sistema de notificaciones

## [1.1] - 2024-03-17

### Añadido
- Implementado sistema de respaldo de base de datos
- Añadida funcionalidad de importación/exportación
- Integrado sistema de gestión de técnicos

### Mejorado
- Optimizada la interfaz de usuario
- Mejorado el rendimiento general

## [1.0] - 2024-03-16

### Añadido
- Versión inicial del sistema
- Gestión de clientes
- Gestión de vehículos
- Gestión de servicios
- Interfaz de usuario básica 