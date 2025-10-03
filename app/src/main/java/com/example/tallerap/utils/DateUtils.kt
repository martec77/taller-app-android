package com.example.tallerap.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DateUtils {
    fun toIsoDate(fecha: String): String {
        return try {
            // Si ya está en ISO, no falla
            LocalDate.parse(fecha, DateTimeFormatter.ISO_DATE).format(DateTimeFormatter.ISO_DATE)
        } catch (e: Exception) {
            try {
                // Intentar parsear desde dd/MM/yyyy
                LocalDate.parse(fecha, DateTimeFormatter.ofPattern("dd/MM/yyyy")).format(DateTimeFormatter.ISO_DATE)
            } catch (e2: Exception) {
                // Si ambos fallan, usar la fecha actual
                LocalDate.now().format(DateTimeFormatter.ISO_DATE)
            }
        }
    }
} 