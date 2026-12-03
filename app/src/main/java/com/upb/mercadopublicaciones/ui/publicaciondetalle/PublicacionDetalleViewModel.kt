package com.upb.mercadopublicaciones.ui.publicaciondetalle

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.Dependencias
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
    val errorComentarios: String? = null,
    /** true cuando el usuario borro su publicacion: la pantalla vuelve atras. */
    val eliminada: Boolean = false
)

class PublicacionDetalleViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repositorio = Dependencias.publicacionRepository(application)

    // Argumentos de la ruta "publicacion/{id}?propia={propia}".
    private val id: Int = checkNotNull(savedStateHandle.get<Int>(ARG_ID))
    private val esPropia: Boolean = savedStateHandle.get<Boolean>(ARG_PROPIA) ?: false

    private val _uiState = MutableStateFlow(PublicacionDetalleUiState())
    val uiState: StateFlow<PublicacionDetalleUiState> = _uiState.asStateFlow()

    init { cargar() }

    /** La publicacion sale de Room (sin internet tambien); los comentarios se piden a la API. */
    fun cargar() {
        _uiState.update {
            it.copy(cargando = true, error = null, cargandoComentarios = !esPropia, errorComentarios = null)
        }
        viewModelScope.launch {
            when (val resultado = repositorio.obtenerPublicacion(id, esPropia)) {
                is Resultado.Exito -> _uiState.update { it.copy(publicacion = resultado.datos, cargando = false) }
                is Resultado.Error -> _uiState.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
        // Una publicacion propia no existe en JSONPlaceholder: no tiene comentarios que pedir.
        if (esPropia) return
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

    /** Solo para publicaciones propias: la borra de Room. */
    fun eliminar() {
        if (!esPropia) return
        viewModelScope.launch {
            repositorio.eliminarPropia(id)
            _uiState.update { it.copy(eliminada = true) }
        }
    }

    companion object {
        const val ARG_ID = "id"
        const val ARG_PROPIA = "propia"
    }
}
