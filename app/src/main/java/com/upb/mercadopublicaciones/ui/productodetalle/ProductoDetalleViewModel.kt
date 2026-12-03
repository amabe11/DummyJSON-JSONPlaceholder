package com.upb.mercadopublicaciones.ui.productodetalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.ProductoRepository
import com.upb.mercadopublicaciones.model.ProductoDetalle
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductoDetalleUiState(
    val detalle: ProductoDetalle? = null,
    val cargando: Boolean = true,
    val error: String? = null
)

class ProductoDetalleViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repositorio = ProductoRepository()

    // El id llega como argumento de la ruta "producto/{id}".
    private val id: Int = checkNotNull(savedStateHandle.get<Int>(ARG_ID))

    private val _uiState = MutableStateFlow(ProductoDetalleUiState())
    val uiState: StateFlow<ProductoDetalleUiState> = _uiState.asStateFlow()

    init { cargar() }

    fun cargar() {
        _uiState.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerProducto(id)) {
                is Resultado.Exito -> _uiState.update { it.copy(detalle = resultado.datos, cargando = false) }
                is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    companion object { const val ARG_ID = "id" }
}
