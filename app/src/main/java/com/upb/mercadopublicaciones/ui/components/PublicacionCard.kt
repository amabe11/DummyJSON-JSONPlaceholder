package com.upb.mercadopublicaciones.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.upb.mercadopublicaciones.model.Publicacion
import java.util.Locale

/** Tarjeta de una publicacion en el muro. */
@Composable
fun PublicacionCard(
    publicacion: Publicacion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    text = " " + autorDe(publicacion),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = publicacion.titulo.capitalizar(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = publicacion.contenido.replace('\n', ' '),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (publicacion.esPropia) {
                AssistChip(onClick = onClick, label = { Text("Mi publicacion") })
            }
        }
    }
}

/** "Usuario #3" o "Tu" si la creo el usuario de la app. */
fun autorDe(publicacion: Publicacion): String =
    if (publicacion.esPropia) "Tu (usuario #${publicacion.usuarioId})" else "Usuario #${publicacion.usuarioId}"

/** JSONPlaceholder escribe todo en minusculas: se pone en mayuscula la primera letra. */
fun String.capitalizar(): String = replaceFirstChar { it.titlecase(Locale.getDefault()) }
