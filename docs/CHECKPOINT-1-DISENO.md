# Checkpoint 1 – Diseño de clases y base de datos

**Grupo 1: Explorador de productos y mercado** · APIs de este repositorio: **DummyJSON + JSONPlaceholder**

| API | Endpoint | Qué aporta a la app |
|---|---|---|
| DummyJSON | `https://dummyjson.com/products` | Listado de productos, precios, categorías e imágenes |
| JSONPlaceholder | `https://jsonplaceholder.typicode.com/posts` | Listado de publicaciones con título y contenido (y sus comentarios) |

La app tiene dos secciones: el **catálogo de productos** (DummyJSON) y el **muro de publicaciones** (JSONPlaceholder),
donde además se pueden **crear publicaciones** con `POST`. Permite marcar productos como **favoritos** y usar la app
**sin internet** (caché en Room). Como JSONPlaceholder no guarda lo que se le envía, las publicaciones propias se guardan en Room.

---

## 1. Arquitectura (MVVM + DataSources)

```
Vista (Compose) <-- ViewModel <-- Repositorio <--+-- RemoteDataSource <-- Interfaz de Retrofit <-- Internet
                                                 |                                         (DummyJSON / JSONPlaceholder)
                                                 +-- LocalDataSource  <-- DAO de Room <-- SQLite (mercado.db)
```

Reglas:

* **Solo los DataSources** tocan Retrofit (remoto) o Room (local). Cada uno trabaja con **una sola** fuente.
* **El repositorio coordina** los DataSources: decide cuándo pedir a la API, qué guardar en Room y qué mostrar.
  Convierte DTO ↔ modelo ↔ entidad y traduce los errores a `Resultado`.
* La Vista y el ViewModel **nunca** saben si los datos llegaron de internet o del teléfono.

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Modelo del dominio | `model` | Lo que la app entiende: `ProductoResumen`, `ProductoDetalle`, `Publicacion`, `Comentario`, `NuevaPublicacion` |
| Fuente remota | `data/remote` | DTO (forma del JSON), interfaces de Retrofit, instancia única de Retrofit y **RemoteDataSources** |
| Fuente local | `data/local` | Entities (tablas), DAO (operaciones), `MercadoDatabase` y **LocalDataSources** |
| Repositorios | `data` | Coordinan los DataSources, mapean y devuelven `Resultado` / `Flow` |
| ViewModel | `ui/*` | Guardan el estado de cada pantalla (`StateFlow`) |
| Vista | `ui/*` | Pantallas Compose: productos, detalle, publicaciones, detalle con comentarios, nueva publicación, favoritos |

---

## 2. Diagrama de clases

```mermaid
classDiagram
    direction LR

    %% ===== Modelo del dominio =====
    class ProductoResumen {
        +Int id
        +String titulo
        +String categoria
        +String? marca
        +Double precio
        +Double descuentoPorcentaje
        +Double calificacion
        +Int stock
        +String miniaturaUrl
        +Double precioFinal
    }
    class ProductoDetalle {
        +Int id
        +String titulo
        +String descripcion
        +String categoria
        +String? marca
        +Double precio
        +Double descuentoPorcentaje
        +Double calificacion
        +Int stock
        +String miniaturaUrl
        +List~String~ imagenes
        +Double precioFinal
        +aResumen() ProductoResumen
    }
    class Publicacion {
        +Int id
        +Int usuarioId
        +String titulo
        +String contenido
        +Boolean esPropia
    }
    class Comentario {
        +Int id
        +Int publicacionId
        +String nombre
        +String email
        +String contenido
    }
    class NuevaPublicacion {
        +String titulo
        +String contenido
        +Int usuarioId
        +validar() String?
    }
    class Resultado~T~ {
        <<sealed>>
    }
    class Exito~T~ { +T datos }
    class Error { +String mensaje }
    Resultado <|-- Exito
    Resultado <|-- Error
    ProductoDetalle ..> ProductoResumen : aResumen()
    Publicacion "1" o-- "*" Comentario

    %% ===== Fuente remota (Retrofit) =====
    class ProductosResponse {
        +List~ProductoDto~ products
        +Int total
        +Int skip
        +Int limit
    }
    class ProductoDto {
        +Int id
        +String title
        +String? description
        +String? category
        +Double price
        +Double? discountPercentage
        +Double? rating
        +Int? stock
        +String? brand
        +String? thumbnail
        +List~String~? images
    }
    class PublicacionDto {
        +Int userId
        +Int id
        +String title
        +String body
    }
    class ComentarioDto {
        +Int postId
        +Int id
        +String name
        +String email
        +String body
    }
    class NuevaPublicacionRequest {
        +String title
        +String body
        +Int userId
    }
    class DummyJsonService {
        <<interface>>
        +obtenerProductos(limit, skip, select) ProductosResponse
        +obtenerProducto(id) ProductoDto
    }
    class JsonPlaceholderService {
        <<interface>>
        +obtenerPublicaciones(start, limit) List~PublicacionDto~
        +obtenerPublicacion(id) PublicacionDto
        +obtenerComentarios(id) List~ComentarioDto~
        +crearPublicacion(cuerpo) PublicacionDto
    }
    class FabricaRetrofit {
        <<object>>
        +crear(baseUrl) Retrofit
    }
    class RetrofitClient {
        <<object>>
        +DummyJsonService productosApi
        +JsonPlaceholderService publicacionesApi
    }
    class ProductoRemoteDataSource {
        +obtenerProductos(limite, desplazamiento) List~ProductoDto~
        +obtenerProducto(id) ProductoDto
    }
    class PublicacionRemoteDataSource {
        +obtenerPublicaciones(inicio, limite) List~PublicacionDto~
        +obtenerPublicacion(id) PublicacionDto
        +obtenerComentarios(id) List~ComentarioDto~
        +crearPublicacion(request) PublicacionDto
    }
    ProductosResponse *-- ProductoDto
    RetrofitClient ..> FabricaRetrofit
    RetrofitClient --> DummyJsonService
    RetrofitClient --> JsonPlaceholderService
    ProductoRemoteDataSource --> DummyJsonService
    PublicacionRemoteDataSource --> JsonPlaceholderService

    %% ===== Fuente local (Room) =====
    class FavoritoEntity {
        <<Entity favoritos>>
        +Int id PK
        +String titulo
        +String categoria
        +String? marca
        +Double precio
        +Double descuentoPorcentaje
        +Double calificacion
        +Int stock
        +String miniaturaUrl
        +Long agregadoEn
    }
    class ProductoCacheEntity {
        <<Entity productos_cache>>
        +Int id PK
        +String titulo
        +String categoria
        +String? marca
        +Double precio
        +Double descuentoPorcentaje
        +Double calificacion
        +Int stock
        +String miniaturaUrl
    }
    class PublicacionCacheEntity {
        <<Entity publicaciones_cache>>
        +Int id PK
        +Int usuarioId
        +String titulo
        +String contenido
    }
    class MiPublicacionEntity {
        <<Entity mis_publicaciones>>
        +Int idLocal PK autoincrement
        +Int idRemoto
        +Int usuarioId
        +String titulo
        +String contenido
        +Long creadaEn
    }
    class FavoritoDao {
        <<interface>>
        +observarFavoritos() Flow~List~FavoritoEntity~~
        +observarIdsFavoritos() Flow~List~Int~~
        +insertar(favorito)
        +eliminarPorId(id)
    }
    class ProductoCacheDao {
        <<interface>>
        +observarTodos() Flow~List~ProductoCacheEntity~~
        +contar() Int
        +insertarTodos(productos)
    }
    class PublicacionCacheDao {
        <<interface>>
        +observarTodas() Flow~List~PublicacionCacheEntity~~
        +obtenerPorId(id) PublicacionCacheEntity?
        +contar() Int
        +insertarTodas(publicaciones)
    }
    class MiPublicacionDao {
        <<interface>>
        +observarTodas() Flow~List~MiPublicacionEntity~~
        +obtenerPorId(idLocal) MiPublicacionEntity?
        +insertar(publicacion) Long
        +eliminar(idLocal)
    }
    class MercadoDatabase {
        <<RoomDatabase>>
        +favoritoDao() FavoritoDao
        +productoCacheDao() ProductoCacheDao
        +publicacionCacheDao() PublicacionCacheDao
        +miPublicacionDao() MiPublicacionDao
        +obtener(context) MercadoDatabase
    }
    class FavoritoLocalDataSource {
        +observarFavoritos() Flow~List~FavoritoEntity~~
        +observarIds() Flow~List~Int~~
        +guardar(favorito)
        +eliminar(id)
    }
    class ProductoLocalDataSource {
        +observarProductos() Flow~List~ProductoCacheEntity~~
        +contar() Int
        +guardarTodos(productos)
    }
    class PublicacionLocalDataSource {
        +observarCache() Flow~List~PublicacionCacheEntity~~
        +observarMias() Flow~List~MiPublicacionEntity~~
        +obtenerDeCache(id) PublicacionCacheEntity?
        +obtenerMia(idLocal) MiPublicacionEntity?
        +contarCache() Int
        +guardarEnCache(publicaciones)
        +guardarMia(publicacion) Long
        +eliminarMia(idLocal)
    }
    MercadoDatabase --> FavoritoDao
    MercadoDatabase --> ProductoCacheDao
    MercadoDatabase --> PublicacionCacheDao
    MercadoDatabase --> MiPublicacionDao
    FavoritoDao ..> FavoritoEntity
    ProductoCacheDao ..> ProductoCacheEntity
    PublicacionCacheDao ..> PublicacionCacheEntity
    MiPublicacionDao ..> MiPublicacionEntity
    FavoritoLocalDataSource --> FavoritoDao
    ProductoLocalDataSource --> ProductoCacheDao
    PublicacionLocalDataSource --> PublicacionCacheDao
    PublicacionLocalDataSource --> MiPublicacionDao

    %% ===== Repositorios =====
    class ProductoRepository {
        +observarProductos() Flow~List~ProductoResumen~~
        +hayProductosGuardados() Boolean
        +cargarSiguientePagina(limite) Resultado~Int~
        +obtenerProducto(id) Resultado~ProductoDetalle~
    }
    class PublicacionRepository {
        +observarPublicaciones() Flow~List~Publicacion~~
        +hayPublicacionesGuardadas() Boolean
        +cargarSiguientePagina(limite) Resultado~Int~
        +obtenerPublicacion(id, esPropia) Resultado~Publicacion~
        +obtenerComentarios(id) Resultado~List~Comentario~~
        +crearPublicacion(nueva) Resultado~Publicacion~
        +eliminarPropia(idLocal)
    }
    class FavoritosRepository {
        +observarFavoritos() Flow~List~ProductoResumen~~
        +observarIds() Flow~Set~Int~~
        +agregar(producto)
        +quitar(id)
    }
    ProductoRepository --> ProductoRemoteDataSource
    ProductoRepository --> ProductoLocalDataSource
    PublicacionRepository --> PublicacionRemoteDataSource
    PublicacionRepository --> PublicacionLocalDataSource
    FavoritosRepository --> FavoritoLocalDataSource

    %% ===== ViewModels =====
    class ProductosViewModel {
        +StateFlow~ProductosUiState~ uiState
        +cargarMas()
        +alternarFavorito(producto)
    }
    class ProductoDetalleViewModel {
        +StateFlow~ProductoDetalleUiState~ uiState
        +cargar()
        +alternarFavorito()
    }
    class PublicacionesViewModel {
        +StateFlow~PublicacionesUiState~ uiState
        +cargarMas()
    }
    class PublicacionDetalleViewModel {
        +StateFlow~PublicacionDetalleUiState~ uiState
        +cargar()
        +eliminar()
    }
    class NuevaPublicacionViewModel {
        +StateFlow~NuevaPublicacionUiState~ uiState
        +cambiarTitulo(texto)
        +cambiarContenido(texto)
        +publicar()
    }
    class FavoritosViewModel {
        +StateFlow~FavoritosUiState~ uiState
        +quitar(producto)
    }
    ProductosViewModel --> ProductoRepository
    ProductosViewModel --> FavoritosRepository
    ProductoDetalleViewModel --> ProductoRepository
    ProductoDetalleViewModel --> FavoritosRepository
    PublicacionesViewModel --> PublicacionRepository
    PublicacionDetalleViewModel --> PublicacionRepository
    NuevaPublicacionViewModel --> PublicacionRepository
    FavoritosViewModel --> FavoritosRepository
```

### Del JSON al modelo y a la tabla

| JSON (API) | DTO (`data/remote`) | Modelo (`model`) | Columna (`data/local`) |
|---|---|---|---|
| DummyJSON `id` | `ProductoDto.id` | `ProductoResumen.id` | `id INTEGER PK` |
| `title` | `title` | `titulo` | `titulo TEXT` |
| `category` | `category` | `categoria` | `categoria TEXT` |
| `brand` (puede faltar) | `brand: String?` | `marca: String?` | `marca TEXT NULL` |
| `price` | `price` | `precio` | `precio REAL` |
| `discountPercentage` | `discountPercentage` | `descuentoPorcentaje` | `descuentoPorcentaje REAL` |
| `rating` | `rating` | `calificacion` | `calificacion REAL` |
| `stock` | `stock` | `stock` | `stock INTEGER` |
| `thumbnail` | `thumbnail` | `miniaturaUrl` | `miniaturaUrl TEXT` |
| JSONPlaceholder `id` | `PublicacionDto.id` | `Publicacion.id` | `id INTEGER PK` |
| `userId` | `userId` | `usuarioId` | `usuarioId INTEGER` |
| `title` | `title` | `titulo` | `titulo TEXT` |
| `body` | `body` | `contenido` | `contenido TEXT` |
| comentario `name` / `email` / `body` | `ComentarioDto` | `Comentario.nombre` / `email` / `contenido` | (no se guarda) |

---

## 3. Diseño de la base de datos (Room · archivo `mercado.db`)

```mermaid
erDiagram
    favoritos {
        INTEGER id PK "id del producto en DummyJSON"
        TEXT titulo "NOT NULL"
        TEXT categoria "NOT NULL"
        TEXT marca "NULL"
        REAL precio "NOT NULL (USD)"
        REAL descuentoPorcentaje "NOT NULL"
        REAL calificacion "NOT NULL"
        INTEGER stock "NOT NULL"
        TEXT miniaturaUrl "NOT NULL"
        INTEGER agregadoEn "NOT NULL, epoch ms (para ordenar)"
    }
    productos_cache {
        INTEGER id PK "id del producto en DummyJSON"
        TEXT titulo "NOT NULL"
        TEXT categoria "NOT NULL"
        TEXT marca "NULL"
        REAL precio "NOT NULL"
        REAL descuentoPorcentaje "NOT NULL"
        REAL calificacion "NOT NULL"
        INTEGER stock "NOT NULL"
        TEXT miniaturaUrl "NOT NULL"
    }
    publicaciones_cache {
        INTEGER id PK "id del post en JSONPlaceholder"
        INTEGER usuarioId "NOT NULL"
        TEXT titulo "NOT NULL"
        TEXT contenido "NOT NULL"
    }
    mis_publicaciones {
        INTEGER idLocal PK "AUTOINCREMENT"
        INTEGER idRemoto "NOT NULL, id que devolvio el POST (siempre 101)"
        INTEGER usuarioId "NOT NULL"
        TEXT titulo "NOT NULL"
        TEXT contenido "NOT NULL"
        INTEGER creadaEn "NOT NULL, epoch ms (para ordenar)"
    }
    productos_cache ||--o| favoritos : "mismo id (sin FK)"
```

| Tabla | Para qué | Clave primaria | ¿Se puede borrar? |
|---|---|---|---|
| `favoritos` | Productos que el usuario marcó con el corazón | `id` del producto (ya es único en DummyJSON) | **No**: son decisiones del usuario |
| `productos_cache` | Copia local del catálogo ya descargado (lista sin internet) | `id` del producto | Sí, se reconstruye desde la API |
| `publicaciones_cache` | Copia local del muro ya descargado (lista y detalle sin internet) | `id` del post | Sí, se reconstruye desde la API |
| `mis_publicaciones` | Publicaciones creadas con `POST` | `idLocal` autoincremental | Solo si el usuario la elimina |

Decisiones:

* `favoritos` y `productos_cache` son tablas **separadas a propósito**: la caché se puede vaciar sin perder los favoritos.
  No hay llave foránea porque un favorito debe existir aunque la caché esté vacía.
* `favoritos` guarda una copia del producto (no solo el `id`) para dibujar la pantalla de Favoritos **sin internet**.
* `mis_publicaciones` usa una clave **local autoincremental**: JSONPlaceholder responde siempre `id = 101` al crear,
  así que ese id no sirve como clave (se guarda aparte en `idRemoto`).
* Los comentarios **no se guardan**: se piden a la API al abrir el detalle (si no hay internet se muestra un aviso, pero la publicación sí se ve).

### Versiones del esquema (migraciones)

| Versión | Cambio | Migración |
|---|---|---|
| 1 | Tabla `favoritos` (Etapa 1 del manual de persistencia) | — |
| 2 | Tablas `productos_cache`, `publicaciones_cache` y `mis_publicaciones` (Etapa 2: caché offline y POST guardado) | `MIGRACION_1_2`: `CREATE TABLE` de las tres tablas nuevas, conserva los favoritos |

---

## 4. Pantallas y navegación

```
 [Productos] ──tap──> [Detalle producto] (corazón)
     │ corazón en la barra
     └────────────> [Favoritos] ──tap──> [Detalle producto]
 [Publicaciones] ──tap──> [Detalle publicación + comentarios]
     │ botón +
     └────────────> [Nueva publicación] (POST)
```

La barra inferior cambia entre **Productos**, **Publicaciones** y **Favoritos**.

---

## 5. Plan por checkpoint

| Checkpoint | Contenido | Etiqueta git |
|---|---|---|
| Habilitador | Proyecto Android (Kotlin + Compose) que compila | incluido en `checkpoint-1` |
| 1 – Diseño (20 pts) | Este documento, modelos del dominio (`model/`), `Resultado`, formato y pruebas unitarias | `checkpoint-1` |
| 2 – APIs (40 pts) | Retrofit + Gson + OkHttp, DTO, servicios, **RemoteDataSources**, repositorios, ViewModels y pantallas (GET y POST) | `checkpoint-2` |
| 3 – Base de datos (40 pts) | Room: favoritos (v1), caché offline y publicaciones propias (v2 + migración), **LocalDataSources** | `checkpoint-3` |
