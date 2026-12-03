package com.upb.mercadopublicaciones.model

/**
 * Modelo del dominio: una publicacion de JSONPlaceholder (/posts).
 * [esPropia] = true cuando la creo el usuario desde la app (POST).
 */
data class Publicacion(
    val id: Int,
    val usuarioId: Int,
    val titulo: String,
    val contenido: String,
    val esPropia: Boolean = false
)

/** Un comentario de una publicacion (/posts/{id}/comments). */
data class Comentario(
    val id: Int,
    val publicacionId: Int,
    val nombre: String,
    val email: String,
    val contenido: String
)

/** Lo que el usuario escribe en el formulario antes de enviarlo con POST. */
data class NuevaPublicacion(
    val titulo: String,
    val contenido: String,
    val usuarioId: Int = USUARIO_APP
) {
    /** Devuelve el mensaje de error del formulario, o null si se puede enviar. */
    fun validar(): String? = when {
        titulo.isBlank() -> "El titulo no puede estar vacio."
        titulo.trim().length < MIN_TITULO -> "El titulo debe tener al menos $MIN_TITULO caracteres."
        contenido.isBlank() -> "El contenido no puede estar vacio."
        else -> null
    }

    companion object {
        const val MIN_TITULO = 3
        /** JSONPlaceholder tiene usuarios del 1 al 10: la app publica como el usuario 1. */
        const val USUARIO_APP = 1
    }
}
