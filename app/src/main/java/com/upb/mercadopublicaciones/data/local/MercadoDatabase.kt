package com.upb.mercadopublicaciones.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoritoEntity::class,
        ProductoCacheEntity::class,     // <- v2
        PublicacionCacheEntity::class,  // <- v2
        MiPublicacionEntity::class      // <- v2
    ],
    version = 2,                        // <- era 1
    exportSchema = true                 // el esquema de cada version queda en app/schemas
)
abstract class MercadoDatabase : RoomDatabase() {

    abstract fun favoritoDao(): FavoritoDao
    abstract fun productoCacheDao(): ProductoCacheDao
    abstract fun publicacionCacheDao(): PublicacionCacheDao
    abstract fun miPublicacionDao(): MiPublicacionDao

    companion object {
        @Volatile
        private var instancia: MercadoDatabase? = null

        /**
         * De la version 1 (solo favoritos) a la 2: crea las tres tablas nuevas y CONSERVA los favoritos.
         * El SQL describe cada tabla exactamente igual que su entidad (ver app/schemas/.../2.json).
         */
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `productos_cache` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`titulo` TEXT NOT NULL, " +
                        "`categoria` TEXT NOT NULL, " +
                        "`marca` TEXT, " +
                        "`precio` REAL NOT NULL, " +
                        "`descuentoPorcentaje` REAL NOT NULL, " +
                        "`calificacion` REAL NOT NULL, " +
                        "`stock` INTEGER NOT NULL, " +
                        "`miniaturaUrl` TEXT NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `publicaciones_cache` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`usuarioId` INTEGER NOT NULL, " +
                        "`titulo` TEXT NOT NULL, " +
                        "`contenido` TEXT NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `mis_publicaciones` (" +
                        "`idLocal` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`idRemoto` INTEGER NOT NULL, " +
                        "`usuarioId` INTEGER NOT NULL, " +
                        "`titulo` TEXT NOT NULL, " +
                        "`contenido` TEXT NOT NULL, " +
                        "`creadaEn` INTEGER NOT NULL)"
                )
            }
        }

        // Singleton: una sola instancia de la base de datos en toda la app.
        fun obtener(context: Context): MercadoDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    MercadoDatabase::class.java,
                    "mercado.db"
                )
                    .addMigrations(MIGRACION_1_2) // <- sin esto la app se cierra al actualizar desde la v1
                    .build()
                    .also { instancia = it }
            }
    }
}
