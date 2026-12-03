package com.upb.mercadopublicaciones.model

/**
 * Modelo del dominio: un producto de DummyJSON tal como lo dibuja la lista.
 * No es el DTO de la API (ver data/remote) ni la fila de Room (ver data/local):
 * si la API o la base de datos cambian, solo se tocan los mapeadores.
 */
data class ProductoResumen(
    val id: Int,
    val titulo: String,
    val categoria: String,
    val marca: String?,
    val precio: Double,
    val descuentoPorcentaje: Double,
    val calificacion: Double,
    val stock: Int,
    val miniaturaUrl: String
) {
    /** Precio que paga el cliente despues de aplicar el descuento. */
    val precioFinal: Double get() = precioConDescuento(precio, descuentoPorcentaje)
}

/** Modelo del dominio para la pantalla de detalle: todo lo del resumen + descripcion e imagenes. */
data class ProductoDetalle(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val marca: String?,
    val precio: Double,
    val descuentoPorcentaje: Double,
    val calificacion: Double,
    val stock: Int,
    val miniaturaUrl: String,
    val imagenes: List<String>
) {
    val precioFinal: Double get() = precioConDescuento(precio, descuentoPorcentaje)

    /** Se usa al marcar favorito desde el detalle. */
    fun aResumen(): ProductoResumen = ProductoResumen(
        id = id,
        titulo = titulo,
        categoria = categoria,
        marca = marca,
        precio = precio,
        descuentoPorcentaje = descuentoPorcentaje,
        calificacion = calificacion,
        stock = stock,
        miniaturaUrl = miniaturaUrl
    )
}

/** Aplica un descuento en porcentaje. Un descuento fuera de 0..100 se recorta a ese rango. */
fun precioConDescuento(precio: Double, descuentoPorcentaje: Double): Double {
    val descuento = descuentoPorcentaje.coerceIn(0.0, 100.0)
    return precio * (1 - descuento / 100)
}
