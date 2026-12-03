package com.upb.mercadopublicaciones.util

import java.util.Locale

/** 9.99 -> "$ 9.99". Siempre con punto decimal para que no dependa del idioma del telefono. */
fun formatearPrecio(monto: Double): String = String.format(Locale.US, "$ %.2f", monto)

/** 10.48 -> "-10%" */
fun formatearDescuento(porcentaje: Double): String = String.format(Locale.US, "-%.0f%%", porcentaje)

/** "home-decoration" -> "Home decoration" */
fun formatearCategoria(categoria: String): String =
    categoria.replace('-', ' ').replaceFirstChar { it.titlecase(Locale.getDefault()) }
