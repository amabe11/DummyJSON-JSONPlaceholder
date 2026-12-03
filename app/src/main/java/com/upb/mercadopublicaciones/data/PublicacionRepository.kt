package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.remote.PublicacionRemoteDataSource
import com.upb.mercadopublicaciones.model.Comentario
import com.upb.mercadopublicaciones.model.NuevaPublicacion
import com.upb.mercadopublicaciones.model.Publicacion
import com.upb.mercadopublicaciones.util.Resultado

/**
 * Repositorio de publicaciones (JSONPlaceholder): lectura con GET y creacion con POST.
 */
class PublicacionRepository(
    private val remoto: PublicacionRemoteDataSource = PublicacionRemoteDataSource()
) {

    suspend fun obtenerPublicaciones(inicio: Int, limite: Int): Resultado<List<Publicacion>> =
        llamarApi { remoto.obtenerPublicaciones(inicio, limite).map { it.aModelo() } }

    suspend fun obtenerPublicacion(id: Int): Resultado<Publicacion> =
        llamarApi { remoto.obtenerPublicacion(id).aModelo() }

    suspend fun obtenerComentarios(id: Int): Resultado<List<Comentario>> =
        llamarApi { remoto.obtenerComentarios(id).map { it.aModelo() } }

    /** POST /posts. JSONPlaceholder responde como si la hubiera creado, pero no la guarda. */
    suspend fun crearPublicacion(nueva: NuevaPublicacion): Resultado<Publicacion> =
        llamarApi { remoto.crearPublicacion(nueva.aRequest()).aModelo().copy(esPropia = true) }
}
