package com.upb.mercadopublicaciones.data.remote

/**
 * Fuente de datos REMOTA de productos: la unica clase que habla con DummyJSON.
 * Devuelve los DTO tal cual llegan; convertirlos y atrapar errores es trabajo del repositorio.
 */
class ProductoRemoteDataSource(
    private val api: DummyJsonService = RetrofitClient.productosApi
) {

    suspend fun obtenerProductos(limite: Int, desplazamiento: Int): List<ProductoDto> =
        api.obtenerProductos(limite, desplazamiento).products

    suspend fun obtenerProducto(id: Int): ProductoDto = api.obtenerProducto(id)
}
