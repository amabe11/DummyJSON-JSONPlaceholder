package com.upb.mercadopublicaciones.ui.publicaciones

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.Dependencias
import com.upb.mercadopublicaciones.model.Publicacion
import com.upb.mercadopublicaciones.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PublicacionesUiState(
    val publicaciones: List<Publicacion> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true
)

// Estado de la conexion con JSONPlaceholder (lo unico que no sale de Room).
private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null,
    val hayMas: Boolean = true
)

class PublicacionesViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = Dependencias.publicacionRepository(application)

    private val _estadoRed = MutableStateFlow(EstadoRed())

    val uiState: StateFlow<PublicacionesUiState> = combine(
        repositorio.observarPublicaciones(), // mis publicaciones + muro guardado (Room)
        _estadoRed
    ) { publicaciones, red ->
        PublicacionesUiState(
            publicaciones = publicaciones,
            cargando = red.cargando,
            error = red.error,
            hayMas = red.hayMas
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PublicacionesUiState(cargando = true)
    )

    init {
        viewModelScope.launch {
            if (repositorio.hayPublicacionesGuardadas()) {
                _estadoRed.update { it.copy(cargando = false) }
            } else {
                pedirSiguientePagina()
            }
        }
    }

    fun cargarMas() {
        val red = _estadoRed.value
        if (red.cargando || !red.hayMas) return

        _estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch { pedirSiguientePagina() }
    }

    private suspend fun pedirSiguientePagina() {
        when (val resultado = repositorio.cargarSiguientePagina(TAMANO_PAGINA)) {
            is Resultado.Exito -> _estadoRed.update {
                it.copy(cargando = false, error = null, hayMas = resultado.datos == TAMANO_PAGINA)
            }
            is Resultado.Error -> _estadoRed.update {
                it.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    private companion object { const val TAMANO_PAGINA = 20 }
}
