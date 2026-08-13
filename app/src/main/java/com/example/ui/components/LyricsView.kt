package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Song
import kotlin.math.max

data class LyricLine(val timeMs: Long, val text: String)

fun parseLyrics(raw: String): List<LyricLine> {
    val regex = Regex("""\[(\d{2}):(\d{2})(?:\.(\d+))?\]\s*(.*)""")
    return raw.lines().mapNotNull { line ->
        val matchResult = regex.find(line)
        if (matchResult != null) {
            val (minStr, secStr, msStr, text) = matchResult.destructured
            val min = minStr.toLongOrNull() ?: 0L
            val sec = secStr.toLongOrNull() ?: 0L
            val ms = if (msStr.isNotEmpty()) msStr.padEnd(3, '0').toLongOrNull() ?: 0L else 0L
            val timeMs = (min * 60 + sec) * 1000 + ms
            LyricLine(timeMs, text.trim())
        } else if (line.isNotBlank()) {
            LyricLine(-1L, line.trim())
        } else {
            null
        }
    }
}

@Composable
fun LyricsView(
    song: Song?,
    currentPositionMs: Long,
    modifier: Modifier = Modifier
) {
    if (song == null || song.lyrics.isBlank()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No lyrics available for this track",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
        return
    }

    val parsedLyrics = remember(song.id, song.lyrics) {
        parseLyrics(song.lyrics)
    }

    val activeLineIndex = remember(parsedLyrics, currentPositionMs) {
        val index = parsedLyrics.indexOfLast { it.timeMs != -1L && it.timeMs <= currentPositionMs }
        if (index != -1) index else 0
    }

    val listState = rememberLazyListState()

    LaunchedEffect(activeLineIndex) {
        if (parsedLyrics.isNotEmpty() && activeLineIndex >= 0) {
            // Scroll to the active line minus offset to keep it centered
            val scrollToIndex = max(0, activeLineIndex - 2)
            listState.animateScrollToItem(scrollToIndex)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(24.dp)),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = "LYRICS",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            itemsIndexed(parsedLyrics) { index, line ->
                val isActive = index == activeLineIndex
                LyricLineItem(line = line.text, isActive = isActive)
            }
        }
    }
}

@Composable
fun LyricLineItem(line: String, isActive: Boolean) {
    val scale by animateFloatAsState(
        targetValue = if (isActive) 1.05f else 0.95f,
        animationSpec = tween(durationMillis = 300),
        label = "lyric_scale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (isActive) 1f else 0.4f,
        animationSpec = tween(durationMillis = 300),
        label = "lyric_alpha"
    )

    Text(
        text = line,
        style = if (isActive) {
            MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp
            )
        } else {
            MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp
            )
        },
        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
    )
}

