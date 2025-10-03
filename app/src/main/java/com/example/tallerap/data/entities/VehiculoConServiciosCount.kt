package com.example.tallerap.data.entities

import androidx.room.Embedded
import androidx.room.Relation

// Clase para combinar VehiculoEntity con el conteo de sus servicios
data class VehiculoConServiciosCount(
    @Embedded val vehiculo: VehiculoEntity,
    val servicioCount: Int
) 