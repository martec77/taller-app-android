package com.example.tallerap.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tallerap.model.TipoServicio
import com.example.tallerap.data.entities.TecnicoEntity
import java.text.NumberFormat
import java.util.Locale

// Clase para la transformación visual de moneda
class CurrencyVisualTransformation(private val currencySymbol: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (text.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val cleanString = text.text.filter { it.isDigit() }
        if (cleanString.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val formattedString = try {
            val number = cleanString.toLong()
            // Usar NumberFormat para formatear con separador de miles
            val formatter = NumberFormat.getNumberInstance(Locale("es", "CL"))
            formatter.format(number)
        } catch (e: NumberFormatException) {
            cleanString // Fallback si la conversión falla (aunque filtramos no dígitos)
        }

        val result = AnnotatedString("$currencySymbol $formattedString")

        // Simple Identity mapping for now, can be improved for cursor position
        // This is a basic implementation; a more advanced one would map cursor positions accurately
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                // Estimate the transformed offset. This is a simplified version.
                // A proper implementation needs to calculate based on added characters (symbol, dots)
                val numDots = formattedString.count { it == '.' }
                return offset + currencySymbol.length + 1 + numDots // +1 for the space
            }

            override fun transformedToOriginal(offset: Int): Int {
                // Estimate the original offset. This is a simplified version.
                // A proper implementation needs to calculate based on added characters
                val offsetWithoutSymbolAndSpace = offset - currencySymbol.length - 1
                val numDotsBeforeOffset = result.text.take(offset).count { it == '.' }
                return if (offsetWithoutSymbolAndSpace - numDotsBeforeOffset > 0) offsetWithoutSymbolAndSpace - numDotsBeforeOffset else 0
            }
        }

        return TransformedText(result, offsetMapping)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceForm(
    selectedTipoServicio: TipoServicio,
    onTipoServicioChange: (TipoServicio) -> Unit,
    tecnicoSeleccionado: TecnicoEntity?,
    tecnicos: List<TecnicoEntity>,
    onTecnicoChange: (String) -> Unit,
    kilometraje: String,
    onKilometrajeChange: (String) -> Unit,
    proximoCambio: String,
    onProximoCambioChange: (String) -> Unit,
    costoServicio: String,
    onCostoServicioChange: (String) -> Unit,
    tipoAceite: String,
    onTipoAceiteChange: (String) -> Unit,
    cantidadAceite: String,
    onCantidadAceiteChange: (String) -> Unit,
    marcaAceite: String,
    onMarcaAceiteChange: (String) -> Unit,
    filtroAceite: String,
    onFiltroAceiteChange: (String) -> Unit,
    filtroAire: String,
    onFiltroAireChange: (String) -> Unit,
    filtroPolen: String,
    onFiltroPolenChange: (String) -> Unit,
    tipoFrenos: String,
    onTipoFrenosChange: (String) -> Unit,
    pastillasFrenos: String,
    onPastillasFrenosChange: (String) -> Unit,
    discosFrenos: String,
    onDiscosFrenosChange: (String) -> Unit,
    liquidoFrenos: String,
    onLiquidoFrenosChange: (String) -> Unit,
    balatas: Boolean,
    onBalatasChange: (Boolean) -> Unit,
    rectificado: Boolean,
    onRectificadoChange: (Boolean) -> Unit,
    gomas: Boolean,
    onGomasChange: (Boolean) -> Unit,
    alineacion: Boolean,
    onAlineacionChange: (Boolean) -> Unit,
    balanceo: Boolean,
    onBalanceoChange: (Boolean) -> Unit,
    amortiguacion: Boolean,
    onAmortiguacionChange: (Boolean) -> Unit,
    regulacion: Boolean,
    onRegulacionChange: (Boolean) -> Unit,
    mantencion: Boolean,
    onMantencionChange: (Boolean) -> Unit,
    tipoParabrisas: String,
    onTipoParabrisasChange: (String) -> Unit,
    modeloParabrisas: String,
    onModeloParabrisasChange: (String) -> Unit,
    descripcionParabrisas: String,
    onDescripcionParabrisasChange: (String) -> Unit,
    parabrisa: Boolean,
    onParabrisaChange: (Boolean) -> Unit,
    luneta: Boolean,
    onLunetaChange: (Boolean) -> Unit,
    piloto: Boolean,
    onPilotoChange: (Boolean) -> Unit,
    copiloto: Boolean,
    onCopilotoChange: (Boolean) -> Unit,
    pTraseraIzquierda: Boolean,
    onPTraseraIzquierdaChange: (Boolean) -> Unit,
    pTraseraDerecha: Boolean,
    onPTraseraDerechaChange: (Boolean) -> Unit,
    aletaTraseroIzquierdo: Boolean,
    onAletaTraseroIzquierdoChange: (Boolean) -> Unit,
    aletaTraseroDerecho: Boolean,
    onAletaTraseroDerechoChange: (Boolean) -> Unit,
    lateralTraseroIzquierdo: Boolean,
    onLateralTraseroIzquierdoChange: (Boolean) -> Unit,
    lateralTraseroDerecho: Boolean,
    onLateralTraseroDerechoChange: (Boolean) -> Unit,
    aletaDelanteroDerecho: Boolean,
    onAletaDelanteroDerechoChange: (Boolean) -> Unit,
    aletaDelanteroIzquierdo: Boolean,
    onAletaDelanteroIzquierdoChange: (Boolean) -> Unit,
    sunroof: Boolean,
    onSunroofChange: (Boolean) -> Unit,
    tipoSunroof: String,
    onTipoSunroofChange: (String) -> Unit,
    descripcionServicio: String,
    onDescripcionServicioChange: (String) -> Unit,
    observaciones: String,
    onObservacionesChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var expandedTecnico by remember { mutableStateOf(false) }
    var costoServicioSinFormato by remember { mutableStateOf("") }
    val formatoPesos = remember { NumberFormat.getCurrencyInstance(Locale("es", "CL")) }
    val currencyTransformation = remember { CurrencyVisualTransformation("$") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Tipo de Servicio (todos como chips horizontales)
        Row(
            modifier = Modifier.fillMaxWidth(),
            // Eliminar espaciado fijo para evitar corte de texto
            // horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TipoServicio.values().forEach { tipo ->
                FilterChip(
                    selected = selectedTipoServicio == tipo,
                    onClick = { onTipoServicioChange(tipo) },
                    label = { Text(tipo.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Técnico
        ExposedDropdownMenuBox(
            expanded = expandedTecnico,
            onExpandedChange = { expandedTecnico = it }
        ) {
            TextField(
                value = tecnicoSeleccionado?.nombre ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Técnico") },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Seleccionar técnico"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expandedTecnico,
                onDismissRequest = { expandedTecnico = false }
            ) {
                tecnicos.forEach { tecnico ->
                    DropdownMenuItem(
                        text = { Text(tecnico.nombre) },
                        onClick = {
                            onTecnicoChange(tecnico.id)
                            expandedTecnico = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Kilometraje
        TextField(
            value = kilometraje,
            onValueChange = onKilometrajeChange,
            label = { Text("Kilometraje") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Campos específicos según el tipo de servicio
        when (selectedTipoServicio) {
            TipoServicio.ACEITE -> {
                // Próximo Cambio (solo para aceite)
                TextField(
                    value = proximoCambio,
                    onValueChange = onProximoCambioChange,
                    label = { Text("Próximo Cambio (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Campos para servicio de aceite
                TextField(
                    value = tipoAceite,
                    onValueChange = onTipoAceiteChange,
                    label = { Text("Tipo de Aceite") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = cantidadAceite,
                    onValueChange = onCantidadAceiteChange,
                    label = { Text("Cantidad de Aceite") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = marcaAceite,
                    onValueChange = onMarcaAceiteChange,
                    label = { Text("Marca de Aceite") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = filtroAceite,
                    onValueChange = onFiltroAceiteChange,
                    label = { Text("Filtro de Aceite") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = filtroAire,
                    onValueChange = onFiltroAireChange,
                    label = { Text("Filtro de Aire") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = filtroPolen,
                    onValueChange = onFiltroPolenChange,
                    label = { Text("Filtro de Polen") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            TipoServicio.FRENOS -> {
                // Campos para servicio de frenos
                TextField(
                    value = tipoFrenos,
                    onValueChange = onTipoFrenosChange,
                    label = { Text("Tipo de Frenos") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = pastillasFrenos,
                    onValueChange = onPastillasFrenosChange,
                    label = { Text("Pastillas de Frenos") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = discosFrenos,
                    onValueChange = onDiscosFrenosChange,
                    label = { Text("Discos de Frenos") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = liquidoFrenos,
                    onValueChange = onLiquidoFrenosChange,
                    label = { Text("Líquido de Frenos") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Checkboxes para componentes de frenos
                var pastillas by remember { mutableStateOf(false) }
                var discos by remember { mutableStateOf(false) }
                var rectificado by remember { mutableStateOf(false) }
                var liquido by remember { mutableStateOf(false) }
                var balatas by remember { mutableStateOf(false) }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Checkbox(checked = pastillas, onCheckedChange = { pastillas = it })
                        Text("Pastillas")
                    }
                    Column {
                        Checkbox(checked = discos, onCheckedChange = { discos = it })
                        Text("Discos")
                    }
                    Column {
                        Checkbox(checked = rectificado, onCheckedChange = { rectificado = it })
                        Text("Rectificado")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Checkbox(checked = liquido, onCheckedChange = { liquido = it })
                        Text("Líquido")
                    }
                    Column {
                        Checkbox(checked = balatas, onCheckedChange = { balatas = it })
                        Text("Balatas")
                    }
                }
            }
            TipoServicio.PARABRISAS -> {
                var expandedParabrisas by remember { mutableStateOf(false) }
                var tipoParabrisas by remember { mutableStateOf("") }
                var modeloParabrisas by remember { mutableStateOf("") }
                var descripcionParabrisas by remember { mutableStateOf("") }
                var tipoSunroof by remember { mutableStateOf("") }
                var sunroof by remember { mutableStateOf(false) }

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

                ExposedDropdownMenuBox(
                    expanded = expandedParabrisas,
                    onExpandedChange = { expandedParabrisas = it }
                ) {
                    TextField(
                        value = modeloSeleccionado,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Modelo de Parabrisas") },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Seleccionar modelo de parabrisas"
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedParabrisas,
                        onDismissRequest = { expandedParabrisas = false }
                    ) {
                        modelosParabrisas.forEach { modelo ->
                            DropdownMenuItem(
                                text = { Text(modelo) },
                                onClick = {
                                    modeloSeleccionado = modelo
                                    expandedParabrisas = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = tipoParabrisas,
                    onValueChange = { tipoParabrisas = it },
                    label = { Text("Tipo de Parabrisas") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = modeloParabrisas,
                    onValueChange = { modeloParabrisas = it },
                    label = { Text("Modelo de Parabrisas") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = descripcionParabrisas,
                    onValueChange = { descripcionParabrisas = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Checkbox(
                            checked = sunroof,
                            onCheckedChange = { sunroof = it }
                        )
                        Text("Sunroof")
                    }
                }

                if (sunroof) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = tipoSunroof,
                        onValueChange = { tipoSunroof = it },
                        label = { Text("Tipo de Sunroof") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            TipoServicio.TALLER -> {
                // Campos para servicio de taller
                TextField(
                    value = descripcionServicio,
                    onValueChange = onDescripcionServicioChange,
                    label = { Text("Descripción del Servicio") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            else -> { /* Otros tipos de servicio */ }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Costo
        Column(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = costoServicio,
                onValueChange = onCostoServicioChange,
                label = { Text("Costo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Observaciones
        TextField(
            value = observaciones,
            onValueChange = onObservacionesChange,
            label = { Text("Observaciones") },
            modifier = Modifier.fillMaxWidth()
        )
    }
} 