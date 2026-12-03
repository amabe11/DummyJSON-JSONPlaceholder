package com.upb.mercadopublicaciones.data

import android.content.Context
import com.upb.mercadopublicaciones.data.local.FavoritoLocalDataSource
import com.upb.mercadopublicaciones.data.local.MercadoDatabase

/**
 * Arma los repositorios con sus DataSources. Asi los ViewModels no repiten
 * "abrir la base de datos -> crear el DAO -> crear el DataSource -> crear el repositorio".
 */
object Dependencias {

    fun favoritosRepository(context: Context): FavoritosRepository =
        FavoritosRepository(FavoritoLocalDataSource(MercadoDatabase.obtener(context).favoritoDao()))
}
