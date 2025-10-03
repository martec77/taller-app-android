package com.example.tallerap.data.dao

import androidx.room.*
import com.example.tallerap.data.entities.TecnicoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TecnicoDao {
    @Query("SELECT * FROM tecnicos ORDER BY nombre ASC")
    fun getAll(): Flow<List<TecnicoEntity>>

    @Query("SELECT * FROM tecnicos WHERE id = :id")
    suspend fun getById(id: String): TecnicoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tecnico: TecnicoEntity)

    @Update
    suspend fun update(tecnico: TecnicoEntity)

    @Delete
    suspend fun delete(tecnico: TecnicoEntity)

    @Query("SELECT * FROM tecnicos WHERE nombre LIKE '%' || :query || '%'")
    fun searchTecnicos(query: String): Flow<List<TecnicoEntity>>
} 