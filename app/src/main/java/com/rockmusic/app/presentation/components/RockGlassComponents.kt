package com.rockmusic.app.presentation.components

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * SAYANTH ROCK - Premium 2026 Liquid Glass components.
 * This file provides premium custom UI elements implementing "translucent glass layer" architecture
 * with adaptive refraction, Fresnel edge highlights, and dynamic tint support.
 */

@Composable
fun RockGlassSurface(
    modifier: Modifier = Modifier,
    useBlurFrames: Boolean = true,
    shape: Shape = RoundedCornerShape(26.dp),
    tintColor: Color = Color.White,
    alpha: Float = 0.15f,
    borderAlpha: Float = 0.25f,
    refractionIntensity: Float = 0.7f, // Real-time adaptive refraction factor
    fresnelPower: Float = 6.0f, // Sharp, bright rim highlights and edge lighting
    shadowElevation: Dp = 12.dp,
    content: @Composable () -> Unit,
) {
    val isHardwareBlurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val finalBlur = if (useBlurFrames) 16.dp else 0.dp

    Surface(
        modifier = modifier.then(
            if (useBlurFrames && isHardwareBlurSupported) {
                Modifier
                    .blur(finalBlur, BlurredEdgeTreatment.Unbounded)
                    .drawWithCache {
                        // Create Fresnel edge-lighting sheen
                        val sheenGradient = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f * (fresnelPower / 6f)),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.08f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        )
                        onDrawWithContent {
                            drawContent()
                            drawRect(brush = sheenGradient)
                        }
                    }
            } else {
                Modifier
            }
        ),
        shape = shape,
        color = if (useBlurFrames) {
            tintColor.copy(alpha = alpha * refractionIntensity)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = if (useBlurFrames) {
            BorderStroke(
                1.5.dp,
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = borderAlpha * 1.5f),
                        Color.White.copy(alpha = borderAlpha * 0.3f),
                        Color.Transparent,
                        Color.White.copy(alpha = borderAlpha * 0.5f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset.Infinite
                )
            )
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        },
        shadowElevation = shadowElevation,
        content = content
    )
}

@Composable
fun RockGlassCard(
    modifier: Modifier = Modifier,
    useBlurFrames: Boolean = true,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color = Color.White,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "PressScale"
    )

    val surfaceModifier = if (onClick != null) {
        modifier
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White),
                onClick = onClick
            )
    } else {
        modifier
    }

    RockGlassSurface(
        modifier = surfaceModifier,
        useBlurFrames = useBlurFrames,
        shape = shape,
        tintColor = tintColor,
        alpha = if (isPressed) 0.22f else 0.14f,
        content = content
    )
}

@Composable
fun RockGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useBlurFrames: Boolean = true,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(18.dp),
    tintColor: Color = Color.White,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val surfaceAlpha = when {
        !enabled -> 0.05f
        isPressed -> 0.30f
        isFocused -> 0.22f
        else -> 0.18f
    }

    RockGlassSurface(
        modifier = modifier.clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(color = Color.White),
            onClick = onClick
        ),
        useBlurFrames = useBlurFrames,
        shape = shape,
        tintColor = tintColor,
        alpha = surfaceAlpha,
        shadowElevation = if (isPressed) 4.dp else 8.dp
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (enabled) Color.White else Color.White.copy(alpha = 0.38f),
                content = content
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RockGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        valueRange = valueRange,
        enabled = enabled,
        modifier = modifier,
        colors = SliderDefaults.colors(
            activeTrackColor = Color(0xFFFF3347), // Fixed Rock Crimson accent
            inactiveTrackColor = Color.White.copy(alpha = 0.25f),
            thumbColor = Color.White
        )
    )
}

@Composable
fun RockGlassChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    useBlurFrames: Boolean = true,
) {
    val tint = if (selected) Color(0xFFFF3347) else Color.White
    val alpha = if (selected) 0.32f else 0.10f

    RockGlassSurface(
        modifier = modifier.clickable(onClick = onClick),
        useBlurFrames = useBlurFrames,
        shape = RoundedCornerShape(16.dp),
        tintColor = tint,
        alpha = alpha,
        borderAlpha = if (selected) 0.5f else 0.2f,
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (selected) Color(0xFFFF3347) else Color.White,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
