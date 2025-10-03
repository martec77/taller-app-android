package com.example.tallerap.ui

import java.text.Normalizer
import java.util.regex.Pattern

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

// Función para normalizar acentos (remover acentos y convertir a minúsculas)
fun normalizarAcentos(texto: String): String {
    val normalized = Normalizer.normalize(texto, Normalizer.Form.NFD)
    val pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+")
    return pattern.matcher(normalized).replaceAll("").lowercase()
} 