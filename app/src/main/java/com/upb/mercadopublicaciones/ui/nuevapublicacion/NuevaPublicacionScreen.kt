package com.upb.mercadopublicaciones.ui.nuevapublicacion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.upb.mercadopublicaciones.model.Publicacion
import com.upb.mercadopublicaciones.ui.theme.VerdeDescuento

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaPublicacionScreen(
    onVolver: () -> Unit,
    viewModel: NuevaPublicacionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val creada = uiState.creada

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva publicacion") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (creada != null) {
                PublicacionCreada(creada, onVolver)
            } else {
                Formulario(
                    uiState = uiState,
                    onTitulo = viewModel::cambiarTitulo,
                    onContenido = viewModel::cambiarContenido,
                    onPublicar = viewModel::publicar
                )
            }
        }
    }
}

@Composable
private fun Formulario(
    uiState: NuevaPublicacionUiState,
    onTitulo: (String) -> Unit,
    onContenido: (String) -> Unit,
    onPublicar: () -> Unit
) {
    Text(
        "Se envia con POST a JSONPlaceholder (https://jsonplaceholder.typicode.com/posts).",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    OutlinedTextField(
        value = uiState.titulo,
        onValueChange = onTitulo,
        label = { Text("Titulo") },
        singleLine = true,
        enabled = !uiState.enviando,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = uiState.contenido,
        onValueChange = onContenido,
        label = { Text("Contenido") },
        minLines = 5,
        enabled = !uiState.enviando,
        modifier = Modifier.fillMaxWidth()
    )
    uiState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Button(
        onClick = onPublicar,
        enabled = !uiState.enviando,
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        if (uiState.enviando) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = MaterialTheme.colorScheme.onPrimary)
        } else {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
            Text("  Publicar")
        }
    }
}

@Composable
private fun PublicacionCreada(creada: Publicacion, onVolver: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = VerdeDescuento, modifier = Modifier.size(48.dp))
            Text("Publicacion creada", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("El servidor respondio con el id ${creada.id}.", textAlign = TextAlign.Center)
            Text(creada.titulo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(
                "JSONPlaceholder no guarda los datos: responde como si los hubiera creado.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver a publicaciones") }
}
