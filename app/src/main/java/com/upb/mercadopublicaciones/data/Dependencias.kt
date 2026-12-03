package com.upb.mercadopublicaciones.data

import android.content.Context
import com.upb.mercadopublicaciones.data.local.FavoritoLocalDataSource
import com.upb.mercadopublicaciones.data.local.MercadoDatabase
import com.upb.mercadopublicaciones.data.local.ProductoLocalDataSource
import com.upb.mercadopublicaciones.data.local.PublicacionLocalDataSource
import com.upb.mercadopublicaciones.data.remote.ProductoRemoteDataSource
import com.upb.mercadopublicaciones.data.remote.PublicacionRemoteDataSource

/**
 * Arma cada repositorio con sus DataSources (remoto = Retrofit, local = Room). Asi los ViewModels no repiten
 * "abrir la base de datos -> crear el DAO -> crear el DataSource -> crear el repositorio".
 */
object Dependencias {

    fun productoRepository(context: Context): ProductoRepository {
        val baseDeDatos = MercadoDatabase.obtener(context)
        return ProductoRepository(
            remoto = ProductoRemoteDataSource(),
            local = ProductoLocalDataSource(baseDeDatos.productoCacheDao())
        )
    }

    fun publicacionRepository(context: Context): PublicacionRepository {
        val baseDeDatos = MercadoDatabase.obtener(context)
        return PublicacionRepository(
            remoto = PublicacionRemoteDataSource(),
            local = PublicacionLocalDataSource(baseDeDatos.publicacionCacheDao(), baseDeDatos.miPublicacionDao())
        )
    }

    fun favoritosRepository(context: Context): FavoritosRepository =
        FavoritosRepository(FavoritoLocalDataSource(MercadoDatabase.obtener(context).favoritoDao()))
}
