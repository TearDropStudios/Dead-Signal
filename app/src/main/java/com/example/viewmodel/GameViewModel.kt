package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RadioAudioEngine
import com.example.data.GamePreferences
import com.example.data.StoryContent
import com.example.model.AppScreen
import com.example.model.EndingType
import com.example.model.GameState
import com.example.model.GameTab
import com.example.model.RadioBand
import com.example.model.RadioChannel
import com.example.model.SectorAction
import com.example.model.SectorId
import com.example.model.StoryChoice
import com.example.model.ThreatEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = GamePreferences(application)
    private val audioEngine = RadioAudioEngine()

    private val _uiState = MutableStateFlow(GameState())
    val uiState: StateFlow<GameState> = _uiState.asStateFlow()

    private var lastDetentStep = -1
    private var bannerJob: Job? = null
    private var elapsedTicks = 0

    init {
        viewModelScope.launch {
            preferences.metaFlow.collect { meta ->
                _uiState.update { state ->
                    state.copy(
                        unlockedEndings = meta.unlockedEndings,
                        bestBatteryLeft = meta.bestBatteryLeft,
                        audioEnabled = meta.audioEnabled,
                        hapticsEnabled = meta.hapticsEnabled
                    )
                }
            }
        }
        startSimulationLoop()
    }

    fun onResume() {
        audioEngine.start()
        syncAudio(_uiState.value)
    }

    fun onPause() {
        audioEngine.stop()
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }

    private fun startSimulationLoop() {
        viewModelScope.launch {
            while (true) {
                delay(100L)
                val current = _uiState.value
                if (current.screen != AppScreen.PLAYING) {
                    syncAudio(current.copy(isMuted = true))
                    continue
                }

                elapsedTicks++
                val isMinuteTick = elapsedTicks % 240 == 0

                // Battery drain tailored for tense, readable pacing (~2-3 min per 1% normal, much slower in Ultra Save)
                var batDrain = if (current.isUltraSave) 0.00055f else 0.00145f
                if (current.isTorchOn) batDrain += 0.0095f
                if (current.lockedChannelId != null && !current.isMuted) batDrain += 0.0005f

                val newBat = (current.batteryPercent - batDrain).coerceAtLeast(0f)

                // Capacitor drain when radio is unmuted
                var capDrain = 0f
                if (!current.isMuted) {
                    capDrain = if (current.lockedChannelId != null) 0.14f else 0.07f
                }
                val newCap = (current.capacitorPercent - capDrain).coerceAtLeast(0f)

                // Acoustic noise decay
                val targetFloor = when {
                    current.isMuted -> 4f
                    current.signalStrength > 0.7f -> 14f
                    else -> 22f
                }
                val newNoise = when {
                    current.acousticNoise > targetFloor -> (current.acousticNoise - 0.85f).coerceAtLeast(targetFloor)
                    else -> (current.acousticNoise + 0.15f).coerceAtMost(targetFloor)
                }

                // Typewriter progress for active story node
                val activeNode = current.activeNodeId?.let { StoryContent.storyNodes[it] }
                val totalChars = activeNode?.lines?.sumOf { it.length + 1 } ?: 0
                val nextRevealed = if (activeNode != null && current.revealedChars < totalChars && newCap > 0f) {
                    (current.revealedChars + 2).coerceAtMost(totalChars)
                } else {
                    current.revealedChars
                }

                // Threat event update
                var nextThreat = current.threatEvent
                var triggerCaught = false
                if (nextThreat != null) {
                    val rem = (nextThreat.secondsRemaining - 0.1f).coerceAtLeast(0f)
                    val tooLoud = !current.isMuted && (current.isCranking || newNoise > 46f)
                    val dangerDelta = if (tooLoud) 0.075f else -0.025f
                    val newDanger = (nextThreat.dangerLevel + dangerDelta).coerceIn(0f, 1f)
                    if (newDanger >= 1f) {
                        triggerCaught = true
                    } else if (rem <= 0f) {
                        nextThreat = null
                        showBanner("Sweep passed. Tunnel is quiet again.")
                    } else {
                        nextThreat = nextThreat.copy(
                            secondsRemaining = rem,
                            dangerLevel = newDanger
                        )
                    }
                }

                // If capacitor hits zero, unlock signal softly until hand-cranked
                val nextLocked = if (newCap <= 0f) null else current.lockedChannelId

                val updated = current.copy(
                    batteryPercent = newBat,
                    capacitorPercent = newCap,
                    acousticNoise = newNoise,
                    minutesElapsed = current.minutesElapsed + if (isMinuteTick) 1 else 0,
                    revealedChars = nextRevealed,
                    lockedChannelId = nextLocked,
                    threatEvent = nextThreat,
                    isCranking = false
                )
                _uiState.value = updated
                syncAudio(updated)

                if (newBat <= 0f) {
                    triggerEnding(EndingType.DEAD_BATTERY, 0f)
                } else if (triggerCaught) {
                    triggerEnding(EndingType.ECHO_CAUGHT, newBat)
                }
            }
        }
    }

    private fun syncAudio(state: GameState) {
        val channel = state.nearestChannelId?.let { id -> StoryContent.channels.find { it.id == id } }
        audioEngine.updateState(
            enabled = state.audioEnabled && state.screen == AppScreen.PLAYING,
            muted = state.isMuted || state.capacitorPercent <= 0f,
            signalStrength = state.signalStrength,
            isMorseBeacon = channel?.morsePattern != null,
            isThreatActive = state.threatEvent != null
        )
    }

    fun startNewGame() {
        elapsedTicks = 0
        audioEngine.triggerClick()
        vibrateLight()
        _uiState.update { prev ->
            val fresh = GameState(
                screen = AppScreen.PLAYING,
                activeTab = GameTab.RADIO,
                unlockedEndings = prev.unlockedEndings,
                bestBatteryLeft = prev.bestBatteryLeft,
                audioEnabled = prev.audioEnabled,
                hapticsEnabled = prev.hapticsEnabled,
                frequency = 89.2f,
                band = RadioBand.FM
            )
            recomputeSignal(fresh)
        }
        showBanner("Tune FM band toward 91.4 MHz for live dispatch.")
    }

    fun returnToTitle() {
        audioEngine.triggerClick()
        _uiState.update { it.copy(screen = AppScreen.TITLE, threatEvent = null, isTorchOn = false) }
    }

    fun selectTab(tab: GameTab) {
        audioEngine.triggerClick()
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun setBand(band: RadioBand) {
        if (_uiState.value.band == band) return
        audioEngine.triggerClick()
        vibrateLight()
        _uiState.update { state ->
            val defaultFreq = if (band == RadioBand.FM) 91.4f else 5.40f
            recomputeSignal(
                state.copy(
                    band = band,
                    frequency = defaultFreq,
                    lockedChannelId = null,
                    activeNodeId = null
                )
            )
        }
    }

    fun setFrequency(rawFreq: Float) {
        _uiState.update { state ->
            val b = state.band
            val clamped = rawFreq.coerceIn(b.minFreq, b.maxFreq)
            val snapped = ((clamped / b.step).roundToInt() * b.step)
            val stepIdx = (snapped / b.step).roundToInt()
            if (stepIdx != lastDetentStep) {
                lastDetentStep = stepIdx
                vibrateDetent()
            }
            val next = state.copy(frequency = snapped)
            val recomputed = recomputeSignal(next)
            // Drop lock if drifted too far
            if (recomputed.lockedChannelId != null && recomputed.nearestChannelId != recomputed.lockedChannelId) {
                recomputed.copy(lockedChannelId = null, activeNodeId = null)
            } else {
                recomputed
            }
        }
    }

    fun nudgeFrequency(delta: Float) {
        setFrequency(_uiState.value.frequency + delta)
    }

    fun quickTuneToChannel(channelId: String) {
        val ch = StoryContent.channels.find { it.id == channelId } ?: return
        audioEngine.triggerClick()
        vibrateLight()
        _uiState.update { state ->
            recomputeSignal(
                state.copy(
                    activeTab = GameTab.RADIO,
                    band = ch.band,
                    frequency = ch.frequency,
                    lockedChannelId = null,
                    activeNodeId = null
                )
            )
        }
    }

    private fun recomputeSignal(state: GameState): GameState {
        val bandChannels = StoryContent.channels.filter { ch ->
            ch.band == state.band && (!ch.requiresRelayPower || state.relayPowered)
        }
        val window = if (state.band == RadioBand.FM) 0.9f else 0.35f
        var bestStrength = 0f
        var bestChannel: RadioChannel? = null

        for (ch in bandChannels) {
            val dist = abs(state.frequency - ch.frequency)
            if (dist <= window) {
                val strength = (1f - (dist / window)).coerceIn(0f, 1f)
                if (strength > bestStrength) {
                    bestStrength = strength
                    bestChannel = ch
                }
            }
        }

        // Subtle ambient floor so oscilloscope stays alive
        val ambient = 0.08f
        val effectiveStrength = if (bestChannel != null) bestStrength else ambient
        return state.copy(
            signalStrength = effectiveStrength,
            nearestChannelId = bestChannel?.id
        )
    }

    fun lockCurrentSignal() {
        val state = _uiState.value
        val chId = state.nearestChannelId ?: return
        if (state.signalStrength < 0.72f) {
            showBanner("Signal too weak — fine tune the dial closer.")
            return
        }
        if (state.capacitorPercent < 4f) {
            showBanner("Capacitor empty — spin the HAND CRANK.")
            return
        }
        val channel = StoryContent.channels.find { it.id == chId } ?: return
        val node = StoryContent.storyNodes[channel.initialNodeId] ?: return
        audioEngine.triggerClick()
        vibrateMedium()

        _uiState.update { prev ->
            val newClues = prev.unlockedClueIds + listOfNotNull(node.unlocksClueId)
            val newDiscovered = prev.discoveredChannelIds + chId
            prev.copy(
                frequency = channel.frequency,
                signalStrength = 1f,
                lockedChannelId = chId,
                activeNodeId = node.id,
                revealedChars = 0,
                discoveredChannelIds = newDiscovered,
                unlockedClueIds = newClues,
                isMuted = false
            )
        }
    }

    fun chooseOption(choice: StoryChoice) {
        val state = _uiState.value
        if (choice.requiresRelayPower && !state.relayPowered) {
            showBanner("Repeater offline — balance breakers in Station tab.")
            return
        }
        if (choice.capacitorCost > 0f && state.capacitorPercent < choice.capacitorCost) {
            showBanner("Not enough radio charge — crank dynamo first.")
            return
        }
        if (choice.batteryCost > 0f && state.batteryPercent < choice.batteryCost) {
            showBanner("Phone battery too low for this action.")
            return
        }

        audioEngine.triggerClick()
        vibrateMedium()

        val nextBat = (state.batteryPercent - choice.batteryCost).coerceAtLeast(0f)
        val nextCap = (state.capacitorPercent - choice.capacitorCost).coerceAtLeast(0f)
        val nextNoise = (state.acousticNoise + choice.noiseDelta).coerceIn(0f, 100f)

        choice.endsGameWith?.let { ending ->
            triggerEnding(ending, nextBat)
            return
        }

        val nextNode = choice.nextNodeId?.let { StoryContent.storyNodes[it] }
        val newClues = state.unlockedClueIds +
            listOfNotNull(choice.unlocksClueId, nextNode?.unlocksClueId)

        val newThreat = if (choice.triggersThreatSeconds > 0) {
            ThreatEvent(
                label = "ACOUSTIC SWEEP",
                instruction = "FLIP MUTE & STOP CRANKING",
                secondsRemaining = choice.triggersThreatSeconds.toFloat(),
                totalSeconds = choice.triggersThreatSeconds.toFloat(),
                dangerLevel = 0.28f
            )
        } else {
            state.threatEvent
        }

        _uiState.update { prev ->
            prev.copy(
                batteryPercent = nextBat,
                capacitorPercent = nextCap,
                acousticNoise = nextNoise,
                activeNodeId = choice.nextNodeId ?: prev.activeNodeId,
                revealedChars = if (choice.nextNodeId != null) 0 else prev.revealedChars,
                unlockedClueIds = newClues,
                currentSector = choice.travelToSector ?: prev.currentSector,
                visitedSectors = prev.visitedSectors + listOfNotNull(choice.travelToSector),
                activeTab = if (choice.travelToSector != null) GameTab.STATION else prev.activeTab,
                threatEvent = newThreat
            )
        }

        choice.statusNote?.let { showBanner(it) }
    }

    fun crankDynamo() {
        val state = _uiState.value
        if (state.screen != AppScreen.PLAYING) return
        audioEngine.triggerCrank()
        vibrateMedium()

        val newCap = (state.capacitorPercent + 11f).coerceAtMost(100f)
        val newNoise = (state.acousticNoise + 10f).coerceAtMost(100f)

        var newThreat = state.threatEvent
        if (newThreat == null && newNoise >= 82f) {
            newThreat = ThreatEvent(
                label = "HOSTILE ECHO DETECTED",
                instruction = "STOP CRANKING & MUTE NOW",
                secondsRemaining = 8f,
                totalSeconds = 8f,
                dangerLevel = 0.35f
            )
            showBanner("Crank echoed down the tunnel — GO SILENT!")
        }

        _uiState.update { prev ->
            prev.copy(
                capacitorPercent = newCap,
                acousticNoise = newNoise,
                isCranking = true,
                threatEvent = newThreat
            )
        }
    }

    fun toggleMute() {
        audioEngine.triggerClick()
        vibrateLight()
        _uiState.update { it.copy(isMuted = !it.isMuted) }
    }

    fun toggleTorch() {
        audioEngine.triggerClick()
        vibrateLight()
        _uiState.update { state ->
            val next = !state.isTorchOn
            if (next && state.batteryPercent < 0.08f) {
                showBanner("Battery critical — torch locked.")
                state
            } else {
                state.copy(isTorchOn = next)
            }
        }
    }

    fun toggleUltraSave() {
        audioEngine.triggerClick()
        vibrateLight()
        _uiState.update { state ->
            val next = !state.isUltraSave
            showBanner(if (next) "Ultra Save engaged — drain reduced." else "Normal display power.")
            state.copy(isUltraSave = next)
        }
    }

    fun travelToSector(sector: SectorId) {
        if (_uiState.value.currentSector == sector) return
        audioEngine.triggerClick()
        vibrateLight()
        _uiState.update { state ->
            state.copy(
                currentSector = sector,
                visitedSectors = state.visitedSectors + sector,
                minutesElapsed = state.minutesElapsed + 1,
                acousticNoise = (state.acousticNoise + 5f).coerceAtMost(100f),
                gateErrorText = null
            )
        }
    }

    fun performSectorAction(action: SectorAction) {
        val state = _uiState.value
        if (action.requiresTorch && !state.isTorchOn) {
            showBanner("Too dark — toggle PHONE TORCH in the top bar first.")
            return
        }
        if (action.batteryCost > 0f && state.batteryPercent < action.batteryCost) {
            showBanner("Insufficient phone battery.")
            return
        }

        audioEngine.triggerClick()
        vibrateMedium()

        val newThreat = if (action.triggersThreatSeconds > 0) {
            ThreatEvent(
                label = "OVERHEAD MOVEMENT",
                instruction = "FLIP MUTE & STAY STILL",
                secondsRemaining = action.triggersThreatSeconds.toFloat(),
                totalSeconds = action.triggersThreatSeconds.toFloat(),
                dangerLevel = 0.30f
            )
        } else {
            state.threatEvent
        }

        _uiState.update { prev ->
            prev.copy(
                batteryPercent = (prev.batteryPercent - action.batteryCost).coerceAtLeast(0f),
                acousticNoise = (prev.acousticNoise + action.noiseDelta).coerceIn(0f, 100f),
                unlockedClueIds = prev.unlockedClueIds + listOfNotNull(action.unlocksClueId),
                completedActionIds = prev.completedActionIds + action.id,
                threatEvent = newThreat
            )
        }
        showBanner(action.resultMessage)
    }

    fun toggleBreaker(breakerId: String) {
        audioEngine.triggerClick()
        vibrateMedium()
        _uiState.update { state ->
            val updatedBreakers = state.breakers.map { sw ->
                if (sw.id == breakerId) sw.copy(isOn = !sw.isOn) else sw
            }
            val amps = updatedBreakers.filter { it.isOn }.sumOf { it.amps }
            val auxLightsOff = updatedBreakers.find { it.id == "lights" }?.isOn == false
            val powered = amps == 120 && auxLightsOff
            val justPowered = powered && !state.relayPowered
            if (justPowered) {
                showBanner("REPEATER BUS 120A ONLINE! Floodgate 07 armed + SW 5.65 unlocked.")
            } else if (amps > 120) {
                showBanner("OVERLOAD ($amps A) — keep exact load at 120A.")
            }
            recomputeSignal(
                state.copy(
                    breakers = updatedBreakers,
                    relayPowered = powered,
                    acousticNoise = (state.acousticNoise + if (justPowered) 12f else 3f).coerceAtMost(100f)
                )
            )
        }
    }

    fun appendGateDigit(digit: String) {
        audioEngine.triggerClick()
        vibrateDetent()
        _uiState.update { state ->
            if (state.gateCodeInput.length >= 4) state
            else state.copy(gateCodeInput = state.gateCodeInput + digit, gateErrorText = null)
        }
    }

    fun clearGateDigit() {
        audioEngine.triggerClick()
        _uiState.update { state ->
            state.copy(
                gateCodeInput = state.gateCodeInput.dropLast(1),
                gateErrorText = null
            )
        }
    }

    fun submitGateCode() {
        val state = _uiState.value
        if (!state.relayPowered) {
            _uiState.update {
                it.copy(gateErrorText = "NO HYDRAULIC POWER — BALANCE RELAY SUBSTATION TO 120A")
            }
            return
        }
        if (state.gateCodeInput == "4729") {
            audioEngine.triggerClick()
            vibrateMedium()
            triggerEnding(EndingType.SURFACE_DAWN, state.batteryPercent)
        } else {
            audioEngine.triggerClick()
            vibrateMedium()
            _uiState.update {
                it.copy(
                    gateCodeInput = "",
                    gateErrorText = "DENIED — TRY: WALL ETCHING (47) + MORSE BEACON (29)",
                    acousticNoise = (it.acousticNoise + 12f).coerceAtMost(100f)
                )
            }
        }
    }

    fun toggleAudioEnabled() {
        val next = !_uiState.value.audioEnabled
        _uiState.update { it.copy(audioEnabled = next) }
        viewModelScope.launch { preferences.setAudioEnabled(next) }
    }

    fun toggleHapticsEnabled() {
        val next = !_uiState.value.hapticsEnabled
        _uiState.update { it.copy(hapticsEnabled = next) }
        viewModelScope.launch { preferences.setHapticsEnabled(next) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(lastEventBanner = null) }
    }

    private fun triggerEnding(ending: EndingType, batteryLeft: Float) {
        _uiState.update { state ->
            state.copy(
                screen = AppScreen.ENDING,
                activeEnding = ending,
                batteryPercent = batteryLeft,
                threatEvent = null,
                isTorchOn = false,
                unlockedEndings = state.unlockedEndings + ending,
                bestBatteryLeft = if (ending.isVictory && batteryLeft > state.bestBatteryLeft) {
                    batteryLeft
                } else {
                    state.bestBatteryLeft
                }
            )
        }
        viewModelScope.launch {
            preferences.recordEnding(ending, batteryLeft)
        }
    }

    private fun showBanner(message: String) {
        bannerJob?.cancel()
        _uiState.update { it.copy(lastEventBanner = message) }
        bannerJob = viewModelScope.launch {
            delay(4200L)
            _uiState.update { state ->
                if (state.lastEventBanner == message) state.copy(lastEventBanner = null) else state
            }
        }
    }

    private fun vibrateDetent() = vibrate(12L, 60)
    private fun vibrateLight() = vibrate(22L, 90)
    private fun vibrateMedium() = vibrate(38L, 150)

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (!_uiState.value.hapticsEnabled) return
        val ctx = getApplication<Application>()
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                mgr.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }
}
