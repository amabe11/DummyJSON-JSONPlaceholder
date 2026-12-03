package com.upb.mercadopublicaciones.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upb.mercadopublicaciones.ui.favoritos.FavoritosScreen
import com.upb.mercadopublicaciones.ui.nuevapublicacion.NuevaPublicacionScreen
import com.upb.mercadopublicaciones.ui.productodetalle.ProductoDetalleScreen
import com.upb.mercadopublicaciones.ui.productodetalle.ProductoDetalleViewModel
import com.upb.mercadopublicaciones.ui.productos.ProductosScreen
import com.upb.mercadopublicaciones.ui.publicaciondetalle.PublicacionDetalleScreen
import com.upb.mercadopublicaciones.ui.publicaciondetalle.PublicacionDetalleViewModel
import com.upb.mercadopublicaciones.ui.publicaciones.PublicacionesScreen

private const val RUTA_PRODUCTOS = "productos"
private const val RUTA_PRODUCTO = "producto"
private const val RUTA_PUBLICACIONES = "publicaciones"
private const val RUTA_PUBLICACION = "publicacion"
private const val RUTA_NUEVA_PUBLICACION = "nueva_publicacion"
private const val RUTA_FAVORITOS = "favoritos"

/** Pestanas de la barra inferior. */
private enum class Pestana(val ruta: String, val titulo: String, val icono: ImageVector) {
    PRODUCTOS(RUTA_PRODUCTOS, "Productos", Icons.Filled.ShoppingBag),
    PUBLICACIONES(RUTA_PUBLICACIONES, "Publicaciones", Icons.AutoMirrored.Filled.Article),
    FAVORITOS(RUTA_FAVORITOS, "Favoritos", Icons.Filled.Favorite)
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    Scaffold(
        // Cada pantalla dibuja su propia barra superior: este Scaffold solo agrega la barra inferior.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            // La barra inferior solo se ve en las pantallas principales (no en los detalles).
            if (Pestana.entries.any { it.ruta == rutaActual }) {
                BarraInferior(rutaActual, navController)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = RUTA_PRODUCTOS,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        ) {
            composable(RUTA_PRODUCTOS) {
                ProductosScreen(
                    onProductoClick = { id -> navController.navigate("$RUTA_PRODUCTO/$id") }
                )
            }
            composable(
                route = "$RUTA_PRODUCTO/{${ProductoDetalleViewModel.ARG_ID}}",
                arguments = listOf(navArgument(ProductoDetalleViewModel.ARG_ID) { type = NavType.IntType })
            ) {
                ProductoDetalleScreen(onVolver = { navController.popBackStack() })
            }
            composable(RUTA_PUBLICACIONES) {
                PublicacionesScreen(
                    onPublicacionClick = { publicacion ->
                        navController.navigate("$RUTA_PUBLICACION/${publicacion.id}?propia=${publicacion.esPropia}")
                    },
                    onNuevaPublicacion = { navController.navigate(RUTA_NUEVA_PUBLICACION) }
                )
            }
            composable(
                route = "$RUTA_PUBLICACION/{${PublicacionDetalleViewModel.ARG_ID}}" +
                    "?${PublicacionDetalleViewModel.ARG_PROPIA}={${PublicacionDetalleViewModel.ARG_PROPIA}}",
                arguments = listOf(
                    navArgument(PublicacionDetalleViewModel.ARG_ID) { type = NavType.IntType },
                    // Opcional: true cuando es una publicacion creada por el usuario (vive solo en Room).
                    navArgument(PublicacionDetalleViewModel.ARG_PROPIA) {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) {
                PublicacionDetalleScreen(onVolver = { navController.popBackStack() })
            }
            composable(RUTA_FAVORITOS) {
                FavoritosScreen(
                    onProductoClick = { id -> navController.navigate("$RUTA_PRODUCTO/$id") }
                )
            }
            composable(RUTA_NUEVA_PUBLICACION) {
                NuevaPublicacionScreen(onVolver = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun BarraInferior(rutaActual: String?, navController: NavHostController) {
    NavigationBar {
        Pestana.entries.forEach { pestana ->
            NavigationBarItem(
                selected = rutaActual == pestana.ruta,
                onClick = {
                    navController.navigate(pestana.ruta) {
                        // Al cambiar de pestana no se apilan pantallas y se conserva el estado de cada una.
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(pestana.icono, contentDescription = null) },
                label = { Text(pestana.titulo) }
            )
        }
    }
}
