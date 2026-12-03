package com.upb.mercadopublicaciones.ui.publicaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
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
import com.upb.mercadopublicaciones.model.Publicacion
import com.upb.mercadopublicaciones.ui.components.MensajeDeError
import com.upb.mercadopublicaciones.ui.components.PantallaCargando
import com.upb.mercadopublicaciones.ui.components.PieDeLista
import com.upb.mercadopublicaciones.ui.components.PublicacionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicacionesScreen(
    onPublicacionClick: (Publicacion) -> Unit,
    onNuevaPublicacion: () -> Unit,
    viewModel: PublicacionesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Publicaciones") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevaPublicacion,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Publicar") }
            )
        }
    ) { padding ->
        val error = uiState.error
        val modifier = Modifier.fillMaxSize().padding(padding)
        when {
            uiState.publicaciones.isEmpty() && uiState.cargando -> PantallaCargando(modifier)
            uiState.publicaciones.isEmpty() && error != null ->
                MensajeDeError(mensaje = error, onReintentar = viewModel::cargarMas, modifier = modifier)
            else -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // La clave combina origen e id: una publicacion propia y una de la API pueden tener el mismo id.
                items(uiState.publicaciones, key = { "${it.esPropia}-${it.id}" }) { publicacion ->
                    PublicacionCard(publicacion = publicacion, onClick = { onPublicacionClick(publicacion) })
                }
                item {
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
