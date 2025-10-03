package com.example.tallerap.data.dao

import androidx.room.*
import com.example.tallerap.data.entities.ServicioEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import com.example.tallerap.data.entities.VehiculoEntity

@Dao
interface ServicioDao {
    @Query("SELECT * FROM servicios ORDER BY fecha DESC")
    fun getAll(): Flow<List<ServicioEntity>>

    @Query("SELECT * FROM servicios WHERE id = :id")
    suspend fun getById(id: String): ServicioEntity?

    @Query("SELECT * FROM servicios WHERE vehiculoId = :vehiculoId ORDER BY fecha DESC")
    fun getAllByVehiculo(vehiculoId: String): Flow<List<ServicioEntity>>

    @Query("SELECT * FROM servicios ORDER BY fecha DESC LIMIT 5")
    fun getServiciosRecientes(): Flow<List<ServicioEntity>>

    @Query("""
        SELECT COUNT(*) as cantidad, 
               CAST(strftime('%m', fecha) AS INTEGER) as mes,
               CAST(strftime('%Y', fecha) AS INTEGER) as anio
        FROM servicios 
        WHERE fechaDate >= :startDate AND fechaDate <= :endDate
        GROUP BY anio, mes
        ORDER BY anio, mes
    """)
    fun getServiciosPorMes(startDate: LocalDate, endDate: LocalDate): Flow<List<ServicioPorMes>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(servicio: ServicioEntity)

    @Update
    suspend fun update(servicio: ServicioEntity)

    @Delete
    suspend fun delete(servicio: ServicioEntity)

    @Query("UPDATE servicios SET recordatorio_enviado = :enviado WHERE id = :servicioId")
    suspend fun actualizarEstadoRecordatorio(servicioId: String, enviado: Boolean)

    @Query("SELECT COUNT(*) FROM servicios WHERE vehiculoId = :vehiculoId")
    fun getServicioCountByVehiculoId(vehiculoId: String): Flow<Int>
}

data class ServicioPorMes(
    val cantidad: Int,
    val mes: Int,
    val anio: Int
) 