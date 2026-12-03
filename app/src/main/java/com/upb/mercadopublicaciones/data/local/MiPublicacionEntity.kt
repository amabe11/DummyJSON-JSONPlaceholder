package com.upb.mercadopublicaciones.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "mis_publicaciones": lo que el usuario creo con POST.
 * JSONPlaceholder responde siempre id = 101 y no guarda nada, por eso:
 *  - la clave es un id LOCAL autoincremental,
 *  - el id que devolvio el servidor se guarda aparte en [idRemoto].
 */
@Entity(tableName = "mis_publicaciones")
data class MiPublicacionEntity(
    @PrimaryKey(autoGenerate = true) val idLocal: Int = 0,
    val idRemoto: Int,
    val usuarioId: Int,
    val titulo: String,
    val contenido: String,
    val creadaEn: Long = System.currentTimeMillis()
)
