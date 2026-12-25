# Melody — Documento Maestro de Contexto Técnico (`CONTEXT.md`)

## 1. Objetivo del Proyecto y Relación con Lark Player

**Melody** (`com.example.melody`) es un reproductor de música local para Android, 100% autónomo y funcional, diseñado sobre **Jetpack Compose (Material 3)**, **AndroidX Media3 (`ExoPlayer` + `MediaSessionService`)** y **Room**.

Para el diseño funcional, visual y de flujos de usuario se realizó ingeniería inversa estática puntual sobre el APK de referencia **Lark Player** (`com.dywx.larkplayer`, ubicado en `C:\Users\yahir\APK_An\apk\extracted\base.apk`) empleando las herramientas MCP de **REA / JADX**. Todas las consultas a `MediaStore`, agrupación por carpetas/artistas/álbumes, detección de archivos `.lrc`, listas inteligentes, menús contextuales, ecualizador y visualizador de espectro se reimplementaron de forma limpia, reactiva y desacoplada en Kotlin moderno dentro de `Melody/`.

---

## 2. Stack Tecnológico Verificado

| Componente | Versión / Configuración | Notas Críticas |
| :--- | :--- | :--- |
| **Android Gradle Plugin (AGP)** | `9.4.1` | Incluye soporte Kotlin integrado (`com.android.application`). **Prohibido** agregar el plugin antiguo `org.jetbrains.kotlin.android`. |
| **Kotlin & Compose Compiler** | `2.2.10` (`org.jetbrains.kotlin.plugin.compose`) | Configurado en `gradle/libs.versions.toml`. |
| **KSP (Kotlin Symbol Processing)** | `2.2.10-2.0.2` (`com.google.devtools.ksp`) | Usado por el compilador de Room (`room-compiler`). |
| **SDK de Compilación / Mínimo** | `compileSdk = 37` / `minSdk = 24` / `targetSdk = 35` | Compatible desde Android 7.0 hasta Android 16+. |
| **Compose BOM** | `2026.02.01` | Material 3, Material Icons Extended, Activity Compose (`1.12.4`), Navigation Compose (`2.8.8`), Lifecycle ViewModel Compose (`2.8.7`). |
| **AndroidX Media3** | `1.5.1` | `media3-exoplayer`, `media3-session`, `media3-ui`, `media3-common`. |
| **AndroidX Room** | `2.7.0` | `room-runtime`, `room-ktx`, `room-compiler` (vía KSP). |
| **Coil Compose** | `2.7.0` | Carga asíncrona de carátulas: miniaturas aisladas en listas (`list_thumb_...`) y carátulas embebidas en alta resolución bajo demanda en el reproductor (`HighResArtworkLoader`, `player_artwork_hires_...`). |

---

## 3. Arquitectura por Capas y Árbol de Archivos (`.kt`)

El proyecto sigue una arquitectura limpia dividida en cuatro capas principales dentro de `app/src/main/java/com/example/melody/`:

```text
com.example.melody/
├── MainActivity.kt                        # Punto de entrada y contenedor raíz (MelodyApp) con Box edge-to-edge que superpone LibraryScreen y ExpandablePlayerContainer.
├── domain/
│   └── model/
│       ├── Song.kt                        # Modelo de pista de audio (id, title, artist, album, duration, contentUri, albumArtUri, folderName, folderPath, fileSize, hasLyrics, lrcFilePath).
│       ├── Playlist.kt                    # Modelo de lista de reproducción de usuario (id, name, createdAt, songIds, songs).
│       ├── SortOption.kt                  # Criterios de ordenamiento de canciones (SortOption) y de agrupaciones Carpetas/Artistas/Álbumes (GroupSortOption).
│       ├── LibraryModels.kt               # Pestañas principales (LibraryTab), tamaño de filas (SongItemSize: LARGE por defecto / COMPACT), agrupaciones (FolderGroup, ArtistGroup, AlbumGroup) y líneas de letras sincronizadas (LyricLine).
│       └── EqualizerModels.kt             # Tipos de listas inteligentes (SmartPlaylistType), temporizador (SleepTimerOption), estilos de visualizador (VisualizerStyle incl. VINYL), y modelos del ecualizador (16 EqualizerPreset estilo Lark Player con bassBoostStrength, EqualizerBand con shortFrequencyLabel, EqualizerUiState).
├── data/
│   ├── local/
│   │   ├── MediaStoreScanner.kt           # Escaneo ultrarrápido O(N) en Dispatchers.IO (< 0.5s) con consulta batch de archivos .lrc en MediaStore.Files, lectura bajo demanda de letras (.lrc o ID3 USLT en readLyricsForSong) y actualización de metadatos en MediaStore.
│   │   ├── MelodyDatabase.kt              # Base de datos Room (versión 3) con fallbackToDestructiveMigration(true).
│   │   ├── FavoriteSongEntity.kt          # Entidad Room para canciones favoritas (favorite_songs).
│   │   ├── FavoriteSongDao.kt             # DAO reactivo (Flow) de canciones favoritas.
│   │   ├── PlaylistEntity.kt              # Entidad Room de listas de usuario (playlists) y relación muchos-a-muchos (PlaylistSongCrossRef).
│   │   ├── PlaylistDao.kt                 # DAO reactivo de listas de reproducción y cruces canción-playlist.
│   │   ├── PlaybackStatsEntity.kt         # Entidad Room para conteo de reproducciones (playCount), fecha de última reproducción (lastPlayedAt) y exclusión (isHidden).
│   │   ├── PlaybackStatsDao.kt            # DAO reactivo de estadísticas de reproducción y gestión de canciones ocultas.
│   │   ├── SongMetadataOverrideEntity.kt  # Entidad Room para sobrescritura local de etiquetas (customTitle, customArtist, customAlbum, updatedAt).
│   │   └── SongMetadataOverrideDao.kt     # DAO reactivo para consultar, guardar y restaurar etiquetas personalizadas por canción.
│   └── repository/
│       └── MusicRepository.kt             # Fuente única de verdad que coordina MediaStoreScanner y los 4 DAOs de Room.
├── playback/
│   ├── AudioPlaybackService.kt            # MediaSessionService con ExoPlayer en segundo plano y AudioEffectsManager (Equalizer + BassBoost sobre el audioSessionId).
│   └── PlayerControllerManager.kt         # Gestor asíncrono de MediaController (cola de reproducción, Play Next, limpiar cola excepto actual, mover pista con moveMediaItem, Shuffle, Repeat, cyclePlaybackMode, modos directos RepeatOne/RepeatAll/Shuffle, Seek y PlaybackSpeed).
└── ui/
    ├── theme/
    │   ├── Color.kt                       # Paleta oscura inspirada en Lark Player (#0E171E fondo, #17232D superficie, #38B6FF acento celeste, #1E7E48 verde MiniPlayer).
    │   ├── Type.kt                        # Tipografía Material 3.
    │   └── Theme.kt                       # Configuración de MelodyTheme.
    ├── viewmodel/
    │   └── PlayerViewModel.kt             # Estado reactivo unificado (PlayerUiState), preferencias persistentes en SharedPreferences ("melody_prefs": SongItemSize y VisualizerStyle), combinación de overrides ID3, listas inteligentes, ordenamiento contextual, temporizador (Sleep Timer), ecualizador y visualizador.
    ├── library/
    │   └── LibraryScreen.kt               # Pantalla principal con cabecera compacta, buscador animado, SlidingLibraryTabBar (píldora celeste deslizante sincronizada frame a frame con HorizontalPager, pageSpacing 12.dp), lista de canciones directa sin cabecera "Reproducir todo" con bottomContentPadding para el MiniPlayer, SortBottomSheet, SongRowItem adaptable (SongItemSize.LARGE por defecto / COMPACT) sin botón ⋮ (menú contextual por pulsación larga de 1000 ms), SongArtwork con caché de miniaturas aislada (`list_thumb_...`), SongActionsBottomSheet, SongInfoDialog, MediaInfoEditDialog y SettingsDialog (Tamaño de canciones en la lista + Efecto Visualizador + Canciones Ocultas).
    ├── player/
    │   ├── HighResArtworkLoader.kt        # Cargador bajo demanda de carátulas en alta resolución en Dispatchers.IO (`MediaMetadataRetriever.embeddedPicture` liberado en `try/finally` para `minSdk = 24`, fallback `ContentResolver.loadThumbnail(1024x1024)` en API 29+, `LruCache` de 8 pistas) y generadores de claves Coil separadas (`list_thumb_...`, `player_artwork_hires_...`, `player_artwork_uri_...`).
    │   ├── MiniPlayer.kt                  # Helpers compartidos de extracción de color dinámico (LruCache + BitmapFactory en Dispatchers.IO con fallback a `HighResArtworkLoader`), métricas MiniPlayerMetrics sincronizadas con SongItemSize (LARGE: 60.dp/12.dp/80.dp; COMPACT: 48.dp/8.dp/68.dp) y MiniPlayerControlsRow (alineado con start=16.dp a SongRowItem, botón de modo y Play/Pause circular con anillo de progreso en Canvas).
    │   ├── ExpandedPlayerSheet.kt         # Contenedor unificado ExpandablePlayerContainer (Animatable expandProgress + eqProgress + queueProgress 0f..1f) con transición continua Morph entre Mini-Reproductor, Reproductor minimalista estilo Lark Player (carátula en alta resolución con `ImageRequest` memorizado, `placeholderMemoryCacheKey` desde la miniatura de lista y `FilterQuality.High`), visualizador Tocadiscos/Vinilo (`VisualizerStyle.VINYL` con rotación continua en `withFrameNanos`, color dinámico y `VinylTonearmOverlay` sincronizado al progreso), Ecualizador vertical MotionEq (consola de barras verticales en Canvas, botón Reiniciar, 16 preajustes en cuadrícula de 2 columnas), Fila deslizante con Morph (`QueuePanelView` con mini-cabecera de 52.dp, línea de progreso bajo el texto, acciones ubicar/limpiar, filas limpias con barras blancas y reordenamiento por arrastre, y 3 píldoras simétricas solo con iconos), PlayerMoreBottomSheet (⋮), MinimalistSeekBar de 3.dp y Letras.
    ├── favorites/
    │   └── FavoritesScreen.kt             # Vista auxiliar de canciones favoritas (usa SongRowItem con pulsación larga de 1000 ms y SongActionsBottomSheet).
    └── playlists/
        └── PlaylistsScreen.kt             # Vista auxiliar de listas de reproducción (usa SongRowItem con pulsación larga de 1000 ms y SongActionsBottomSheet).
```

---

## 4. Esquema de `MelodyDatabase` (Room `version = 3`)

1. **`favorite_songs` (`FavoriteSongEntity`)**:
   - `songId: Long` (`@PrimaryKey`)
   - `addedAt: Long`
2. **`playlists` (`PlaylistEntity`)**:
   - `playlistId: Long` (`@PrimaryKey(autoGenerate = true)`)
   - `name: String`
   - `createdAt: Long`
3. **`playlist_song_cross_ref` (`PlaylistSongCrossRef`)**:
   - `playlistId: Long`, `songId: Long` (`primaryKeys = ["playlistId", "songId"]`)
   - `addedAt: Long`
4. **`playback_stats` (`PlaybackStatsEntity`)**:
   - `songId: Long` (`@PrimaryKey`)
   - `playCount: Int`
   - `lastPlayedAt: Long`
   - `isHidden: Boolean`
5. **`song_metadata_overrides` (`SongMetadataOverrideEntity`)**:
   - `songId: Long` (`@PrimaryKey`)
   - `customTitle: String?`
   - `customArtist: String?`
   - `customAlbum: String?`
   - `updatedAt: Long`

---

## 5. Funcionalidades Implementadas (Iteraciones 1 a 4) y Alcance

### Funcionalidades Completadas (`✅`)
- **Iteración 1 — Núcleo de Audio y Persistencia**:
  - Escaneo real de `MediaStore.Audio.Media`, reproducción en segundo plano con `MediaSessionService` (`ExoPlayer`), notificación multimedia del sistema, `MiniPlayer`, reproductor expandido, favoritos y playlists locales en Room.
- **Iteración 2 — Agrupaciones, Letras `.lrc` y Estética Lark Player**:
  - Navegación por Chips (`Canciones`, `Playlists`, `Carpetas`, `Artistas`, `Álbumes`), detección y parser de archivos `.lrc` sincronizados (`[mm:ss.xx]`), insignia `LETRAS` en filas, indicador animado de ecualizador en la pista activa y paleta oscura de Lark Player.
- **Iteración 3 — Mapa de Navegación, Listas Inteligentes, Menú Contextual y Efectos de Audio**:
  - Eliminación del `NavigationBar` inferior redundante, `SortBottomSheet` contextual con dirección Ascendente/Descendente, 4 listas inteligentes (*Favoritos*, *Más reproducidas*, *Recién reproducidas / Historial*, *Con letras*), menú contextual `SongActionsBottomSheet` (*Reproducir siguiente*, *Añadir a playlist*, *Compartir*, *Ocultar/Restaurar*), control de velocidad (`0.5x` - `2.0x`), temporizador de apagado (*Sleep Timer*) y ecualizador multibanda + *Bass Boost* vinculado al `audioSessionId`.
- **Iteración 4 — Editor de Etiquetas ID3, Visualizador de Espectro / Onda y Optimización en Dispositivo Real**:
  - `MediaInfoEditDialog` con persistencia reactiva en Room (`SongMetadataOverrideEntity`), restauración a valores originales y actualización opcional en `MediaStore`.
  - Visualizador reactivo en `Canvas` (`VisualizerArtworkStage`) sin requerir `RECORD_AUDIO` (`Desactivado`, `Espectro Circular`, `Barras de Frecuencia`, `Onda`), configurable desde el diálogo **Configuración (`SettingsDialog`)** de la cabecera junto con la gestión de **Canciones Ocultas**.
  - Barra de progreso limpia y fluida con `Slider` de Material 3 en `ExpandedPlayerSheet.kt`.
  - Optimización crítica $O(N)$ en memoria dentro de `MediaStoreScanner.scanSongs` (`Dispatchers.IO`, consulta batch única a `MediaStore.Files` para `.lrc` y lectura diferida de letras embebidas ID3 `USLT` bajo demanda en `readLyricsForSong`), reduciendo el tiempo de carga inicial en dispositivos físicos reales a `< 0.5s`.
- **Iteración 5 — Filas de Canciones Limpias y Menú Contextual por Pulsación Larga (1 s)**:
  - Se eliminó el botón de tres puntos (`⋮` / `Icons.Default.MoreVert`) del extremo derecho de `SongRowItem`, conservando únicamente el botón de favorito (corazón) para dar mayor ancho disponible a título y artista/álbum.
  - `SongActionsBottomSheet` ahora se invoca manteniendo presionada cualquier fila de canción durante **1 segundo exacto (`1000 ms`)** mediante detección segura contra scroll (`pointerInput` + `awaitEachGesture` + `viewConfiguration.touchSlop` + `PressInteraction` + feedback háptico `HapticFeedbackType.LongPress`), consumiendo los eventos restantes al disparar el menú para evitar que se active `onClick`. Un toque corto sigue reproduciendo la canción al instante.
  - Comportamiento unificado en `Canciones`, `Playlists` (inteligentes y de usuario), `Carpetas`, `Artistas`, `Álbumes`, `FavoritesScreen.kt` y `PlaylistsScreen.kt`.
- **Iteración 6 — Lista de Canciones Directa y Rediseño Edge-to-Edge de `MiniPlayer.kt`**:
  - Se eliminó la fila/cabecera "Reproducir todo (N)" en `LibraryTab.SONGS` (`LibraryScreen.kt`) para que las canciones comiencen directamente debajo de la fila de chips horizontales.
  - `MainActivity.kt` ahora permite que las listas se desplacen detrás del borde superior redondeado del `MiniPlayer`, propagando `innerPadding.calculateBottomPadding()` como `bottomContentPadding` a todas las listas y vistas de detalle de `LibraryScreen.kt`.
  - Rediseño completo de `MiniPlayer.kt` estilo Lark Player: anclado edge-to-edge abajo con esquinas redondeadas solo arriba (`20.dp`) y fondo extendido tras la barra de gestos (`navigationBarsPadding()` aplicado al contenido interno); color de fondo dinámico extraído del `Bitmap` de la carátula con `BitmapFactory` (`inSampleSize` en `Dispatchers.IO`, caché `LruCache` y mezcla con `#141C22`, fallback `#1B2A34`, transición con `animateColorAsState`); carátula cuadrada redondeada de `48.dp`; 2 controles a la derecha (botón único de ciclo `cyclePlaybackMode` y botón circular Play/Pause de `42.dp` con anillo de progreso `Canvas`); sin botón de siguiente pista ni barra lineal inferior; gesto horizontal (`detectHorizontalDragGestures`) para pista siguiente/anterior.
- **Iteración 7 — Navegación Horizontal con `HorizontalPager` en `LibraryScreen.kt`**:
  - Se reemplazó el intercambio estático `when (activeTab)` por `androidx.compose.foundation.pager.HorizontalPager` (`rememberPagerState`, `beyondViewportPageCount = 1`) con las 5 pestañas de `LibraryTab.entries` (`Canciones`, `Playlists`, `Carpetas`, `Artistas`, `Álbumes`).
  - Sincronización bidireccional sin bucles: al deslizar el pager, `LaunchedEffect(pagerState.settledPage)` limpia cualquier detalle previo, actualiza `PlayerViewModel` (`onSelectTab`) y hace `chipsListState.animateScrollToItem(settledPage)`; al tocar un chip, actualiza `onSelectTab` y lanza en paralelo `chipsListState.animateScrollToItem(index)` y `pagerState.animateScrollToPage(index)`.
  - Se bloquea el deslizamiento entre pestañas (`userScrollEnabled = !isShowingDetail`) al navegar dentro de una Carpeta, Artista, Álbum o Playlist (con `BackHandler(enabled = activeTab == ...)`), y se comprobó que `SongRowItem` cancela su temporizador de pulsación larga de 1 s al superar `touchSlop` o al consumirse el movimiento horizontal.
- **Iteración 8 — Píldora Deslizante en Chips y Transición Continua Morph (`ExpandablePlayerContainer`)**:
  - `SlidingLibraryTabBar` en `LibraryScreen.kt` dibuja una píldora celeste (`#38B6FF`) única en `drawBehind`, interpolando posición `x` y ancho exactos con `onGloballyPositioned` y `pagerState.currentPage + pagerState.currentPageOffsetFraction`, con interpolación de color del texto (`LarkTextSecondary` ↔ `Color.White`), `pageSpacing = 12.dp` en `HorizontalPager` y auto-scroll suave centrado.
  - Se reemplazó `ModalBottomSheet` por `ExpandablePlayerContainer` en `ExpandedPlayerSheet.kt` y `MainActivity.kt`, un contenedor único gobernado por `Animatable(0f)` (`0f` = colapsado, `1f` = expandido) con color dinámico compartido extraído de la carátula, scrim oscuro (`0.55f * progress`), interpolación de altura y esquinas (`20.dp` → `0.dp`), cross-fade de controles y **carátula única compartida** (tamaño, posición y radio con `lerp`).
  - Soporta toque para expandir, arrastre vertical 1:1 desde el mini-reproductor o reproductor expandido (con umbrales `0.35f` / `0.65f` y velocidad), `NestedScrollConnection` para colapsar listas internas (`Letras`, `Efectos`, `Cola`) solo al estar en el tope, `BackHandler(enabled = expandProgress.value > 0.5f)` y swipe horizontal en el mini-reproductor para pista siguiente/anterior sin conflictos.
- **Iteración 9 — Preferencia Persistente de Tamaño de Filas (`SongItemSize`) en `SettingsDialog`**:
  - Se agregó `SongItemSize` (`LARGE` = `"Grande (Lark)"` por defecto, `COMPACT` = `"Compacto"`) en `LibraryModels.kt`, expuesto en `PlayerUiState` y persistido en `SharedPreferences("melody_prefs", MODE_PRIVATE)` bajo la clave `"song_item_size"` en `PlayerViewModel.kt`.
  - `SongRowItem` (y `SongArtwork` / `EqualizerBarsOverlay`) ajustan dinámicamente carátula (`60.dp`/`12.dp` vs `48.dp`/`8.dp`), espaciado (`vertical 10.dp`, `gap 14.dp` vs `8.dp`/`12.dp`), indicador de ecualizador (`22.dp` vs `18.dp`) y tipografía (`16.5.sp`/`13.sp` vs `bodyLarge`/`bodySmall`) en toda la app (`Canciones`, detalles de `Playlists`, `Carpetas`, `Artistas`, `Álbumes`, `FavoritesScreen.kt` y `PlaylistsScreen.kt`).
  - Se añadió la sección **"Tamaño de canciones en la lista"** en `SettingsDialog` (`LibraryScreen.kt`) con scroll vertical integrado para evitar conflictos con la lista de canciones ocultas.
- **Iteración 10 — Reproductor Expandido Minimalista, `PlayerMoreBottomSheet` y Vista `Fila`**:
  - Se eliminaron la barra superior de píldoras (`Carátula | Letras | Efectos | Cola`), los botones superiores de flecha/cola y la caja oscura de 5 acciones rápidas en `ExpandablePlayerContainer` (`ExpandedPlayerSheet.kt`).
  - Nueva vista principal minimalista estilo Lark Player: carátula protagonista arriba (`fillMaxWidth()`, `padding(horizontal = 24.dp)`, `aspectRatio(1f)`, `RoundedCornerShape(16.dp)`) manteniendo el Morph compartido y mostrando `VisualizerArtworkStage` solo cuando `visualizerStyle != NONE`; bloque de título (`24.sp` negrita) y artista (`15.sp`) con solo 2 iconos (**Favorito** y **`⋮`**); `MinimalistSeekBar` de `3.dp` con pulgar discreto y tiempos (`12.sp`); 3 controles de transporte limpios en blanco/crema (`FastRewind`, `Play/Pause` sin círculo, `FastForward`); y barra inferior con **Ecualizador** (`Tune`), verso sincronizado / `"Ver letras"` clickeable y **Fila** (`QueueMusic`).
  - `PlayerMoreBottomSheet` (`⋮`): `ModalBottomSheet` oscuro agrupado con cabecera (carátula `48.dp`, título, artista y lápiz → `MediaInfoEditDialog`), Grupo 1 (*Agregar a la lista de reproducción*, *Compartir*), Grupo 2 (*Visualizador de música*, *Velocidad*, *Temporizador para dormir*) y Grupo 3 (*Ocultar* → oculta y avanza a la siguiente pista).
  - Nueva sub-vista **`Fila`** (`QueueSubView`): mini-cabecera con canción actual + línea delgada de progreso (`2.dp`), panel central con botón de cierre hacia abajo y lista interactiva de la cola, y 3 botones píldora abajo (**Repetir una**, **Repetir todo**, **Aleatorio**) conectados a los nuevos setters directos de `PlayerControllerManager` y `PlayerViewModel`. Las vistas de **Letras** y **Ecualizador** conservan el fondo dinámico con cabecera sencilla de flecha atrás.
- **Iteración 11 — Proporciones y Alineación del Mini-Reproductor Sincronizadas con `SongItemSize`**:
  - Se reemplazó `MiniPlayerCollapsedContentHeight` por `MiniPlayerMetrics` / `miniPlayerMetricsFor(songItemSize)` en `MiniPlayer.kt`.
  - En **`LARGE` (por defecto):** carátula `60.dp` (`12.dp` de radio), `startPadding = 16.dp` alineado en columna con `SongRowItem`, separación `14.dp`, `verticalPadding = 10.dp` (altura total `80.dp`), título `16.5.sp`, artista `13.sp` (`3.dp` entre líneas), icono de modo `24.dp` y Play/Pause circular con anillo de `46.dp`.
  - En **`COMPACT`:** carátula `48.dp` (`8.dp`), `startPadding = 16.dp`, altura `68.dp`, tipografía compacta, icono de modo `22.dp` y Play/Pause de `42.dp`.
  - `ExpandablePlayerContainer` y `MainActivity.kt` derivan la altura colapsada, el origen exacto del Morph de la carátula y `bottomContentPadding` de `miniPlayerMetricsFor(uiState.songItemSize)` para eliminar saltos visuales y evitar que la última canción quede cubierta.
- **Iteración 12 — Ecualizador `MotionEqFragment` con Morph Interactivo, Consola Vertical y 16 Preajustes**:
  - Se reemplazó la navegación plana (`← Ecualizador`) por un `Animatable(0f)` (`eqProgress` en `0f..1f`) en `ExpandablePlayerContainer`: al abrir el ecualizador, la carátula grande escala/vuela con `lerp` a miniatura `48.dp` (`10.dp` de radio) en la mini-cabecera superior junto a título, artista, botón Play/Pause y barra de progreso (`2.dp`), mientras el panel del ecualizador (`24.dp` arriba, tono dinámico más claro) sube desde abajo. Soporta arrastre vertical desde cabecera/chevron y `BackHandler` para regresar suavemente.
  - Nueva consola vertical `VerticalEqualizerBandSlider` en `Canvas` con `detectTapGestures` y `detectVerticalDragGestures`, relleno activo desde `0 dB`, valores en dB arriba y `shortFrequencyLabel` (`60`, `230`, `910`, `3.6K`, `14K`) abajo, animación en cascada con `animateFloatAsState` al cambiar preajustes, botón **"Reiniciar"** (`AudioEffectsManager.reset()`) y atenuación al estar desactivado (mover cualquier banda activa el EQ y selecciona `"Personalizado"`).
  - Cuadrícula `LazyVerticalGrid` de 2 columnas con los **16 preajustes de Lark Player** (*Personalizado*, *Aumento de graves*, *Aumento de voz*, *Aumento de agudos*, *Normal*, *Pop*, *HipHop*, *Rock*, *Electrónica*, *Heavy metal*, *R&B*, *Folk*, *Baile*, *Jazz*, *Clásico*, *Latín*), con curvas en milibelios interpoladas al hardware real y ajuste automático de `BassBoost` en `AudioPlaybackService.kt`.
- **Iteración 13 — Carátulas en Alta Resolución (`HighResArtworkLoader`) y Separación de Cachés Coil**:
  - Se creó `HighResArtworkLoader.kt` manteniendo `MediaStoreScanner.scanSongs()` 100% intacto ($O(N)$): extrae bajo demanda en `Dispatchers.IO` la carátula original embebida mediante `MediaMetadataRetriever.embeddedPicture` (liberando siempre el retriever en `try/finally` por compatibilidad con `minSdk = 24`, sin `.use {}`), con fallback en API 29+ a `ContentResolver.loadThumbnail(uri, Size(1024, 1024), null)` y respaldo final a `song.albumArtUri`. Incluye una caché `LruCache<Long, HighResArtworkSource>(8)` (sin reciclar bitmaps cacheados).
  - Se aislaron las cachés de Coil entre las listas (`list_thumb_{uri}_{thumbnailPx}` en `SongArtwork` con `thumbnailSize` explícito en `SongRowItem` y `MiniPlayerControlsRow`) y el reproductor expandido (`player_artwork_hires_{songId}_{targetPx}` / `player_artwork_uri_{songId}_{targetPx}` en `ArtworkContent`), evitando que el morph reutilice o decodifique al tamaño de `60.dp`/`48.dp`.
  - En `ArtworkContent`, `ImageRequest` se memoriza con `remember(context, song.id, song.albumArtUri, highResSource, targetPx, listThumbnailPx)` (sin regenerarse durante frames del morph), usa `placeholderMemoryCacheKey` apuntando a `list_thumb_...` para evitar parpadeos negros y renderiza con `FilterQuality.High`.
  - `extractMiniPlayerColor` reutiliza `HighResArtworkLoader` (`EmbeddedBytes` o copia escalada de `LoadedBitmap` sin reciclar el original) cuando `albumArtUri` no devuelve un bitmap válido, manteniendo el cálculo en `Dispatchers.IO` y cacheando por `"${songId}_${albumArtUri.orEmpty()}"`.
- **Iteración 14 — Visualizador Tocadiscos / Vinilo (`VisualizerStyle.VINYL`) y Persistencia de Visualizador**:
  - Se agregó `VisualizerStyle.VINYL` (`"Vinilo / Tocadiscos"`) en `EqualizerModels.kt`, disponible automáticamente en `SettingsDialog` (`LibraryScreen.kt`) y `VisualizerPickerDialog` (`ExpandedPlayerSheet.kt`, ahora con scroll vertical).
  - Se persistió `visualizerStyle` en `SharedPreferences("melody_prefs", MODE_PRIVATE)` bajo la clave `"visualizer_style"` en `PlayerViewModel.kt` (junto con `song_item_size`).
  - `VisualizerArtworkStage` dibuja el disco de vinilo en `Canvas` derivado dinámicamente de `animatedBgColor` (paleta HSV con contraste elegante), sombra radial inferior, 26 surcos concéntricos giratorios con arcos de micro-destello, reflejo diagonal fijo (`SweepGradient`), borde exterior iluminado y anillo oscuro alrededor de la etiqueta circular central (`50%` del diámetro del vinilo).
  - La rotación continua (`28°/s * playbackSpeed`) usa `withFrameNanos` compartiendo el ángulo con la carátula en alta resolución de la CAPA 3 (`graphicsLayer { rotationZ = ... }`), conservando su posición exacta al pausar y reanudando sin saltos.
  - `VinylTonearmOverlay` (CAPA 4, encima del disco y de la carátula) dibuja el brazo minimalista blanco/gris claro con base circular, contrapeso, varilla curva y cápsula redondeada. Su ángulo se interpola suavemente con `animateFloatAsState` (`tween(450, FastOutSlowInEasing)`): en reposo (`-20°`) fuera del disco al pausar, y recorriendo los surcos (`-9° → +8°`) según el progreso real sin invadir la carátula central.
  - Integración limpia con el Morph (`vinylRevealAlpha` para `expandProgress > 0.55f`, interpolación circular de la carátula compartida y retorno de ángulo por camino más corto al colapsar o entrar en `Fila`, `Letras` o `Ecualizador`).
- **Iteración 15 — Vista de Fila con Animación Morph, Reordenamiento Real y Rediseño Lark Player**:
  - Se reemplazó el cambio plano a `Fila` por un `Animatable(0f)` (`queueProgress` en `0f..1f`) con exclusión mutua respecto a `eqProgress`: la carátula grande (o vinilo) escala con `lerp` hacia la esquina superior izquierda (`52.dp`, `RoundedCornerShape(10.dp)`) junto a título, artista, botón Play/Pause y una línea fina de progreso (`2.dp`) alineada únicamente debajo del texto.
  - `QueuePanelView` ocupa el ancho completo sin márgenes laterales (`RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)`, mismo color dinámico `eqPanelColor`), con arrastre vertical para cerrar y `BackHandler` acotados a la cabecera superior (chevron + título `"Fila"` + acciones **Ubicar canción actual** y **Limpiar cola**). `playerNestedScrollConnection` ignora scrolls cuando `eqProgress > 0.01f` o `queueProgress > 0.01f` para evitar cierres accidentales al desplazar la lista.
  - Filas limpias sin tarjeta gris ni duración ni icono duplicado: carátula `48.dp` con barras animadas **blancas** (`equalizerBarColor = Color.White` en `SongArtwork`/`EqualizerBarsOverlay`) en la pista activa, subtítulo `Artista - Álbum` y asa minimalista `DragHandle` con reordenamiento real mediante `MediaController.moveMediaItem` (claves estables por instancia en `LazyColumn`).
  - Barra inferior con 3 píldoras simétricas (`weight(1f)`, `44.dp`, `RoundedCornerShape(50)`, solo icono centrado: `RepeatOne`, `Repeat`, `Shuffle`), resaltando el modo activo con acento cálido claro derivado del fondo dinámico e icono oscuro.

### Elementos Descartados por Decisión de Alcance (`➖`)
- **Pestaña de Videos (`SearchBarVideoGridFragment`)**: Omitida porque **Melody** es un reproductor dedicado exclusivamente a música/audio.
- **Estadísticas de Tiempo de Escucha / "Recuerdos" (`MusicRecapFragment` / `PlayingTimeFragment`)**: Omitidas de forma definitiva por alcance funcional.
- **Recortador de Tonos de Llamada (`RingToneEditFragment`)**: Omitido del alcance principal.

---

## 6. Reglas de Mantenimiento para Agentes Futuros

1. **NO modificar archivos de configuración Gradle sin autorización explícita**:
   - No alterar `gradle/libs.versions.toml`, `build.gradle.kts` ni `app/build.gradle.kts`.
   - Nunca añadir el plugin `org.jetbrains.kotlin.android` (ya viene integrado en AGP `9.4.1`).
2. **NO agregar el permiso `RECORD_AUDIO` en `AndroidManifest.xml`**:
   - Todo efecto visual o espectral debe derivarse del estado de reproducción, posición, velocidad y ganancias de `AudioEffectsManager` sin capturar el micrófono.
3. **Migraciones de Room**:
   - Si en el futuro se añade o modifica una entidad de `MelodyDatabase`, incrementar el número de `version` manteniendo `.fallbackToDestructiveMigration(true)`.
4. **Verificación obligatoria**:
   - Antes de dar por terminada cualquier tarea, ejecutar siempre `.\gradlew.bat assembleDebug` dentro de `C:\Users\yahir\AndroidStudioProjects\Melody` y asegurar `BUILD SUCCESSFUL`.
