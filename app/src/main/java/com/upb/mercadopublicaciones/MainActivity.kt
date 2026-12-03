package com.upb.mercadopublicaciones

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.upb.mercadopublicaciones.ui.navigation.AppNavigation
import com.upb.mercadopublicaciones.ui.theme.MercadoPublicacionesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MercadoPublicacionesTheme {
                AppNavigation()
            }
        }
    }
}
