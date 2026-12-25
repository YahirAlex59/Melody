package com.example.melody.domain.model

import java.util.Locale

enum class SmartPlaylistType(
    val id: String,
    val title: String,
    val subtitle: String
) {
    FAVORITES("favorites", "Favoritos", "Canciones que te gustan"),
    MOST_PLAYED("most_played", "Más reproducidas", "Tus pistas más escuchadas"),
    RECENTLY_PLAYED("recently_played", "Recién reproducidas", "Historial de reproducción"),
    WITH_LYRICS("with_lyrics", "Canciones con letras", "Pistas con letras .lrc")
}

enum class SleepTimerOption(
    val label: String,
    val minutes: Int
) {
    OFF("Desactivado", 0),
    MIN_15("15 minutos", 15),
    MIN_30("30 minutos", 30),
    MIN_45("45 minutos", 45),
    MIN_60("60 minutos", 60),
    END_OF_TRACK("Al terminar la canción actual", -1)
}

enum class VisualizerStyle(
    val label: String,
    val description: String
) {
    NONE("Desactivado", "Carátula tradicional sin espectro"),
    CIRCULAR_SPECTRUM("Espectro Circular", "Anillo dinámico de barras alrededor de la carátula"),
    BARS_SPECTRUM("Barras de Frecuencia", "Barras de espectro simétricas reactivas al ritmo"),
    WAVEFORM("Onda", "Forma de onda animada sobre la carátula"),
    VINYL("Vinilo / Tocadiscos", "Disco de vinilo giratorio con brazo sincronizado al progreso")
}

enum class EqualizerPreset(
    val label: String,
    val bandLevelsMillibels: List<Int>,
    val bassBoostStrength: Int = 0
) {
    CUSTOM("Personalizado", listOf(0, 0, 0, 0, 0), 0),
    BASS_BOOST("Aumento de graves", listOf(800, 500, 100, 0, 0), 750),
    VOCAL_BOOST("Aumento de voz", listOf(-200, 100, 600, 450, 100), 0),
    TREBLE_BOOST("Aumento de agudos", listOf(0, 0, 150, 550, 800), 0),
    NORMAL("Normal", listOf(0, 0, 0, 0, 0), 0),
    POP("Pop", listOf(-100, 250, 500, 200, -150), 150),
    HIP_HOP("HipHop", listOf(650, 400, 0, 200, 350), 650),
    ROCK("Rock", listOf(500, 300, -100, 300, 500), 300),
    ELECTRONIC("Electrónica", listOf(600, 400, 50, 300, 550), 600),
    HEAVY_METAL("Heavy metal", listOf(450, 150, 750, 300, 0), 350),
    RNB("R&B", listOf(450, 550, 200, -100, 300), 400),
    FOLK("Folk", listOf(300, 100, 0, 200, -100), 100),
    DANCE("Baile", listOf(550, 100, 250, 450, 150), 500),
    JAZZ("Jazz", listOf(350, 150, -150, 250, 400), 150),
    CLASSICAL("Clásico", listOf(450, 200, -200, 300, 450), 0),
    LATIN("Latín", listOf(450, 100, -100, 150, 450), 300)
}

data class EqualizerBand(
    val index: Int,
    val centerFreqHz: Int,
    val levelMillibels: Int,
    val minLevelMillibels: Int = -1500,
    val maxLevelMillibels: Int = 1500
) {
    val formattedFrequency: String
        get() = if (centerFreqHz >= 1000) {
            val khz = centerFreqHz / 1000f
            if (centerFreqHz % 1000 == 0) "${centerFreqHz / 1000} kHz" else String.format(Locale.US, "%.1f kHz", khz)
        } else {
            "$centerFreqHz Hz"
        }

    val shortFrequencyLabel: String
        get() = when {
            centerFreqHz >= 1000 && centerFreqHz % 1000 == 0 -> "${centerFreqHz / 1000}K"
            centerFreqHz >= 1000 -> String.format(Locale.US, "%.1fK", centerFreqHz / 1000f)
            else -> centerFreqHz.toString()
        }
}

data class EqualizerUiState(
    val enabled: Boolean = false,
    val preset: EqualizerPreset = EqualizerPreset.NORMAL,
    val bands: List<EqualizerBand> = defaultEqualizerBands(),
    val bassBoostStrength: Int = 0
)

fun defaultEqualizerBands(): List<EqualizerBand> = listOf(
    EqualizerBand(index = 0, centerFreqHz = 60, levelMillibels = 0),
    EqualizerBand(index = 1, centerFreqHz = 230, levelMillibels = 0),
    EqualizerBand(index = 2, centerFreqHz = 910, levelMillibels = 0),
    EqualizerBand(index = 3, centerFreqHz = 3600, levelMillibels = 0),
    EqualizerBand(index = 4, centerFreqHz = 14000, levelMillibels = 0)
)
