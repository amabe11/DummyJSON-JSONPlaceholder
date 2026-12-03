package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.local.ProductoLocalDataSource
import com.upb.mercadopublicaciones.data.remote.ProductoRemoteDataSource
import com.upb.mercadopublicaciones.model.ProductoDetalle
import com.upb.mercadopublicaciones.model.ProductoResumen
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Coordina las dos fuentes de datos del catalogo.
 *
 *   API --llena--> Room (cache) --Flow--> Repositorio --> ViewModel --> Pantalla
 *
 * Regla de oro (fuente unica de verdad): la pantalla nunca muestra lo que llega de la API;
 * siempre muestra lo que hay en Room. La API solo sirve para llenar Room.
 */
class ProductoRepository(
    private val remoto: ProductoRemoteDataSource,
    private val local: ProductoLocalDataSource
) {

    // La lista que ve el usuario: lo que haya guardado en Room, con o sin internet.
    fun observarProductos(): Flow<List<ProductoResumen>> =
        local.observarProductos().map { entidades -> entidades.map { it.aResumen() } }

    suspend fun hayProductosGuardados(): Boolean = local.contar() > 0

    /**
     * Pide la pagina que sigue a la API y la GUARDA en Room. No devuelve la lista:
     * Room la emite sola. Devuelve cuantos productos llegaron.
     */
    suspend fun cargarSiguientePagina(limite: Int): Resultado<Int> = llamarApi {
        val desplazamiento = local.contar() // lo ya guardado = punto de partida
        val nuevos = remoto.obtenerProductos(limite, desplazamiento).map { it.aResumen() }
        local.guardarTodos(nuevos.map { it.aEntidadCache() })
        nuevos.size
    }

    // El detalle (descripcion y galeria) se pide a la API al abrirlo.
    suspend fun obtenerProducto(id: Int): Resultado<ProductoDetalle> =
        llamarApi { remoto.obtenerProducto(id).aDetalle() }
}
