package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.RadioBand

@Composable
fun AnalogTuningDial(
    band: RadioBand,
    frequency: Float,
    onSelectBand: (RadioBand) -> Unit,
    onFrequencyChange: (Float) -> Unit,
    onNudge: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentFreq by rememberUpdatedState(frequency)
    val currentBand by rememberUpdatedState(band)
    var wheelOffset by remember { mutableFloatStateOf(0f) }

    val notchColor = MaterialTheme.colorScheme.outlineVariant
    val accentColor = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Band selector + fine range hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RadioBand.entries.forEach { b ->
                        val active = b == band
                        Surface(
                            onClick = { onSelectBand(b) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("band_${b.label.lowercase()}"),
                            shape = RoundedCornerShape(6.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = b.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "DRAG · ${band.minFreq}–${band.maxFreq}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }

            // Rotary horizontal knurled wheel + fine step buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { onNudge(-band.step) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tune_step_down"),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ChevronLeft,
                            contentDescription = "Tune frequency down",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Tactile knurled thumb wheel
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("radio_tuning_wheel")
                        .pointerInput(band) {
                            detectHorizontalDragGestures { _, dragAmount ->
                                wheelOffset = (wheelOffset + dragAmount) % 24f
                                val span = currentBand.maxFreq - currentBand.minFreq
                                val delta = (dragAmount / size.width.coerceAtLeast(1)) * span * 0.42f
                                onFrequencyChange(currentFreq + delta)
                            }
                        },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val spacing = 18.dp.toPx()
                        val w = size.width
                        val h = size.height
                        val offset = ((wheelOffset % spacing) + spacing) % spacing
                        var x = -spacing + offset
                        while (x < w + spacing) {
                            val distFromCenter = kotlin.math.abs(x - w / 2f) / (w / 2f)
                            val alpha = (1f - distFromCenter * 0.65f).coerceIn(0.2f, 1f)
                            drawLine(
                                color = notchColor.copy(alpha = alpha),
                                start = Offset(x, 8.dp.toPx()),
                                end = Offset(x, h - 8.dp.toPx()),
                                strokeWidth = 2.5.dp.toPx()
                            )
                            x += spacing
                        }
                        // Center amber indicator line
                        drawLine(
                            color = accentColor,
                            start = Offset(w / 2f, 2.dp.toPx()),
                            end = Offset(w / 2f, h - 2.dp.toPx()),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                }

                Surface(
                    onClick = { onNudge(band.step) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tune_step_up"),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Tune frequency up",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
