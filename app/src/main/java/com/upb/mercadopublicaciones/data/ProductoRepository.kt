package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.remote.ProductoRemoteDataSource
import com.upb.mercadopublicaciones.model.ProductoDetalle
import com.upb.mercadopublicaciones.model.ProductoResumen
import com.upb.mercadopublicaciones.util.Resultado

/**
 * Repositorio de productos. Pide los datos al DataSource remoto, convierte los DTO a modelos
 * y los errores a [Resultado]. Los ViewModels solo ven modelos del dominio.
 */
class ProductoRepository(
    private val remoto: ProductoRemoteDataSource = ProductoRemoteDataSource()
) {

    suspend fun obtenerProductos(limite: Int, desplazamiento: Int): Resultado<List<ProductoResumen>> =
        llamarApi { remoto.obtenerProductos(limite, desplazamiento).map { it.aResumen() } }

    suspend fun obtenerProducto(id: Int): Resultado<ProductoDetalle> =
        llamarApi { remoto.obtenerProducto(id).aDetalle() }
}
