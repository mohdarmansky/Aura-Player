cat << 'INNER_EOF' > app/src/main/java/com/example/ui/screens/SplashScreen.kt
package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AuraLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        val gradient = Brush.linearGradient(
            colors = listOf(Color(0xFF7C4DFF), Color(0xFF00E5FF)),
            start = Offset(0f, height),
            end = Offset(width, 0f)
        )

        val path = Path().apply {
            moveTo(width * 0.5f, height * 0.15f)
            lineTo(width * 0.25f, height * 0.85f)
            moveTo(width * 0.5f, height * 0.15f)
            lineTo(width * 0.75f, height * 0.85f)
            moveTo(width * 0.35f, height * 0.6f)
            lineTo(width * 0.65f, height * 0.6f)
        }
        
        drawPath(
            path = path,
            brush = gradient,
            style = Stroke(
                width = width * 0.12f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        
        val wavePath = Path().apply {
            moveTo(width * 0.1f, height * 0.6f)
            cubicTo(
                width * 0.35f, height * 0.2f,
                width * 0.65f, height * 0.95f,
                width * 0.9f, height * 0.45f
            )
        }
        
        drawPath(
            path = wavePath,
            brush = gradient,
            style = Stroke(width = width * 0.08f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AnimatedAuraBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "aura_bg")
    
    // Slow continuous rotation
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    
    // Pulsing orbs
    val scale1 by infiniteTransition.animateFloat(
        initialValue = 0.85f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "scale1"
    )
    
    val scale2 by infiniteTransition.animateFloat(
        initialValue = 1.15f, targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "scale2"
    )
    
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2, h / 2)
        
        // Deep dark base color
        drawRect(Color(0xFF08080C))
        
        rotate(rotation, center) {
            // Deep Purple Glowing Orb
            translate(left = -w * 0.15f * scale1, top = -h * 0.15f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF7C4DFF).copy(alpha = 0.4f), Color.Transparent),
                        center = center,
                        radius = w * 0.7f * scale1
                    ),
                    radius = w * 0.7f * scale1,
                    center = center
                )
            }
            
            // Bright Cyan Glowing Orb
            translate(left = w * 0.15f * scale2, top = h * 0.15f * scale2) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.35f), Color.Transparent),
                        center = center,
                        radius = w * 0.6f * scale2
                    ),
                    radius = w * 0.6f * scale2,
                    center = center
                )
            }
            
            // Extra Pink/Magenta accent orb for richer color blending
            translate(left = w * 0.1f, top = -h * 0.2f * scale1) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF00AA).copy(alpha = 0.2f), Color.Transparent),
                        center = center,
                        radius = w * 0.5f
                    ),
                    radius = w * 0.5f,
                    center = center
                )
            }
        }
    }
}

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
    val scale = remember { Animatable(0f) }
    val fadeOutAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetY = remember { Animatable(20f) }
    
    LaunchedEffect(key1 = true) {
        // Animate icon scale with a bouncy spring
        scale.animateTo(
            targetValue = 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
        
        // Fade in and slide up text
        launch {
            textAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        }
        launch {
            textOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
            )
        }
        
        // Wait a bit (increase delay slightly so user can enjoy the beautiful animation)
        delay(1800)
        
        // Fade out everything before transitioning
        fadeOutAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500)
        )
        
        onSplashFinished()
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(1f - fadeOutAlpha.value),
        contentAlignment = Alignment.Center
    ) {
        // Dynamic Wallpaper Background
        AnimatedAuraBackground(modifier = Modifier.fillMaxSize())
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(scale.value)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Slightly larger logo for emphasis against dark background
                AuraLogo(modifier = Modifier.size(110.dp))
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "AURA PLAYER",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 6.sp
                ),
                color = Color.White,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .offset(y = textOffsetY.value.dp)
            )
        }
    }
}
INNER_EOF
