package com.upb.mercadopublicaciones.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ProductoTest {

    private fun producto(precio: Double, descuento: Double) = ProductoResumen(
        id = 1, titulo = "Mascara", categoria = "beauty", marca = null,
        precio = precio, descuentoPorcentaje = descuento, calificacion = 4.0, stock = 10,
        miniaturaUrl = ""
    )

    @Test
    fun aplica_el_descuento_al_precio() {
        assertEquals(90.0, producto(100.0, 10.0).precioFinal, 0.0001)
    }

    @Test
    fun sin_descuento_el_precio_no_cambia() {
        assertEquals(9.99, producto(9.99, 0.0).precioFinal, 0.0001)
    }

    @Test
    fun un_descuento_fuera_de_rango_se_recorta() {
        assertEquals(0.0, precioConDescuento(50.0, 150.0), 0.0001)
        assertEquals(50.0, precioConDescuento(50.0, -5.0), 0.0001)
    }

    @Test
    fun el_detalle_se_convierte_en_resumen_sin_perder_datos() {
        val detalle = ProductoDetalle(
            id = 7, titulo = "Laptop", descripcion = "Rapida", categoria = "laptops", marca = "Apple",
            precio = 1000.0, descuentoPorcentaje = 5.0, calificacion = 4.5, stock = 3,
            miniaturaUrl = "https://cdn/thumb.webp", imagenes = listOf("a", "b")
        )
        val resumen = detalle.aResumen()

        assertEquals(7, resumen.id)
        assertEquals("Laptop", resumen.titulo)
        assertEquals("Apple", resumen.marca)
        assertEquals(detalle.precioFinal, resumen.precioFinal, 0.0001)
    }
}
