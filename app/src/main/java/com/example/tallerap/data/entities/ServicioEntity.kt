package com.example.tallerap.data.entities

import androidx.room.*
import java.time.LocalDate
import java.util.*

@Entity(
    tableName = "servicios",
    foreignKeys = [
        ForeignKey(
            entity = VehiculoEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehiculoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehiculoId")]
)
data class ServicioEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val tipo: String,
    val fecha: String,
    val fechaDate: LocalDate? = null,
    val kilometraje: String,
    val proximoCambio: String,
    val detalles: String,
    @ColumnInfo(name = "observaciones", defaultValue = "")
    val observaciones: String,
    val vehiculoId: String,
    val tecnicoId: String? = null,
    var costo: String = "",
    @ColumnInfo(name = "recordatorio_enviado", defaultValue = "0")
    var recordatorioEnviado: Boolean = false
) 