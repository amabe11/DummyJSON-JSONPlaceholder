package com.upb.mercadopublicaciones.data.remote

/** Una sola instancia de Retrofit por cada baseUrl. Las dos deben terminar en "/". */
object RetrofitClient {

    private const val URL_DUMMYJSON = "https://dummyjson.com/"
    private const val URL_JSONPLACEHOLDER = "https://jsonplaceholder.typicode.com/"

    val productosApi: DummyJsonService by lazy {
        FabricaRetrofit.crear(URL_DUMMYJSON).create(DummyJsonService::class.java)
    }

    val publicacionesApi: JsonPlaceholderService by lazy {
        FabricaRetrofit.crear(URL_JSONPLACEHOLDER).create(JsonPlaceholderService::class.java)
    }
}
