@file:Suppress("OPT_IN_IS_NOT_ENABLED")
@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.animation.ExperimentalAnimationApi::class)
package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.EqualizerDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.NowPlayingBottomSheet
import com.example.ui.components.SettingsDrawerContent
import com.example.ui.components.SleepTimerDialog
import com.example.ui.screens.AlbumsAndArtistsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlaylistsAndFavoritesScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SongsScreen
import com.example.ui.theme.AuraPlayerTheme
import com.example.ui.viewmodel.MusicViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MusicViewModel = viewModel()
            val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
            var showSplash by remember { mutableStateOf(true) }

            AuraPlayerTheme(themeOption = userSettings.themeOption) {
                if (showSplash) {
                    com.example.ui.screens.SplashScreen(onSplashFinished = { showSplash = false })
                } else {
                    AuraPlayerApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun AnimatedNavIcon(
    imageVector: ImageVector,
    contentDescription: String,
    isSelected: Boolean,
    animationType: String
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.22f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "nav_icon_scale"
    )

    val rotation by animateFloatAsState(
        targetValue = when {
            isSelected && animationType == "home" -> -12f
            isSelected && animationType == "settings" -> 180f
            else -> 0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_rotation"
    )

    val rotationY by animateFloatAsState(
        targetValue = if (isSelected && animationType == "explore") 360f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "nav_icon_flip"
    )

    val translateY by animateFloatAsState(
        targetValue = if (isSelected && (animationType == "songs" || animationType == "library")) -4f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioHighBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_icon_translate_y"
    )

    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationZ = rotation
            this.rotationY = rotationY
            translationY = translateY
        }
    )
}

@Composable
fun AuraPlayerApp(viewModel: MusicViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()

    val allSongs by viewModel.allSongs.collectAsStateWithLifecycle()
    val favoriteSongs by viewModel.favoriteSongs.collectAsStateWithLifecycle()
    val topSongs by viewModel.topPlayedSongs.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()

    val currentSong by viewModel.currentSong.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val currentPositionMs by viewModel.currentPositionMs.collectAsStateWithLifecycle()
    val visualizerWave by viewModel.audioVisualizerWave.collectAsStateWithLifecycle()

    val isShuffle by viewModel.isShuffle.collectAsStateWithLifecycle()
    val repeatMode by viewModel.repeatMode.collectAsStateWithLifecycle()
    val playbackQueue by viewModel.playbackQueue.collectAsStateWithLifecycle()
    val queueIndex by viewModel.queueIndex.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    val showNowPlayingSheet by viewModel.showNowPlayingSheet.collectAsStateWithLifecycle()
    val showCreatePlaylistDialog by viewModel.showCreatePlaylistDialog.collectAsStateWithLifecycle()
    val songToAddToPlaylist by viewModel.songToAddToPlaylist.collectAsStateWithLifecycle()
    val showEqualizerDialog by viewModel.showEqualizerDialog.collectAsStateWithLifecycle()
    val showSleepTimerDialog by viewModel.showSleepTimerDialog.collectAsStateWithLifecycle()
    val sleepTimerSeconds by viewModel.sleepTimerRemainingSeconds.collectAsStateWithLifecycle()
    val automaticScannerState by viewModel.automaticScannerState.collectAsStateWithLifecycle()

    // Handle back button to close Now Playing overlay when open
    BackHandler(enabled = showNowPlayingSheet) {
        viewModel.setShowNowPlayingSheet(false)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = activeTab == "for_you",
            drawerContent = {
                SettingsDrawerContent(
                    activeTab = activeTab,
                    userSettings = userSettings,
                    onSelectTab = { viewModel.setActiveTab(it) },
                    onSelectTheme = { viewModel.updateTheme(it) },
                    onOpenEqualizer = { viewModel.setShowEqualizerDialog(true) },
                    onOpenSleepTimer = { viewModel.setShowSleepTimerDialog(true) },
                    onCloseDrawer = { scope.launch { drawerState.close() } }
                )
            },
            modifier = Modifier.testTag("app_navigation_drawer")
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    Column {
                        // Floating Mini Player Bar above Navigation Bar with AnimatedVisibility
                        AnimatedVisibility(
                            visible = currentSong != null && !showNowPlayingSheet,
                            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(animationSpec = tween(250)),
                            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(animationSpec = tween(200))
                        ) {
                            currentSong?.let { song ->
                                MiniPlayerBar(
                                    song = song,
                                    isPlaying = isPlaying,
                                    currentPositionMs = currentPositionMs,
                                    onPlayPauseToggle = { viewModel.togglePlayPause() },
                                    onSkipNext = { viewModel.skipToNext() },
                                    onToggleFavorite = { viewModel.toggleFavorite(song) },
                                    onClickBar = { viewModel.setShowNowPlayingSheet(true) }
                                )
                            }
                        }

                        val navItemColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )

                        // Bottom Navigation Bar with Animated Icons
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp,
                            modifier = Modifier.testTag("bottom_navigation_bar")
                        ) {
                            NavigationBarItem(
                                icon = {
                                    AnimatedNavIcon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "Home",
                                        isSelected = activeTab == "for_you",
                                        animationType = "home"
                                    )
                                },
                                label = { Text("Home") },
                                selected = activeTab == "for_you",
                                onClick = { viewModel.setActiveTab("for_you") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("tab_home")
                            )
                            NavigationBarItem(
                                icon = {
                                    AnimatedNavIcon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = "Songs",
                                        isSelected = activeTab == "songs",
                                        animationType = "songs"
                                    )
                                },
                                label = { Text("Songs") },
                                selected = activeTab == "songs",
                                onClick = { viewModel.setActiveTab("songs") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("tab_songs")
                            )
                            NavigationBarItem(
                                icon = {
                                    AnimatedNavIcon(
                                        imageVector = Icons.Default.Album,
                                        contentDescription = "Explore",
                                        isSelected = activeTab == "albums",
                                        animationType = "explore"
                                    )
                                },
                                label = { Text("Explore") },
                                selected = activeTab == "albums",
                                onClick = { viewModel.setActiveTab("albums") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("tab_explore")
                            )
                            NavigationBarItem(
                                icon = {
                                    AnimatedNavIcon(
                                        imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                                        contentDescription = "Library",
                                        isSelected = activeTab == "playlists",
                                        animationType = "library"
                                    )
                                },
                                label = { Text("Library") },
                                selected = activeTab == "playlists",
                                onClick = { viewModel.setActiveTab("playlists") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("tab_library")
                            )
                            NavigationBarItem(
                                icon = {
                                    AnimatedNavIcon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        isSelected = activeTab == "settings",
                                        animationType = "settings"
                                    )
                                },
                                label = { Text("Settings") },
                                selected = activeTab == "settings",
                                onClick = { viewModel.setActiveTab("settings") },
                                colors = navItemColors,
                                modifier = Modifier.testTag("tab_settings")
                            )
                        }
                    }
                }
            ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        when (targetState) {
                            "for_you" -> fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.92f) togetherWith fadeOut(animationSpec = tween(200)) + scaleOut(targetScale = 0.95f)
                            "songs" -> slideInVertically(initialOffsetY = { it / 3 }) + fadeIn(animationSpec = tween(250)) togetherWith slideOutVertically(targetOffsetY = { -it / 3 }) + fadeOut(animationSpec = tween(200))
                            "albums" -> slideInHorizontally(initialOffsetX = { it }) + fadeIn(animationSpec = tween(250)) togetherWith slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(animationSpec = tween(200))
                            "playlists" -> slideInHorizontally(initialOffsetX = { -it }) + fadeIn(animationSpec = tween(250)) togetherWith slideOutHorizontally(targetOffsetX = { it }) + fadeOut(animationSpec = tween(200))
                            "settings" -> slideInVertically(initialOffsetY = { it }) + fadeIn(animationSpec = tween(250)) togetherWith slideOutVertically(targetOffsetY = { it }) + fadeOut(animationSpec = tween(200))
                            else -> fadeIn(animationSpec = tween(250)) + scaleIn(initialScale = 0.95f) togetherWith fadeOut(animationSpec = tween(200))
                        }
                    },
                    label = "screen_tab_transition"
                ) { targetTab ->
                    when (targetTab) {
                        "for_you" -> HomeScreen(
                            allSongs = allSongs,
                            topSongs = topSongs,
                            playlists = playlists,
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                            onOpenDrawer = { scope.launch { drawerState.open() } },
                            onSongSelect = { song, queue -> viewModel.playSong(song, queue) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onOpenSearch = { viewModel.setActiveTab("search") },
                            onOpenEqualizer = { viewModel.setShowEqualizerDialog(true) }
                        )
                        "songs" -> SongsScreen(
                            songs = allSongs,
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                            onSongSelect = { song, queue -> viewModel.playSong(song, queue) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) }
                        )
                        "albums" -> AlbumsAndArtistsScreen(
                            songs = allSongs,
                            onSongSelect = { song, queue -> viewModel.playSong(song, queue) }
                        )
                        "playlists" -> PlaylistsAndFavoritesScreen(
                            playlists = playlists,
                            favoriteSongs = favoriteSongs,
                            allSongs = allSongs,
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                            onCreatePlaylistClick = { viewModel.setShowCreatePlaylistDialog(true) },
                            onDeletePlaylist = { viewModel.deletePlaylist(it) },
                            onSongSelect = { song, queue -> viewModel.playSong(song, queue) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) }
                        )
                        "search" -> SearchScreen(
                            query = searchQuery,
                            results = searchResults,
                            currentSong = currentSong,
                            isPlaying = isPlaying,
                            onQueryChange = { viewModel.setSearchQuery(it) },
                            onSongSelect = { song, queue -> viewModel.playSong(song, queue) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) }
                        )
                        "settings" -> SettingsScreen(
                            userSettings = userSettings,
                            automaticScannerState = automaticScannerState,
                            onRunAutomaticScanner = { viewModel.runAutomaticSongScanner() },
                            onSelectTheme = { viewModel.updateTheme(it) },
                            onSelectAudioProcessing = { viewModel.updateAudioProcessingOption(it) },
                            onToggleHighResAudio = { viewModel.toggleHighResAudio(it) },
                            onToggleGaplessPlayback = { viewModel.toggleGaplessPlayback(it) },
                            onOpenEqualizer = { viewModel.setShowEqualizerDialog(true) },
                            onOpenSleepTimer = { viewModel.setShowSleepTimerDialog(true) }
                        )
                    }
                }

                // Now Playing Full Screen Modal Sheet Overlay
                AnimatedVisibility(
                    visible = showNowPlayingSheet,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(animationSpec = tween(250)),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(animationSpec = tween(200))
                ) {
                    NowPlayingBottomSheet(
                        song = currentSong,
                        isPlaying = isPlaying,
                        currentPositionMs = currentPositionMs,
                        visualizerWave = visualizerWave,
                        isShuffle = isShuffle,
                        repeatMode = repeatMode,
                        queue = playbackQueue,
                        queueIndex = queueIndex,
                        sleepTimerSeconds = sleepTimerSeconds,
                        onDismiss = { viewModel.setShowNowPlayingSheet(false) },
                        onPlayPauseToggle = { viewModel.togglePlayPause() },
                        onSkipNext = { viewModel.skipToNext() },
                        onSkipPrevious = { viewModel.skipToPrevious() },
                        onSeekTo = { viewModel.seekTo(it) },
                        onToggleShuffle = { viewModel.toggleShuffle() },
                        onToggleRepeat = { viewModel.toggleRepeat() },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onOpenEqualizer = { viewModel.setShowEqualizerDialog(true) },
                        onOpenSleepTimer = { viewModel.setShowSleepTimerDialog(true) },
                        onPlayQueueSong = { song -> viewModel.playSong(song, playbackQueue) }
                    )
                }
            }
        }
    }

    // Dialog Overlays
    if (showEqualizerDialog) {
        EqualizerDialog(
            userSettings = userSettings,
            onDismiss = { viewModel.setShowEqualizerDialog(false) },
            onSaveEqualizer = { enabled, preset, b60, b230, b910, b36k, b14k, bass, virt ->
                viewModel.updateEqualizer(enabled, preset, b60, b230, b910, b36k, b14k, bass, virt)
            }
        )
    }

    if (showSleepTimerDialog) {
        SleepTimerDialog(
            remainingSeconds = sleepTimerSeconds,
            onDismiss = { viewModel.setShowSleepTimerDialog(false) },
            onSetTimerMinutes = { mins -> viewModel.startSleepTimer(mins) }
        )
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { viewModel.setShowCreatePlaylistDialog(false) },
            onCreatePlaylist = { title, desc -> viewModel.createPlaylist(title, desc) }
        )
    }

    if (songToAddToPlaylist != null) {
        AddToPlaylistDialog(
            song = songToAddToPlaylist,
            playlists = playlists,
            onDismiss = { viewModel.setSongToAddToPlaylist(null) },
            onSelectPlaylist = { playlistId ->
                songToAddToPlaylist?.let { song ->
                    viewModel.addSongToPlaylist(playlistId, song.id)
                }
            }
        )
    }
}
}
