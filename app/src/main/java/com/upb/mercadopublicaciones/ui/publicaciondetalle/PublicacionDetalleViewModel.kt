package com.upb.mercadopublicaciones.ui.publicaciondetalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.PublicacionRepository
import com.upb.mercadopublicaciones.model.Comentario
import com.upb.mercadopublicaciones.model.Publicacion
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PublicacionDetalleUiState(
    val publicacion: Publicacion? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val comentarios: List<Comentario> = emptyList(),
    val cargandoComentarios: Boolean = true,
    val errorComentarios: String? = null
)

class PublicacionDetalleViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repositorio = PublicacionRepository()

    // El id llega como argumento de la ruta "publicacion/{id}".
    private val id: Int = checkNotNull(savedStateHandle.get<Int>(ARG_ID))

    private val _uiState = MutableStateFlow(PublicacionDetalleUiState())
    val uiState: StateFlow<PublicacionDetalleUiState> = _uiState.asStateFlow()

    init { cargar() }

    /** Pide la publicacion y sus comentarios en paralelo (dos corrutinas). */
    fun cargar() {
        _uiState.update {
            it.copy(cargando = true, error = null, cargandoComentarios = true, errorComentarios = null)
        }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerPublicacion(id)) {
                is Resultado.Exito -> _uiState.update { it.copy(publicacion = resultado.datos, cargando = false) }
                is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerComentarios(id)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(comentarios = resultado.datos, cargandoComentarios = false)
                }
                is Resultado.Error -> _uiState.update {
                    it.copy(cargandoComentarios = false, errorComentarios = resultado.mensaje)
                }
            }
        }
    }

    companion object {
        const val ARG_ID = "id"
    }
}
