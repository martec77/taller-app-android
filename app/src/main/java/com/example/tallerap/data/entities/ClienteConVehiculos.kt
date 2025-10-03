package com.example.tallerap.data.entities

import androidx.room.Embedded
import androidx.room.Relation

data class ClienteConVehiculos(
    @Embedded val cliente: ClienteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "clienteId"
    )
    val vehiculos: List<VehiculoEntity>
) 