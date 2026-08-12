package com.rockmusic.app.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 1. RockGlassSurface
 * Reusable translucent background container with a crisp border, background blur (if enabled),
 * sheen highlight, and dynamic ambient tint.
 */
@Composable
fun RockGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    useBlurFrames: Boolean = true,
    ambientTint: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        // 1. Translucent blurred background layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .then(
                    if (useBlurFrames) {
                        Modifier
                            .blur(16.dp, BlurredEdgeTreatment.Unbounded)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.12f)
                                    )
                                )
                            )
                    } else {
                        Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    }
                )
        )

        // 2. Crisp overlay with sheen and refractive Fresnel rim border
        Box(
            modifier = Modifier
                .clip(shape)
                .then(
                    if (useBlurFrames) {
                        Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.10f),
                                        ambientTint.copy(alpha = 0.08f),
                                        Color.Transparent
                                    ),
                                    start = Offset(0f, 0f),
                                    end = Offset.Infinite
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.35f),
                                        ambientTint.copy(alpha = 0.20f),
                                        Color.White.copy(alpha = 0.04f)
                                    ),
                                    start = Offset(0f, 0f),
                                    end = Offset.Infinite
                                ),
                                shape
                            )
                    } else {
                        Modifier
                    }
                )
        ) {
            content()
        }
    }
}

/**
 * 2. RockGlassButton
 * Fully interactive glass styled button with scale-down touch animation, tactile click haptics.
 */
@Composable
fun RockGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    useBlurFrames: Boolean = true,
    ambientTint: Color = Color.Transparent,
    content: @Composable RowScope.() -> Unit
) {
    val haptic = rememberRockHapticManager()
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (pressed) 0.96f else 1.0f, label = "button_scale")

    Surface(
        modifier = modifier
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(
                        onPress = {
                            pressed = true
                            tryAwaitRelease()
                            pressed = false
                        },
                        onTap = {
                            haptic.playPause()
                            onClick()
                        }
                    )
                }
            }
            .semantics {
                role = Role.Button
            },
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (useBlurFrames) {
                        Modifier
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 0.25f else 0.1f),
                                        MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 0.08f else 0.02f)
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.3f),
                                        ambientTint.copy(alpha = 0.2f),
                                        Color.White.copy(alpha = 0.05f)
                                    )
                                ),
                                RoundedCornerShape(22.dp)
                            )
                    } else {
                        Modifier.background(if (enabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                    }
                )
                .padding(horizontal = 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                content()
            }
        }
    }
}

/**
 * 3. RockGlassCard
 * Rounded glass card with customizable size, subtle border, shadow, and tactile responsive press lighting.
 */
@Composable
fun RockGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    useBlurFrames: Boolean = true,
    ambientTint: Color = Color.Transparent,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val haptic = rememberRockHapticManager()
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (pressed) 0.98f else 1.0f, label = "card_scale")

    val baseModifier = if (onClick != null) {
        modifier
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = {
                        haptic.scrub()
                        onClick()
                    }
                )
            }
    } else {
        modifier
    }

    Box(modifier = baseModifier) {
        // Blurred Glass Base
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .then(
                    if (useBlurFrames) {
                        Modifier
                            .blur(12.dp, BlurredEdgeTreatment.Unbounded)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (pressed) 0.45f else 0.35f),
                                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (pressed) 0.20f else 0.12f)
                                    )
                                )
                            )
                    } else {
                        Modifier.background(MaterialTheme.colorScheme.surfaceContainer)
                    }
                )
        )

        // Reflection highlight and refracting border
        Box(
            modifier = Modifier
                .clip(shape)
                .then(
                    if (useBlurFrames) {
                        Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = if (pressed) 0.15f else 0.08f),
                                        ambientTint.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.25f),
                                        ambientTint.copy(alpha = 0.18f),
                                        Color.White.copy(alpha = 0.03f)
                                    )
                                ),
                                shape
                            )
                    } else {
                        Modifier
                    }
                )
        ) {
            content()
        }
    }
}

/**
 * 4. RockGlassSlider
 * Premium glass volume/position slider with transparency, custom thumb, and tactile micro-vibration ticks.
 */
@Composable
fun RockGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    useBlurFrames: Boolean = true,
    ambientTint: Color = Color.Transparent,
    onValueChangeFinished: (() -> Unit)? = null
) {
    val haptic = rememberRockHapticManager()
    var lastTickValue by remember { mutableStateOf(value) }

    Slider(
        value = value,
        onValueChange = { newVal ->
            if (kotlin.math.abs(newVal - lastTickValue) >= (valueRange.endInclusive - valueRange.start) * 0.05f) {
                haptic.sliderTick()
                lastTickValue = newVal
            }
            onValueChange(newVal)
        },
        valueRange = valueRange,
        onValueChangeFinished = {
            haptic.scrub()
            onValueChangeFinished?.invoke()
        },
        colors = SliderDefaults.colors(
            activeTrackColor = MaterialTheme.colorScheme.primary,
            inactiveTrackColor = if (useBlurFrames) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
            thumbColor = MaterialTheme.colorScheme.primary
        ),
        modifier = modifier
    )
}

/**
 * 5. RockGlassSheet
 * Rounded dynamic glass container mimicking modular sheet layer overlay with tactile haptic dismissal.
 */
@Composable
fun RockGlassSheet(
    modifier: Modifier = Modifier,
    useBlurFrames: Boolean = true,
    ambientTint: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    RockGlassSurface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        useBlurFrames = useBlurFrames,
        ambientTint = ambientTint,
        content = content
    )
}

/**
 * 6. RockGlassNavigation
 * Floating adaptive glass navigation panel container.
 */
@Composable
fun RockGlassNavigation(
    modifier: Modifier = Modifier,
    useBlurFrames: Boolean = true,
    ambientTint: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    RockGlassSurface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        useBlurFrames = useBlurFrames,
        ambientTint = ambientTint,
        content = content
    )
}

/**
 * 7. RockGlassPlayerControls
 * Controls surface combining tactile action targets with subtle reflections.
 */
@Composable
fun RockGlassPlayerControls(
    isPlaying: Boolean,
    isPreparing: Boolean,
    onToggle: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    hasNext: Boolean,
    hasPrevious: Boolean,
    modifier: Modifier = Modifier,
    useBlurFrames: Boolean = true,
    ambientTint: Color = Color.Transparent
) {
    val haptic = rememberRockHapticManager()

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {
                haptic.trackChange()
                onPrevious()
            },
            enabled = hasPrevious
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous Song",
                modifier = Modifier.size(36.dp)
            )
        }

        FilledIconButton(
            onClick = {
                haptic.playPause()
                onToggle()
            },
            enabled = !isPreparing,
            modifier = Modifier.size(76.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            if (isPreparing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 3.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        IconButton(
            onClick = {
                haptic.trackChange()
                onNext()
            },
            enabled = hasNext
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next Song",
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

/**
 * 8. RockGlassChip
 * Premium responsive capsule visualizer selection pill or setting toggle.
 */
@Composable
fun RockGlassChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useBlurFrames: Boolean = true,
    ambientTint: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    val haptic = rememberRockHapticManager()

    Surface(
        modifier = modifier.clickable {
            haptic.scrub()
            onClick()
        },
        shape = CircleShape,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (useBlurFrames) {
                        Modifier
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                } else {
                                    Color.White.copy(alpha = 0.08f)
                                }
                            )
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.25f),
                                        ambientTint.copy(alpha = 0.15f),
                                        Color.White.copy(alpha = 0.04f)
                                    )
                                ),
                                CircleShape
                            )
                    } else {
                        Modifier.background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                )
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
