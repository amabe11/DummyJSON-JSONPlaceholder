package com.upb.mercadopublicaciones.ui.productos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.mercadopublicaciones.ui.components.MensajeDeError
import com.upb.mercadopublicaciones.ui.components.PantallaCargando
import com.upb.mercadopublicaciones.ui.components.PieDeLista
import com.upb.mercadopublicaciones.ui.components.ProductoCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosScreen(
    onProductoClick: (Int) -> Unit,
    viewModel: ProductosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Productos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        val error = uiState.error
        val modifier = Modifier.fillMaxSize().padding(padding)
        when {
            // Primera carga: todavia no hay nada que mostrar.
            uiState.productos.isEmpty() && uiState.cargando -> PantallaCargando(modifier)
            uiState.productos.isEmpty() && error != null ->
                MensajeDeError(mensaje = error, onReintentar = viewModel::cargarMas, modifier = modifier)
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                modifier = modifier,
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.productos, key = { it.id }) { producto ->
                    ProductoCard(
                        producto = producto,
                        esFavorito = producto.id in uiState.favoritosIds,
                        onClick = { onProductoClick(producto.id) },
                        onFavoritoClick = { viewModel.alternarFavorito(producto) }
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    PieDeLista(
                        cargando = uiState.cargando,
                        error = error,
                        hayMas = uiState.hayMas,
                        onCargarMas = viewModel::cargarMas
                    )
                }
            }
        }
    }
}
