package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        SongEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class,
        UserSettingsEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AuraDatabase : RoomDatabase() {

    abstract fun auraDao(): AuraDao

    companion object {
        @Volatile
        private var INSTANCE: AuraDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AuraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AuraDatabase::class.java,
                    "aura_player_database"
                )
                .fallbackToDestructiveMigration(true)
                .addCallback(AuraDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class AuraDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.auraDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(dao: AuraDao) {
            val initialSongs = listOf(
                SongEntity(
                    id = 1,
                    title = "Midnight Neon Drift",
                    artist = "Aura Synthetics",
                    album = "Cyber Pulse",
                    durationMs = 214000,
                    genre = "Synthwave",
                    lyrics = """
                        [00:05] Driving down the neon lights
                        [00:15] Shadows fade into the night
                        [00:28] Electric pulse inside my veins
                        [00:40] Lost in endless cyber rains
                        [00:55] (Synth Solo)
                        [01:15] Glowing aura in the dark
                        [01:30] Catch the frequency and spark
                        [01:50] We roam until the break of day
                    """.trimIndent(),
                    colorStartHex = 0xFF7C4DFF,
                    colorEndHex = 0xFF00E5FF,
                    coverIconType = "cyber",
                    isFavorite = true,
                    playCount = 42,
                    baseFreq = 440f
                ),
                SongEntity(
                    id = 2,
                    title = "Lo-Fi Rain Reflections",
                    artist = "Chill Horizon",
                    album = "Coffee & Clouds",
                    durationMs = 186000,
                    genre = "Lo-Fi Hip Hop",
                    lyrics = """
                        [00:08] Raindrops falling on the pane
                        [00:20] Soft piano, gentle rain
                        [00:35] Warm tea by the window side
                        [00:50] No worries left to hide
                        [01:10] Just beats and quiet peace
                        [01:30] Let all the tension cease
                    """.trimIndent(),
                    colorStartHex = 0xFFFF7043,
                    colorEndHex = 0xFFAB47BC,
                    coverIconType = "chill",
                    isFavorite = true,
                    playCount = 38,
                    baseFreq = 329.63f
                ),
                SongEntity(
                    id = 3,
                    title = "Celestial Drift",
                    artist = "Starlight Echo",
                    album = "Cosmic Odyssey",
                    durationMs = 245000,
                    genre = "Ambient",
                    lyrics = """
                        [00:10] Floating through the starry sky
                        [00:30] Watching distant worlds go by
                        [00:55] Infinite silence, endless space
                        [01:20] Lost in gravity's embrace
                        [01:50] Harmonic waves across the dark
                    """.trimIndent(),
                    colorStartHex = 0xFF1E88E5,
                    colorEndHex = 0xFFD81B60,
                    coverIconType = "space",
                    isFavorite = false,
                    playCount = 15,
                    baseFreq = 261.63f
                ),
                SongEntity(
                    id = 4,
                    title = "Acoustic Sunset Serenade",
                    artist = "Luna & Strings",
                    album = "Golden Hour",
                    durationMs = 198000,
                    genre = "Acoustic",
                    lyrics = """
                        [00:06] Sun dipping low below the hill
                        [00:18] Soft breeze whispering still
                        [00:32] Six nylon strings play a tune
                        [00:48] Under the rising amber moon
                        [01:05] Hold onto this golden glow
                        [01:25] Where gentle waters flow
                    """.trimIndent(),
                    colorStartHex = 0xFFFFA726,
                    colorEndHex = 0xFFE91E63,
                    coverIconType = "guitar",
                    isFavorite = true,
                    playCount = 29,
                    baseFreq = 392f
                ),
                SongEntity(
                    id = 5,
                    title = "Electric Resonance",
                    artist = "Hyperion",
                    album = "Cyber Pulse",
                    durationMs = 208000,
                    genre = "EDM",
                    lyrics = """
                        [00:10] Feel the bass drop through the floor
                        [00:25] Turn it up, we need some more
                        [00:40] High voltage in the room
                        [00:58] Light up the darkness and the gloom
                        [01:20] Resonate, vibrate, ignite!
                    """.trimIndent(),
                    colorStartHex = 0xFF00E676,
                    colorEndHex = 0xFF2979FF,
                    coverIconType = "wave",
                    isFavorite = false,
                    playCount = 19,
                    baseFreq = 523.25f
                ),
                SongEntity(
                    id = 6,
                    title = "Velvet Midnight Lounge",
                    artist = "The Blue Note Trio",
                    album = "Smoky City Jazz",
                    durationMs = 230000,
                    genre = "Jazz",
                    lyrics = """
                        [00:12] Dimmed lights and saxophone
                        [00:28] Walking these city streets alone
                        [00:45] Velvet chords and brassy tone
                        [01:02] A melody that feels like home
                        [01:30] (Saxophone Solo)
                    """.trimIndent(),
                    colorStartHex = 0xFF5C6BC0,
                    colorEndHex = 0xFF8E24AA,
                    coverIconType = "jazz",
                    isFavorite = false,
                    playCount = 22,
                    baseFreq = 349.23f
                ),
                SongEntity(
                    id = 7,
                    title = "Deep Focus Theta Waves",
                    artist = "Mindscape Labs",
                    album = "Flow State Vol. 1",
                    durationMs = 300000,
                    genre = "Focus & Relaxation",
                    lyrics = """
                        [00:00] (Pure Binaural Focus Soundscape)
                        [01:00] Deep breathing in...
                        [02:00] Pure clarity achieved...
                        [03:00] Unbroken flow state...
                    """.trimIndent(),
                    colorStartHex = 0xFF26A69A,
                    colorEndHex = 0xFF7E57C2,
                    coverIconType = "wave",
                    isFavorite = false,
                    playCount = 50,
                    baseFreq = 220f
                ),
                SongEntity(
                    id = 8,
                    title = "Solar Flare",
                    artist = "Aura Synthetics",
                    album = "Cyber Pulse",
                    durationMs = 195000,
                    genre = "Synthwave",
                    lyrics = """
                        [00:05] Flashing lights across the grid
                        [00:20] Secret dreams we kept so hid
                        [00:35] Rising up like solar heat
                        [00:50] Dancing to the heavy beat
                    """.trimIndent(),
                    colorStartHex = 0xFFFF1744,
                    colorEndHex = 0xFFFF9100,
                    coverIconType = "cyber",
                    isFavorite = true,
                    playCount = 31,
                    baseFreq = 493.88f
                )
            )

            dao.insertSongs(initialSongs)

            // Initial Default Playlists
            val p1Id = dao.insertPlaylist(
                PlaylistEntity(
                    id = 1,
                    title = "Night Drive Vibes",
                    description = "Late night neon synthwave and chill electronic beats",
                    coverGradientStartHex = 0xFF7C4DFF,
                    coverGradientEndHex = 0xFF00E5FF
                )
            )
            val p2Id = dao.insertPlaylist(
                PlaylistEntity(
                    id = 2,
                    title = "Focus & Productivity",
                    description = "Ambient soundscapes and lo-fi tunes for deep work",
                    coverGradientStartHex = 0xFF26A69A,
                    coverGradientEndHex = 0xFF7E57C2
                )
            )

            dao.addSongToPlaylist(PlaylistItemEntity(p1Id, 1, 1))
            dao.addSongToPlaylist(PlaylistItemEntity(p1Id, 5, 2))
            dao.addSongToPlaylist(PlaylistItemEntity(p1Id, 8, 3))

            dao.addSongToPlaylist(PlaylistItemEntity(p2Id, 2, 1))
            dao.addSongToPlaylist(PlaylistItemEntity(p2Id, 3, 2))
            dao.addSongToPlaylist(PlaylistItemEntity(p2Id, 7, 3))

            // Default settings
            dao.saveUserSettings(UserSettingsEntity())
        }
    }
}
