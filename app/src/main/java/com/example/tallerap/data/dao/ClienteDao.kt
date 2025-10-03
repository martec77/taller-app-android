package com.example.tallerap.data.dao

import androidx.room.*
import com.example.tallerap.data.entities.ClienteEntity
import com.example.tallerap.data.entities.ClienteConVehiculos
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {
    @Transaction
    @Query("SELECT * FROM clientes ORDER BY nombre")
    fun getClientesConVehiculos(): Flow<List<ClienteConVehiculos>>

    @Query("SELECT * FROM clientes ORDER BY nombre")
    fun getAll(): Flow<List<ClienteEntity>>

    @Query("SELECT * FROM clientes WHERE id = :id")
    suspend fun getById(id: String): ClienteEntity?

    @Query("SELECT * FROM clientes WHERE id = :id")
    fun getByIdFlow(id: String): Flow<ClienteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cliente: ClienteEntity)

    @Update
    suspend fun update(cliente: ClienteEntity)

    @Delete
    suspend fun delete(cliente: ClienteEntity)

    @Query("SELECT * FROM clientes WHERE nombre LIKE '%' || :query || '%' OR rut LIKE '%' || :query || '%' OR nombreEmpresa LIKE '%' || :query || '%' ORDER BY nombre")
    fun searchClientes(query: String): Flow<List<ClienteEntity>>

    // Buscar clientes por patente (relación con vehículos)
    @Query("SELECT c.* FROM clientes c INNER JOIN vehiculos v ON c.id = v.clienteId WHERE v.patente LIKE '%' || :patente || '%' GROUP BY c.id ORDER BY c.nombre")
    fun searchClientesPorPatente(patente: String): Flow<List<ClienteEntity>>

    // Nueva función para buscar clientes ignorando acentos
    @Query("SELECT * FROM clientes ORDER BY nombre")
    fun getAllForAccentSearch(): Flow<List<ClienteEntity>>
} 