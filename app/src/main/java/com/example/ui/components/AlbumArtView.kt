package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.Song

@Composable
fun AlbumArtView(
    song: Song?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    cornerRadius: Dp = 16.dp,
    showVinylRing: Boolean = false
) {
    val startColor = song?.startColor ?: MaterialTheme.colorScheme.primary
    val endColor = song?.endColor ?: MaterialTheme.colorScheme.secondary

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = startColor,
                spotColor = endColor
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(startColor, endColor)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.3f), Color.Transparent)
                ),
                shape = RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (showVinylRing) {
            // Vinyl Groove Ring overlay
            Box(
                modifier = Modifier
                    .fillMaxSize(0.85f)
                    .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize(0.6f)
                    .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            )
        }

        val icon = when (song?.coverIconType) {
            "cyber" -> Icons.Default.AutoAwesome
            "chill" -> Icons.Default.Nightlight
            "space" -> Icons.Default.Album
            "guitar" -> Icons.Default.Headphones
            "wave" -> Icons.Default.GraphicEq
            "jazz" -> Icons.Default.Radio
            else -> Icons.Default.MusicNote
        }

        Icon(
            imageVector = icon,
            contentDescription = "Album Cover",
            tint = Color.White,
            modifier = Modifier.size(size * 0.45f)
        )
    }
}
