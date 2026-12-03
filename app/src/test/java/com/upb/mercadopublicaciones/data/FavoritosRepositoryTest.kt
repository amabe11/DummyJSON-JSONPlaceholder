package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.local.FavoritoDaoEnMemoria
import com.upb.mercadopublicaciones.data.local.FavoritoLocalDataSource
import com.upb.mercadopublicaciones.model.ProductoResumen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FavoritosRepositoryTest {

    private val dao = FavoritoDaoEnMemoria()
    private val repositorio = FavoritosRepository(FavoritoLocalDataSource(dao))

    private val laptop = ProductoResumen(
        id = 78, titulo = "Laptop", categoria = "laptops", marca = "Apple", precio = 1999.99,
        descuentoPorcentaje = 10.0, calificacion = 4.6, stock = 5, miniaturaUrl = "thumb.webp"
    )

    @Test fun agregar_guarda_una_copia_completa_del_producto() = runBlocking {
        repositorio.agregar(laptop)

        assertEquals(setOf(78), repositorio.observarIds().first())
        assertEquals(laptop, repositorio.observarFavoritos().first().single())
    }

    @Test fun quitar_lo_elimina() = runBlocking {
        repositorio.agregar(laptop)
        repositorio.quitar(78)

        assertTrue(repositorio.observarIds().first().isEmpty())
    }
}
