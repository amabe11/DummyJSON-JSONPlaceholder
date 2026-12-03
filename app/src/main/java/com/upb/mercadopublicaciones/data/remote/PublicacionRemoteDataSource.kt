package com.upb.mercadopublicaciones.data.remote

/**
 * Fuente de datos REMOTA de publicaciones: la unica clase que habla con JSONPlaceholder.
 * Devuelve los DTO tal cual llegan; convertirlos y atrapar errores es trabajo del repositorio.
 */
class PublicacionRemoteDataSource(
    private val api: JsonPlaceholderService = RetrofitClient.publicacionesApi
) {

    suspend fun obtenerPublicaciones(inicio: Int, limite: Int): List<PublicacionDto> =
        api.obtenerPublicaciones(inicio, limite)

    suspend fun obtenerPublicacion(id: Int): PublicacionDto = api.obtenerPublicacion(id)

    suspend fun obtenerComentarios(id: Int): List<ComentarioDto> = api.obtenerComentarios(id)

    suspend fun crearPublicacion(request: NuevaPublicacionRequest): PublicacionDto =
        api.crearPublicacion(request)
}
