package com.example.data.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

class AudioSynthEngine(private val scope: CoroutineScope) {

    private var audioTrack: AudioTrack? = null
    private var synthJob: Job? = null

    private val sampleRate = 22050
    private val bufferSize = AudioTrack.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    ).coerceAtLeast(2048)

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _audioVisualizerWave = MutableStateFlow(FloatArray(16) { 0.2f })
    val audioVisualizerWave: StateFlow<FloatArray> = _audioVisualizerWave.asStateFlow()

    private var currentSong: Song? = null
    private var isMuted = false

    init {
        try {
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playSong(song: Song, startPositionMs: Long = 0L) {
        currentSong = song
        _currentPositionMs.value = startPositionMs
        startSynthesis(song)
    }

    fun resume() {
        currentSong?.let { song ->
            startSynthesis(song)
        }
    }

    fun pause() {
        _isPlaying.value = false
        synthJob?.cancel()
        synthJob = null
        try {
            if (audioTrack?.state == AudioTrack.STATE_INITIALIZED &&
                audioTrack?.playState == AudioTrack.PLAYSTATE_PLAYING) {
                audioTrack?.pause()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun seekTo(positionMs: Long) {
        val song = currentSong ?: return
        val clamped = positionMs.coerceIn(0L, song.durationMs)
        _currentPositionMs.value = clamped
    }

    fun stop() {
        pause()
        _currentPositionMs.value = 0L
    }

    private fun startSynthesis(song: Song) {
        synthJob?.cancel()
        _isPlaying.value = true

        try {
            if (audioTrack?.state == AudioTrack.STATE_INITIALIZED &&
                audioTrack?.playState != AudioTrack.PLAYSTATE_PLAYING) {
                audioTrack?.play()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        synthJob = scope.launch(Dispatchers.Default) {
            val baseFrequency = song.baseFreq
            val notesPattern = floatArrayOf(
                baseFrequency,
                baseFrequency * 1.125f,
                baseFrequency * 1.25f,
                baseFrequency * 1.333f,
                baseFrequency * 1.5f,
                baseFrequency * 1.666f,
                baseFrequency * 1.875f,
                baseFrequency * 2.0f
            )

            val pcmBuffer = ShortArray(1024)
            var sampleAngle = 0.0
            var noteIndex = 0
            var stepCount = 0

            while (isActive && _isPlaying.value) {
                val currentPos = _currentPositionMs.value
                if (currentPos >= song.durationMs) {
                    _currentPositionMs.value = song.durationMs
                    _isPlaying.value = false
                    break
                }

                // Change note every ~300ms
                if (stepCount % 6 == 0) {
                    noteIndex = (noteIndex + 1) % notesPattern.size
                }
                stepCount++

                val freq = notesPattern[noteIndex]
                val angleIncrement = (2.0 * Math.PI * freq) / sampleRate

                for (i in pcmBuffer.indices) {
                    sampleAngle += angleIncrement
                    val rawSample = sin(sampleAngle) * 0.25 // smooth volume
                    pcmBuffer[i] = (rawSample * Short.MAX_VALUE).toInt().toShort()
                }

                if (audioTrack?.state == AudioTrack.STATE_INITIALIZED) {
                    audioTrack?.write(pcmBuffer, 0, pcmBuffer.size)
                }

                // Update position
                val chunkMs = (1024.0 / sampleRate * 1000).toLong()
                _currentPositionMs.value = (currentPos + chunkMs).coerceAtMost(song.durationMs)

                // Update Visualizer wave bands
                val newVisualizerWave = FloatArray(16) { idx ->
                    val waveBase = (sin(stepCount * 0.3 + idx * 0.4) * 0.4 + 0.5).toFloat()
                    waveBase.coerceIn(0.1f, 1.0f)
                }
                _audioVisualizerWave.value = newVisualizerWave

                delay(chunkMs)
            }
        }
    }

    fun release() {
        stop()
        try {
            audioTrack?.release()
            audioTrack = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
