package com.upb.mercadopublicaciones.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "productos_cache": copia local del catalogo ya descargado de DummyJSON.
 * Es una tabla DISTINTA de favoritos a proposito: la cache se puede borrar o reconstruir,
 * pero los favoritos son decisiones del usuario y nunca deben perderse.
 */
@Entity(tableName = "productos_cache")
data class ProductoCacheEntity(
    @PrimaryKey val id: Int,
    val titulo: String,
    val categoria: String,
    val marca: String?,
    val precio: Double,
    val descuentoPorcentaje: Double,
    val calificacion: Double,
    val stock: Int,
    val miniaturaUrl: String
)
