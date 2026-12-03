package com.upb.mercadopublicaciones.data.local

import kotlinx.coroutines.flow.Flow

/** Fuente de datos LOCAL del catalogo: la unica clase que usa [ProductoCacheDao]. */
class ProductoLocalDataSource(private val cacheDao: ProductoCacheDao) {

    fun observarProductos(): Flow<List<ProductoCacheEntity>> = cacheDao.observarTodos()

    suspend fun contar(): Int = cacheDao.contar()

    suspend fun guardarTodos(productos: List<ProductoCacheEntity>) = cacheDao.insertarTodos(productos)
}
