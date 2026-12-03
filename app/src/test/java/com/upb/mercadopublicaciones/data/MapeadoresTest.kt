package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.remote.ComentarioDto
import com.upb.mercadopublicaciones.data.remote.ProductoDto
import com.upb.mercadopublicaciones.data.remote.PublicacionDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class MapeadoresTest {

    private val dtoIncompleto = ProductoDto(
        id = 3, title = "Perfume", description = null, category = null, price = 50.0,
        discountPercentage = null, rating = null, stock = null, brand = null,
        thumbnail = "thumb.webp", images = null
    )

    @Test fun los_campos_que_faltan_reciben_valores_por_defecto() {
        val resumen = dtoIncompleto.aResumen()

        assertEquals("", resumen.categoria)
        assertNull(resumen.marca)
        assertEquals(0.0, resumen.descuentoPorcentaje, 0.0)
        assertEquals(0, resumen.stock)
        assertEquals(50.0, resumen.precioFinal, 0.0001)
    }

    @Test fun sin_galeria_el_detalle_usa_la_miniatura() {
        assertEquals(listOf("thumb.webp"), dtoIncompleto.aDetalle().imagenes)
    }

    @Test fun publicacion_dto_se_convierte_al_modelo() {
        val publicacion = PublicacionDto(userId = 2, id = 15, title = "t", body = "b").aModelo()

        assertEquals(15, publicacion.id)
        assertEquals(2, publicacion.usuarioId)
        assertEquals("b", publicacion.contenido)
        assertFalse(publicacion.esPropia)
    }

    @Test fun comentario_dto_se_convierte_al_modelo() {
        val comentario = ComentarioDto(postId = 1, id = 4, name = "n", email = "e", body = "c").aModelo()

        assertEquals(1, comentario.publicacionId)
        assertEquals("c", comentario.contenido)
    }
}
