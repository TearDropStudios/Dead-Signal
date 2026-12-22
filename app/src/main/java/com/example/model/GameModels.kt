package com.example.model

enum class AppScreen {
    TITLE,
    PLAYING,
    ENDING
}

enum class GameTab {
    RADIO,
    STATION,
    LOG
}

enum class RadioBand(
    val label: String,
    val unit: String,
    val minFreq: Float,
    val maxFreq: Float,
    val step: Float
) {
    FM("FM", "MHz", 88.0f, 108.0f, 0.1f),
    SW("SW", "MHz", 4.50f, 9.50f, 0.05f)
}

enum class SectorId(
    val title: String,
    val code: String,
    val shortLabel: String,
    val mapX: Float,
    val mapY: Float
) {
    PLATFORM_B("Platform B", "SEC-B", "PLAT B", 0.22f, 0.72f),
    TICKET_HALL("Ticket Hall", "SEC-A", "CONC.", 0.50f, 0.56f),
    SERVICE_SHAFT("Service Shaft", "SEC-V", "VENT", 0.26f, 0.36f),
    RELAY_SUBSTATION("Relay Substation", "SEC-R", "RELAY", 0.78f, 0.64f),
    FLOODGATE_07("Floodgate 07", "EXIT-07", "GATE 07", 0.72f, 0.24f)
}

enum class EndingType(
    val title: String,
    val code: String,
    val subtitle: String,
    val summary: String,
    val isVictory: Boolean
) {
    SURFACE_DAWN(
        title = "SURFACE DAWN",
        code = "END-01",
        subtitle = "Floodgate 07 Breached",
        summary = "Steel hydraulics groaned upward against the rain. Kate's flare lit the concrete stairwell as fresh night air poured down into Meridian Central. Your phone died on the last step—right as the sirens found you.",
        isVictory = true
    ),
    GHOST_FREQUENCY(
        title = "GHOST FREQUENCY",
        code = "END-02",
        subtitle = "Quarantine Seal Confirmed",
        summary = "You traced SW 7.42 MHz and held the deep relay open long enough to lock down the city's lower grid. Someone on the surface finally knows the tunnel wasn't abandoned by accident. The radio hums your name back.",
        isVictory = true
    ),
    DEAD_BATTERY(
        title = "DEAD BATTERY",
        code = "END-03",
        subtitle = "0.00% Power Remaining",
        summary = "The amber screen dimmed to a single dying phosphor line before going completely dark. Without your decoder or lamp, the concrete corridors swallow every step. Only static answers now.",
        isVictory = false
    ),
    ECHO_CAUGHT(
        title = "SIGNAL INTERCEPTED",
        code = "END-04",
        subtitle = "Acoustic Threshold Exceeded",
        summary = "Too loud. The scraping along the iron rafters stopped directly overhead. Your hand-crank clicked one last time before the radio speaker burst into feedback.",
        isVictory = false
    )
}

data class RadioChannel(
    val id: String,
    val band: RadioBand,
    val frequency: Float,
    val callsign: String,
    val label: String,
    val requiresRelayPower: Boolean = false,
    val isSecret: Boolean = false,
    val morsePattern: String? = null,
    val morseDecodedHint: String? = null,
    val initialNodeId: String
)

data class StoryChoice(
    val id: String,
    val label: String,
    val batteryCost: Float = 0f,
    val capacitorCost: Float = 0f,
    val noiseDelta: Float = 0f,
    val nextNodeId: String? = null,
    val unlocksClueId: String? = null,
    val triggersThreatSeconds: Int = 0,
    val travelToSector: SectorId? = null,
    val requiresRelayPower: Boolean = false,
    val requiresClueId: String? = null,
    val endsGameWith: EndingType? = null,
    val statusNote: String? = null
)

data class StoryNode(
    val id: String,
    val speaker: String,
    val frequencyLabel: String,
    val lines: List<String>,
    val unlocksClueId: String? = null,
    val unlocksChannelId: String? = null,
    val choices: List<StoryChoice> = emptyList()
)

data class ClueItem(
    val id: String,
    val title: String,
    val codeTag: String,
    val detail: String,
    val source: String
)

data class ThreatEvent(
    val label: String,
    val instruction: String,
    val secondsRemaining: Float,
    val totalSeconds: Float,
    val dangerLevel: Float
)

data class BreakerSwitch(
    val id: String,
    val label: String,
    val amps: Int,
    val isOn: Boolean
)

data class SectorAction(
    val id: String,
    val label: String,
    val requiresTorch: Boolean = false,
    val batteryCost: Float = 0f,
    val noiseDelta: Float = 0f,
    val unlocksClueId: String? = null,
    val resultMessage: String,
    val triggersThreatSeconds: Int = 0
)

data class GameState(
    val screen: AppScreen = AppScreen.TITLE,
    val activeTab: GameTab = GameTab.RADIO,

    // Core survival stats
    val batteryPercent: Float = 3.00f,
    val capacitorPercent: Float = 42f,
    val acousticNoise: Float = 10f,
    val minutesElapsed: Int = 0,
    val isMuted: Boolean = false,
    val isTorchOn: Boolean = false,
    val isUltraSave: Boolean = false,
    val isCranking: Boolean = false,

    // Radio state
    val band: RadioBand = RadioBand.FM,
    val frequency: Float = 89.2f,
    val signalStrength: Float = 0f,
    val nearestChannelId: String? = null,
    val lockedChannelId: String? = null,
    val activeNodeId: String? = null,
    val revealedChars: Int = 0,
    val isTransmitting: Boolean = false,

    // World & progression
    val currentSector: SectorId = SectorId.PLATFORM_B,
    val visitedSectors: Set<SectorId> = setOf(SectorId.PLATFORM_B),
    val discoveredChannelIds: Set<String> = emptySet(),
    val unlockedClueIds: Set<String> = emptySet(),
    val completedActionIds: Set<String> = emptySet(),
    val breakers: List<BreakerSwitch> = listOf(
        BreakerSwitch("main", "MAIN FEED", 50, false),
        BreakerSwitch("lights", "AUX LIGHTS", 25, true),
        BreakerSwitch("aux", "BOOST COIL", 40, false),
        BreakerSwitch("repeat", "REPEATER", 30, false)
    ),
    val relayPowered: Boolean = false,
    val gateCodeInput: String = "",
    val gateUnlocked: Boolean = false,
    val gateErrorText: String? = null,

    // Tension / Feedback
    val threatEvent: ThreatEvent? = null,
    val lastEventBanner: String? = null,
    val activeEnding: EndingType? = null,

    // Persisted meta
    val unlockedEndings: Set<EndingType> = emptySet(),
    val bestBatteryLeft: Float = 0f,
    val audioEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
) {
    val totalBreakerAmps: Int get() = breakers.filter { it.isOn }.sumOf { it.amps }
    val clockString: String
        get() {
            val totalMins = (4 * 60 + 12) + minutesElapsed
            val h = (totalMins / 60) % 24
            val m = totalMins % 60
            return "%02d:%02d".format(h, m)
        }
}
