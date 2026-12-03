package com.upb.mercadopublicaciones.ui.productos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.Dependencias
import com.upb.mercadopublicaciones.data.ProductoRepository
import com.upb.mercadopublicaciones.model.ProductoResumen
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductosUiState(
    val productos: List<ProductoResumen> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true,
    val favoritosIds: Set<Int> = emptySet()
)

class ProductosViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = ProductoRepository()
    private val favoritosRepositorio = Dependencias.favoritosRepository(application)

    // Estado que viene de la API (privado: solo este ViewModel lo modifica).
    private val _estadoApi = MutableStateFlow(ProductosUiState())

    // Lo que ve la pantalla = estado de la API + ids favoritos que emite Room.
    val uiState: StateFlow<ProductosUiState> = combine(
        _estadoApi,
        favoritosRepositorio.observarIds()
    ) { estadoApi, ids ->
        estadoApi.copy(favoritosIds = ids)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProductosUiState(cargando = true)
    )

    init { cargarMas() }

    /** Pide la pagina siguiente (skip = lo que ya hay). Tambien sirve como Reintentar. */
    fun cargarMas() {
        val estadoActual = _estadoApi.value
        if (estadoActual.cargando || !estadoActual.hayMas) return

        _estadoApi.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            val resultado = repositorio.obtenerProductos(
                limite = TAMANO_PAGINA,
                desplazamiento = estadoActual.productos.size
            )
            when (resultado) {
                is Resultado.Exito -> _estadoApi.update {
                    it.copy(
                        productos = it.productos + resultado.datos,
                        cargando = false,
                        hayMas = resultado.datos.size == TAMANO_PAGINA
                    )
                }
                is Resultado.Error -> _estadoApi.update {
                    it.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }

    // Si ya era favorito lo quita; si no, lo guarda. Room avisa y el corazon cambia solo.
    fun alternarFavorito(producto: ProductoResumen) {
        val esFavorito = producto.id in uiState.value.favoritosIds
        viewModelScope.launch {
            if (esFavorito) favoritosRepositorio.quitar(producto.id)
            else favoritosRepositorio.agregar(producto)
        }
    }

    private companion object { const val TAMANO_PAGINA = 20 }
}
