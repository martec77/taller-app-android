package com.example.tallerap.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "taller_config")
data class TallerConfigEntity(
    @PrimaryKey val id: Int = 1, // Solo tendremos una configuración
    val nombreTaller: String? = null,
    val direccion: String? = null,
    val telefono: String? = null,
    val paginaWeb: String? = null,
    val email: String? = null,
    val horarioAtencion: String? = null,
    val carpetaAutoguardado: String? = null
) 