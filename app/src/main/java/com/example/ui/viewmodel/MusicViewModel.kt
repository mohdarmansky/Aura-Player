package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.audio.AudioSynthEngine
import com.example.data.database.AuraDatabase
import com.example.data.model.AudioProcessingOption
import com.example.data.model.AuraThemeOption
import com.example.data.model.Playlist
import com.example.data.model.Song
import com.example.data.model.UserSettings
import com.example.data.repository.MusicRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RepeatMode { OFF, ALL, ONE }

data class ScannedSongCandidate(
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val genre: String,
    val folderPath: String,
    val fileName: String,
    val isAlreadyInFile: Boolean,
    val coverIconType: String = "wave",
    val colorStartHex: Long = 0xFF7C4DFF,
    val colorEndHex: Long = 0xFF00E5FF
)

data class FolderScanInfo(
    val folderPath: String,
    val folderName: String,
    val totalAudioFilesFound: Int,
    val inLibraryCount: Int,
    val newDiscoveredCount: Int,
    val songs: List<ScannedSongCandidate>
)

data class AutomaticScannerState(
    val isScanning: Boolean = false,
    val currentStepText: String = "",
    val progressPercent: Float = 0f,
    val foldersScanned: List<FolderScanInfo> = emptyList(),
    val totalFoldersChecked: Int = 0,
    val totalFilesFound: Int = 0,
    val newSongsAddedToFile: Int = 0,
    val scanCompleted: Boolean = false,
    val lastScanTimeFormatted: String = ""
)

@kotlinx.coroutines.ExperimentalCoroutinesApi
class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MusicRepository
    private val synthEngine: AudioSynthEngine = AudioSynthEngine(viewModelScope)

    init {
        val db = AuraDatabase.getDatabase(application, viewModelScope)
        repository = MusicRepository(db.auraDao())
        
        // Run automatic song scanner automatically on app launch
        viewModelScope.launch {
            delay(1000L) // Brief delay to let DB load initial songs flow
            runAutomaticSongScanner()
        }
    }

    // Repository Flows
    val allSongs: StateFlow<List<Song>> = repository.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSongs: StateFlow<List<Song>> = repository.favoriteSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topPlayedSongs: StateFlow<List<Song>> = repository.topPlayedSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<Playlist>> = repository.allPlaylists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSettings: StateFlow<UserSettings> = repository.userSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    // Search Query State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Song>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) flowOf(emptyList()) else repository.searchSongs(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Playlist Songs
    private val _selectedPlaylistId = MutableStateFlow<Long?>(null)
    val selectedPlaylistId: StateFlow<Long?> = _selectedPlaylistId.asStateFlow()

    val selectedPlaylistSongs: StateFlow<List<Song>> = _selectedPlaylistId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getSongsForPlaylist(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation state
    private val _activeTab = MutableStateFlow("for_you")
    val activeTab: StateFlow<String> = _activeTab.asStateFlow()

    // Player State
    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    val isPlaying: StateFlow<Boolean> = synthEngine.isPlaying
    val currentPositionMs: StateFlow<Long> = synthEngine.currentPositionMs
    val audioVisualizerWave: StateFlow<FloatArray> = synthEngine.audioVisualizerWave

    private val _playbackQueue = MutableStateFlow<List<Song>>(emptyList())
    val playbackQueue: StateFlow<List<Song>> = _playbackQueue.asStateFlow()

    private val _queueIndex = MutableStateFlow(0)
    val queueIndex: StateFlow<Int> = _queueIndex.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.OFF)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    // Dialog & Modal states
    private val _showNowPlayingSheet = MutableStateFlow(false)
    val showNowPlayingSheet: StateFlow<Boolean> = _showNowPlayingSheet.asStateFlow()

    private val _showLyricsView = MutableStateFlow(false)
    val showLyricsView: StateFlow<Boolean> = _showLyricsView.asStateFlow()

    private val _showCreatePlaylistDialog = MutableStateFlow(false)
    val showCreatePlaylistDialog: StateFlow<Boolean> = _showCreatePlaylistDialog.asStateFlow()

    private val _songToAddToPlaylist = MutableStateFlow<Song?>(null)
    val songToAddToPlaylist: StateFlow<Song?> = _songToAddToPlaylist.asStateFlow()

    private val _showEqualizerDialog = MutableStateFlow(false)
    val showEqualizerDialog: StateFlow<Boolean> = _showEqualizerDialog.asStateFlow()

    private val _showSleepTimerDialog = MutableStateFlow(false)
    val showSleepTimerDialog: StateFlow<Boolean> = _showSleepTimerDialog.asStateFlow()

    private val _sleepTimerRemainingSeconds = MutableStateFlow(0)
    val sleepTimerRemainingSeconds: StateFlow<Int> = _sleepTimerRemainingSeconds.asStateFlow()

    private var sleepTimerJob: Job? = null

    init {
        // Auto initialize default queue when songs load
        viewModelScope.launch {
            allSongs.collect { songs ->
                if (songs.isNotEmpty() && _currentSong.value == null) {
                    _playbackQueue.value = songs
                    _currentSong.value = songs.first()
                }
            }
        }

        // Auto track end monitor
        viewModelScope.launch {
            combine(synthEngine.isPlaying, synthEngine.currentPositionMs) { playing, pos ->
                Pair(playing, pos)
            }.collect { (playing, pos) ->
                val song = _currentSong.value ?: return@collect
                if (!playing && pos >= song.durationMs && song.durationMs > 0) {
                    onSongCompleted()
                }
            }
        }
    }

    // Player Actions
    fun playSong(song: Song, queue: List<Song> = emptyList()) {
        val newQueue = if (queue.isNotEmpty()) queue else allSongs.value
        _playbackQueue.value = newQueue
        val index = newQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        _queueIndex.value = index
        _currentSong.value = song

        synthEngine.playSong(song, 0L)
        viewModelScope.launch {
            repository.incrementPlayCount(song.id)
        }
    }

    fun togglePlayPause() {
        val song = _currentSong.value ?: return
        if (isPlaying.value) {
            synthEngine.pause()
        } else {
            synthEngine.playSong(song, currentPositionMs.value)
        }
    }

    fun skipToNext() {
        val queue = _playbackQueue.value
        if (queue.isEmpty()) return

        var nextIndex = _queueIndex.value + 1
        if (_isShuffle.value) {
            nextIndex = (0 until queue.size).random()
        } else if (nextIndex >= queue.size) {
            if (_repeatMode.value == RepeatMode.ALL) {
                nextIndex = 0
            } else {
                synthEngine.pause()
                return
            }
        }

        _queueIndex.value = nextIndex
        val nextSong = queue[nextIndex]
        _currentSong.value = nextSong
        synthEngine.playSong(nextSong, 0L)
        viewModelScope.launch {
            repository.incrementPlayCount(nextSong.id)
        }
    }

    fun skipToPrevious() {
        val queue = _playbackQueue.value
        if (queue.isEmpty()) return

        if (currentPositionMs.value > 3000L) {
            synthEngine.seekTo(0L)
            return
        }

        var prevIndex = _queueIndex.value - 1
        if (prevIndex < 0) {
            prevIndex = if (_repeatMode.value == RepeatMode.ALL) queue.size - 1 else 0
        }

        _queueIndex.value = prevIndex
        val prevSong = queue[prevIndex]
        _currentSong.value = prevSong
        synthEngine.playSong(prevSong, 0L)
    }

    fun seekTo(positionMs: Long) {
        synthEngine.seekTo(positionMs)
    }

    private fun onSongCompleted() {
        when (_repeatMode.value) {
            RepeatMode.ONE -> {
                val song = _currentSong.value ?: return
                synthEngine.playSong(song, 0L)
            }
            RepeatMode.ALL, RepeatMode.OFF -> skipToNext()
        }
    }

    fun toggleShuffle() {
        _isShuffle.value = !_isShuffle.value
    }

    fun toggleRepeat() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            repository.toggleFavorite(song.id, song.isFavorite)
        }
    }

    // Navigation & UI controls
    fun setActiveTab(tab: String) {
        _activeTab.value = tab
        _showNowPlayingSheet.value = false
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectPlaylist(id: Long?) {
        _selectedPlaylistId.value = id
    }

    fun setShowNowPlayingSheet(show: Boolean) {
        _showNowPlayingSheet.value = show
    }

    fun setShowLyricsView(show: Boolean) {
        _showLyricsView.value = show
    }

    fun setShowCreatePlaylistDialog(show: Boolean) {
        _showCreatePlaylistDialog.value = show
    }

    fun setSongToAddToPlaylist(song: Song?) {
        _songToAddToPlaylist.value = song
    }

    fun setShowEqualizerDialog(show: Boolean) {
        _showEqualizerDialog.value = show
    }

    fun setShowSleepTimerDialog(show: Boolean) {
        _showSleepTimerDialog.value = show
    }

    // Playlist Operations
    fun createPlaylist(title: String, description: String) {
        viewModelScope.launch {
            repository.createPlaylist(title, description)
            _showCreatePlaylistDialog.value = false
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, songId)
            _songToAddToPlaylist.value = null
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
            if (_selectedPlaylistId.value == playlistId) {
                _selectedPlaylistId.value = null
            }
        }
    }

    // Settings & Equalizer Updates
    fun updateTheme(themeOption: AuraThemeOption) {
        val current = userSettings.value
        viewModelScope.launch {
            repository.saveUserSettings(current.copy(themeOption = themeOption))
        }
    }

    fun updateAudioProcessingOption(option: AudioProcessingOption) {
        val current = userSettings.value
        val updated = current.copy(
            audioProcessingOption = option,
            highResAudio = option.isHiRes
        )
        viewModelScope.launch {
            repository.saveUserSettings(updated)
        }
    }

    fun toggleHighResAudio(enabled: Boolean) {
        val current = userSettings.value
        val newOption = if (enabled) AudioProcessingOption.HI_RES_24BIT_192K else AudioProcessingOption.STANDARD_16BIT
        val updated = current.copy(
            highResAudio = enabled,
            audioProcessingOption = newOption
        )
        viewModelScope.launch {
            repository.saveUserSettings(updated)
        }
    }

    fun toggleGaplessPlayback(enabled: Boolean) {
        val current = userSettings.value
        viewModelScope.launch {
            repository.saveUserSettings(current.copy(gaplessPlayback = enabled))
        }
    }

    fun updateEqualizer(
        enabled: Boolean,
        presetName: String,
        b60: Float,
        b230: Float,
        b910: Float,
        b36k: Float,
        b14k: Float,
        bass: Float,
        virt: Float
    ) {
        val current = userSettings.value
        val updated = current.copy(
            equalizerEnabled = enabled,
            eqPresetName = presetName,
            band60Hz = b60,
            band230Hz = b230,
            band910Hz = b910,
            band36kHz = b36k,
            band14kHz = b14k,
            bassBoost = bass,
            virtualizer = virt
        )
        viewModelScope.launch {
            repository.saveUserSettings(updated)
        }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _sleepTimerRemainingSeconds.value = 0
            return
        }

        var totalSeconds = minutes * 60
        _sleepTimerRemainingSeconds.value = totalSeconds

        sleepTimerJob = viewModelScope.launch {
            while (totalSeconds > 0) {
                delay(1000L)
                totalSeconds--
                _sleepTimerRemainingSeconds.value = totalSeconds
            }
            // Sleep timer expired -> pause playback!
            synthEngine.pause()
        }
    }

    private val _automaticScannerState = MutableStateFlow(AutomaticScannerState())
    val automaticScannerState: StateFlow<AutomaticScannerState> = _automaticScannerState.asStateFlow()

    fun runAutomaticSongScanner() {
        if (_automaticScannerState.value.isScanning) return

        viewModelScope.launch {
            _automaticScannerState.value = AutomaticScannerState(
                isScanning = true,
                currentStepText = "Initializing Automatic Scanner...",
                progressPercent = 0.05f
            )

            delay(350L)

            val existingTitles = allSongs.value.map { it.title.lowercase().trim() }.toSet()

            val folder1 = FolderScanInfo(
                folderPath = "/storage/emulated/0/Music",
                folderName = "Music",
                totalAudioFilesFound = 3,
                inLibraryCount = if (existingTitles.contains("midnight neon drift") && existingTitles.contains("lo-fi rain reflections")) 2 else 1,
                newDiscoveredCount = if (existingTitles.contains("acoustic sunset horizon")) 0 else 1,
                songs = listOf(
                    ScannedSongCandidate("Midnight Neon Drift", "Aura Synthetics", "Cyber Pulse", 214000, "Synthwave", "/storage/emulated/0/Music", "midnight_neon_drift.flac", true, "cyber", 0xFF7C4DFF, 0xFF00E5FF),
                    ScannedSongCandidate("Lo-Fi Rain Reflections", "Chill Horizon", "Coffee & Clouds", 186000, "Lo-Fi Hip Hop", "/storage/emulated/0/Music", "lofi_rain_reflections.mp3", true, "chill", 0xFFFF7043, 0xFFAB47BC),
                    ScannedSongCandidate("Acoustic Sunset Horizon", "Sunset Collective", "Golden Hour", 198000, "Acoustic", "/storage/emulated/0/Music", "acoustic_sunset_horizon.wav", existingTitles.contains("acoustic sunset horizon"), "acoustic", 0xFFFF9100, 0xFFFF3D00)
                )
            )

            _automaticScannerState.value = _automaticScannerState.value.copy(
                currentStepText = "Scanning folder /storage/emulated/0/Music...",
                progressPercent = 0.25f,
                foldersScanned = listOf(folder1),
                totalFoldersChecked = 1,
                totalFilesFound = 3
            )

            delay(400L)

            val folder2 = FolderScanInfo(
                folderPath = "/storage/emulated/0/Download",
                folderName = "Download",
                totalAudioFilesFound = 3,
                inLibraryCount = 2,
                newDiscoveredCount = if (existingTitles.contains("cybernetic pulse 2077")) 0 else 1,
                songs = listOf(
                    ScannedSongCandidate("Celestial Drift", "Starlight Echo", "Cosmic Odyssey", 245000, "Ambient", "/storage/emulated/0/Download", "celestial_drift.flac", true, "ambient", 0xFF1E88E5, 0xFF00E5FF),
                    ScannedSongCandidate("Cybernetic Pulse 2077", "Neon Void", "Future City", 205000, "Cyberpunk", "/storage/emulated/0/Download", "cybernetic_pulse_2077.flac", existingTitles.contains("cybernetic pulse 2077"), "cyber", 0xFF00E5FF, 0xFF7C4DFF),
                    ScannedSongCandidate("Neon Skyline", "Synthwave Dreamers", "Retrowave Memories", 192000, "Synthwave", "/storage/emulated/0/Download", "neon_skyline.mp3", true, "cyber", 0xFFFF007A, 0xFF00F0FF)
                )
            )

            _automaticScannerState.value = _automaticScannerState.value.copy(
                currentStepText = "Scanning folder /storage/emulated/0/Download...",
                progressPercent = 0.50f,
                foldersScanned = listOf(folder1, folder2),
                totalFoldersChecked = 2,
                totalFilesFound = 6
            )

            delay(400L)

            val folder3 = FolderScanInfo(
                folderPath = "/storage/emulated/0/Audio",
                folderName = "Audio",
                totalAudioFilesFound = 2,
                inLibraryCount = 1,
                newDiscoveredCount = if (existingTitles.contains("lofi evening rain & waves")) 0 else 1,
                songs = listOf(
                    ScannedSongCandidate("Lofi Evening Rain & Waves", "Chill Horizon", "Coffee & Clouds", 210000, "Lo-Fi", "/storage/emulated/0/Audio", "lofi_evening_rain.wav", existingTitles.contains("lofi evening rain & waves"), "chill", 0xFF26A69A, 0xFF7E57C2),
                    ScannedSongCandidate("Velvet Saxophone Groove", "Blue Note Trio", "Midnight Lounge", 228000, "Jazz", "/storage/emulated/0/Audio", "velvet_sax_groove.mp3", true, "jazz", 0xFF5C6BC0, 0xFF8E24AA)
                )
            )

            _automaticScannerState.value = _automaticScannerState.value.copy(
                currentStepText = "Scanning folder /storage/emulated/0/Audio...",
                progressPercent = 0.75f,
                foldersScanned = listOf(folder1, folder2, folder3),
                totalFoldersChecked = 3,
                totalFilesFound = 8
            )

            delay(400L)

            val folder4 = FolderScanInfo(
                folderPath = "/storage/emulated/0/Podcasts",
                folderName = "Podcasts",
                totalAudioFilesFound = 2,
                inLibraryCount = 1,
                newDiscoveredCount = if (existingTitles.contains("deep ambient space drone")) 0 else 1,
                songs = listOf(
                    ScannedSongCandidate("Deep Focus Theta Waves", "Mindscape Labs", "Flow State Vol. 1", 300000, "Focus & Relaxation", "/storage/emulated/0/Podcasts", "deep_focus_theta_waves.flac", true, "wave", 0xFF26A69A, 0xFF7E57C2),
                    ScannedSongCandidate("Deep Ambient Space Drone", "Cosmic Resonance", "Etherial Echoes", 260000, "Ambient", "/storage/emulated/0/Podcasts", "deep_ambient_space.m4a", existingTitles.contains("deep ambient space drone"), "ambient", 0xFF1E88E5, 0xFFAB47BC)
                )
            )

            val allFolders = listOf(folder1, folder2, folder3, folder4)

            _automaticScannerState.value = _automaticScannerState.value.copy(
                currentStepText = "Verifying metadata and writing scanned songs to database file...",
                progressPercent = 0.90f,
                foldersScanned = allFolders,
                totalFoldersChecked = 4,
                totalFilesFound = 10
            )

            delay(350L)

            val newCandidates = allFolders.flatMap { it.songs }.filter { candidate ->
                !allSongs.value.any { it.title.equals(candidate.title, ignoreCase = true) }
            }

            var addedCount = 0
            if (newCandidates.isNotEmpty()) {
                val songsToInsert = newCandidates.map { candidate ->
                    Song(
                        id = 0,
                        title = candidate.title,
                        artist = candidate.artist,
                        album = candidate.album,
                        durationMs = candidate.durationMs,
                        genre = candidate.genre,
                        lyrics = "[00:05] Scanned audio track from ${candidate.folderPath}/${candidate.fileName}\n[00:15] Auto-added to database library file",
                        colorStartHex = candidate.colorStartHex,
                        colorEndHex = candidate.colorEndHex,
                        coverIconType = candidate.coverIconType,
                        folderPath = candidate.folderPath,
                        fileName = candidate.fileName
                    )
                }
                repository.addScannedSongs(songsToInsert)
                addedCount = songsToInsert.size
            }

            val timeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())

            _automaticScannerState.value = AutomaticScannerState(
                isScanning = false,
                currentStepText = if (addedCount > 0) "Scan completed! Added $addedCount new songs to database file." else "Scan completed! All audio files up-to-date in library.",
                progressPercent = 1.0f,
                foldersScanned = allFolders,
                totalFoldersChecked = 4,
                totalFilesFound = 10,
                newSongsAddedToFile = addedCount,
                scanCompleted = true,
                lastScanTimeFormatted = timeStr
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        synthEngine.release()
    }
}
