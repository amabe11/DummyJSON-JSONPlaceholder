package com.upb.mercadopublicaciones.ui.publicaciondetalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.mercadopublicaciones.model.Comentario
import com.upb.mercadopublicaciones.ui.components.MensajeDeError
import com.upb.mercadopublicaciones.ui.components.PantallaCargando
import com.upb.mercadopublicaciones.ui.components.autorDe
import com.upb.mercadopublicaciones.ui.components.capitalizar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicacionDetalleScreen(
    onVolver: () -> Unit,
    viewModel: PublicacionDetalleViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val publicacion = uiState.publicacion
    val error = uiState.error

    // Al borrar una publicacion propia se vuelve a la lista.
    LaunchedEffect(uiState.eliminada) { if (uiState.eliminada) onVolver() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publicacion") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (publicacion?.esPropia == true) {
                        IconButton(onClick = viewModel::eliminar) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar mi publicacion")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when {
            uiState.cargando -> PantallaCargando(modifier)
            error != null -> MensajeDeError(mensaje = error, onReintentar = viewModel::cargar, modifier = modifier)
            publicacion != null -> LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(20.dp))
                        Text(
                            " " + autorDe(publicacion),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                item {
                    Text(
                        publicacion.titulo.capitalizar(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                item { Text(publicacion.contenido.capitalizar(), style = MaterialTheme.typography.bodyLarge) }
                item { HorizontalDivider() }
                item {
                    Text(
                        // El numero solo se muestra si los comentarios llegaron bien.
                        "Comentarios" + if (uiState.cargandoComentarios || uiState.errorComentarios != null) "" else " (${uiState.comentarios.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                val errorComentarios = uiState.errorComentarios
                when {
                    uiState.cargandoComentarios -> item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    errorComentarios != null -> item {
                        MensajeDeError(mensaje = errorComentarios, onReintentar = viewModel::cargar)
                    }
                    uiState.comentarios.isEmpty() -> item {
                        Text(
                            if (publicacion.esPropia) "Las publicaciones propias solo existen en tu telefono: no tienen comentarios."
                            else "Todavia no hay comentarios.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> items(uiState.comentarios, key = { it.id }) { ComentarioItem(it) }
                }
            }
        }
    }
}

@Composable
private fun ComentarioItem(comentario: Comentario) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(comentario.nombre.capitalizar(), style = MaterialTheme.typography.titleSmall)
            Text(comentario.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text(comentario.contenido.replace('\n', ' '), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
