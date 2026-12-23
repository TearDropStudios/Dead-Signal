package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppScreen
import com.example.model.GameTab
import com.example.ui.components.HardwareHud
import com.example.ui.screens.EndingScreen
import com.example.ui.screens.LogScreen
import com.example.ui.screens.RadioScreen
import com.example.ui.screens.StationScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.DeadSignalTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeadSignalTheme {
                DeadSignalApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onPause()
    }
}

@Composable
fun DeadSignalApp(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = state.screen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            AppScreen.TITLE -> {
                TitleScreen(
                    unlockedEndingsCount = state.unlockedEndings.size,
                    bestBatteryLeft = state.bestBatteryLeft,
                    freeRoamUnlocked = state.freeRoamUnlocked,
                    onStartGame = viewModel::startNewGame,
                    onStartFreeRoam = viewModel::startFreeRoam
                )
            }

            AppScreen.ENDING -> {
                BackHandler { viewModel.returnToTitle() }
                state.activeEnding?.let { ending ->
                    EndingScreen(
                        ending = ending,
                        state = state,
                        onPlayAgain = viewModel::startNewGame,
                        onBackToTitle = viewModel::returnToTitle
                    )
                }
            }

            AppScreen.PLAYING -> {
                BackHandler {
                    if (state.activeTab != GameTab.RADIO) {
                        viewModel.selectTab(GameTab.RADIO)
                    } else {
                        viewModel.returnToTitle()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    // Subtle warm torch cone when Phone Torch is active
                    if (state.isTorchOn) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val useRail = maxWidth >= 700.dp

                        if (useRail) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                            ) {
                                DeadSignalNavigationRail(
                                    activeTab = state.activeTab,
                                    clueCount = state.unlockedClueIds.size,
                                    onSelectTab = viewModel::selectTab
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .widthIn(max = 1120.dp)
                                        .align(Alignment.Top)
                                ) {
                                    HardwareHud(
                                        state = state,
                                        onToggleMute = viewModel::toggleMute,
                                        onToggleTorch = viewModel::toggleTorch,
                                        onToggleUltraSave = viewModel::toggleUltraSave
                                    )
                                    EventBannerStrip(
                                        message = state.lastEventBanner,
                                        onDismiss = viewModel::dismissBanner
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        ActiveGameTabContent(state = state, viewModel = viewModel)
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                            ) {
                                HardwareHud(
                                    state = state,
                                    onToggleMute = viewModel::toggleMute,
                                    onToggleTorch = viewModel::toggleTorch,
                                    onToggleUltraSave = viewModel::toggleUltraSave
                                )
                                EventBannerStrip(
                                    message = state.lastEventBanner,
                                    onDismiss = viewModel::dismissBanner
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    ActiveGameTabContent(state = state, viewModel = viewModel)
                                }
                                DeadSignalBottomBar(
                                    activeTab = state.activeTab,
                                    clueCount = state.unlockedClueIds.size,
                                    onSelectTab = viewModel::selectTab
                                )
                            }
                        }
                    }

                    // Ultra Battery Saver subtle hardware dimming overlay
                    if (state.isUltraSave) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.24f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveGameTabContent(
    state: com.example.model.GameState,
    viewModel: GameViewModel
) {
    AnimatedContent(
        targetState = state.activeTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "tab_content"
    ) { tab ->
        when (tab) {
            GameTab.RADIO -> RadioScreen(
                state = state,
                onSelectBand = viewModel::setBand,
                onFrequencyChange = viewModel::setFrequency,
                onNudgeFrequency = viewModel::nudgeFrequency,
                onLockSignal = viewModel::lockCurrentSignal,
                onCrankDynamo = viewModel::crankDynamo,
                onChooseOption = viewModel::chooseOption
            )

            GameTab.STATION -> StationScreen(
                state = state,
                onTravel = viewModel::travelToSector,
                onAction = viewModel::performSectorAction,
                onUseItem = viewModel::useItem,
                onToggleBreaker = viewModel::toggleBreaker,
                onForceOverload = viewModel::forceBreakerOverload,
                onGateDigit = viewModel::appendGateDigit,
                onGateClear = viewModel::clearGateDigit,
                onGateSubmit = viewModel::submitGateCode
            )

            GameTab.LOG -> LogScreen(
                state = state,
                onQuickTune = viewModel::quickTuneToChannel,
                onUseItem = viewModel::useItem,
                onToggleAudio = viewModel::toggleAudioEnabled,
                onToggleHaptics = viewModel::toggleHapticsEnabled,
                onRestartGame = viewModel::startNewGame
            )
        }
    }
}

@Composable
private fun EventBannerStrip(
    message: String?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 }
    ) {
        message?.let { text ->
            Surface(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeadSignalBottomBar(
    activeTab: GameTab,
    clueCount: Int,
    onSelectTab: (GameTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        windowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.navigationBarsPadding()
    ) {
        GameTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val (label, icon) = when (tab) {
                GameTab.RADIO -> "RADIO" to if (selected) Icons.Filled.Radio else Icons.Outlined.Radio
                GameTab.STATION -> "STATION" to if (selected) Icons.Filled.Map else Icons.Outlined.Map
                GameTab.LOG -> (if (clueCount > 0) "LOG ($clueCount)" else "LOG") to
                    if (selected) Icons.Filled.Description else Icons.Outlined.Description
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = {
                    Icon(imageVector = icon, contentDescription = label)
                },
                label = {
                    Text(text = label, style = MaterialTheme.typography.labelSmall)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun DeadSignalNavigationRail(
    activeTab: GameTab,
    clueCount: Int,
    onSelectTab: (GameTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        GameTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val (label, icon) = when (tab) {
                GameTab.RADIO -> "RADIO" to if (selected) Icons.Filled.Radio else Icons.Outlined.Radio
                GameTab.STATION -> "STATION" to if (selected) Icons.Filled.Map else Icons.Outlined.Map
                GameTab.LOG -> (if (clueCount > 0) "LOG ($clueCount)" else "LOG") to
                    if (selected) Icons.Filled.Description else Icons.Outlined.Description
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                icon = {
                    Icon(imageVector = icon, contentDescription = label)
                },
                label = {
                    Text(text = label, style = MaterialTheme.typography.labelSmall)
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
