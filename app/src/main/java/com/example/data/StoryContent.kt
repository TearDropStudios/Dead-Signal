package com.example.data

import com.example.model.ClueItem
import com.example.model.EndingType
import com.example.model.FloodgateCodeGenerator
import com.example.model.ItemType
import com.example.model.RadioBand
import com.example.model.RadioChannel
import com.example.model.SectorAction
import com.example.model.SectorId
import com.example.model.StoryChoice
import com.example.model.StoryNode

object StoryContent {

    val baseChannelIds: List<String> = listOf(
        "kate_dispatch",
        "beacon_04",
        "halvorsen_tape",
        "city_lockdown",
        "relay_diag",
        "ghost_zero"
    )

    fun channelsFor(floodgateCode: String, isFreeRoam: Boolean = false): List<RadioChannel> {
        val part2 = FloodgateCodeGenerator.partTwo(floodgateCode)
        return listOf(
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
                morsePattern = FloodgateCodeGenerator.toMorsePattern(part2),
                morseDecodedHint = "Digits: ${FloodgateCodeGenerator.spacedDigits(part2)}",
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
                requiresRelayPower = !isFreeRoam,
                initialNodeId = "relay_diag_node"
            ),
            RadioChannel(
                id = "ghost_zero",
                band = RadioBand.SW,
                frequency = 7.42f,
                callsign = "??? // ZERO-LINE",
                label = "Unregistered Signal",
                isSecret = !isFreeRoam,
                initialNodeId = "ghost_intro"
            )
        )
    }

    fun cluesFor(floodgateCode: String): Map<String, ClueItem> {
        val part1 = FloodgateCodeGenerator.partOne(floodgateCode)
        val part2 = FloodgateCodeGenerator.partTwo(floodgateCode)
        val spaced1 = FloodgateCodeGenerator.spacedDigits(part1)
        val spaced2 = FloodgateCodeGenerator.spacedDigits(part2)
        val morse2 = FloodgateCodeGenerator.toMorsePattern(part2)
        return listOf(
            ClueItem(
                id = "clue_gate_part1",
                title = "Wall Etching · Platform B",
                codeTag = "$spaced1 _ _",
                detail = "Scratched beside the emergency cabinet: 'FLOODGATE 07 — FIRST TWO: $spaced1'.",
                source = "Platform B (Torch)"
            ),
            ClueItem(
                id = "clue_gate_part2",
                title = "Beacon 04 Morse Digits",
                codeTag = "_ _ $spaced2",
                detail = "Automated beacon repeats '$morse2' which translates to digits $spaced2.",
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
    }

    fun storyNodeFor(id: String, floodgateCode: String): StoryNode? {
        val part2 = FloodgateCodeGenerator.partTwo(floodgateCode)
        val spaced2 = FloodgateCodeGenerator.spacedDigits(part2)
        val morse2 = FloodgateCodeGenerator.toMorsePattern(part2)

        return when (id) {
            "kate_intro" -> StoryNode(
                id = "kate_intro",
                speaker = "KATE V. · DISPATCH",
                frequencyLabel = "FM 91.4 MHz",
                lines = listOf(
                    "—cck— ...if anybody is still down on Meridian Central, respond.",
                    "Power grid dropped forty minutes ago. Cell towers are dark.",
                    "Keep your speaker low, watch your hunger, and look for spare emergency supplies in the lockers.",
                    "Get to the Relay Substation to boost the door hydraulics, then assemble the 4-digit Floodgate 07 code."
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
            )
            "kate_reply_1" -> StoryNode(
                id = "kate_reply_1",
                speaker = "KATE V. · DISPATCH",
                frequencyLabel = "FM 91.4 MHz",
                lines = listOf(
                    "Thank God—I thought the lower shaft was empty.",
                    "Save your phone battery. Check dark lockers for Backup Batteries and emergency food rations.",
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
            )
            "kate_code_hint" -> StoryNode(
                id = "kate_code_hint",
                speaker = "KATE V. · DISPATCH",
                frequencyLabel = "FM 91.4 MHz",
                lines = listOf(
                    "Protocol rotates the Floodgate 07 code on every lockdown cycle.",
                    "The first two digits are etched on a pillar near Platform B—flash your phone torch to read them.",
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
            )
            "kate_powered_reply" -> StoryNode(
                id = "kate_powered_reply",
                speaker = "KATE V. · DISPATCH",
                frequencyLabel = "FM 91.4 MHz",
                lines = listOf(
                    "I see the green beacon flashing from the stairwell vent! You balanced the substation!",
                    "Floodgate 07 hydraulics are unlocked on my side. Or if you're at Ticket Hall, my crew can cut the street grate overhead.",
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
                        id = "kate_grate_rescue",
                        label = "Signal rescue team at Ticket Hall grate",
                        capacitorCost = 10f,
                        noiseDelta = 15f,
                        requiresRelayPower = true,
                        endsGameWith = EndingType.STREET_GRATE_RESCUE
                    ),
                    StoryChoice(
                        id = "kate_stay_radio",
                        label = "Stay on radio & scan SW",
                        statusNote = "Try switching band to SW"
                    )
                )
            )
            "beacon_node" -> StoryNode(
                id = "beacon_node",
                speaker = "BEACON-04 // AUTO",
                frequencyLabel = "FM 98.2 MHz",
                lines = listOf(
                    "[AUTOMATED MORSE CARRIER ACTIVE]",
                    "SIGNAL PATTERN:  $morse2",
                    "DECODED SUFFIX:  $spaced2",
                    "NOTE: Pairs with Platform B sector etching for Floodgate 07."
                ),
                unlocksClueId = "clue_gate_part2",
                choices = listOf(
                    StoryChoice(
                        id = "beacon_boost_decode",
                        label = "Save digits to Phone Log (0.05% bat)",
                        batteryCost = 0.05f,
                        unlocksClueId = "clue_gate_part2",
                        statusNote = "Saved '_ _ $spaced2' to Log"
                    )
                )
            )
            "halvorsen_node" -> StoryNode(
                id = "halvorsen_node",
                speaker = "R. HALVORSEN · TAPE",
                frequencyLabel = "FM 104.7 MHz",
                lines = listOf(
                    "Looping chief engineer note—do NOT trust the breaker defaults.",
                    "Someone left AUX LIGHTS drawing 25 amps on the relay bus. Trip it off.",
                    "Target exact load is 120A: MAIN FEED (50) + BOOST COIL (40) + REPEATER (30).",
                    "If all 6 field notes are gathered, use this band to archive the truth before the tunnel closes."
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
                        id = "halv_archive_truth",
                        label = "Broadcast complete station archive",
                        capacitorCost = 14f,
                        requiresMinClues = 6,
                        endsGameWith = EndingType.LONE_ARCHIVIST
                    ),
                    StoryChoice(
                        id = "halv_rewind",
                        label = "Replay tape (low volume)",
                        noiseDelta = 4f,
                        capacitorCost = 4f,
                        statusNote = "120A = MAIN + BOOST + REPEATER"
                    )
                )
            )
            "lockdown_node" -> StoryNode(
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
                    ),
                    StoryChoice(
                        id = "lock_wait_bench",
                        label = "Lower volume and wait out the loop",
                        endsGameWith = EndingType.STATIC_LULLABY
                    )
                )
            )
            "relay_diag_node" -> StoryNode(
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
                        statusNote = "SW anomaly logged"
                    ),
                    StoryChoice(
                        id = "diag_exit",
                        label = "Ignore & head to Floodgate 07",
                        travelToSector = SectorId.FLOODGATE_07
                    )
                )
            )
            "ghost_intro" -> StoryNode(
                id = "ghost_intro",
                speaker = "??? // ZERO-LINE",
                frequencyLabel = "SW 7.42 MHz",
                lines = listOf(
                    "...stop running. The surface thinks it was a power failure.",
                    "The acoustic sweepers aren't hunting you—they're keeping the seal intact.",
                    "Your MK-IV radio can lock the deep quarantine relay right now—or listen closer while hungry and unmuted."
                ),
                choices = listOf(
                    StoryChoice(
                        id = "ghost_lock_seal",
                        label = "Transmit quarantine seal pulse",
                        batteryCost = 0.25f,
                        capacitorCost = 20f,
                        endsGameWith = EndingType.GHOST_FREQUENCY
                    ),
                    StoryChoice(
                        id = "ghost_step_pit",
                        label = "Follow the unmuted hum below",
                        requiresMaxHunger = 35f,
                        requiresUnmuted = true,
                        endsGameWith = EndingType.DEEP_ECHO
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
            else -> null
        }
    }

    val sectorDescriptions: Map<SectorId, String> = mapOf(
        SectorId.PLATFORM_B to "Flickering amber tube lights reflect across flooded concrete. Dust hangs thick over the third rail. Your MK-IV radio hums softly beside a cracked steel locker.",
        SectorId.TICKET_HALL to "Turnstiles frozen mid-rotation. A smashed vending box leans beside the wall, while the street grate drips rain overhead.",
        SectorId.SERVICE_SHAFT to "A cramped galvanized crawlspace linking Platform B directly to the upper exhaust louvers. Every metallic tap echoes dangerously.",
        SectorId.RELAY_SUBSTATION to "Heavy steel breaker cabinets smell of ozone and damp iron. The Repeater Bus needs exactly 120A to wake Floodgate 07.",
        SectorId.FLOODGATE_07 to "Pressurized steel blast door sealing the rain-lit exit stairwell. Beside the hydraulic wheel glows a dead-faced 4-digit override keypad."
    )

    val freeRoamDescriptions: Map<SectorId, String> = mapOf(
        SectorId.PLATFORM_B to "Station 04 sits quiet under warm amber and jade service lamps. No sweeps, no failing cells—just wet tiles, distant rain, and open tracks.",
        SectorId.TICKET_HALL to "The turnstiles rest softly in golden emergency glow. Rain taps rhythmically against the street grate above the empty concourse.",
        SectorId.SERVICE_SHAFT to "Steady ventilation hums gently through the clean steel ducts, carrying cool night air down from the surface.",
        SectorId.RELAY_SUBSTATION to "All analog dials steady and quiet. The junction buzzes calmly with restored emergency power.",
        SectorId.FLOODGATE_07 to "A thin blue sliver of night sky shines cleanly down the wet stairwell steps beyond the unsealed hatch."
    )

    fun sectorActionsFor(sector: SectorId, floodgateCode: String): List<SectorAction> {
        val part1 = FloodgateCodeGenerator.spacedDigits(FloodgateCodeGenerator.partOne(floodgateCode))
        return when (sector) {
            SectorId.PLATFORM_B -> listOf(
                SectorAction(
                    id = "act_torch_wall",
                    label = "Flash Phone Torch on Pillar",
                    requiresTorch = true,
                    batteryCost = 0.16f,
                    noiseDelta = 2f,
                    unlocksClueId = "clue_gate_part1",
                    resultMessage = "Torch reveals etched paint: 'GATE 07 — FIRST TWO: $part1'."
                ),
                SectorAction(
                    id = "act_check_locker",
                    label = "Search Maintenance Locker",
                    batteryCost = 0f,
                    noiseDelta = 12f,
                    grantsItem = ItemType.RATION_BAR,
                    resultMessage = "Found an Emergency Ration Bar (+35% Hunger) inside!"
                )
            )
            SectorId.TICKET_HALL -> listOf(
                SectorAction(
                    id = "act_search_vending",
                    label = "Check Cracked Vending Box",
                    noiseDelta = 10f,
                    grantsItem = ItemType.CRACKERS,
                    resultMessage = "Recovered sealed Dry Crackers (+22% Hunger)."
                ),
                SectorAction(
                    id = "act_search_kiosk",
                    label = "Inspect Booth Drawer",
                    requiresTorch = true,
                    batteryCost = 0.10f,
                    grantsItem = ItemType.BACKUP_BATTERY,
                    resultMessage = "Found a Backup Battery (+0.50% Phone Charge)!"
                ),
                SectorAction(
                    id = "act_ping_intercom",
                    label = "Tap Emergency Intercom",
                    noiseDelta = 26f,
                    triggersThreatSeconds = 8,
                    resultMessage = "LOUD BUZZ! Something shifted in the iron ceiling rafters!"
                )
            )
            SectorId.SERVICE_SHAFT -> listOf(
                SectorAction(
                    id = "act_read_stencil",
                    label = "Flash Torch on Duct Stencil",
                    requiresTorch = true,
                    batteryCost = 0.12f,
                    unlocksClueId = "clue_vent_note",
                    resultMessage = "Stencil warns: 'MUTE speaker during acoustic sweeps.'"
                ),
                SectorAction(
                    id = "act_check_satchel",
                    label = "Search Tech Satchel",
                    grantsItem = ItemType.BROTH_TIN,
                    noiseDelta = 4f,
                    resultMessage = "Found a Sealed Broth Tin (+28% Hunger, calms nerves)."
                ),
                SectorAction(
                    id = "act_vent_escape",
                    label = "Climb Powered Exhaust Louvers",
                    requiresRelayPower = true,
                    requiresMinHunger = 40f,
                    hungerCost = 10f,
                    endsGameWith = EndingType.VENTILATION_RUN,
                    resultMessage = "Exhaust louvers opened quietly into the night."
                )
            )
            SectorId.RELAY_SUBSTATION -> listOf(
                SectorAction(
                    id = "act_torch_schematic",
                    label = "Flash Torch on Cabinet Door",
                    requiresTorch = true,
                    batteryCost = 0.14f,
                    unlocksClueId = "clue_breaker_load",
                    resultMessage = "Wiring diagram found: 'EXACT 120A = MAIN 50 + BOOST 40 + REPEATER 30'."
                ),
                SectorAction(
                    id = "act_take_spare_cell",
                    label = "Salvage Radio Capacitor Cell",
                    grantsItem = ItemType.CAPACITOR_CELL,
                    resultMessage = "Picked up Capacitor Cell (+35% Radio Charge, silent)."
                ),
                SectorAction(
                    id = "act_substation_battery",
                    label = "Unplug Emergency Backup Pack",
                    grantsItem = ItemType.BACKUP_BATTERY,
                    noiseDelta = 6f,
                    resultMessage = "Salvaged Backup Battery (+0.50% Phone Charge)!"
                )
            )
            SectorId.FLOODGATE_07 -> listOf(
                SectorAction(
                    id = "act_knock_hatch",
                    label = "Knock on Steel Floodgate",
                    noiseDelta = 22f,
                    resultMessage = "A faint answering tap from above—they're waiting right outside."
                )
            )
        }
    }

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
