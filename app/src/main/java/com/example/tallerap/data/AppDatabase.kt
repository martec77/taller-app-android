package com.example.tallerap.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.tallerap.data.dao.*
import com.example.tallerap.data.entities.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

@Database(
    entities = [
        ClienteEntity::class,
        VehiculoEntity::class,
        ServicioEntity::class,
        TallerConfigEntity::class,
        TecnicoEntity::class
    ],
    version = 10,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clienteDao(): ClienteDao
    abstract fun vehiculoDao(): VehiculoDao
    abstract fun servicioDao(): ServicioDao
    abstract fun tallerConfigDao(): TallerConfigDao
    abstract fun tecnicoDao(): TecnicoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        private val _serviceUpdateFlow = MutableSharedFlow<Unit>()
        val serviceUpdateFlow: SharedFlow<Unit> = _serviceUpdateFlow

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    // Crear tabla temporal con la nueva estructura
                    db.execSQL("""
                        CREATE TABLE IF NOT EXISTS vehiculos_temp (
                            id TEXT NOT NULL,
                            marca TEXT NOT NULL,
                            modelo TEXT NOT NULL,
                            patente TEXT NOT NULL,
                            clienteId TEXT NOT NULL,
                            anio TEXT NOT NULL DEFAULT '',
                            PRIMARY KEY (id),
                            FOREIGN KEY (clienteId) REFERENCES clientes(id) ON DELETE CASCADE
                        )
                    """)

                    // Copiar datos existentes a la tabla temporal
                    db.execSQL("""
                        INSERT INTO vehiculos_temp (id, marca, modelo, patente, clienteId, anio)
                        SELECT id, marca, modelo, patente, clienteId, '' as anio
                        FROM vehiculos
                    """)

                    // Eliminar tabla original
                    db.execSQL("DROP TABLE vehiculos")

                    // Renombrar tabla temporal a original
                    db.execSQL("ALTER TABLE vehiculos_temp RENAME TO vehiculos")

                    // Agregar las nuevas columnas a clientes
                    db.execSQL("ALTER TABLE clientes ADD COLUMN nombreEmpresa TEXT DEFAULT ''")
                    db.execSQL("ALTER TABLE clientes ADD COLUMN rut TEXT DEFAULT ''")
                    db.execSQL("ALTER TABLE clientes ADD COLUMN fechaRegistro TEXT NOT NULL DEFAULT '${LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}'")

                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error en migración: ${e.message}", e)
                    throw e
                }
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE servicios ADD COLUMN fechaDate INTEGER")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Agregar índices para mejorar el rendimiento
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_vehiculos_clienteId` ON `vehiculos` (`clienteId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_servicios_vehiculoId` ON `servicios` (`vehiculoId`)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Recrear la tabla de técnicos con la estructura correcta
                db.execSQL("DROP TABLE IF EXISTS tecnicos")
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS tecnicos (
                        id TEXT NOT NULL,
                        nombre TEXT NOT NULL,
                        PRIMARY KEY (id)
                    )
                """)
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE taller_config ADD COLUMN carpetaAutoguardado TEXT")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE servicios ADD COLUMN costo REAL NOT NULL DEFAULT 0.0")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    // Crear tabla temporal con la nueva estructura
                    db.execSQL("""
                        CREATE TABLE IF NOT EXISTS servicios_temp (
                            id TEXT NOT NULL,
                            tipo TEXT NOT NULL,
                            fecha TEXT NOT NULL,
                            fechaDate INTEGER,
                            kilometraje TEXT NOT NULL,
                            proximoCambio TEXT NOT NULL,
                            detalles TEXT NOT NULL,
                            observaciones TEXT NOT NULL DEFAULT '',
                            vehiculoId TEXT NOT NULL,
                            tecnicoId TEXT,
                            costo TEXT NOT NULL DEFAULT '',
                            recordatorio_enviado INTEGER NOT NULL DEFAULT 0,
                            PRIMARY KEY (id),
                            FOREIGN KEY (vehiculoId) REFERENCES vehiculos(id) ON DELETE CASCADE
                        )
                    """)
                    
                    // Copiar datos existentes y actualizar fechaDate
                    db.execSQL("""
                        INSERT INTO servicios_temp 
                        SELECT 
                            id, 
                            tipo, 
                            fecha, 
                            CASE 
                                WHEN fechaDate IS NULL THEN strftime('%s', substr(fecha, 1, 4) || '-' || substr(fecha, 6, 2) || '-' || substr(fecha, 9, 2)) / 86400
                                ELSE fechaDate 
                            END as fechaDate,
                            kilometraje, 
                            proximoCambio, 
                            detalles, 
                            observaciones, 
                            vehiculoId, 
                            tecnicoId, 
                            costo, 
                            0
                        FROM servicios
                    """)
                    
                    // Eliminar tabla original y renombrar la temporal
                    db.execSQL("DROP TABLE servicios")
                    db.execSQL("ALTER TABLE servicios_temp RENAME TO servicios")
                    
                    // Recrear índices
                    db.execSQL("CREATE INDEX IF NOT EXISTS `index_servicios_vehiculoId` ON `servicios` (`vehiculoId`)")
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error en migración 8_9: ${e.message}", e)
                    throw e
                }
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                try {
                    // Actualizar fechaDate para todos los servicios existentes
                    db.execSQL("""
                        UPDATE servicios 
                        SET fechaDate = strftime('%s', substr(fecha, 1, 4) || '-' || substr(fecha, 6, 2) || '-' || substr(fecha, 9, 2)) / 86400
                        WHERE fechaDate IS NULL OR fechaDate = 0
                    """)
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error en migración 9_10: ${e.message}", e)
                    throw e
                }
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                try {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "taller_database"
                    )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10
                    )
                    .fallbackToDestructiveMigration()
                    .build()
                    
                    INSTANCE = instance
                    instance
                } catch (e: Exception) {
                    android.util.Log.e("AppDatabase", "Error al inicializar la base de datos: ${e.message}", e)
                    throw e
                }
            }
        }

        fun clearDatabase(context: Context) {
            try {
                // Cerrar la base de datos si está abierta
                INSTANCE?.close()
                INSTANCE = null

                // Eliminar la base de datos
                context.deleteDatabase("taller_database")

                // Eliminar archivos de base de datos adicionales
                val dbFile = context.getDatabasePath("taller_database")
                if (dbFile.exists()) {
                    dbFile.delete()
                }
                
                // Eliminar archivos de journal
                val journalFile = context.getDatabasePath("taller_database-journal")
                if (journalFile.exists()) {
                    journalFile.delete()
                }

                android.util.Log.i("AppDatabase", "Base de datos limpiada exitosamente")
            } catch (e: Exception) {
                android.util.Log.e("AppDatabase", "Error al limpiar la base de datos: ${e.message}", e)
                throw e
            }
        }

        suspend fun notifyServiceUpdate() {
            try {
                _serviceUpdateFlow.emit(Unit)
            } catch (e: Exception) {
                android.util.Log.e("AppDatabase", "Error al notificar actualización de servicio: ${e.message}", e)
            }
        }
    }
} 