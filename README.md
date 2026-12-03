# Mercado y Publicaciones (DummyJSON + JSONPlaceholder)

Segundo Parcial – Programación III (UPB) · **Grupo 1: Explorador de productos y mercado**

App Android (Kotlin + Jetpack Compose + MVVM + DataSources) que muestra el catálogo de productos de **DummyJSON**
y el muro de publicaciones de **JSONPlaceholder**.

| API | Endpoint | Uso |
|---|---|---|
| DummyJSON | `https://dummyjson.com/products` | Listado de productos, precios, categorías e imágenes |
| JSONPlaceholder | `https://jsonplaceholder.typicode.com/posts` | Listado de publicaciones con título y contenido |

## Checkpoints

| Checkpoint | Documento | Etiqueta git |
|---|---|---|
| Habilitador – Compilación | `./gradlew assembleDebug` | — |
| 1 – Diseño de clases y base de datos (20 pts) | [docs/CHECKPOINT-1-DISENO.md](docs/CHECKPOINT-1-DISENO.md) | `checkpoint-1` |
| 2 – Implementación de APIs (40 pts) | [docs/CHECKPOINT-2-APIS.md](docs/CHECKPOINT-2-APIS.md) | `checkpoint-2` |
| 3 – Implementación de base de datos (40 pts) | [docs/CHECKPOINT-3-BASE-DE-DATOS.md](docs/CHECKPOINT-3-BASE-DE-DATOS.md) | `checkpoint-3` |

## Arquitectura

```
Vista (Compose) <-- ViewModel <-- Repositorio <--+-- RemoteDataSource <-- Retrofit <-- DummyJSON / JSONPlaceholder
                                                 +-- LocalDataSource  <-- DAO     <-- Room (mercado.db)
```

| Funcionalidad | API / tabla |
|---|---|
| Catálogo paginado, detalle con galería y descuento | DummyJSON `GET /products`, `GET /products/{id}` → caché `productos_cache` |
| Muro paginado, detalle con comentarios | JSONPlaceholder `GET /posts`, `GET /posts/{id}/comments` → caché `publicaciones_cache` |
| Crear publicación | JSONPlaceholder `POST /posts` → guardada en `mis_publicaciones` |
| Favoritos (sin internet) | tabla `favoritos` |

## Cómo ejecutar

1. Abrir la carpeta en Android Studio y pulsar **Sync Now**.
2. Ejecutar en un emulador o teléfono con internet (**Run ▶**).
3. Pruebas unitarias: `./gradlew testDebugUnitTest` (en Windows `.\gradlew.bat testDebugUnitTest`).

Requisitos: Android Studio reciente con JDK 17 o superior y Android SDK 37.
