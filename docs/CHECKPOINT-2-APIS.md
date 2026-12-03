# Checkpoint 2 – Implementación de APIs

Se siguió el **Manual de Retrofit** (Etapas 1 a 5) con las dos APIs del repositorio, agregando una capa de
**DataSources remotos** entre el repositorio y Retrofit.

```
Vista (Compose) <-- ViewModel <-- Repositorio <-- RemoteDataSource <-- Interfaz de Retrofit <-- Internet
 dibuja el estado   guarda el     convierte DTO     unica clase que      describe los
                    estado        y traduce errores  llama a Retrofit     endpoints
```

## 1. Instalación (Etapa 1 del manual)

| Archivo | Cambio |
|---|---|
| `gradle/libs.versions.toml` / `app/build.gradle.kts` | Retrofit 2.9.0, converter-gson, OkHttp logging-interceptor 4.12.0, corrutinas, Coil (imágenes), navigation-compose, MockWebServer (pruebas) |
| `settings.gradle.kts` | `mavenCentral()` (ahí vive Retrofit) |
| `AndroidManifest.xml` | `<uses-permission android:name="android.permission.INTERNET" />` |
| `app/build.gradle.kts` | `buildConfig = true` para usar `BuildConfig.DEBUG` (registro de peticiones solo en debug) |
| `proguard-rules.pro` | `-keep` de los DTO para que R8 no renombre sus campos |

## 2. Endpoints consumidos

| API | Verbo | Ruta | Función en el servicio | Pantalla |
|---|---|---|---|---|
| DummyJSON | `GET` | `products?limit=20&skip=0&select=...` | `DummyJsonService.obtenerProductos` | Productos (cuadrícula paginada) |
| DummyJSON | `GET` | `products/{id}` | `DummyJsonService.obtenerProducto` | Detalle del producto (galería, precio, descuento, descripción) |
| JSONPlaceholder | `GET` | `posts?_start=0&_limit=20` | `JsonPlaceholderService.obtenerPublicaciones` | Publicaciones (lista paginada) |
| JSONPlaceholder | `GET` | `posts/{id}` | `JsonPlaceholderService.obtenerPublicacion` | Detalle de la publicación |
| JSONPlaceholder | `GET` | `posts/{id}/comments` | `JsonPlaceholderService.obtenerComentarios` | Comentarios en el detalle |
| JSONPlaceholder | `POST` | `posts` (cuerpo JSON con `@Body`) | `JsonPlaceholderService.crearPublicacion` | Nueva publicación |

`baseUrl` (terminan en `/`, y las rutas no empiezan con `/`):

* `https://dummyjson.com/`
* `https://jsonplaceholder.typicode.com/`

## 3. Archivos

| Capa | Archivo | Qué hace |
|---|---|---|
| DTO | `data/remote/ProductoDtos.kt` | `ProductosResponse`, `ProductoDto` (campos opcionales anulables) |
| DTO | `data/remote/PublicacionDtos.kt` | `PublicacionDto`, `ComentarioDto`, `NuevaPublicacionRequest` (`@SerializedName`) |
| Servicio | `data/remote/DummyJsonService.kt`, `JsonPlaceholderService.kt` | Endpoints con `@GET`, `@POST`, `@Query`, `@Path`, `@Body` |
| Retrofit | `data/remote/FabricaRetrofit.kt`, `RetrofitClient.kt` | Un solo `OkHttpClient` (timeouts de 15 s, logging en debug) y una instancia por `baseUrl` |
| **DataSource remoto** | `data/remote/ProductoRemoteDataSource.kt`, `PublicacionRemoteDataSource.kt` | Única clase que llama a cada servicio; devuelve DTO |
| Repositorio | `data/ProductoRepository.kt`, `PublicacionRepository.kt` | DTO → modelo (`Mapeadores.kt`) y errores → `Resultado` (`LlamarApi.kt`) |
| ViewModel | `ui/productos`, `ui/productodetalle`, `ui/publicaciones`, `ui/publicaciondetalle`, `ui/nuevapublicacion` | `StateFlow` con cargando / datos / error |
| Vista | `ui/*Screen.kt`, `ui/components/*`, `ui/navigation/AppNavigation.kt` | Tres estados (cargando, error con Reintentar, datos), "Cargar más", barra inferior |

## 4. Manejo de errores (`data/LlamarApi.kt`)

| Excepción | Cuándo | Mensaje |
|---|---|---|
| `HttpException` | 4xx / 5xx | "El servidor respondio con un error (codigo 404)." |
| `IOException` | Sin internet, servidor caído, timeout | "No hay conexion a internet..." |
| `CancellationException` | Se salió de la pantalla | Se vuelve a lanzar (no es error) |
| `Exception` | JSON que no coincide, etc. | "Ocurrio un error inesperado." |

## 5. POST a JSONPlaceholder

```
POST https://jsonplaceholder.typicode.com/posts
Content-Type: application/json; charset=UTF-8

{"title":"Hola","body":"Mi primer POST","userId":1}

<-- 201  { "title": "Hola", "body": "Mi primer POST", "userId": 1, "id": 101 }
```

El formulario valida (`NuevaPublicacion.validar()`) antes de enviar. **JSONPlaceholder no guarda nada**: responde con
`id = 101`, pero la publicación no aparece en `GET /posts`. En el Checkpoint 3 se guarda en Room para que sí se vea.

## 6. Pruebas (sin internet, con MockWebServer)

`.\gradlew.bat testDebugUnitTest`

| Prueba | Qué comprueba |
|---|---|
| `JsonPlaceholderServiceTest` | `_start`/`_limit` en la URL, `@Path` de comentarios, el POST envía exactamente el JSON esperado |
| `DummyJsonServiceTest` | `limit`/`skip`/`select`, campo faltante (`brand`) queda en `null` sin error |
| `PublicacionRepositoryTest` | 404 → `Resultado.Error` con el código, servidor caído → error de conexión, JSON roto → error inesperado, POST marca la publicación como propia |
| `MapeadoresTest` | Valores por defecto cuando faltan campos en el JSON |

## 7. Cómo probarlo

1. Abrir la app con internet: aparece la cuadrícula de productos (20). Tocar **Cargar más** trae los siguientes 20.
2. Tocar un producto: galería, precio con descuento, calificación, stock y descripción.
3. Pestaña **Publicaciones**: lista del muro; al tocar una se ven su contenido y sus comentarios.
4. Botón **Publicar**: llenar título y contenido → aparece "Publicación creada, id 101".
5. Con **modo avión**: error con botón **Reintentar** (en el Checkpoint 3 la app funciona sin internet).
6. En Logcat, filtro `OkHttp`: se ven cada petición y su respuesta.
