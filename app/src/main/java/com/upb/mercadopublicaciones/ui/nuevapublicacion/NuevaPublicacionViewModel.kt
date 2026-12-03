package com.upb.mercadopublicaciones.ui.nuevapublicacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.PublicacionRepository
import com.upb.mercadopublicaciones.model.NuevaPublicacion
import com.upb.mercadopublicaciones.model.Publicacion
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NuevaPublicacionUiState(
    val titulo: String = "",
    val contenido: String = "",
    val enviando: Boolean = false,
    val error: String? = null,
    /** La publicacion que devolvio el servidor despues del POST (con su id). */
    val creada: Publicacion? = null
)

class NuevaPublicacionViewModel(
    private val repositorio: PublicacionRepository = PublicacionRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(NuevaPublicacionUiState())
    val uiState: StateFlow<NuevaPublicacionUiState> = _uiState.asStateFlow()

    fun cambiarTitulo(texto: String) = _uiState.update { it.copy(titulo = texto, error = null) }

    fun cambiarContenido(texto: String) = _uiState.update { it.copy(contenido = texto, error = null) }

    /** Valida el formulario y envia el POST. */
    fun publicar() {
        val estado = _uiState.value
        if (estado.enviando) return

        val nueva = NuevaPublicacion(titulo = estado.titulo, contenido = estado.contenido)
        val errorFormulario = nueva.validar()
        if (errorFormulario != null) {
            _uiState.update { it.copy(error = errorFormulario) }
            return
        }

        _uiState.update { it.copy(enviando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.crearPublicacion(nueva)) {
                is Resultado.Exito -> _uiState.update { it.copy(enviando = false, creada = resultado.datos) }
                is Resultado.Error -> _uiState.update { it.copy(enviando = false, error = resultado.mensaje) }
            }
        }
    }
}
