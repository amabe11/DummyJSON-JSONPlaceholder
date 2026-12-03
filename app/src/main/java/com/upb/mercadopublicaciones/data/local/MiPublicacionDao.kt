package com.upb.mercadopublicaciones.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MiPublicacionDao {

    // Las mas nuevas primero.
    @Query("SELECT * FROM mis_publicaciones ORDER BY creadaEn DESC, idLocal DESC")
    fun observarTodas(): Flow<List<MiPublicacionEntity>>

    @Query("SELECT * FROM mis_publicaciones WHERE idLocal = :idLocal")
    suspend fun obtenerPorId(idLocal: Int): MiPublicacionEntity?

    // Devuelve el idLocal que genero SQLite.
    @Insert
    suspend fun insertar(publicacion: MiPublicacionEntity): Long

    @Query("DELETE FROM mis_publicaciones WHERE idLocal = :idLocal")
    suspend fun eliminar(idLocal: Int)
}
