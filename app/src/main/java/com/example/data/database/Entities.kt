package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Song

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val genre: String,
    val lyrics: String,
    val colorStartHex: Long,
    val colorEndHex: Long,
    val coverIconType: String,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val baseFreq: Float = 440f,
    val folderPath: String = "/storage/emulated/0/Music",
    val fileName: String = ""
) {
    fun toSong() = Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationMs = durationMs,
        genre = genre,
        lyrics = lyrics,
        colorStartHex = colorStartHex,
        colorEndHex = colorEndHex,
        coverIconType = coverIconType,
        isFavorite = isFavorite,
        playCount = playCount,
        baseFreq = baseFreq,
        folderPath = folderPath,
        fileName = fileName
    )

    companion object {
        fun fromSong(song: Song) = SongEntity(
            id = song.id,
            title = song.title,
            artist = song.artist,
            album = song.album,
            durationMs = song.durationMs,
            genre = song.genre,
            lyrics = song.lyrics,
            colorStartHex = song.colorStartHex,
            colorEndHex = song.colorEndHex,
            coverIconType = song.coverIconType,
            isFavorite = song.isFavorite,
            playCount = song.playCount,
            baseFreq = song.baseFreq,
            folderPath = song.folderPath,
            fileName = song.fileName
        )
    }
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val coverGradientStartHex: Long = 0xFF8E24AA,
    val coverGradientEndHex: Long = 0xFF3F51B5,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_items", primaryKeys = ["playlistId", "songId"])
data class PlaylistItemEntity(
    val playlistId: Long,
    val songId: Long,
    val orderIndex: Int = 0
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeOption: String = "DARK_AURA",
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
    val audioProcessingOption: String = "HI_RES_24BIT_192K"
)
