package com.upb.mercadopublicaciones.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NuevaPublicacionTest {

    @Test
    fun una_publicacion_completa_es_valida() {
        assertNull(NuevaPublicacion("Hola", "Mi primer POST").validar())
    }

    @Test
    fun el_titulo_vacio_no_es_valido() {
        assertEquals("El titulo no puede estar vacio.", NuevaPublicacion("   ", "texto").validar())
    }

    @Test
    fun el_titulo_muy_corto_no_es_valido() {
        assertEquals(
            "El titulo debe tener al menos 3 caracteres.",
            NuevaPublicacion("Ho", "texto").validar()
        )
    }

    @Test
    fun el_contenido_vacio_no_es_valido() {
        assertEquals("El contenido no puede estar vacio.", NuevaPublicacion("Hola", "").validar())
    }

    @Test
    fun por_defecto_publica_como_el_usuario_1() {
        assertEquals(1, NuevaPublicacion("Hola", "texto").usuarioId)
    }
}
