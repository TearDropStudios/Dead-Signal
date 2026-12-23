package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StoryContent
import com.example.model.GameState
import com.example.model.ItemType
import com.example.model.SectorAction
import com.example.model.SectorId

@Composable
fun StationScreen(
    state: GameState,
    onTravel: (SectorId) -> Unit,
    onAction: (SectorAction) -> Unit,
    onUseItem: (ItemType) -> Unit,
    onToggleBreaker: (String) -> Unit,
    onForceOverload: () -> Unit,
    onGateDigit: (String) -> Unit,
    onGateClear: () -> Unit,
    onGateSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sectorImage = when {
        state.isFreeRoam && state.currentSector == SectorId.PLATFORM_B -> R.drawable.img_metro_freeroam
        state.currentSector == SectorId.RELAY_SUBSTATION -> R.drawable.img_metro_substation
        state.currentSector == SectorId.FLOODGATE_07 -> R.drawable.img_metro_hatch
        state.isFreeRoam && state.currentSector == SectorId.TICKET_HALL -> R.drawable.img_metro_freeroam
        else -> R.drawable.img_metro_platform
    }

    val actions = remember(state.currentSector, state.floodgateCode) {
        StoryContent.sectorActionsFor(state.currentSector, state.floodgateCode)
    }
    val description = if (state.isFreeRoam) {
        StoryContent.freeRoamDescriptions[state.currentSector].orEmpty()
    } else {
        StoryContent.sectorDescriptions[state.currentSector].orEmpty()
    }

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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        StationBlueprintMap(
                            currentSector = state.currentSector,
                            visitedSectors = state.visitedSectors,
                            relayPowered = state.relayPowered,
                            onSelectSector = onTravel
                        )
                    }
                    item {
                        SectorArtCard(
                            state = state,
                            sectorImage = sectorImage,
                            description = description
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.inventory.isNotEmpty() || !state.isFreeRoam) {
                        item {
                            SurvivalPackCard(state = state, onUseItem = onUseItem)
                        }
                    }
                    item {
                        SectorActionsCard(
                            state = state,
                            actions = actions,
                            onAction = onAction
                        )
                    }
                    if (state.currentSector == SectorId.RELAY_SUBSTATION) {
                        item {
                            BreakerPuzzleCard(
                                state = state,
                                onToggleBreaker = onToggleBreaker,
                                onForceOverload = onForceOverload
                            )
                        }
                    }
                    if (state.currentSector == SectorId.FLOODGATE_07) {
                        item {
                            FloodgateKeypadCard(
                                state = state,
                                onDigit = onGateDigit,
                                onClear = onGateClear,
                                onSubmit = onGateSubmit
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    StationBlueprintMap(
                        currentSector = state.currentSector,
                        visitedSectors = state.visitedSectors,
                        relayPowered = state.relayPowered,
                        onSelectSector = onTravel
                    )
                }
                item {
                    SectorArtCard(
                        state = state,
                        sectorImage = sectorImage,
                        description = description
                    )
                }
                if (state.inventory.isNotEmpty() || !state.isFreeRoam) {
                    item {
                        SurvivalPackCard(state = state, onUseItem = onUseItem)
                    }
                }
                item {
                    SectorActionsCard(
                        state = state,
                        actions = actions,
                        onAction = onAction
                    )
                }
                if (state.currentSector == SectorId.RELAY_SUBSTATION) {
                    item {
                        BreakerPuzzleCard(
                            state = state,
                            onToggleBreaker = onToggleBreaker,
                            onForceOverload = onForceOverload
                        )
                    }
                }
                if (state.currentSector == SectorId.FLOODGATE_07) {
                    item {
                        FloodgateKeypadCard(
                            state = state,
                            onDigit = onGateDigit,
                            onClear = onGateClear,
                            onSubmit = onGateSubmit
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectorArtCard(
    state: GameState,
    sectorImage: Int,
    description: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                Image(
                    painter = painterResource(id = sectorImage),
                    contentDescription = state.currentSector.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.25f),
                                1.0f to MaterialTheme.colorScheme.surfaceContainer
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (state.isFreeRoam) "${state.currentSector.code} · FREE ROAM"
                        else state.currentSector.code,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.isFreeRoam) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = state.currentSector.title.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SurvivalPackCard(
    state: GameState,
    onUseItem: (ItemType) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Inventory2,
                    contentDescription = "Survival pack",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "SURVIVAL PACK (${state.totalInventoryCount})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (state.inventory.isEmpty()) {
                Text(
                    text = "No supplies carried yet. Search lockers, kiosks, and satchels for Backup Batteries and food.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.inventory.forEach { entry ->
                        val itemIcon = when {
                            entry.type == ItemType.BACKUP_BATTERY -> Icons.Filled.BatteryChargingFull
                            entry.type.isFood -> Icons.Filled.Restaurant
                            else -> Icons.Filled.Bolt
                        }
                        val accent = when {
                            entry.type == ItemType.BACKUP_BATTERY -> MaterialTheme.colorScheme.secondary
                            entry.type.isFood -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.tertiary
                        }
                        Surface(
                            onClick = { onUseItem(entry.type) },
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("use_item_${entry.type.name.lowercase()}"),
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = itemIcon,
                                    contentDescription = entry.type.title,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "${entry.type.title} ×${entry.count}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "USE · ${entry.type.shortEffect}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectorActionsCard(
    state: GameState,
    actions: List<SectorAction>,
    onAction: (SectorAction) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "SECTOR ACTIONS",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            actions.forEach { action ->
                if (state.isFreeRoam && action.endsGameWith != null) return@forEach
                val done = action.id in state.completedActionIds
                val needsTorch = action.requiresTorch && !state.isTorchOn
                val needsPower = action.requiresRelayPower && !state.relayPowered
                Surface(
                    onClick = { onAction(action) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("action_${action.id}"),
                    shape = RoundedCornerShape(8.dp),
                    color = if (done) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        when {
                            done -> MaterialTheme.colorScheme.secondary
                            needsTorch || needsPower -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            when {
                                done -> Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Action completed",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                action.requiresTorch -> Icon(
                                    imageVector = Icons.Filled.FlashlightOn,
                                    contentDescription = "Requires phone torch",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                done && action.grantsItem != null -> "TAKEN"
                                done -> "LOGGED"
                                action.requiresRelayPower && !state.relayPowered -> "NO PWR"
                                !state.isFreeRoam && action.batteryCost > 0f -> "-%.2f%%".format(action.batteryCost)
                                action.grantsItem != null -> "LOOT"
                                else -> "INSPECT"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (done) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StationBlueprintMap(
    currentSector: SectorId,
    visitedSectors: Set<SectorId>,
    relayPowered: Boolean,
    onSelectSector: (SectorId) -> Unit
) {
    val lineColor = MaterialTheme.colorScheme.outlineVariant
    val activeLineColor = MaterialTheme.colorScheme.secondary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STATION 04 BLUEPRINT · TAP TO MOVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (relayPowered) "POWER: 120A" else "POWER: OFF",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (relayPowered) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(6.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest, RoundedCornerShape(6.dp))
            ) {
                val widthDp = maxWidth
                val heightDp = maxHeight

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val connections = listOf(
                        SectorId.PLATFORM_B to SectorId.TICKET_HALL,
                        SectorId.PLATFORM_B to SectorId.SERVICE_SHAFT,
                        SectorId.SERVICE_SHAFT to SectorId.FLOODGATE_07,
                        SectorId.TICKET_HALL to SectorId.RELAY_SUBSTATION,
                        SectorId.TICKET_HALL to SectorId.FLOODGATE_07
                    )
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    connections.forEach { (a, b) ->
                        val p1 = Offset(a.mapX * size.width, a.mapY * size.height)
                        val p2 = Offset(b.mapX * size.width, b.mapY * size.height)
                        val lit = relayPowered && (a == SectorId.RELAY_SUBSTATION || b == SectorId.RELAY_SUBSTATION)
                        drawLine(
                            color = if (lit) activeLineColor else lineColor,
                            start = p1,
                            end = p2,
                            strokeWidth = if (lit) 3.5f else 2.2f,
                            pathEffect = if (lit) null else dash
                        )
                    }
                }

                SectorId.entries.forEach { sector ->
                    val isCurrent = sector == currentSector
                    val visited = sector in visitedSectors
                    val nodeX = (widthDp * sector.mapX - 36.dp).coerceIn(0.dp, (widthDp - 72.dp).coerceAtLeast(0.dp))
                    val nodeY = (heightDp * sector.mapY - 24.dp).coerceIn(0.dp, (heightDp - 48.dp).coerceAtLeast(0.dp))

                    Column(
                        modifier = Modifier
                            .offset(x = nodeX, y = nodeY)
                            .width(72.dp)
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectSector(sector) }
                            .testTag("map_node_${sector.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 16.dp else 12.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isCurrent -> MaterialTheme.colorScheme.primary
                                        sector == SectorId.FLOODGATE_07 && relayPowered -> MaterialTheme.colorScheme.secondary
                                        visited -> MaterialTheme.colorScheme.onSurfaceVariant
                                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                    }
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (isCurrent) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = sector.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakerPuzzleCard(
    state: GameState,
    onToggleBreaker: (String) -> Unit,
    onForceOverload: () -> Unit
) {
    val amps = state.totalBreakerAmps
    val ampColor = when {
        state.relayPowered -> MaterialTheme.colorScheme.secondary
        amps > 120 -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, ampColor.copy(alpha = 0.7f))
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = "Breaker amp meter",
                        tint = ampColor
                    )
                    Text(
                        text = "REPEATER BREAKER BUS",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "$amps / 120A",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ampColor
                )
            }

            Text(
                text = if (state.relayPowered) {
                    "NOMINAL 120A LOCKED. Floodgate 07 armed & SW 5.65 MHz active."
                } else {
                    "Engage switches to reach EXACTLY 120A with AUX LIGHTS OFF."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.breakers.chunked(2).forEach { pair ->
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { sw ->
                            Surface(
                                onClick = { onToggleBreaker(sw.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .testTag("breaker_${sw.id}"),
                                shape = RoundedCornerShape(8.dp),
                                color = if (sw.isOn) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    1.5.dp,
                                    if (sw.isOn) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sw.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${sw.amps}A",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (sw.isOn) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = if (sw.isOn) "ON" else "OFF",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (sw.isOn) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!state.isFreeRoam && amps > 120) {
                Button(
                    onClick = onForceOverload,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("breaker_force_overload"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Overload warning",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("FORCE BUS RESET (${amps}A)", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun FloodgateKeypadCard(
    state: GameState,
    onDigit: (String) -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (state.relayPowered) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "FLOODGATE 07 OVERRIDE KEYPAD",
                style = MaterialTheme.typography.titleMedium,
                color = if (state.relayPowered) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(4) { idx ->
                    val char = state.gateCodeInput.getOrNull(idx)?.toString() ?: "_"
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                            .border(
                                1.5.dp,
                                if (idx < state.gateCodeInput.length) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (!state.isFreeRoam) {
                Text(
                    text = "ATTEMPTS REMAINING: ${state.gateAttemptsRemaining}/3",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            state.gateErrorText?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("CLR", "0", "OPEN")
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { key ->
                            when (key) {
                                "CLR" -> Surface(
                                    onClick = onClear,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("keypad_clear"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "Delete digit",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                "OPEN" -> Button(
                                    onClick = onSubmit,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("keypad_submit"),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LockOpen,
                                        contentDescription = "Unlock floodgate",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("OPEN", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                }
                                else -> Surface(
                                    onClick = { onDigit(key) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("keypad_$key"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
