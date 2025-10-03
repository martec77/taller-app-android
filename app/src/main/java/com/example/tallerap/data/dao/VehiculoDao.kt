package com.example.tallerap.data.dao

import androidx.room.*
import com.example.tallerap.data.entities.VehiculoEntity
import kotlinx.coroutines.flow.Flow
import com.example.tallerap.data.entities.VehiculoConServiciosCount

@Dao
interface VehiculoDao {
    @Query("SELECT * FROM vehiculos ORDER BY marca, modelo")
    fun getAll(): Flow<List<VehiculoEntity>>

    @Query("SELECT * FROM vehiculos WHERE id = :id")
    suspend fun getById(id: String): VehiculoEntity?

    @Query("SELECT * FROM vehiculos WHERE id = :id")
    fun getByIdFlow(id: String): Flow<VehiculoEntity?>

    @Query("SELECT * FROM vehiculos WHERE clienteId = :clienteId ORDER BY marca, modelo")
    fun getByClienteId(clienteId: String): Flow<List<VehiculoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vehiculo: VehiculoEntity)

    @Update
    suspend fun update(vehiculo: VehiculoEntity)

    @Delete
    suspend fun delete(vehiculo: VehiculoEntity)

    @Query("SELECT * FROM vehiculos WHERE patente LIKE '%' || :query || '%'")
    fun searchVehiculos(query: String): Flow<List<VehiculoEntity>>

    @Query("SELECT * FROM vehiculos ORDER BY marca, modelo")
    fun getAllForAccentSearch(): Flow<List<VehiculoEntity>>

    @Query("""
        SELECT v.*, COUNT(s.id) AS servicioCount
        FROM vehiculos v
        LEFT JOIN servicios s ON v.id = s.vehiculoId
        WHERE v.clienteId = :clienteId
        GROUP BY v.id
        ORDER BY v.marca, v.modelo
    """)
    fun getVehiculosConServiciosCountByClienteId(clienteId: String): Flow<List<VehiculoConServiciosCount>>
} 