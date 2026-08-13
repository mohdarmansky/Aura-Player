package com.example.data.repository

import com.example.data.database.AuraDao
import com.example.data.database.PlaylistEntity
import com.example.data.database.PlaylistItemEntity
import com.example.data.database.SongEntity
import com.example.data.database.UserSettingsEntity
import com.example.data.model.AudioProcessingOption
import com.example.data.model.AuraThemeOption
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MusicRepository(private val dao: AuraDao) {

    val allSongs: Flow<List<Song>> = dao.getAllSongs().map { list ->
        list.map { it.toSong() }
    }

    val favoriteSongs: Flow<List<Song>> = dao.getFavoriteSongs().map { list ->
        list.map { it.toSong() }
    }

    val topPlayedSongs: Flow<List<Song>> = dao.getTopPlayedSongs().map { list ->
        list.map { it.toSong() }
    }

    val userSettings: Flow<UserSettings> = dao.getUserSettings().map { entity ->
        entity?.let {
            UserSettings(
                themeOption = try { AuraThemeOption.valueOf(it.themeOption) } catch (e: Exception) { AuraThemeOption.DARK_AURA },
                equalizerEnabled = it.equalizerEnabled,
                eqPresetName = it.eqPresetName,
                band60Hz = it.band60Hz,
                band230Hz = it.band230Hz,
                band910Hz = it.band910Hz,
                band36kHz = it.band36kHz,
                band14kHz = it.band14kHz,
                bassBoost = it.bassBoost,
                virtualizer = it.virtualizer,
                crossfadeSeconds = it.crossfadeSeconds,
                sleepTimerMinutes = it.sleepTimerMinutes,
                gaplessPlayback = it.gaplessPlayback,
                highResAudio = it.highResAudio,
                audioProcessingOption = try { AudioProcessingOption.valueOf(it.audioProcessingOption) } catch (e: Exception) { AudioProcessingOption.HI_RES_24BIT_192K }
            )
        } ?: UserSettings()
    }

    val allPlaylists: Flow<List<Playlist>> = dao.getAllPlaylists().map { list ->
        list.map { entity ->
            Playlist(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                coverGradientStartHex = entity.coverGradientStartHex,
                coverGradientEndHex = entity.coverGradientEndHex
            )
        }
    }

    fun searchSongs(query: String): Flow<List<Song>> = dao.searchSongs(query).map { list ->
        list.map { it.toSong() }
    }

    fun getSongsForPlaylist(playlistId: Long): Flow<List<Song>> = dao.getSongsForPlaylist(playlistId).map { list ->
        list.map { it.toSong() }
    }

    suspend fun toggleFavorite(songId: Long, currentIsFav: Boolean) {
        dao.setFavorite(songId, !currentIsFav)
    }

    suspend fun incrementPlayCount(songId: Long) {
        dao.incrementPlayCount(songId)
    }

    suspend fun createPlaylist(title: String, description: String): Long {
        val gradients = listOf(
            0xFF7C4DFF to 0xFF00E5FF,
            0xFFFF4081 to 0xFFFF9100,
            0xFF00E676 to 0xFF3D5AFF,
            0xFFAB47BC to 0xFF26A69A
        )
        val selected = gradients.random()
        return dao.insertPlaylist(
            PlaylistEntity(
                title = title,
                description = description,
                coverGradientStartHex = selected.first,
                coverGradientEndHex = selected.second
            )
        )
    }

    suspend fun deletePlaylist(playlistId: Long) {
        dao.deletePlaylist(playlistId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
        dao.addSongToPlaylist(PlaylistItemEntity(playlistId = playlistId, songId = songId))
    }

    suspend fun addScannedSongs(songs: List<Song>) {
        dao.insertSongs(songs.map { SongEntity.fromSong(it) })
    }

    suspend fun addScannedSong(song: Song): Long {
        return dao.insertSong(SongEntity.fromSong(song))
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        dao.removeSongFromPlaylist(playlistId = playlistId, songId = songId)
    }

    suspend fun saveUserSettings(settings: UserSettings) {
        val entity = UserSettingsEntity(
            id = 1,
            themeOption = settings.themeOption.name,
            equalizerEnabled = settings.equalizerEnabled,
            eqPresetName = settings.eqPresetName,
            band60Hz = settings.band60Hz,
            band230Hz = settings.band230Hz,
            band910Hz = settings.band910Hz,
            band36kHz = settings.band36kHz,
            band14kHz = settings.band14kHz,
            bassBoost = settings.bassBoost,
            virtualizer = settings.virtualizer,
            crossfadeSeconds = settings.crossfadeSeconds,
            sleepTimerMinutes = settings.sleepTimerMinutes,
            gaplessPlayback = settings.gaplessPlayback,
            highResAudio = settings.highResAudio,
            audioProcessingOption = settings.audioProcessingOption.name
        )
        dao.saveUserSettings(entity)
    }
}
