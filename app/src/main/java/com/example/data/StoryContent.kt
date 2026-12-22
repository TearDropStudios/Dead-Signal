package com.example.data

import com.example.model.ClueItem
import com.example.model.RadioBand
import com.example.model.RadioChannel
import com.example.model.SectorAction
import com.example.model.SectorId
import com.example.model.StoryChoice
import com.example.model.StoryNode

object StoryContent {

    val channels: List<RadioChannel> = listOf(
        RadioChannel(
            id = "kate_dispatch",
            band = RadioBand.FM,
            frequency = 91.4f,
            callsign = "RELAY-09 // KATE V.",
            label = "Surface Dispatch",
            initialNodeId = "kate_intro"
        ),
        RadioChannel(
            id = "beacon_04",
            band = RadioBand.FM,
            frequency = 98.2f,
            callsign = "BEACON-04 // AUTO",
            label = "Distress Morse",
            morsePattern = "..---  ----.",
            morseDecodedHint = "Digits: 2 9",
            initialNodeId = "beacon_node"
        ),
        RadioChannel(
            id = "halvorsen_tape",
            band = RadioBand.FM,
            frequency = 104.7f,
            callsign = "ENG-R. HALVORSEN",
            label = "Maintenance Log",
            initialNodeId = "halvorsen_node"
        ),
        RadioChannel(
            id = "city_lockdown",
            band = RadioBand.FM,
            frequency = 107.1f,
            callsign = "CIV-ALERT // LOOP",
            label = "Emergency Loop",
            initialNodeId = "lockdown_node"
        ),
        RadioChannel(
            id = "relay_diag",
            band = RadioBand.SW,
            frequency = 5.65f,
            callsign = "SUB-04 // TELEM",
            label = "Repeater Diagnostics",
            requiresRelayPower = true,
            initialNodeId = "relay_diag_node"
        ),
        RadioChannel(
            id = "ghost_zero",
            band = RadioBand.SW,
            frequency = 7.42f,
            callsign = "??? // ZERO-LINE",
            label = "Unregistered Signal",
            isSecret = true,
            initialNodeId = "ghost_intro"
        )
    )

    val clues: Map<String, ClueItem> = listOf(
        ClueItem(
            id = "clue_gate_part1",
            title = "Wall Etching · Platform B",
            codeTag = "4 7 _ _",
            detail = "Scratched beside the emergency cabinet: 'FLOODGATE 07 — FIRST TWO: 4 7'.",
            source = "Platform B (Torch)"
        ),
        ClueItem(
            id = "clue_gate_part2",
            title = "Beacon 04 Morse Digits",
            codeTag = "_ _ 2 9",
            detail = "Automated beacon repeats '..--- ----.' which translates to digits 2 and 9.",
            source = "FM 98.2 MHz"
        ),
        ClueItem(
            id = "clue_breaker_load",
            title = "Substation Load Spec",
            codeTag = "120A EXACT",
            detail = "Chief Engineer Halvorsen: 'Keep AUX LIGHTS OFF. Engage MAIN (50) + BOOST (40) + REPEATER (30) = 120A.'",
            source = "FM 104.7 MHz"
        ),
        ClueItem(
            id = "clue_ghost_freq",
            title = "Hidden Shortwave Leak",
            codeTag = "SW 7.42",
            detail = "Repeater telemetry detected an unlicensed carrier radiating beneath Meridian Central on SW 7.42 MHz.",
            source = "SW 5.65 MHz"
        ),
        ClueItem(
            id = "clue_vent_note",
            title = "Maintenance Stencil",
            codeTag = "SILENCE < 60%",
            detail = "Painted inside the Service Shaft: 'Acoustics amplify crank whine. Cut speaker Mute when sweeps cross overhead.'",
            source = "Service Shaft"
        ),
        ClueItem(
            id = "clue_kate_route",
            title = "Kate's Extraction Order",
            codeTag = "GATE 07",
            detail = "Rescue team staged above Floodgate 07. Restore the Relay Substation before keying the blast door.",
            source = "FM 91.4 MHz"
        )
    ).associateBy { it.id }

    val storyNodes: Map<String, StoryNode> = listOf(
        StoryNode(
            id = "kate_intro",
            speaker = "KATE V. · DISPATCH",
            frequencyLabel = "FM 91.4 MHz",
            lines = listOf(
                "—cck— ...if anybody is still down on Meridian Central, respond.",
                "Power grid dropped forty minutes ago. Cell towers are dark.",
                "If you can hear me, keep your speaker low. Something in the upper tunnels reacts to loud bursts.",
                "Get to the Relay Substation to boost the door hydraulics, then find the 4-digit Floodgate 07 code."
            ),
            unlocksClueId = "clue_kate_route",
            choices = listOf(
                StoryChoice(
                    id = "kate_reply_status",
                    label = "Reply: 'Phone at 3%. Still alive.'",
                    capacitorCost = 10f,
                    noiseDelta = 18f,
                    nextNodeId = "kate_reply_1",
                    statusNote = "Transmission sent"
                ),
                StoryChoice(
                    id = "kate_ask_code",
                    label = "Ask about the Floodgate code",
                    capacitorCost = 8f,
                    noiseDelta = 12f,
                    nextNodeId = "kate_code_hint"
                ),
                StoryChoice(
                    id = "kate_relay_check",
                    label = "Report: 'Repeater power is ONLINE'",
                    capacitorCost = 6f,
                    noiseDelta = 8f,
                    requiresRelayPower = true,
                    nextNodeId = "kate_powered_reply"
                )
            )
        ),
        StoryNode(
            id = "kate_reply_1",
            speaker = "KATE V. · DISPATCH",
            frequencyLabel = "FM 91.4 MHz",
            lines = listOf(
                "Thank God—I thought the lower shaft was empty.",
                "Save your phone battery. Use your hand-crank radio whenever you can, and toggle ULTRA SAVE if it dips below 1%.",
                "Wait... did you hear that scrape above your line? Cut your mute switch right now!"
            ),
            choices = listOf(
                StoryChoice(
                    id = "kate_duck_threat",
                    label = "Go silent & hold breath",
                    noiseDelta = -10f,
                    triggersThreatSeconds = 9,
                    statusNote = "SWEEP INCOMING — MUTE & HOLD"
                ),
                StoryChoice(
                    id = "kate_head_ticket",
                    label = "Slip toward Ticket Hall",
                    travelToSector = SectorId.TICKET_HALL,
                    noiseDelta = 8f,
                    statusNote = "Moved to Ticket Hall"
                )
            )
        ),
        StoryNode(
            id = "kate_code_hint",
            speaker = "KATE V. · DISPATCH",
            frequencyLabel = "FM 91.4 MHz",
            lines = listOf(
                "Protocol splits the Floodgate 07 code across two sources.",
                "The first two digits are etched on a wall near Platform B—you'll need a quick phone torch flash to read them.",
                "The last two digits cycle in Morse on FM 98.2 MHz. Check your Log tab for the Morse decoder."
            ),
            choices = listOf(
                StoryChoice(
                    id = "kate_back_intro",
                    label = "Back to main line",
                    nextNodeId = "kate_intro"
                ),
                StoryChoice(
                    id = "kate_goto_plat",
                    label = "Inspect Platform B",
                    travelToSector = SectorId.PLATFORM_B
                )
            )
        ),
        StoryNode(
            id = "kate_powered_reply",
            speaker = "KATE V. · DISPATCH",
            frequencyLabel = "FM 91.4 MHz",
            lines = listOf(
                "I see the green beacon flashing from the stairwell vent! You actually balanced the substation!",
                "Floodgate 07 hydraulics are unlocked on my side. Key the 4-digit override on the gate keypad to open it.",
                "Also... check Shortwave 5.65 MHz before you leave if you want to know why they really sealed the line."
            ),
            unlocksChannelId = "relay_diag",
            choices = listOf(
                StoryChoice(
                    id = "kate_goto_gate",
                    label = "Proceed to Floodgate 07",
                    travelToSector = SectorId.FLOODGATE_07,
                    statusNote = "Ready to enter gate code"
                ),
                StoryChoice(
                    id = "kate_stay_radio",
                    label = "Stay on radio & scan SW",
                    statusNote = "Try switching band to SW"
                )
            )
        ),
        StoryNode(
            id = "beacon_node",
            speaker = "BEACON-04 // AUTO",
            frequencyLabel = "FM 98.2 MHz",
            lines = listOf(
                "[AUTOMATED MORSE CARRIER ACTIVE]",
                "SIGNAL PATTERN:  ..---   ----.",
                "DECODED SUFFIX:  2   9",
                "NOTE: Pairs with Platform B sector etching for Floodgate 07."
            ),
            unlocksClueId = "clue_gate_part2",
            choices = listOf(
                StoryChoice(
                    id = "beacon_boost_decode",
                    label = "Save digits to Phone Log (0.05% bat)",
                    batteryCost = 0.05f,
                    unlocksClueId = "clue_gate_part2",
                    statusNote = "Saved '_ _ 2 9' to Log"
                )
            )
        ),
        StoryNode(
            id = "halvorsen_node",
            speaker = "R. HALVORSEN · TAPE",
            frequencyLabel = "FM 104.7 MHz",
            lines = listOf(
                "Looping chief engineer note—do NOT trust the breaker defaults.",
                "Someone left AUX LIGHTS drawing 25 amps on the relay bus. Trip it off.",
                "Target exact load is 120A: MAIN FEED (50) + BOOST COIL (40) + REPEATER (30).",
                "One last warning: if you crank past 75% noise, something in the vent shaft wakes up."
            ),
            unlocksClueId = "clue_breaker_load",
            choices = listOf(
                StoryChoice(
                    id = "halv_go_substation",
                    label = "Head to Relay Substation",
                    travelToSector = SectorId.RELAY_SUBSTATION,
                    statusNote = "Open Station tab for breakers"
                ),
                StoryChoice(
                    id = "halv_rewind",
                    label = "Replay tape (low volume)",
                    noiseDelta = 4f,
                    capacitorCost = 4f,
                    statusNote = "120A = MAIN + BOOST + REPEATER"
                )
            )
        ),
        StoryNode(
            id = "lockdown_node",
            speaker = "CIV-ALERT // LOOP",
            frequencyLabel = "FM 107.1 MHz",
            lines = listOf(
                "ATTENTION MERIDIAN DISTRICT. SUBSURFACE TRANSIT SUSPENDED.",
                "DO NOT USE EMERGENCY TELEPHONES. CELLULAR BACKHAUL SEVERED.",
                "ACOUSTIC CONTAINMENT DOORS SEALED UNTIL MANUAL OVERRIDE."
            ),
            choices = listOf(
                StoryChoice(
                    id = "lock_boost_antenna",
                    label = "Probe hidden carrier bleed",
                    capacitorCost = 12f,
                    noiseDelta = 10f,
                    statusNote = "Faint harmonic detected on SW band"
                )
            )
        ),
        StoryNode(
            id = "relay_diag_node",
            speaker = "SUB-04 // TELEM",
            frequencyLabel = "SW 5.65 MHz",
            lines = listOf(
                "REPEATER BUS: 120.0 A NOMINAL.",
                "FLOODGATE 07 HYDRAULICS: ARMED.",
                "ANOMALY WARNING: UNAUTHORIZED CARRIER DETECTED ON SW 7.42 MHz.",
                "ORIGIN: 40 METERS BELOW PLATFORM B."
            ),
            unlocksClueId = "clue_ghost_freq",
            unlocksChannelId = "ghost_zero",
            choices = listOf(
                StoryChoice(
                    id = "diag_ack",
                    label = "Log anomaly frequency SW 7.42",
                    unlocksClueId = "clue_ghost_freq",
                    statusNote = "Tune SW 7.42 MHz to investigate"
                ),
                StoryChoice(
                    id = "diag_exit",
                    label = "Ignore & head to Floodgate 07",
                    travelToSector = SectorId.FLOODGATE_07
                )
            )
        ),
        StoryNode(
            id = "ghost_intro",
            speaker = "??? // ZERO-LINE",
            frequencyLabel = "SW 7.42 MHz",
            lines = listOf(
                "...stop running. The surface thinks it was a power failure.",
                "The acoustic sweepers aren't hunting you—they're keeping the seal intact.",
                "Your MK-IV radio can lock the deep quarantine relay right now. Use your last spark to close it—or climb out and leave the city listening."
            ),
            choices = listOf(
                StoryChoice(
                    id = "ghost_lock_seal",
                    label = "TRANSMIT SEAL PULSE (Ending II)",
                    batteryCost = 0.25f,
                    capacitorCost = 20f,
                    endsGameWith = com.example.model.EndingType.GHOST_FREQUENCY
                ),
                StoryChoice(
                    id = "ghost_disconnect",
                    label = "Cut line & escape via Floodgate",
                    travelToSector = SectorId.FLOODGATE_07,
                    triggersThreatSeconds = 8,
                    statusNote = "THE TUNNEL HEARD YOU — MUTE!"
                )
            )
        )
    ).associateBy { it.id }

    val sectorDescriptions: Map<SectorId, String> = mapOf(
        SectorId.PLATFORM_B to "Flickering amber tube lights reflect across flooded concrete. Dust hangs thick over the third rail. Your MK-IV radio hums softly beside a cracked steel locker.",
        SectorId.TICKET_HALL to "Turnstiles frozen mid-rotation. The emergency intercom bleeds faint rain static from the street grate three floors up.",
        SectorId.SERVICE_SHAFT to "A cramped galvanized crawlspace linking Platform B directly to the upper conduits. Every metallic tap echoes dangerously.",
        SectorId.RELAY_SUBSTATION to "Heavy steel breaker cabinets smell of ozone and damp iron. One dial sits at zero — the Repeater Bus needs exactly 120A to wake Floodgate 07.",
        SectorId.FLOODGATE_07 to "Pressurized steel blast door sealing the rain-lit exit stairwell. Beside the hydraulic wheel glows a dead-faced 4-digit override keypad."
    )

    val sectorActions: Map<SectorId, List<SectorAction>> = mapOf(
        SectorId.PLATFORM_B to listOf(
            SectorAction(
                id = "act_torch_wall",
                label = "Flash Phone Torch on Pillar",
                requiresTorch = true,
                batteryCost = 0.16f,
                noiseDelta = 2f,
                unlocksClueId = "clue_gate_part1",
                resultMessage = "Torch reveals etched paint: 'GATE 07 — FIRST TWO: 4 7'."
            ),
            SectorAction(
                id = "act_check_locker",
                label = "Search Maintenance Locker",
                batteryCost = 0f,
                noiseDelta = 14f,
                resultMessage = "Found dry crank grease. Noise echoed slightly down the track."
            )
        ),
        SectorId.TICKET_HALL to listOf(
            SectorAction(
                id = "act_listen_grate",
                label = "Press Ear to Street Grate",
                noiseDelta = -5f,
                resultMessage = "Rain pounding asphalt overhead. Distant siren sweep—rescue is close."
            ),
            SectorAction(
                id = "act_ping_intercom",
                label = "Tap Emergency Intercom",
                noiseDelta = 26f,
                triggersThreatSeconds = 8,
                resultMessage = "LOUD BUZZ! Something shifted in the iron ceiling rafters!"
            )
        ),
        SectorId.SERVICE_SHAFT to listOf(
            SectorAction(
                id = "act_read_stencil",
                label = "Flash Torch on Duct Stencil",
                requiresTorch = true,
                batteryCost = 0.12f,
                unlocksClueId = "clue_vent_note",
                resultMessage = "Stencil warns: 'MUTE speaker during acoustic sweeps.'"
            )
        ),
        SectorId.RELAY_SUBSTATION to listOf(
            SectorAction(
                id = "act_torch_schematic",
                label = "Flash Torch on Cabinet Door",
                requiresTorch = true,
                batteryCost = 0.14f,
                unlocksClueId = "clue_breaker_load",
                resultMessage = "Wiring diagram found: 'EXACT 120A = MAIN 50 + BOOST 40 + REPEATER 30'."
            )
        ),
        SectorId.FLOODGATE_07 to listOf(
            SectorAction(
                id = "act_knock_hatch",
                label = "Knock on Steel Floodgate",
                noiseDelta = 22f,
                resultMessage = "A faint answering tap from above—they're waiting right outside."
            )
        )
    )

    val morseReference: List<Pair<String, String>> = listOf(
        "0" to "-----",
        "1" to ".----",
        "2" to "..---",
        "3" to "...--",
        "4" to "....-",
        "5" to ".....",
        "6" to "-....",
        "7" to "--...",
        "8" to "---..",
        "9" to "----."
    )
}
