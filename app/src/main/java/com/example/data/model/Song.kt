package com.example.data.model

import androidx.compose.ui.graphics.Color

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val genre: String,
    val lyrics: String = "",
    val colorStartHex: Long = 0xFF7C4DFF,
    val colorEndHex: Long = 0xFF00E5FF,
    val coverIconType: String = "wave",
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val baseFreq: Float = 440f,
    val folderPath: String = "/storage/emulated/0/Music",
    val fileName: String = ""
) {
    val durationFormatted: String
        get() {
            val totalSeconds = durationMs / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return String.format("%d:%02d", minutes, seconds)
        }

    val startColor: Color get() = Color(colorStartHex)
    val endColor: Color get() = Color(colorEndHex)
}

data class Playlist(
    val id: Long,
    val title: String,
    val description: String = "",
    val songCount: Int = 0,
    val coverGradientStartHex: Long = 0xFF8E24AA,
    val coverGradientEndHex: Long = 0xFF3F51B5,
    val isSystemGenerated: Boolean = false
)

enum class AuraThemeOption(val displayName: String, val description: String) {
    DARK_AURA("Dark Aura", "Deep purple & cyan glow"),
    NEON_CYBER("Neon Cyber", "Vibrant hot pink & cyan electric"),
    MIDNIGHT_OLED("Midnight OLED", "Pure OLED black with emerald accent"),
    SUNSET_GLOW("Sunset Glow", "Warm coral, magenta & golden sunset")
}

enum class AudioProcessingOption(
    val displayName: String,
    val bitDepth: String,
    val sampleRate: String,
    val description: String,
    val isHiRes: Boolean
) {
    LOW_8BIT("8-bit Lo-Fi", "8-bit", "22.05 kHz", "Low bit processing (Retro Lo-Fi sound)", false),
    STANDARD_16BIT("16-bit Standard", "16-bit", "44.1 kHz", "Standard CD Quality processing", false),
    HIGH_24BIT_96K("24-bit Studio", "24-bit", "96 kHz", "High bit studio resolution processing", true),
    HI_RES_24BIT_192K("24-bit Hi-Res", "24-bit", "192 kHz", "High Resolution Audio (24-bit, 192 kHz)", true),
    MASTER_32BIT_384K("32-bit Master Ultra", "32-bit Float", "384 kHz", "Ultra High Bit Master Audio processing", true)
}

data class UserSettings(
    val themeOption: AuraThemeOption = AuraThemeOption.DARK_AURA,
    val equalizerEnabled: Boolean = true,
    val eqPresetName: String = "Bass Boost",
    val band60Hz: Float = 4f,
    val band230Hz: Float = 2f,
    val band910Hz: Float = 0f,
    val band36kHz: Float = 3f,
    val band14kHz: Float = 5f,
    val bassBoost: Float = 60f,
    val virtualizer: Float = 40f,
    val crossfadeSeconds: Int = 2,
    val sleepTimerMinutes: Int = 0,
    val gaplessPlayback: Boolean = true,
    val highResAudio: Boolean = true,
    val audioProcessingOption: AudioProcessingOption = AudioProcessingOption.HI_RES_24BIT_192K
)
