package com.upb.mercadopublicaciones.ui.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.ProductoRepository
import com.upb.mercadopublicaciones.model.ProductoResumen
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductosUiState(
    val productos: List<ProductoResumen> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true
)

class ProductosViewModel(
    private val repositorio: ProductoRepository = ProductoRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductosUiState())
    val uiState: StateFlow<ProductosUiState> = _uiState.asStateFlow()

    init { cargarMas() }

    /** Pide la pagina siguiente (skip = lo que ya hay). Tambien sirve como Reintentar. */
    fun cargarMas() {
        val estadoActual = _uiState.value
        if (estadoActual.cargando || !estadoActual.hayMas) return

        _uiState.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            val resultado = repositorio.obtenerProductos(
                limite = TAMANO_PAGINA,
                desplazamiento = estadoActual.productos.size
            )
            when (resultado) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(
                        productos = it.productos + resultado.datos,
                        cargando = false,
                        hayMas = resultado.datos.size == TAMANO_PAGINA
                    )
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }

    private companion object { const val TAMANO_PAGINA = 20 }
}
