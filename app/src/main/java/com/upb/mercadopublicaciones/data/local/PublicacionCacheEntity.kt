package com.upb.mercadopublicaciones.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla "publicaciones_cache": copia local del muro ya descargado de JSONPlaceholder. */
@Entity(tableName = "publicaciones_cache")
data class PublicacionCacheEntity(
    @PrimaryKey val id: Int,
    val usuarioId: Int,
    val titulo: String,
    val contenido: String
)
