package com.example.tallerap.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Index
import java.util.UUID

@Entity(
    tableName = "vehiculos",
    foreignKeys = [
        ForeignKey(
            entity = ClienteEntity::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("clienteId")]
)
data class VehiculoEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val clienteId: String,
    val marca: String,
    val modelo: String,
    val patente: String,
    val anio: String = ""
) 