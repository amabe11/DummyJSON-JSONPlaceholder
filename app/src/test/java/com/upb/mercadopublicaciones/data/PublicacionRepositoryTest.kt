package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.local.MiPublicacionDaoEnMemoria
import com.upb.mercadopublicaciones.data.local.PublicacionCacheDaoEnMemoria
import com.upb.mercadopublicaciones.data.local.PublicacionCacheEntity
import com.upb.mercadopublicaciones.data.local.PublicacionLocalDataSource
import com.upb.mercadopublicaciones.data.remote.FabricaRetrofit
import com.upb.mercadopublicaciones.data.remote.JsonPlaceholderService
import com.upb.mercadopublicaciones.data.remote.PublicacionRemoteDataSource
import com.upb.mercadopublicaciones.model.NuevaPublicacion
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** El repositorio coordina el DataSource remoto (MockWebServer) y el local (DAOs en memoria). */
class PublicacionRepositoryTest {

    private lateinit var servidor: MockWebServer
    private val cacheDao = PublicacionCacheDaoEnMemoria()
    private val misDao = MiPublicacionDaoEnMemoria()
    private lateinit var repositorio: PublicacionRepository

    @Before fun preparar() {
        servidor = MockWebServer().apply { start() }
        val api = FabricaRetrofit.crear(servidor.url("/").toString()).create(JsonPlaceholderService::class.java)
        repositorio = PublicacionRepository(
            remoto = PublicacionRemoteDataSource(api),
            local = PublicacionLocalDataSource(cacheDao, misDao)
        )
    }

    @After fun cerrar() { servidor.shutdown() }

    private fun responder(json: String, codigo: Int = 200) = servidor.enqueue(
        MockResponse().setResponseCode(codigo).addHeader("Content-Type", "application/json").setBody(json)
    )

    // ----- Errores de la API -> Resultado -----

    @Test fun un_404_se_convierte_en_error_con_el_codigo() = runBlocking {
        responder("{}", codigo = 404)

        val resultado = repositorio.obtenerPublicacion(999, esPropia = false)

        assertEquals("El servidor respondio con un error (codigo 404).", (resultado as Resultado.Error).mensaje)
    }

    @Test fun servidor_caido_se_convierte_en_error_de_conexion() = runBlocking {
        servidor.shutdown()

        val resultado = repositorio.obtenerComentarios(1)

        assertTrue((resultado as Resultado.Error).mensaje.startsWith("No hay conexion a internet"))
    }

    @Test fun json_que_no_coincide_es_un_error_inesperado() = runBlocking {
        responder("\"texto\"")

        val resultado = repositorio.cargarSiguientePagina(20)

        assertEquals("Ocurrio un error inesperado.", (resultado as Resultado.Error).mensaje)
    }

    // ----- Cache (fuente unica de verdad) -----

    @Test fun la_pagina_se_guarda_en_room_y_la_siguiente_empieza_donde_termino() = runBlocking {
        responder("""[{"userId":1,"id":1,"title":"a","body":"x"},{"userId":1,"id":2,"title":"b","body":"y"}]""")
        responder("""[{"userId":1,"id":3,"title":"c","body":"z"}]""")

        assertEquals(2, (repositorio.cargarSiguientePagina(2) as Resultado.Exito).datos)
        assertEquals(1, (repositorio.cargarSiguientePagina(2) as Resultado.Exito).datos)

        assertEquals("/posts?_start=0&_limit=2", servidor.takeRequest().path)
        assertEquals("/posts?_start=2&_limit=2", servidor.takeRequest().path)
        assertEquals(listOf(1, 2, 3), repositorio.observarPublicaciones().first().map { it.id })
        assertTrue(repositorio.hayPublicacionesGuardadas())
    }

    @Test fun sin_internet_el_detalle_sale_de_room() = runBlocking {
        cacheDao.insertarTodas(listOf(PublicacionCacheEntity(id = 7, usuarioId = 2, titulo = "guardada", contenido = "c")))
        servidor.shutdown()

        val resultado = repositorio.obtenerPublicacion(7, esPropia = false)

        assertEquals("guardada", (resultado as Resultado.Exito).datos.titulo)
    }

    @Test fun un_error_de_red_no_borra_lo_guardado() = runBlocking {
        cacheDao.insertarTodas(listOf(PublicacionCacheEntity(1, 1, "t", "c")))
        servidor.shutdown()

        assertTrue(repositorio.cargarSiguientePagina(20) is Resultado.Error)
        assertEquals(1, repositorio.observarPublicaciones().first().size)
    }

    // ----- POST + Room -----

    @Test fun la_publicacion_creada_se_guarda_en_room_y_aparece_primero() = runBlocking {
        cacheDao.insertarTodas(listOf(PublicacionCacheEntity(1, 1, "de la api", "c")))
        responder("""{"title":"Hola","body":"Texto","userId":1,"id":101}""", codigo = 201)

        val creada = (repositorio.crearPublicacion(NuevaPublicacion("  Hola ", "Texto")) as Resultado.Exito).datos

        assertTrue(creada.esPropia)
        assertEquals(1, creada.id) // id LOCAL, no el 101 del servidor
        assertEquals(101, misDao.tabla.value.getValue(1).idRemoto)
        assertTrue(servidor.takeRequest().body.readUtf8().contains("\"title\":\"Hola\""))

        val lista = repositorio.observarPublicaciones().first()
        assertEquals(listOf("Hola", "de la api"), lista.map { it.titulo })
    }

    @Test fun si_el_post_falla_no_se_guarda_nada() = runBlocking {
        responder("{}", codigo = 500)

        assertTrue(repositorio.crearPublicacion(NuevaPublicacion("Hola", "Texto")) is Resultado.Error)
        assertTrue(misDao.tabla.value.isEmpty())
    }

    @Test fun una_publicacion_propia_se_lee_y_se_elimina_de_room() = runBlocking {
        responder("""{"title":"Mia","body":"Texto","userId":1,"id":101}""", codigo = 201)
        val creada = (repositorio.crearPublicacion(NuevaPublicacion("Mia", "Texto")) as Resultado.Exito).datos

        assertEquals("Mia", (repositorio.obtenerPublicacion(creada.id, esPropia = true) as Resultado.Exito).datos.titulo)

        repositorio.eliminarPropia(creada.id)
        assertTrue(repositorio.obtenerPublicacion(creada.id, esPropia = true) is Resultado.Error)
    }
}
