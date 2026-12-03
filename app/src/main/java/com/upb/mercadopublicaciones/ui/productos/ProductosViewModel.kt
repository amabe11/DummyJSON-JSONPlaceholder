package com.upb.mercadopublicaciones.ui.productos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.Dependencias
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

// Lo unico que el ViewModel maneja por su cuenta: el estado de la conexion con la API.
private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null,
    val hayMas: Boolean = true
)

class ProductosViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = Dependencias.productoRepository(application)
    private val favoritosRepositorio = Dependencias.favoritosRepository(application)

    private val _estadoRed = MutableStateFlow(EstadoRed())

    val uiState: StateFlow<ProductosUiState> = combine(
        repositorio.observarProductos(),   // 1. la lista guardada en Room
        _estadoRed,                        // 2. cargando / error / hay mas
        favoritosRepositorio.observarIds() // 3. los favoritos
    ) { productos, red, favoritosIds ->
        ProductosUiState(
            productos = productos,
            cargando = red.cargando,
            error = red.error,
            hayMas = red.hayMas,
            favoritosIds = favoritosIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProductosUiState(cargando = true)
    )

    init {
        viewModelScope.launch {
            if (repositorio.hayProductosGuardados()) {
                // Ya hay datos: se muestran al instante y NO se llama a la API.
                _estadoRed.update { it.copy(cargando = false) }
            } else {
                // Primera vez (cache vacia): hay que descargar la primera pagina.
                pedirSiguientePagina()
            }
        }
    }

    /** Boton "Cargar mas" y tambien Reintentar. */
    fun cargarMas() {
        val red = _estadoRed.value
        if (red.cargando || !red.hayMas) return

        _estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch { pedirSiguientePagina() }
    }

    private suspend fun pedirSiguientePagina() {
        // El resultado NO trae la lista: el repositorio la guarda en Room y Room la emite sola.
        when (val resultado = repositorio.cargarSiguientePagina(TAMANO_PAGINA)) {
            is Resultado.Exito -> _estadoRed.update {
                it.copy(cargando = false, error = null, hayMas = resultado.datos == TAMANO_PAGINA)
            }
            is Resultado.Error -> _estadoRed.update {
                it.copy(cargando = false, error = resultado.mensaje)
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
