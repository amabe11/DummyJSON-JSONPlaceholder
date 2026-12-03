package com.upb.mercadopublicaciones.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PublicacionCacheDao {

    @Query("SELECT * FROM publicaciones_cache ORDER BY id ASC")
    fun observarTodas(): Flow<List<PublicacionCacheEntity>>

    // El detalle se abre desde Room: funciona sin internet.
    @Query("SELECT * FROM publicaciones_cache WHERE id = :id")
    suspend fun obtenerPorId(id: Int): PublicacionCacheEntity?

    // Cuantas hay guardadas: tambien es el "_start" de la siguiente pagina de la API.
    @Query("SELECT COUNT(*) FROM publicaciones_cache")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(publicaciones: List<PublicacionCacheEntity>)
}
