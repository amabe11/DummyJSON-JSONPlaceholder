package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.local.ProductoCacheDaoEnMemoria
import com.upb.mercadopublicaciones.data.local.ProductoLocalDataSource
import com.upb.mercadopublicaciones.data.remote.DummyJsonService
import com.upb.mercadopublicaciones.data.remote.FabricaRetrofit
import com.upb.mercadopublicaciones.data.remote.ProductoRemoteDataSource
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProductoRepositoryTest {

    private lateinit var servidor: MockWebServer
    private val cacheDao = ProductoCacheDaoEnMemoria()
    private lateinit var repositorio: ProductoRepository

    @Before fun preparar() {
        servidor = MockWebServer().apply { start() }
        val api = FabricaRetrofit.crear(servidor.url("/").toString()).create(DummyJsonService::class.java)
        repositorio = ProductoRepository(ProductoRemoteDataSource(api), ProductoLocalDataSource(cacheDao))
    }

    @After fun cerrar() { servidor.shutdown() }

    private fun pagina(vararg ids: Int) = servidor.enqueue(
        MockResponse().addHeader("Content-Type", "application/json").setBody(
            """{"products":[${ids.joinToString(",") { """{"id":$it,"title":"P$it","price":10.0,"discountPercentage":50.0}""" }}],
               "total":194,"skip":0,"limit":2}"""
        )
    )

    @Test fun la_lista_sale_de_room_y_el_skip_es_lo_ya_guardado() = runBlocking {
        assertFalse(repositorio.hayProductosGuardados())
        pagina(1, 2)
        pagina(3)

        repositorio.cargarSiguientePagina(2)
        repositorio.cargarSiguientePagina(2)

        assertEquals("0", servidor.takeRequest().requestUrl!!.queryParameter("skip"))
        assertEquals("2", servidor.takeRequest().requestUrl!!.queryParameter("skip"))
        val productos = repositorio.observarProductos().first()
        assertEquals(listOf(1, 2, 3), productos.map { it.id })
        assertEquals(5.0, productos.first().precioFinal, 0.0001)
        assertTrue(repositorio.hayProductosGuardados())
    }

    @Test fun sin_internet_la_cache_sigue_disponible() = runBlocking {
        pagina(1, 2)
        repositorio.cargarSiguientePagina(2)
        servidor.shutdown()

        val resultado = repositorio.cargarSiguientePagina(2)

        assertTrue(resultado is Resultado.Error)
        assertEquals(2, repositorio.observarProductos().first().size)
    }
}
