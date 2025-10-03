package com.example.tallerap.data.dao

import androidx.room.*
import com.example.tallerap.data.entities.TallerConfigEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TallerConfigDao {
    @Query("SELECT * FROM taller_config WHERE id = 1")
    fun getConfig(): Flow<TallerConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: TallerConfigEntity)

    @Update
    suspend fun update(config: TallerConfigEntity)

    @Query("DELETE FROM taller_config")
    suspend fun deleteAll()
} 