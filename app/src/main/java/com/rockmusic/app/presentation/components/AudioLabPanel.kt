package com.rockmusic.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AudioLabPanel(
    useBlurFrames: Boolean,
    onClose: () -> Unit
) {
    var isEnabled by remember { mutableStateOf(true) }
    var bassBoost by remember { mutableStateOf(0.6f) }
    var trebleBoost by remember { mutableStateOf(0.4f) }
    var virtualizerStrength by remember { mutableStateOf(0.5f) }
    var selectedPreset by remember { mutableStateOf("Rock") }

    val presets = listOf("Flat", "Rock", "Pop", "Jazz", "Classical", "Bass Boost")

    RockGlassSurface(
        useBlurFrames = useBlurFrames,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        modifier = Modifier.fillMaxWidth(),
        alpha = 0.2f
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3347).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = Color(0xFFFF3347))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("AUDIO LABORATORY", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFF3347))
                    Text("Equalizer & Sound Effects", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Enable Audio Processing", fontWeight = FontWeight.Bold, color = Color.White)
                Switch(
                    checked = isEnabled,
                    onCheckedChange = { isEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFFFF3347)
                    )
                )
            }

            if (isEnabled) {
                Text("PRESETS", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.6f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.take(3).forEach { preset ->
                        RockGlassChip(
                            selected = selectedPreset == preset,
                            onClick = {
                                selectedPreset = preset
                                when (preset) {
                                    "Rock" -> { bassBoost = 0.8f; trebleBoost = 0.6f }
                                    "Bass Boost" -> { bassBoost = 1.0f; trebleBoost = 0.2f }
                                    "Flat" -> { bassBoost = 0.0f; trebleBoost = 0.0f }
                                    else -> { bassBoost = 0.5f; trebleBoost = 0.5f }
                                }
                            },
                            label = preset,
                            useBlurFrames = useBlurFrames
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.drop(3).forEach { preset ->
                        RockGlassChip(
                            selected = selectedPreset == preset,
                            onClick = {
                                selectedPreset = preset
                                when (preset) {
                                    "Rock" -> { bassBoost = 0.8f; trebleBoost = 0.6f }
                                    "Bass Boost" -> { bassBoost = 1.0f; trebleBoost = 0.2f }
                                    "Flat" -> { bassBoost = 0.0f; trebleBoost = 0.0f }
                                    else -> { bassBoost = 0.5f; trebleBoost = 0.5f }
                                }
                            },
                            label = preset,
                            useBlurFrames = useBlurFrames
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text("BASS BOOST", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.6f))
                RockGlassSlider(
                    value = bassBoost,
                    onValueChange = { bassBoost = it; selectedPreset = "Custom" },
                    enabled = isEnabled
                )

                Text("TREBLE RESOLUTION", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.6f))
                RockGlassSlider(
                    value = trebleBoost,
                    onValueChange = { trebleBoost = it; selectedPreset = "Custom" },
                    enabled = isEnabled
                )

                Text("3D SPATIAL VIRTUALIZER", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.6f))
                RockGlassSlider(
                    value = virtualizerStrength,
                    onValueChange = { virtualizerStrength = it },
                    enabled = isEnabled
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Audio Laboratory Processing Disabled", color = Color.White.copy(alpha = 0.4f))
                }
            }
        }
    }
}
