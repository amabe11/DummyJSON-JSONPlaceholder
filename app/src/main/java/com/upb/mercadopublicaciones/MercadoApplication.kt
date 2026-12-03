package com.upb.mercadopublicaciones

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

/**
 * Coil guarda en disco las imagenes que descarga, pero algunas cabeceras HTTP las dan por "vencidas".
 * Se le pide reutilizar la copia guardada aunque este vencida: asi las imagenes ya vistas se ven sin internet.
 */
class MercadoApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .respectCacheHeaders(false) // reutiliza la imagen guardada aunque este "vencida"
            .build()
}
