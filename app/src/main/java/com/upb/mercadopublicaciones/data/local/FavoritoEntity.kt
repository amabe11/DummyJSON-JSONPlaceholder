package com.upb.mercadopublicaciones.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "favoritos": productos que el usuario marco con el corazon.
 * Guarda una copia del producto (no solo el id) para dibujar la pantalla Favoritos sin internet.
 */
@Entity(tableName = "favoritos")
data class FavoritoEntity(
    // El id del producto ya es unico en DummyJSON: lo usamos como clave primaria.
    @PrimaryKey val id: Int,
    val titulo: String,
    val categoria: String,
    val marca: String?,
    val precio: Double,
    val descuentoPorcentaje: Double,
    val calificacion: Double,
    val stock: Int,
    val miniaturaUrl: String,
    // Momento en que se marco como favorito; sirve para ordenar.
    val agregadoEn: Long = System.currentTimeMillis()
)
