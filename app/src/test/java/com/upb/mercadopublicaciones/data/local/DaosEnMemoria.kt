package com.upb.mercadopublicaciones.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/*
 * DAOs falsos en memoria para probar los repositorios en la JVM (sin telefono).
 * Los DAO de Room son interfaces: aqui se implementan con un MutableStateFlow que emite
 * cada vez que la "tabla" cambia, igual que Room.
 */

class ProductoCacheDaoEnMemoria : ProductoCacheDao {
    val tabla = MutableStateFlow<Map<Int, ProductoCacheEntity>>(emptyMap())
    override fun observarTodos(): Flow<List<ProductoCacheEntity>> = tabla.map { it.values.sortedBy { p -> p.id } }
    override suspend fun contar(): Int = tabla.value.size
    override suspend fun insertarTodos(productos: List<ProductoCacheEntity>) {
        tabla.value = tabla.value + productos.associateBy { it.id }
    }
}

class PublicacionCacheDaoEnMemoria : PublicacionCacheDao {
    val tabla = MutableStateFlow<Map<Int, PublicacionCacheEntity>>(emptyMap())
    override fun observarTodas(): Flow<List<PublicacionCacheEntity>> = tabla.map { it.values.sortedBy { p -> p.id } }
    override suspend fun obtenerPorId(id: Int): PublicacionCacheEntity? = tabla.value[id]
    override suspend fun contar(): Int = tabla.value.size
    override suspend fun insertarTodas(publicaciones: List<PublicacionCacheEntity>) {
        tabla.value = tabla.value + publicaciones.associateBy { it.id }
    }
}

class MiPublicacionDaoEnMemoria : MiPublicacionDao {
    val tabla = MutableStateFlow<Map<Int, MiPublicacionEntity>>(emptyMap())
    private var siguienteId = 1
    override fun observarTodas(): Flow<List<MiPublicacionEntity>> =
        tabla.map { it.values.sortedWith(compareByDescending<MiPublicacionEntity> { p -> p.creadaEn }.thenByDescending { p -> p.idLocal }) }
    override suspend fun obtenerPorId(idLocal: Int): MiPublicacionEntity? = tabla.value[idLocal]
    override suspend fun insertar(publicacion: MiPublicacionEntity): Long {
        val conId = publicacion.copy(idLocal = siguienteId++)
        tabla.value = tabla.value + (conId.idLocal to conId)
        return conId.idLocal.toLong()
    }
    override suspend fun eliminar(idLocal: Int) { tabla.value = tabla.value - idLocal }
}

class FavoritoDaoEnMemoria : FavoritoDao {
    val tabla = MutableStateFlow<Map<Int, FavoritoEntity>>(emptyMap())
    override fun observarFavoritos(): Flow<List<FavoritoEntity>> =
        tabla.map { it.values.sortedByDescending { f -> f.agregadoEn } }
    override fun observarIdsFavoritos(): Flow<List<Int>> = tabla.map { it.keys.toList() }
    override suspend fun insertar(favorito: FavoritoEntity) { tabla.value = tabla.value + (favorito.id to favorito) }
    override suspend fun eliminarPorId(id: Int) { tabla.value = tabla.value - id }
}
