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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Restaurant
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
import androidx.compose.ui.text.style.TextOverflow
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
    val isBatteryCritical = !state.isFreeRoam && state.batteryPercent < 1.0f
    val isHungerCritical = !state.isFreeRoam && state.hungerPercent < 25f
    val pulse = rememberInfiniteTransition(label = "hud_pulse")
    val criticalAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (isBatteryCritical || isHungerCritical) 0.4f else 1f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "critical_alpha"
    )

    val batteryColor by animateColorAsState(
        targetValue = when {
            state.isFreeRoam -> MaterialTheme.colorScheme.secondary
            state.batteryPercent < 1.0f -> MaterialTheme.colorScheme.error
            state.batteryPercent < 2.0f -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.secondary
        },
        label = "battery_color"
    )

    val hungerColor by animateColorAsState(
        targetValue = when {
            state.isFreeRoam -> MaterialTheme.colorScheme.secondary
            state.hungerPercent < 25f -> MaterialTheme.colorScheme.error
            state.hungerPercent < 50f -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.secondary
        },
        label = "hunger_color"
    )

    val noiseColor by animateColorAsState(
        targetValue = when {
            state.isFreeRoam -> MaterialTheme.colorScheme.secondary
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
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isVeryNarrow = maxWidth < 360.dp

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isVeryNarrow) 8.dp else 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Top telemetry strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        state.isFreeRoam -> MaterialTheme.colorScheme.secondary
                                        state.threatEvent != null -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                )
                        )
                        Text(
                            text = "${state.currentSector.code} · ${state.clockString}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (state.isFreeRoam) {
                            Text(
                                text = "FREE ROAM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.secondaryContainer,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1
                            )
                        } else if (state.relayPowered) {
                            Text(
                                text = "120A LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.secondaryContainer,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = if (state.isFreeRoam) "PEACEFUL" else "NO SERVICE",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.isFreeRoam) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.error,
                        maxLines = 1
                    )
                }

                // 4 Responsive Survival Gauges (single row on standard screens, 2x2 grid on narrow phones)
                if (isVeryNarrow) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            PhoneGauge(state, batteryColor, isBatteryCritical, criticalAlpha, Modifier.weight(1f))
                            CapGauge(state, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            HungerGauge(state, hungerColor, isHungerCritical, criticalAlpha, Modifier.weight(1f))
                            NoiseGauge(state, noiseColor, Modifier.weight(1f))
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PhoneGauge(state, batteryColor, isBatteryCritical, criticalAlpha, Modifier.weight(1f))
                        CapGauge(state, Modifier.weight(1f))
                        HungerGauge(state, hungerColor, isHungerCritical, criticalAlpha, Modifier.weight(1f))
                        NoiseGauge(state, noiseColor, Modifier.weight(1f))
                    }
                }

                // Hardware toggle switches — full 48dp touch targets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                        label = if (state.isUltraSave) "SAVE ON" else if (isVeryNarrow) "SAVE" else "ULTRA SAVE",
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
}

@Composable
private fun PhoneGauge(
    state: GameState,
    color: Color,
    critical: Boolean,
    criticalAlpha: Float,
    modifier: Modifier
) {
    HudGauge(
        icon = {
            Icon(
                imageVector = if (critical) Icons.Filled.BatteryAlert
                else Icons.Filled.BatteryChargingFull,
                contentDescription = "Phone battery",
                tint = color,
                modifier = Modifier
                    .size(12.dp)
                    .alpha(if (critical) criticalAlpha else 1f)
            )
        },
        label = "BAT",
        valueText = if (state.isFreeRoam) "INF" else "%.2f%%".format(state.batteryPercent),
        fraction = if (state.isFreeRoam) 1f else (state.batteryPercent / 3.0f).coerceIn(0f, 1f),
        accent = color,
        modifier = modifier
    )
}

@Composable
private fun CapGauge(state: GameState, modifier: Modifier) {
    HudGauge(
        icon = {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = "Radio capacitor",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp)
            )
        },
        label = "CAP",
        valueText = if (state.isFreeRoam) "MAX" else "${state.capacitorPercent.toInt()}%",
        fraction = (state.capacitorPercent / 100f).coerceIn(0f, 1f),
        accent = MaterialTheme.colorScheme.primary,
        modifier = modifier
    )
}

@Composable
private fun HungerGauge(
    state: GameState,
    color: Color,
    critical: Boolean,
    criticalAlpha: Float,
    modifier: Modifier
) {
    HudGauge(
        icon = {
            Icon(
                imageVector = Icons.Filled.Restaurant,
                contentDescription = "Hunger meter",
                tint = color,
                modifier = Modifier
                    .size(12.dp)
                    .alpha(if (critical) criticalAlpha else 1f)
            )
        },
        label = "FOOD",
        valueText = if (state.isFreeRoam) "FULL" else "${state.hungerPercent.toInt()}%",
        fraction = (state.hungerPercent / 100f).coerceIn(0f, 1f),
        accent = color,
        modifier = modifier
    )
}

@Composable
private fun NoiseGauge(state: GameState, color: Color, modifier: Modifier) {
    HudGauge(
        icon = {
            Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = "Acoustic noise",
                tint = color,
                modifier = Modifier.size(12.dp)
            )
        },
        label = "DB",
        valueText = if (state.isFreeRoam) "CALM" else "${state.acousticNoise.toInt()}%",
        fraction = if (state.isFreeRoam) 0.1f else (state.acousticNoise / 100f).coerceIn(0f, 1f),
        accent = color,
        modifier = modifier
    )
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
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                icon()
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                fontSize = 9.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Clip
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
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
