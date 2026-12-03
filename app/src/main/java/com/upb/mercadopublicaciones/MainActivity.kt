package com.upb.mercadopublicaciones

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.upb.mercadopublicaciones.ui.theme.MercadoPublicacionesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MercadoPublicacionesTheme {
                Scaffold { padding ->
                    // Checkpoint 1: solo el esqueleto. Las pantallas llegan en el Checkpoint 2.
                    Column(
                        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Mercado y Publicaciones", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                        Text("DummyJSON + JSONPlaceholder", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
