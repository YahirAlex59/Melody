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
| **Coil Compose** | `2.7.0` | Carga asíncrona de carátulas de álbum (`content://media/external/audio/albumart/{albumId}`). |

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
│       ├── LibraryModels.kt               # Pestañas principales (LibraryTab), agrupaciones (FolderGroup, ArtistGroup, AlbumGroup) y líneas de letras sincronizadas (LyricLine).
│       └── EqualizerModels.kt             # Tipos de listas inteligentes (SmartPlaylistType), temporizador (SleepTimerOption), estilos de visualizador (VisualizerStyle) y modelos del ecualizador (EqualizerPreset, EqualizerBand, EqualizerUiState).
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
│   └── PlayerControllerManager.kt         # Gestor asíncrono de MediaController (cola de reproducción, Play Next, Shuffle, Repeat, cyclePlaybackMode, Seek y PlaybackSpeed).
└── ui/
    ├── theme/
    │   ├── Color.kt                       # Paleta oscura inspirada en Lark Player (#0E171E fondo, #17232D superficie, #38B6FF acento celeste, #1E7E48 verde MiniPlayer).
    │   ├── Type.kt                        # Tipografía Material 3.
    │   └── Theme.kt                       # Configuración de MelodyTheme.
    ├── viewmodel/
    │   └── PlayerViewModel.kt             # Estado reactivo unificado (PlayerUiState), combinación de overrides ID3, listas inteligentes, ordenamiento contextual, temporizador (Sleep Timer), ecualizador y visualizador.
    ├── library/
    │   └── LibraryScreen.kt               # Pantalla principal con cabecera compacta, buscador animado, SlidingLibraryTabBar (píldora celeste deslizante sincronizada frame a frame con HorizontalPager, pageSpacing 12.dp), lista de canciones directa sin cabecera "Reproducir todo" con bottomContentPadding para el MiniPlayer, SortBottomSheet, SongRowItem sin botón ⋮ (menú contextual por pulsación larga de 1000 ms), SongActionsBottomSheet, SongInfoDialog, MediaInfoEditDialog y SettingsDialog (selector de Efecto Visualizador + Canciones Ocultas).
    ├── player/
    │   ├── MiniPlayer.kt                  # Helpers compartidos de extracción de color dinámico (LruCache + BitmapFactory en Dispatchers.IO), constante MiniPlayerCollapsedContentHeight y MiniPlayerControlsRow (botón único de ciclo de modo + botón circular Play/Pause con anillo de progreso en Canvas).
    │   └── ExpandedPlayerSheet.kt         # Contenedor unificado ExpandablePlayerContainer (Animatable expandProgress 0f..1f) con transición continua Morph entre Mini-Reproductor y Reproductor Expandido (toque, arrastre vertical 1:1, nestedScroll, BackHandler, carátula única compartida, VisualizerArtworkStage, Letras .lrc sincronizadas, Ecualizador MotionEq, Cola, Slider fluido Material 3, Velocidad, Sleep Timer y Compartir).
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
