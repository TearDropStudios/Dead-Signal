package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryContent
import com.example.model.GameState
import com.example.model.RadioBand
import com.example.model.StoryChoice
import com.example.ui.components.AnalogTuningDial
import com.example.ui.components.OscilloscopePanel

@Composable
fun RadioScreen(
    state: GameState,
    onSelectBand: (RadioBand) -> Unit,
    onFrequencyChange: (Float) -> Unit,
    onNudgeFrequency: (Float) -> Unit,
    onLockSignal: () -> Unit,
    onCrankDynamo: () -> Unit,
    onChooseOption: (StoryChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    val discoveredFreqsOnBand = remember(state.discoveredChannelIds, state.band) {
        StoryContent.channels
            .filter { it.band == state.band && it.id in state.discoveredChannelIds }
            .map { it.frequency }
    }

    val nearestChannel = remember(state.nearestChannelId) {
        state.nearestChannelId?.let { id -> StoryContent.channels.find { it.id == id } }
    }

    val activeNode = remember(state.activeNodeId) {
        state.activeNodeId?.let { StoryContent.storyNodes[it] }
    }

    val canLock = state.signalStrength >= 0.72f && state.nearestChannelId != null
    var crankAngle by remember { mutableFloatStateOf(0f) }
    val animatedAngle by animateFloatAsState(
        targetValue = crankAngle,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
        label = "crank_rotation"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Active acoustic threat warning banner
        item {
            AnimatedVisibility(visible = state.threatEvent != null) {
                state.threatEvent?.let { threat ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = "Acoustic danger warning",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = threat.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(
                                    text = "%.1fs".format(threat.secondsRemaining),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onError
                                )
                            }
                            Text(
                                text = threat.instruction,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.background)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(threat.dangerLevel)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(MaterialTheme.colorScheme.error)
                                )
                            }
                        }
                    }
                }
            }
        }

        // CRT Oscilloscope Panel
        item {
            OscilloscopePanel(
                band = state.band,
                frequency = state.frequency,
                signalStrength = state.signalStrength,
                isLocked = state.lockedChannelId != null,
                isMuted = state.isMuted,
                isPowered = state.capacitorPercent > 0f,
                discoveredFreqs = discoveredFreqsOnBand
            )
        }

        // Analog Tuning Dial
        item {
            AnalogTuningDial(
                band = state.band,
                frequency = state.frequency,
                onSelectBand = onSelectBand,
                onFrequencyChange = onFrequencyChange,
                onNudge = onNudgeFrequency
            )
        }

        // Dual Action Hardware Deck: Lock Signal + Hand-Crank Dynamo
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLockSignal,
                    modifier = Modifier
                        .weight(1.25f)
                        .height(58.dp)
                        .testTag("lock_signal_button"),
                    shape = RoundedCornerShape(8.dp),
                    enabled = canLock || state.lockedChannelId != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.lockedChannelId != null)
                            MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = if (state.lockedChannelId != null) Icons.Filled.Lock else Icons.Filled.Radio,
                        contentDescription = "Lock radio signal",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            state.lockedChannelId != null -> "SIGNAL LOCKED"
                            canLock -> "LOCK SIGNAL"
                            else -> "SCANNING..."
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Surface(
                    onClick = {
                        crankAngle += 90f
                        onCrankDynamo()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("hand_crank_button"),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (state.capacitorPercent < 25f) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Autorenew,
                            contentDescription = "Spin hand crank dynamo",
                            tint = if (state.capacitorPercent < 25f) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(22.dp)
                                .rotate(animatedAngle)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "HAND CRANK",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "+11% CAP / +NOISE",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Active Transmission Transcript OR Signal Guide Card
        item {
            if (activeNode != null && state.lockedChannelId != null) {
                val fullText = activeNode.lines.joinToString("\n\n")
                val visibleText = fullText.take(state.revealedChars)
                val lockedChannel = StoryContent.channels.find { it.id == state.lockedChannelId }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeNode.speaker,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = activeNode.frequencyLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Special Morse indicator bar when locked on Beacon 04
                        lockedChannel?.morsePattern?.let { morse ->
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "MORSE: $morse",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    lockedChannel.morseDecodedHint?.let {
                                        Text(
                                            text = it,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = visibleText.ifEmpty { "..." },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Interactive branching choices
                        if (activeNode.choices.isNotEmpty() && state.revealedChars >= (fullText.length * 0.45f).toInt()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                activeNode.choices.forEach { choice ->
                                    val lockedByRelay = choice.requiresRelayPower && !state.relayPowered
                                    Surface(
                                        onClick = { onChooseOption(choice) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("choice_${choice.id}"),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (lockedByRelay) MaterialTheme.colorScheme.surfaceContainerLow
                                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        border = BorderStroke(
                                            1.dp,
                                            if (lockedByRelay) MaterialTheme.colorScheme.outline
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = if (lockedByRelay) "🔒 ${choice.label}" else "▸ ${choice.label}",
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                                color = if (lockedByRelay) MaterialTheme.colorScheme.onSurfaceVariant
                                                else MaterialTheme.colorScheme.onSurface
                                            )
                                            val tags = buildList {
                                                if (choice.batteryCost > 0f) add("-%.2f%% BAT".format(choice.batteryCost))
                                                if (choice.capacitorCost > 0f) add("-${choice.capacitorCost.toInt()}% CAP")
                                                if (choice.noiseDelta > 0f) add("+${choice.noiseDelta.toInt()}% NOISE")
                                                if (choice.requiresRelayPower && !state.relayPowered) add("NEEDS 120A RELAY")
                                                if (choice.endsGameWith != null) add("FINAL ACTION")
                                            }
                                            if (tags.isNotEmpty()) {
                                                Text(
                                                    text = tags.joinToString("  ·  "),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (choice.endsGameWith != null) MaterialTheme.colorScheme.error
                                                    else MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Helpful scanner frequencies cheat card while sweeping
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (nearestChannel != null) {
                                "CARRIER DETECTED · ${nearestChannel.callsign}"
                            } else {
                                "KNOWN EMERGENCY FREQUENCIES"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (nearestChannel != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (nearestChannel != null) {
                                "Signal strength ${(state.signalStrength * 100).toInt()}%. Center the dial until >= 72%, then press LOCK SIGNAL."
                            } else {
                                "FM 91.4 Dispatch  ·  FM 98.2 Beacon  ·  FM 104.7 Tape  ·  FM 107.1 Alert\nRestore Relay Substation (Station tab) to unlock SW shortwave."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
