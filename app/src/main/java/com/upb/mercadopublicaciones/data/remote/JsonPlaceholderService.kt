package com.upb.mercadopublicaciones.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints de JSONPlaceholder (baseUrl https://jsonplaceholder.typicode.com/). */
interface JsonPlaceholderService {

    /** Lista paginada: /posts?_start=0&_limit=20 (JSONPlaceholder pagina con _start y _limit). */
    @GET("posts")
    suspend fun obtenerPublicaciones(
        @Query("_start") inicio: Int,
        @Query("_limit") limite: Int
    ): List<PublicacionDto>

    /** Detalle: /posts/1 */
    @GET("posts/{id}")
    suspend fun obtenerPublicacion(@Path("id") id: Int): PublicacionDto

    /** Comentarios de una publicacion: /posts/1/comments */
    @GET("posts/{id}/comments")
    suspend fun obtenerComentarios(@Path("id") id: Int): List<ComentarioDto>

    /**
     * POST: el objeto se convierte a JSON y viaja en el cuerpo.
     * JSONPlaceholder responde 201 con el objeto y un id nuevo (siempre 101), pero NO lo guarda.
     */
    @POST("posts")
    suspend fun crearPublicacion(@Body publicacion: NuevaPublicacionRequest): PublicacionDto
}
