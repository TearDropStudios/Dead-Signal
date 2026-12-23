package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StoryContent
import com.example.model.EndingType
import com.example.model.GameState
import com.example.model.ItemType

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogScreen(
    state: GameState,
    onQuickTune: (String) -> Unit,
    onUseItem: (ItemType) -> Unit,
    onToggleAudio: () -> Unit,
    onToggleHaptics: () -> Unit,
    onRestartGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allClues = remember(state.floodgateCode) {
        StoryContent.cluesFor(state.floodgateCode)
    }
    val allChannels = remember(state.floodgateCode, state.isFreeRoam) {
        StoryContent.channelsFor(state.floodgateCode, state.isFreeRoam)
    }
    val unlockedClues = allClues.values.filter { it.id in state.unlockedClueIds }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTwoPane = maxWidth >= 680.dp

        if (isTwoPane) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.inventory.isNotEmpty()) {
                        item { SurvivalPackCard(state = state, onUseItem = onUseItem) }
                    }
                    item { FieldNotesCard(unlockedClues, allClues.size) }
                    item { FrequenciesCard(state, allChannels, onQuickTune) }
                    item { MorseDecoderCard() }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { EndingsArchiveCard(state) }
                    item { PreferencesCard(state, onToggleAudio, onToggleHaptics, onRestartGame) }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.inventory.isNotEmpty()) {
                    item { SurvivalPackCard(state = state, onUseItem = onUseItem) }
                }
                item { FieldNotesCard(unlockedClues, allClues.size) }
                item { FrequenciesCard(state, allChannels, onQuickTune) }
                item { MorseDecoderCard() }
                item { EndingsArchiveCard(state) }
                item { PreferencesCard(state, onToggleAudio, onToggleHaptics, onRestartGame) }
            }
        }
    }
}

@Composable
private fun FieldNotesCard(
    unlockedClues: List<com.example.model.ClueItem>,
    totalClues: Int
) {
    SectionCard(title = "FIELD NOTES & CODES (${unlockedClues.size}/$totalClues)") {
        if (unlockedClues.isEmpty()) {
            Text(
                text = "No clues saved yet. Lock onto FM transmissions or flash your Phone Torch inside Station sectors.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                unlockedClues.forEach { clue ->
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = clue.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = clue.codeTag,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = clue.detail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "SOURCE: ${clue.source}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FrequenciesCard(
    state: GameState,
    channels: List<com.example.model.RadioChannel>,
    onQuickTune: (String) -> Unit
) {
    SectionCard(title = "FREQUENCIES (${state.discoveredChannelIds.size}/${channels.size})") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            channels.forEach { ch ->
                val unlocked = ch.id in state.discoveredChannelIds
                val canJump = state.isFreeRoam || unlocked || (!ch.isSecret && (!ch.requiresRelayPower || state.relayPowered))
                Surface(
                    onClick = { if (canJump) onQuickTune(ch.id) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("quick_tune_${ch.id}"),
                    shape = RoundedCornerShape(8.dp),
                    color = if (unlocked) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.background,
                    border = BorderStroke(
                        1.dp,
                        if (unlocked) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (canJump) Icons.Filled.Radio else Icons.Filled.Lock,
                            contentDescription = ch.label,
                            tint = if (unlocked) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (ch.isSecret && !unlocked && !state.isFreeRoam) "SW ???"
                            else "${ch.band.label} ${ch.frequency}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (unlocked) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MorseDecoderCard() {
    SectionCard(title = "MORSE DIGIT DECODER") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StoryContent.morseReference.forEach { (digit, pattern) ->
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = digit,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = pattern,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EndingsArchiveCard(state: GameState) {
    val total = EndingType.entries.size
    SectionCard(title = "ENDINGS ARCHIVE (${state.unlockedEndings.size}/$total)") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            EndingType.entries.forEach { ending ->
                val found = ending in state.unlockedEndings
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (found) "${ending.code} · ${ending.title}" else "${ending.code} · [LOCKED]",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (found) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (found) ending.subtitle else "Undiscovered outcome",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (found) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Ending unlocked",
                            tint = if (ending.isVictory) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferencesCard(
    state: GameState,
    onToggleAudio: () -> Unit,
    onToggleHaptics: () -> Unit,
    onRestartGame: () -> Unit
) {
    SectionCard(title = "HARDWARE PREFERENCES") {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Synthesized Radio Audio",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = state.audioEnabled,
                    onCheckedChange = { onToggleAudio() },
                    modifier = Modifier.testTag("toggle_audio_switch")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Dial Detent Haptics",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = state.hapticsEnabled,
                    onCheckedChange = { onToggleHaptics() },
                    modifier = Modifier.testTag("toggle_haptics_switch")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = onRestartGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("restart_game_button"),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
            ) {
                Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = "Restart game",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.isFreeRoam) "START NEW CAMPAIGN" else "RESTART FROM 3.00%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}
