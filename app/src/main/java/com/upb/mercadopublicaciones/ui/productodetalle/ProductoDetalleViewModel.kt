package com.upb.mercadopublicaciones.ui.productodetalle

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.Dependencias
import com.upb.mercadopublicaciones.data.ProductoRepository
import com.upb.mercadopublicaciones.model.ProductoDetalle
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductoDetalleUiState(
    val detalle: ProductoDetalle? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val esFavorito: Boolean = false
)

class ProductoDetalleViewModel(
    application: Application,          // <- primero Application...
    savedStateHandle: SavedStateHandle // <- ...despues SavedStateHandle
) : AndroidViewModel(application) {

    private val repositorio = ProductoRepository()
    private val favoritosRepositorio = Dependencias.favoritosRepository(application)

    // El id llega como argumento de la ruta "producto/{id}".
    private val id: Int = checkNotNull(savedStateHandle.get<Int>(ARG_ID))

    private val _estadoApi = MutableStateFlow(ProductoDetalleUiState())

    val uiState: StateFlow<ProductoDetalleUiState> = combine(
        _estadoApi,
        favoritosRepositorio.observarIds()
    ) { estadoApi, ids ->
        estadoApi.copy(esFavorito = id in ids)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProductoDetalleUiState()
    )

    init { cargar() }

    fun cargar() {
        _estadoApi.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerProducto(id)) {
                is Resultado.Exito -> _estadoApi.update { it.copy(detalle = resultado.datos, cargando = false) }
                is Resultado.Error -> _estadoApi.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    fun alternarFavorito() {
        val estado = uiState.value
        val detalle = estado.detalle ?: return
        viewModelScope.launch {
            if (estado.esFavorito) favoritosRepositorio.quitar(detalle.id)
            else favoritosRepositorio.agregar(detalle.aResumen())
        }
    }

    companion object { const val ARG_ID = "id" }
}
