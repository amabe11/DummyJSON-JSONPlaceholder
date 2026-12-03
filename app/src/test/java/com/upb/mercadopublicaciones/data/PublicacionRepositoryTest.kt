package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.remote.FabricaRetrofit
import com.upb.mercadopublicaciones.data.remote.JsonPlaceholderService
import com.upb.mercadopublicaciones.data.remote.PublicacionRemoteDataSource
import com.upb.mercadopublicaciones.model.NuevaPublicacion
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** El repositorio traduce las respuestas y los errores de la API a Resultado. */
class PublicacionRepositoryTest {

    private lateinit var servidor: MockWebServer
    private lateinit var repositorio: PublicacionRepository

    @Before fun preparar() {
        servidor = MockWebServer().apply { start() }
        val api = FabricaRetrofit.crear(servidor.url("/").toString()).create(JsonPlaceholderService::class.java)
        repositorio = PublicacionRepository(PublicacionRemoteDataSource(api))
    }

    @After fun cerrar() { servidor.shutdown() }

    @Test fun un_404_se_convierte_en_error_con_el_codigo() = runBlocking {
        servidor.enqueue(MockResponse().setResponseCode(404).setBody("{}"))

        val resultado = repositorio.obtenerPublicacion(999)

        assertTrue(resultado is Resultado.Error)
        assertEquals("El servidor respondio con un error (codigo 404).", (resultado as Resultado.Error).mensaje)
    }

    @Test fun servidor_caido_se_convierte_en_error_de_conexion() = runBlocking {
        servidor.shutdown()

        val resultado = repositorio.obtenerComentarios(1)

        assertTrue((resultado as Resultado.Error).mensaje.startsWith("No hay conexion a internet"))
    }

    @Test fun json_que_no_coincide_es_un_error_inesperado() = runBlocking {
        servidor.enqueue(MockResponse().addHeader("Content-Type", "application/json").setBody("\"texto\""))

        val resultado = repositorio.obtenerPublicaciones(0, 20)

        assertEquals("Ocurrio un error inesperado.", (resultado as Resultado.Error).mensaje)
    }

    @Test fun la_publicacion_creada_se_marca_como_propia() = runBlocking {
        servidor.enqueue(
            MockResponse().setResponseCode(201).addHeader("Content-Type", "application/json")
                .setBody("""{"title":"Hola","body":"Texto","userId":1,"id":101}""")
        )

        val resultado = repositorio.crearPublicacion(NuevaPublicacion("  Hola ", "Texto"))

        val creada = (resultado as Resultado.Exito).datos
        assertEquals(101, creada.id)
        assertTrue(creada.esPropia)
        // El repositorio recorta los espacios antes de enviar.
        assertTrue(servidor.takeRequest().body.readUtf8().contains("\"title\":\"Hola\""))
    }
}
