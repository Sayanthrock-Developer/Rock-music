package com.rockmusic.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
fun SpatialAudioPanel(
    useBlurFrames: Boolean,
    onClose: () -> Unit
) {
    var mode by remember { mutableStateOf("Off") } // Modes: Off, Standard, Immersive
    var stereoWidth by remember { mutableStateOf(0.7f) }
    var headTrackingEnabled by remember { mutableStateOf(false) }

    RockGlassSurface(
        useBlurFrames = useBlurFrames,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        modifier = Modifier.fillMaxWidth(),
        alpha = 0.22f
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
                    Icon(Icons.Rounded.Headphones, contentDescription = null, tint = Color(0xFFFF3347))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("SPATIAL SOUND ENGINE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFF3347))
                    Text("3D Audio & Dynamic Head Tracking", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Text("SPATIAL AUDIO PRESETS", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.6f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Off", "Standard", "Immersive").forEach { preset ->
                    RockGlassChip(
                        selected = mode == preset,
                        onClick = {
                            mode = preset
                            headTrackingEnabled = preset == "Immersive"
                        },
                        label = preset,
                        useBlurFrames = useBlurFrames
                    )
                }
            }

            if (mode != "Off") {
                Text("STEREO WIDTH FIELD", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.6f))
                RockGlassSlider(
                    value = stereoWidth,
                    onValueChange = { stereoWidth = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Dynamic Head Tracking", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Uses hardware rotation vector sensors", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.5f))
                    }
                    RockGlassChip(
                        selected = headTrackingEnabled,
                        onClick = { headTrackingEnabled = !headTrackingEnabled },
                        label = if (headTrackingEnabled) "Active" else "Disabled",
                        useBlurFrames = useBlurFrames
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Standard Stereo Output Mode Active", color = Color.White.copy(alpha = 0.4f))
                }
            }
        }
    }
}
