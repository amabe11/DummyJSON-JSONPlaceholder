package com.upb.mercadopublicaciones.ui.publicaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.PublicacionRepository
import com.upb.mercadopublicaciones.model.Publicacion
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PublicacionesUiState(
    val publicaciones: List<Publicacion> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true
)

class PublicacionesViewModel(
    private val repositorio: PublicacionRepository = PublicacionRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PublicacionesUiState())
    val uiState: StateFlow<PublicacionesUiState> = _uiState.asStateFlow()

    init { cargarMas() }

    /** Pide la pagina siguiente (_start = lo que ya hay). Tambien sirve como Reintentar. */
    fun cargarMas() {
        val estadoActual = _uiState.value
        if (estadoActual.cargando || !estadoActual.hayMas) return

        _uiState.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            val resultado = repositorio.obtenerPublicaciones(
                inicio = estadoActual.publicaciones.size,
                limite = TAMANO_PAGINA
            )
            when (resultado) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(
                        publicaciones = it.publicaciones + resultado.datos,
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
