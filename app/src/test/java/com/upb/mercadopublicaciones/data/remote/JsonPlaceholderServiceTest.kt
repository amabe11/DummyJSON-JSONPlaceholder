package com.upb.mercadopublicaciones.data.remote

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Prueba JSONPlaceholderService contra un servidor falso: no necesita internet. */
class JsonPlaceholderServiceTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: JsonPlaceholderService

    @Before fun preparar() {
        servidor = MockWebServer().apply { start() }
        api = FabricaRetrofit.crear(servidor.url("/").toString()).create(JsonPlaceholderService::class.java)
    }

    @After fun cerrar() { servidor.shutdown() }

    private fun responder(json: String, codigo: Int = 200) = servidor.enqueue(
        MockResponse().setResponseCode(codigo).addHeader("Content-Type", "application/json").setBody(json)
    )

    @Test fun get_publicaciones_pagina_con_start_y_limit() = runBlocking {
        responder("""[{"userId":1,"id":21,"title":"hola","body":"mundo"}]""")

        val publicaciones = api.obtenerPublicaciones(inicio = 20, limite = 20)

        val peticion = servidor.takeRequest()
        assertEquals("GET", peticion.method)
        assertEquals("/posts?_start=20&_limit=20", peticion.path)
        assertEquals(1, publicaciones.size)
        assertEquals(21, publicaciones.first().id)
        assertEquals("mundo", publicaciones.first().body)
    }

    @Test fun get_comentarios_usa_el_id_en_la_ruta() = runBlocking {
        responder("""[{"postId":3,"id":11,"name":"n","email":"a@b.c","body":"texto"}]""")

        val comentarios = api.obtenerComentarios(3)

        assertEquals("/posts/3/comments", servidor.takeRequest().path)
        assertEquals("a@b.c", comentarios.first().email)
    }

    @Test fun post_envia_el_objeto_como_json_en_el_cuerpo() = runBlocking {
        responder("""{"title":"Hola","body":"Mi primer POST","userId":1,"id":101}""", codigo = 201)

        val creada = api.crearPublicacion(NuevaPublicacionRequest("Hola", "Mi primer POST", 1))

        val peticion = servidor.takeRequest()
        assertEquals("POST", peticion.method)
        assertEquals("/posts", peticion.path)
        assertEquals("""{"title":"Hola","body":"Mi primer POST","userId":1}""", peticion.body.readUtf8())
        assertEquals(101, creada.id)
    }
}
