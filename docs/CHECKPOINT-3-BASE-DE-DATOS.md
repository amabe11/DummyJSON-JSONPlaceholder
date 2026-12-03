# Checkpoint 3 – Implementación de base de datos (Room)

Se siguió el **Manual de persistencia** en sus dos etapas, agregando una capa de **DataSources locales**
entre los repositorios y los DAO de Room.

```
                    +-- RemoteDataSource --> Retrofit --> DummyJSON / JSONPlaceholder
Repositorio --------+
  (coordina)        +-- LocalDataSource  --> DAO de Room --> SQLite (mercado.db)

API --llena--> Room (caché) --Flow--> Repositorio --> ViewModel --> Pantalla
```

**Regla de oro (fuente única de verdad):** las listas nunca muestran lo que llega de la API; siempre muestran lo que hay
en Room. La API solo sirve para llenar Room.

## 0. Dependencias

| Archivo | Cambio |
|---|---|
| `build.gradle.kts` (raíz) | plugins `com.google.devtools.ksp` 2.3.14 y `androidx.room` 2.8.5 |
| `app/build.gradle.kts` | `room-runtime`, `room-ktx` (Flow y suspend), `ksp(room-compiler)`, `room { schemaDirectory("$projectDir/schemas") }` |

> El manual usa **kapt** con Kotlin 1.9. Este proyecto usa Kotlin 2.2 + AGP 9 (los que trae el Android Studio
> actual con JDK 25), donde el procesador recomendado es **KSP**: cumple el mismo papel (`ksp(...)` en vez de
> `kapt(...)`). El esquema de cada versión queda exportado en `app/schemas/` (`1.json`, `2.json`).

## Etapa 1 – Favoritos (base de datos versión 1)

| Archivo | Qué es |
|---|---|
| `data/local/FavoritoEntity.kt` | `@Entity(tableName = "favoritos")`: copia completa del producto + `agregadoEn` |
| `data/local/FavoritoDao.kt` | `observarFavoritos(): Flow`, `observarIdsFavoritos(): Flow`, `insertar` (REPLACE), `eliminarPorId` |
| `data/local/MercadoDatabase.kt` | `@Database` singleton, archivo `mercado.db` |
| `data/local/FavoritoLocalDataSource.kt` | Única clase que usa el `FavoritoDao` |
| `data/FavoritosRepository.kt` | Entidad ↔ `ProductoResumen` (`Mapeadores.kt`) |
| `ui/productos/ProductosViewModel.kt`, `ui/productodetalle/ProductoDetalleViewModel.kt` | `AndroidViewModel` + `combine(estado, favoritosIds)` |
| `ui/favoritos/FavoritosViewModel.kt`, `FavoritosScreen.kt` | Pantalla que sale **solo de Room** (funciona sin internet) |
| `ui/components/ProductoCard.kt`, `ProductoDetalleScreen.kt` | Corazón (la tarjeta no sabe de Room: recibe `esFavorito` y `onFavoritoClick`) |
| `ui/navigation/AppNavigation.kt` | Pestaña **Favoritos** |

## Etapa 2 – Caché offline y publicaciones propias (versión 2 + migración)

| Archivo | Qué es |
|---|---|
| `data/local/ProductoCacheEntity.kt` / `ProductoCacheDao.kt` | Tabla `productos_cache`: `observarTodos`, `contar` (= `skip` de la página siguiente), `insertarTodos` |
| `data/local/PublicacionCacheEntity.kt` / `PublicacionCacheDao.kt` | Tabla `publicaciones_cache`: también `obtenerPorId` para abrir el detalle sin internet |
| `data/local/MiPublicacionEntity.kt` / `MiPublicacionDao.kt` | Tabla `mis_publicaciones`: lo creado con `POST` (clave local autoincremental) |
| `data/local/ProductoLocalDataSource.kt`, `PublicacionLocalDataSource.kt` | DataSources locales |
| `data/local/MercadoDatabase.kt` | `version = 2`, 4 entidades, `MIGRACION_1_2`, `addMigrations(...)` |
| `data/ProductoRepository.kt`, `PublicacionRepository.kt` | Coordinan remoto + local: `observar...()` (Room), `cargarSiguientePagina()` (API → Room) |
| `data/Dependencias.kt` | Arma cada repositorio con sus DataSources |
| `ui/productos/ProductosViewModel.kt`, `ui/publicaciones/PublicacionesViewModel.kt` | `combine(listaDeRoom, estadoRed, ...)`; si ya hay caché **no** se llama a la API al abrir |
| `MercadoApplication.kt` + `AndroidManifest.xml` | Coil con `respectCacheHeaders(false)`: las imágenes ya vistas se ven sin internet |

### La migración 1 → 2 (receta del manual)

1. Se crean las entidades nuevas. 2. Se sube `version = 2`. 3. Se escribe `Migration(1, 2)` con el SQL.
4. Se registra con `addMigrations(MIGRACION_1_2)`.

```kotlin
val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `productos_cache` (`id` INTEGER NOT NULL, `titulo` TEXT NOT NULL, " +
            "`categoria` TEXT NOT NULL, `marca` TEXT, `precio` REAL NOT NULL, `descuentoPorcentaje` REAL NOT NULL, " +
            "`calificacion` REAL NOT NULL, `stock` INTEGER NOT NULL, `miniaturaUrl` TEXT NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `publicaciones_cache` (`id` INTEGER NOT NULL, `usuarioId` INTEGER NOT NULL, " +
            "`titulo` TEXT NOT NULL, `contenido` TEXT NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `mis_publicaciones` (`idLocal` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`idRemoto` INTEGER NOT NULL, `usuarioId` INTEGER NOT NULL, `titulo` TEXT NOT NULL, " +
            "`contenido` TEXT NOT NULL, `creadaEn` INTEGER NOT NULL)")
    }
}
```

El SQL se comparó contra el `createSql` que Room generó en `app/schemas/.../2.json`: las tres tablas coinciden
exactamente, y `favoritos` es idéntica en `1.json` y `2.json` (la migración no la toca, así que los favoritos se conservan).

### POST + Room

JSONPlaceholder responde `201` con `id = 101`, pero **no guarda** la publicación. Por eso
`PublicacionRepository.crearPublicacion()` hace el `POST` y, si sale bien, la guarda en `mis_publicaciones`.
La lista de publicaciones combina `mis_publicaciones` (primero, con la etiqueta "Mi publicacion") y `publicaciones_cache`.
Las publicaciones propias se pueden eliminar desde su detalle.

## Pruebas

`.\gradlew.bat testDebugUnitTest` → **31 pruebas, 0 fallos**. Los DAO de Room son interfaces, así que los repositorios
se prueban en la JVM con DAOs en memoria (`DaosEnMemoria.kt`) + MockWebServer:

| Prueba | Qué comprueba |
|---|---|
| `ProductoRepositoryTest` | La página se guarda en Room, `skip` = lo ya guardado, sin internet la caché sigue disponible |
| `PublicacionRepositoryTest` | `_start` = lo guardado, detalle desde Room sin internet, un error de red no borra la caché, el POST se guarda y aparece primero, si el POST falla no se guarda nada, eliminar una propia |
| `FavoritosRepositoryTest` | Agregar guarda una copia completa, quitar la elimina |

## Cómo probarlo (Database Inspector: *View > Tool Windows > App Inspection*, base `mercado.db`)

**Favoritos**
- [ ] Tocar el corazón de 3 productos: se ponen rojos. En la pestaña **Favoritos** aparecen.
- [ ] Abrir el detalle de uno: el corazón de la barra superior está relleno. Quitarlo: en la lista ya está vacío.
- [ ] Cerrar la app por completo y abrirla: los favoritos siguen ahí.

**Caché offline**
- [ ] Primera vez con internet: `productos_cache` y `publicaciones_cache` tienen 20 filas cada una.
- [ ] Modo avión + cerrar y abrir la app: las listas aparecen al instante (no se llama a la API).
- [ ] Modo avión + **Cargar más**: la lista sigue visible y abajo aparece el error con **Reintentar**.
- [ ] Modo avión: abrir una publicación guardada → se ve su contenido; los comentarios muestran el error.
- [ ] Primera vez sin internet (Wipe Data): error a pantalla completa con **Reintentar**.

**Publicaciones propias**
- [ ] **Publicar** → la publicación aparece primero en la lista y en la tabla `mis_publicaciones` (`idRemoto = 101`).
- [ ] Abrirla → icono de papelera → desaparece de la lista y de la tabla.

**Migración**
- [ ] Instalar la versión de la etapa 1 (commit "Checkpoint 3 (etapa 1)"), marcar favoritos y actualizar a la
      versión final **sin desinstalar**: los favoritos siguen y existen las tablas nuevas.
