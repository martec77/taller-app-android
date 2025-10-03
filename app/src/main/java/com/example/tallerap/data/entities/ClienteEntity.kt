package com.example.tallerap.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "clientes")
data class ClienteEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val correo: String,
    val telefono: String,
    val nombreEmpresa: String = "",
    val rut: String = "",
    val fechaRegistro: String
) 