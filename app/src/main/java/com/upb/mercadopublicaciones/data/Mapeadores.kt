package com.upb.mercadopublicaciones.data

import com.upb.mercadopublicaciones.data.local.FavoritoEntity
import com.upb.mercadopublicaciones.data.local.MiPublicacionEntity
import com.upb.mercadopublicaciones.data.local.ProductoCacheEntity
import com.upb.mercadopublicaciones.data.local.PublicacionCacheEntity
import com.upb.mercadopublicaciones.data.remote.ComentarioDto
import com.upb.mercadopublicaciones.data.remote.NuevaPublicacionRequest
import com.upb.mercadopublicaciones.data.remote.ProductoDto
import com.upb.mercadopublicaciones.data.remote.PublicacionDto
import com.upb.mercadopublicaciones.model.Comentario
import com.upb.mercadopublicaciones.model.NuevaPublicacion
import com.upb.mercadopublicaciones.model.ProductoDetalle
import com.upb.mercadopublicaciones.model.ProductoResumen
import com.upb.mercadopublicaciones.model.Publicacion

/*
 * Conversiones DTO <-> modelo del dominio <-> entidad de Room.
 * Si la API o la base de datos cambian, solo se ajusta este archivo: las pantallas no se enteran.
 * Los campos que pueden faltar en el JSON reciben un valor por defecto.
 */

// ----- DummyJSON -----

fun ProductoDto.aResumen(): ProductoResumen = ProductoResumen(
    id = id,
    titulo = title,
    categoria = category.orEmpty(),
    marca = brand,
    precio = price,
    descuentoPorcentaje = discountPercentage ?: 0.0,
    calificacion = rating ?: 0.0,
    stock = stock ?: 0,
    miniaturaUrl = thumbnail.orEmpty()
)

fun ProductoDto.aDetalle(): ProductoDetalle = ProductoDetalle(
    id = id,
    titulo = title,
    descripcion = description.orEmpty(),
    categoria = category.orEmpty(),
    marca = brand,
    precio = price,
    descuentoPorcentaje = discountPercentage ?: 0.0,
    calificacion = rating ?: 0.0,
    stock = stock ?: 0,
    miniaturaUrl = thumbnail.orEmpty(),
    // Si no trae galeria, al menos se muestra la miniatura.
    imagenes = images.orEmpty().ifEmpty { listOfNotNull(thumbnail) }
)

// ----- JSONPlaceholder -----

fun PublicacionDto.aModelo(): Publicacion =
    Publicacion(id = id, usuarioId = userId, titulo = title, contenido = body)

fun ComentarioDto.aModelo(): Comentario =
    Comentario(id = id, publicacionId = postId, nombre = name, email = email, contenido = body)

fun NuevaPublicacion.aRequest(): NuevaPublicacionRequest =
    NuevaPublicacionRequest(titulo = titulo.trim(), contenido = contenido.trim(), usuarioId = usuarioId)

// ----- Room: favoritos -----

fun FavoritoEntity.aResumen(): ProductoResumen = ProductoResumen(
    id = id,
    titulo = titulo,
    categoria = categoria,
    marca = marca,
    precio = precio,
    descuentoPorcentaje = descuentoPorcentaje,
    calificacion = calificacion,
    stock = stock,
    miniaturaUrl = miniaturaUrl
)

fun ProductoResumen.aEntidadFavorito(): FavoritoEntity = FavoritoEntity(
    id = id,
    titulo = titulo,
    categoria = categoria,
    marca = marca,
    precio = precio,
    descuentoPorcentaje = descuentoPorcentaje,
    calificacion = calificacion,
    stock = stock,
    miniaturaUrl = miniaturaUrl
)

// ----- Room: caches y publicaciones propias -----

fun ProductoCacheEntity.aResumen(): ProductoResumen = ProductoResumen(
    id = id,
    titulo = titulo,
    categoria = categoria,
    marca = marca,
    precio = precio,
    descuentoPorcentaje = descuentoPorcentaje,
    calificacion = calificacion,
    stock = stock,
    miniaturaUrl = miniaturaUrl
)

fun ProductoResumen.aEntidadCache(): ProductoCacheEntity = ProductoCacheEntity(
    id = id,
    titulo = titulo,
    categoria = categoria,
    marca = marca,
    precio = precio,
    descuentoPorcentaje = descuentoPorcentaje,
    calificacion = calificacion,
    stock = stock,
    miniaturaUrl = miniaturaUrl
)

fun PublicacionCacheEntity.aModelo(): Publicacion =
    Publicacion(id = id, usuarioId = usuarioId, titulo = titulo, contenido = contenido)

fun Publicacion.aEntidadCache(): PublicacionCacheEntity =
    PublicacionCacheEntity(id = id, usuarioId = usuarioId, titulo = titulo, contenido = contenido)

/** Una publicacion propia usa su id LOCAL como id del modelo (el remoto siempre es 101). */
fun MiPublicacionEntity.aModelo(): Publicacion = Publicacion(
    id = idLocal,
    usuarioId = usuarioId,
    titulo = titulo,
    contenido = contenido,
    esPropia = true
)

/** Lo que respondio el POST, listo para guardarse en mis_publicaciones. */
fun PublicacionDto.aMiPublicacion(): MiPublicacionEntity =
    MiPublicacionEntity(idRemoto = id, usuarioId = userId, titulo = title, contenido = body)
