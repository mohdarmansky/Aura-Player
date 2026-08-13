package com.example.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserSettings

@Composable
fun EqualizerDialog(
    userSettings: UserSettings,
    onDismiss: () -> Unit,
    onSaveEqualizer: (enabled: Boolean, preset: String, b60: Float, b230: Float, b910: Float, b36k: Float, b14k: Float, bass: Float, virt: Float) -> Unit
) {
    var enabled by remember { mutableStateOf(userSettings.equalizerEnabled) }
    var presetName by remember { mutableStateOf(userSettings.eqPresetName) }

    var b60 by remember { mutableFloatStateOf(userSettings.band60Hz) }
    var b230 by remember { mutableFloatStateOf(userSettings.band230Hz) }
    var b910 by remember { mutableFloatStateOf(userSettings.band910Hz) }
    var b36k by remember { mutableFloatStateOf(userSettings.band36kHz) }
    var b14k by remember { mutableFloatStateOf(userSettings.band14kHz) }

    var bass by remember { mutableFloatStateOf(userSettings.bassBoost) }
    var virt by remember { mutableFloatStateOf(userSettings.virtualizer) }

    val presets = listOf("Flat", "Bass Boost", "Rock", "Pop", "Jazz", "Classical", "Custom")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .testTag("equalizer_dialog"),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Equalizer",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Aura Equalizer",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        modifier = Modifier.testTag("eq_switch")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Presets Chips
                Text(
                    text = "PRESETS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(presets) { p ->
                        FilterChip(
                            selected = presetName == p,
                            onClick = {
                                presetName = p
                                when (p) {
                                    "Flat" -> { b60 = 0f; b230 = 0f; b910 = 0f; b36k = 0f; b14k = 0f; bass = 0f; virt = 0f }
                                    "Bass Boost" -> { b60 = 6f; b230 = 4f; b910 = 0f; b36k = 2f; b14k = 4f; bass = 70f; virt = 30f }
                                    "Rock" -> { b60 = 5f; b230 = 3f; b910 = -1f; b36k = 4f; b14k = 6f; bass = 50f; virt = 40f }
                                    "Pop" -> { b60 = -1f; b230 = 2f; b910 = 5f; b36k = 3f; b14k = -1f; bass = 30f; virt = 20f }
                                    "Jazz" -> { b60 = 3f; b230 = 2f; b910 = 1f; b36k = 2f; b14k = 5f; bass = 40f; virt = 50f }
                                    "Classical" -> { b60 = 4f; b230 = 3f; b910 = 2f; b36k = 4f; b14k = 4f; bass = 20f; virt = 60f }
                                }
                            },
                            label = { Text(p) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 5 Frequency Bands Sliders
                Text(
                    text = "5-BAND EQUALIZER",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                EqBandSlider("60 Hz", b60, enabled) { b60 = it; presetName = "Custom" }
                EqBandSlider("230 Hz", b230, enabled) { b230 = it; presetName = "Custom" }
                EqBandSlider("910 Hz", b910, enabled) { b910 = it; presetName = "Custom" }
                EqBandSlider("3.6 kHz", b36k, enabled) { b36k = it; presetName = "Custom" }
                EqBandSlider("14 kHz", b14k, enabled) { b14k = it; presetName = "Custom" }

                Spacer(modifier = Modifier.height(16.dp))

                // Audio FX: Bass Boost & Virtualizer
                Text(
                    text = "AUDIO EFFECTS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Bass Boost: ${bass.toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = bass,
                    onValueChange = { bass = it },
                    valueRange = 0f..100f,
                    enabled = enabled,
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary)
                )

                Text("3D Virtualizer: ${virt.toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = virt,
                    onValueChange = { virt = it },
                    valueRange = 0f..100f,
                    enabled = enabled,
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.secondary)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            onSaveEqualizer(enabled, presetName, b60, b230, b910, b36k, b14k, bass, virt)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("save_eq_button")
                    ) {
                        Text("Apply & Save")
                    }
                }
            }
        }
    }
}

@Composable
private fun EqBandSlider(
    label: String,
    value: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(60.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = -10f..10f,
            enabled = enabled,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${if (value > 0) "+" else ""}${value.toInt()}dB",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(44.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
