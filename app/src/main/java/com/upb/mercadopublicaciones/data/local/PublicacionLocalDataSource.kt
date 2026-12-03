package com.upb.mercadopublicaciones.data.local

import kotlinx.coroutines.flow.Flow

/**
 * Fuente de datos LOCAL de publicaciones: la cache del muro y las publicaciones propias.
 * Es la unica clase que usa [PublicacionCacheDao] y [MiPublicacionDao].
 */
class PublicacionLocalDataSource(
    private val cacheDao: PublicacionCacheDao,
    private val misPublicacionesDao: MiPublicacionDao
) {

    // ----- Cache de JSONPlaceholder -----

    fun observarCache(): Flow<List<PublicacionCacheEntity>> = cacheDao.observarTodas()

    suspend fun obtenerDeCache(id: Int): PublicacionCacheEntity? = cacheDao.obtenerPorId(id)

    suspend fun contarCache(): Int = cacheDao.contar()

    suspend fun guardarEnCache(publicaciones: List<PublicacionCacheEntity>) =
        cacheDao.insertarTodas(publicaciones)

    // ----- Publicaciones creadas por el usuario -----

    fun observarMias(): Flow<List<MiPublicacionEntity>> = misPublicacionesDao.observarTodas()

    suspend fun obtenerMia(idLocal: Int): MiPublicacionEntity? = misPublicacionesDao.obtenerPorId(idLocal)

    suspend fun guardarMia(publicacion: MiPublicacionEntity): Long = misPublicacionesDao.insertar(publicacion)

    suspend fun eliminarMia(idLocal: Int) = misPublicacionesDao.eliminar(idLocal)
}
