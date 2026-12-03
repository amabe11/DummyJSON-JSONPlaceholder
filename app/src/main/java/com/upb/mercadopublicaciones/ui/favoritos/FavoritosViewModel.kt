package com.upb.mercadopublicaciones.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.upb.mercadopublicaciones.data.Dependencias
import com.upb.mercadopublicaciones.model.ProductoResumen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<ProductoResumen> = emptyList(),
    val cargando: Boolean = true
)

/** Aqui no hay red: todo sale de Room. Por eso esta pantalla funciona sin internet. */
class FavoritosViewModel(application: Application) : AndroidViewModel(application) {

    private val favoritosRepositorio = Dependencias.favoritosRepository(application)

    val uiState: StateFlow<FavoritosUiState> = favoritosRepositorio.observarFavoritos()
        .map { lista -> FavoritosUiState(favoritos = lista, cargando = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosUiState()
        )

    fun quitar(producto: ProductoResumen) {
        viewModelScope.launch { favoritosRepositorio.quitar(producto.id) }
    }
}
