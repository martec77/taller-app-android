package com.example.tallerap.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tecnicos")
data class TecnicoEntity(
    @PrimaryKey
    val id: String,
    val nombre: String
) 