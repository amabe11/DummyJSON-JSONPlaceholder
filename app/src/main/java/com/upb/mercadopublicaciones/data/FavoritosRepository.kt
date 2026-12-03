package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.local.FavoritoLocalDataSource
import com.upb.mercadopublicaciones.model.ProductoResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repositorio de favoritos: el "hermano" de ProductoRepository.
 * Uno habla con la base de datos y el otro con la API; los ViewModels solo ven modelos del dominio.
 */
class FavoritosRepository(private val local: FavoritoLocalDataSource) {

    fun observarFavoritos(): Flow<List<ProductoResumen>> =
        local.observarFavoritos().map { entidades -> entidades.map { it.aResumen() } }

    fun observarIds(): Flow<Set<Int>> =
        local.observarIds().map { ids -> ids.toSet() }

    suspend fun agregar(producto: ProductoResumen) = local.guardar(producto.aEntidadFavorito())

    suspend fun quitar(id: Int) = local.eliminar(id)
}
