package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EnergySavingsLeaf
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameState

@Composable
fun HardwareHud(
    state: GameState,
    onToggleMute: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleUltraSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBatteryCritical = state.batteryPercent < 1.0f
    val pulse = rememberInfiniteTransition(label = "hud_pulse")
    val criticalAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isBatteryCritical) 0.4f else 1f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "critical_alpha"
    )

    val batteryColor by animateColorAsState(
        targetValue = when {
            state.batteryPercent < 1.0f -> MaterialTheme.colorScheme.error
            state.batteryPercent < 2.0f -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.secondary
        },
        label = "battery_color"
    )

    val noiseColor by animateColorAsState(
        targetValue = when {
            state.acousticNoise >= 68f -> MaterialTheme.colorScheme.error
            state.acousticNoise >= 42f -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.secondary
        },
        label = "noise_color"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top micro-telemetry strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (state.threatEvent != null) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary
                            )
                    )
                    Text(
                        text = "${state.currentSector.code} · ${state.clockString}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (state.relayPowered) {
                        Text(
                            text = "120A LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "NO SERVICE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Three core gauges + compact hardware buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HudGauge(
                    icon = {
                        Icon(
                            imageVector = if (isBatteryCritical) Icons.Filled.BatteryAlert
                            else Icons.Filled.BatteryChargingFull,
                            contentDescription = "Phone battery",
                            tint = batteryColor,
                            modifier = Modifier
                                .size(14.dp)
                                .alpha(criticalAlpha)
                        )
                    },
                    label = "PHONE",
                    valueText = "%.2f%%".format(state.batteryPercent),
                    fraction = (state.batteryPercent / 3.0f).coerceIn(0f, 1f),
                    accent = batteryColor,
                    modifier = Modifier.weight(1f)
                )
                HudGauge(
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Radio capacitor",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    label = "CAP",
                    valueText = "${state.capacitorPercent.toInt()}%",
                    fraction = (state.capacitorPercent / 100f).coerceIn(0f, 1f),
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                HudGauge(
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = "Acoustic noise",
                            tint = noiseColor,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    label = "NOISE",
                    valueText = "${state.acousticNoise.toInt()}%",
                    fraction = (state.acousticNoise / 100f).coerceIn(0f, 1f),
                    accent = noiseColor,
                    modifier = Modifier.weight(1f)
                )
            }

            // Hardware toggle switches — full 48dp touch target heights
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HardwareTogglePill(
                    label = if (state.isMuted) "MUTED" else "MUTE",
                    active = state.isMuted,
                    activeColor = MaterialTheme.colorScheme.secondary,
                    onClick = onToggleMute,
                    tag = "hud_mute_toggle",
                    modifier = Modifier.weight(1f),
                    icon = {
                        Icon(
                            imageVector = if (state.isMuted) Icons.AutoMirrored.Filled.VolumeOff
                            else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Toggle radio mute",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                HardwareTogglePill(
                    label = if (state.isTorchOn) "TORCH ON" else "TORCH",
                    active = state.isTorchOn,
                    activeColor = MaterialTheme.colorScheme.primary,
                    onClick = onToggleTorch,
                    tag = "hud_torch_toggle",
                    modifier = Modifier.weight(1f),
                    icon = {
                        Icon(
                            imageVector = if (state.isTorchOn) Icons.Filled.FlashlightOn
                            else Icons.Filled.FlashlightOff,
                            contentDescription = "Toggle phone torch",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                HardwareTogglePill(
                    label = if (state.isUltraSave) "SAVE ON" else "ULTRA SAVE",
                    active = state.isUltraSave,
                    activeColor = MaterialTheme.colorScheme.tertiary,
                    onClick = onToggleUltraSave,
                    tag = "hud_ultrasave_toggle",
                    modifier = Modifier.weight(1f),
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.EnergySavingsLeaf,
                            contentDescription = "Toggle ultra battery saver",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun HudGauge(
    icon: @Composable () -> Unit,
    label: String,
    valueText: String,
    fraction: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(6.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                icon()
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                fontSize = 10.sp,
                color = accent
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent)
            )
        }
    }
}

@Composable
private fun HardwareTogglePill(
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    val bg = if (active) activeColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer
    val borderColor = if (active) activeColor else MaterialTheme.colorScheme.outline
    val contentColor = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag(tag),
        shape = RoundedCornerShape(6.dp),
        color = bg,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}
