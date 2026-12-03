package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.local.PublicacionLocalDataSource
import com.upb.mercadopublicaciones.data.remote.PublicacionRemoteDataSource
import com.upb.mercadopublicaciones.model.Comentario
import com.upb.mercadopublicaciones.model.NuevaPublicacion
import com.upb.mercadopublicaciones.model.Publicacion
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Coordina las fuentes de datos de publicaciones (JSONPlaceholder + Room).
 * Igual que con los productos, la lista que se ve siempre sale de Room.
 */
class PublicacionRepository(
    private val remoto: PublicacionRemoteDataSource,
    private val local: PublicacionLocalDataSource
) {

    /** Mis publicaciones (las mas nuevas primero) + el muro guardado de JSONPlaceholder. */
    fun observarPublicaciones(): Flow<List<Publicacion>> =
        combine(local.observarMias(), local.observarCache()) { mias, cache ->
            mias.map { it.aModelo() } + cache.map { it.aModelo() }
        }

    suspend fun hayPublicacionesGuardadas(): Boolean = local.contarCache() > 0

    /** Pide la pagina siguiente (_start = lo ya guardado) y la guarda en Room. Devuelve cuantas llegaron. */
    suspend fun cargarSiguientePagina(limite: Int): Resultado<Int> = llamarApi {
        val inicio = local.contarCache()
        val nuevas = remoto.obtenerPublicaciones(inicio, limite).map { it.aModelo() }
        local.guardarEnCache(nuevas.map { it.aEntidadCache() })
        nuevas.size
    }

    /**
     * Primero busca en Room (funciona sin internet). Solo si no esta guardada la pide a la API.
     * Las publicaciones propias solo existen en Room (JSONPlaceholder no las guardo).
     */
    suspend fun obtenerPublicacion(id: Int, esPropia: Boolean): Resultado<Publicacion> {
        if (esPropia) {
            val mia = local.obtenerMia(id) ?: return Resultado.Error("La publicacion ya no existe.")
            return Resultado.Exito(mia.aModelo())
        }
        local.obtenerDeCache(id)?.let { return Resultado.Exito(it.aModelo()) }
        return llamarApi { remoto.obtenerPublicacion(id).aModelo() }
    }

    // Los comentarios no se guardan: se piden a la API cada vez.
    suspend fun obtenerComentarios(id: Int): Resultado<List<Comentario>> =
        llamarApi { remoto.obtenerComentarios(id).map { it.aModelo() } }

    /**
     * POST a JSONPlaceholder y, si responde bien, se GUARDA en Room:
     * asi la publicacion aparece en la lista aunque el servidor no la haya guardado.
     */
    suspend fun crearPublicacion(nueva: NuevaPublicacion): Resultado<Publicacion> = llamarApi {
        val respuesta = remoto.crearPublicacion(nueva.aRequest())
        val entidad = respuesta.aMiPublicacion()
        val idLocal = local.guardarMia(entidad)
        entidad.copy(idLocal = idLocal.toInt()).aModelo()
    }

    suspend fun eliminarPropia(idLocal: Int) = local.eliminarMia(idLocal)
}
