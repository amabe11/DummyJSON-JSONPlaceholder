package com.upb.mercadopublicaciones.data.remote

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class DummyJsonServiceTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: DummyJsonService

    @Before fun preparar() {
        servidor = MockWebServer().apply { start() }
        api = FabricaRetrofit.crear(servidor.url("/").toString()).create(DummyJsonService::class.java)
    }

    @After fun cerrar() { servidor.shutdown() }

    @Test fun get_productos_pagina_con_limit_skip_y_select() = runBlocking {
        servidor.enqueue(
            MockResponse().addHeader("Content-Type", "application/json").setBody(
                """{"products":[{"id":1,"title":"Mascara","price":9.99,"category":"beauty"}],
                   "total":194,"skip":40,"limit":20}"""
            )
        )

        val respuesta = api.obtenerProductos(limite = 20, desplazamiento = 40)

        val ruta = servidor.takeRequest().requestUrl!!
        assertEquals("/products", ruta.encodedPath)
        assertEquals("20", ruta.queryParameter("limit"))
        assertEquals("40", ruta.queryParameter("skip"))
        assertEquals(DummyJsonService.CAMPOS_LISTA, ruta.queryParameter("select"))
        assertEquals(194, respuesta.total)
        assertEquals(9.99, respuesta.products.first().price, 0.0001)
        // "brand" no vino en el JSON: queda en null sin error.
        assertNull(respuesta.products.first().brand)
    }

    @Test fun get_producto_usa_el_id_en_la_ruta() = runBlocking {
        servidor.enqueue(
            MockResponse().addHeader("Content-Type", "application/json")
                .setBody("""{"id":5,"title":"Laptop","price":999.0,"images":["a.webp","b.webp"]}""")
        )

        val producto = api.obtenerProducto(5)

        assertEquals("/products/5", servidor.takeRequest().path)
        assertEquals(listOf("a.webp", "b.webp"), producto.images)
    }
}
