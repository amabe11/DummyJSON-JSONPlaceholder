package com.upb.mercadopublicaciones.data.remote

import com.google.gson.annotations.SerializedName

/*
 * DTO de JSONPlaceholder.
 *
 * GET https://jsonplaceholder.typicode.com/posts?_start=0&_limit=20
 * [ { "userId": 1, "id": 1, "title": "sunt aut facere...", "body": "quia et suscipit..." }, ... ]
 */

// Lo que se RECIBE de /posts y /posts/{id}:
data class PublicacionDto(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)

// Lo que se RECIBE de /posts/{id}/comments:
data class ComentarioDto(
    val postId: Int,
    val id: Int,
    val name: String,
    val email: String,
    val body: String
)

// Lo que se ENVIA en el cuerpo del POST /posts. @SerializedName deja claro el nombre exacto que viaja en el JSON.
data class NuevaPublicacionRequest(
    @SerializedName("title") val titulo: String,
    @SerializedName("body") val contenido: String,
    @SerializedName("userId") val usuarioId: Int
)
