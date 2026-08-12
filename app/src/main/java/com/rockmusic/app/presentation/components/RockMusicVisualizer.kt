package com.rockmusic.app.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/**
 * SAYANTH ROCK - Premium 2026 Interactive Real-Time Music Visualizer.
 * Displays high-performance animated math waveforms & concentric ripples
 * reflecting a rich rock visual style.
 */
@Composable
fun RockMusicVisualizer(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "Visualizer")

    // Animation progress multiplier
    val animationPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val centerY = height / 2f
        val pointsCount = 60
        val step = width / pointsCount

        if (isPlaying) {
            // Render multiple floating glass-ripple wave paths
            for (waveIdx in 0..2) {
                val alpha = 0.4f - (waveIdx * 0.12f)
                val frequencyScale = 1.0f + (waveIdx * 0.5f)
                val amplitudeScale = 40.dp.toPx() - (waveIdx * 10.dp.toPx())

                val crimsonBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFF3347).copy(alpha = alpha),
                        Color(0xFFFF8692).copy(alpha = alpha * 0.5f),
                        Color.White.copy(alpha = alpha * 0.1f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(width, height)
                )

                for (i in 0 until pointsCount) {
                    val x = i * step
                    // Interactive math sine waves simulating a physical rock music visualizer
                    val sineVal = sin((i.toFloat() / pointsCount) * 2f * Math.PI * frequencyScale + animationPhase)
                    val y = centerY + sineVal.toFloat() * amplitudeScale

                    drawLine(
                        brush = crimsonBrush,
                        start = Offset(x, centerY),
                        end = Offset(x, y),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        } else {
            // Idle state: draw elegant flat concentric highlights
            val idleBrush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFF3347).copy(alpha = 0.15f),
                    Color.White.copy(alpha = 0.05f)
                )
            )
            drawRect(brush = idleBrush)
            drawLine(
                color = Color.White.copy(alpha = 0.1f),
                start = Offset(0f, centerY),
                end = Offset(width, centerY),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}
