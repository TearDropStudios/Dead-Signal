package com.example

import com.example.data.StoryContent
import com.example.model.EndingType
import com.example.model.FloodgateCodeGenerator
import com.example.model.GameState
import com.example.model.ItemType
import com.example.model.SectorId
import com.example.viewmodel.DeadSignalRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DeadSignalMechanicsTest {

    @Test
    fun floodgateCodeGenerator_producesValidFourDigitCodesAndVaries() {
        val codes = (1..20).map { FloodgateCodeGenerator.generateCode(Random(it)) }
        codes.forEach { code ->
            assertEquals(4, code.length)
            assertTrue(code.all { it.isDigit() })
        }
        assertTrue("Expected distinct randomized codes across playthroughs", codes.toSet().size > 10)
    }

    @Test
    fun floodgateCode_dynamicallyUpdatesOnlyCodeCluesAndMorseBeacon() {
        val codeA = "3815"
        val codeB = "9402"

        val cluesA = StoryContent.cluesFor(codeA)
        val cluesB = StoryContent.cluesFor(codeB)
        assertTrue(cluesA["clue_gate_part1"]!!.detail.contains("3 8"))
        assertTrue(cluesA["clue_gate_part2"]!!.detail.contains("1 5"))
        assertTrue(cluesB["clue_gate_part1"]!!.detail.contains("9 4"))
        assertTrue(cluesB["clue_gate_part2"]!!.detail.contains("0 2"))

        val beaconA = StoryContent.channelsFor(codeA).first { it.id == "beacon_04" }
        val beaconB = StoryContent.channelsFor(codeB).first { it.id == "beacon_04" }
        assertEquals(FloodgateCodeGenerator.toMorsePattern("15"), beaconA.morsePattern)
        assertEquals(FloodgateCodeGenerator.toMorsePattern("02"), beaconB.morsePattern)
        assertNotEquals(beaconA.morsePattern, beaconB.morsePattern)

        // Ensure gate verification matches the playthrough's randomized code only
        assertTrue(DeadSignalRules.verifyGateCode(codeA, "3815"))
        assertFalse(DeadSignalRules.verifyGateCode(codeA, "9402"))
        assertFalse(DeadSignalRules.verifyGateCode(codeA, "4729"))

        // Ensure other Floodgate 07 sector structure stays unchanged
        val gateActionsA = StoryContent.sectorActionsFor(SectorId.FLOODGATE_07, codeA)
        val gateActionsB = StoryContent.sectorActionsFor(SectorId.FLOODGATE_07, codeB)
        assertEquals(gateActionsA, gateActionsB)
    }

    @Test
    fun backupBatteryItem_restoresExactHalfPercentPhoneBattery() {
        val start = GameState(
            batteryPercent = 1.25f,
            inventory = DeadSignalRules.addItem(emptyList(), ItemType.BACKUP_BATTERY)
        )
        val after = DeadSignalRules.applyItem(start, ItemType.BACKUP_BATTERY)
        assertEquals(1.75f, after.batteryPercent, 0.0001f)
        assertTrue(after.inventory.isEmpty())
    }

    @Test
    fun foodItems_restoreHungerAndReduceNoiseWhereSpecified() {
        var inv = DeadSignalRules.addItem(emptyList(), ItemType.RATION_BAR)
        inv = DeadSignalRules.addItem(inv, ItemType.BROTH_TIN)
        inv = DeadSignalRules.addItem(inv, ItemType.CRACKERS)

        val hungry = GameState(hungerPercent = 20f, acousticNoise = 40f, inventory = inv)
        val afterRation = DeadSignalRules.applyItem(hungry, ItemType.RATION_BAR)
        assertEquals(55f, afterRation.hungerPercent, 0.01f)

        val afterBroth = DeadSignalRules.applyItem(afterRation, ItemType.BROTH_TIN)
        assertEquals(83f, afterBroth.hungerPercent, 0.01f)
        assertEquals(34f, afterBroth.acousticNoise, 0.01f)

        val afterCrackers = DeadSignalRules.applyItem(afterBroth, ItemType.CRACKERS)
        assertEquals(100f, afterCrackers.hungerPercent, 0.01f)
        assertTrue(afterCrackers.inventory.isEmpty())
    }

    @Test
    fun capacitorCell_restoresRadioChargeSilently() {
        val lowCap = GameState(
            capacitorPercent = 20f,
            acousticNoise = 15f,
            inventory = DeadSignalRules.addItem(emptyList(), ItemType.CAPACITOR_CELL)
        )
        val after = DeadSignalRules.applyItem(lowCap, ItemType.CAPACITOR_CELL)
        assertEquals(55f, after.capacitorPercent, 0.01f)
        assertEquals(15f, after.acousticNoise, 0.01f)
    }

    @Test
    fun endings_containTwelveDistinctEntriesWithUniqueCodes() {
        val all = EndingType.entries
        assertEquals(12, all.size)
        assertEquals(12, all.map { it.code }.toSet().size)
        assertEquals(12, all.map { it.title }.toSet().size)
    }

    @Test
    fun freeRoam_unlocksExclusivelyAfterAllTwelveEndings() {
        val eleven = EndingType.entries.dropLast(1).toSet()
        assertEquals(11, eleven.size)
        assertFalse(DeadSignalRules.canUnlockFreeRoam(eleven))
        assertFalse(GameState(unlockedEndings = eleven).freeRoamUnlocked)

        val twelve = EndingType.entries.toSet()
        assertEquals(12, twelve.size)
        assertTrue(DeadSignalRules.canUnlockFreeRoam(twelve))
        assertTrue(GameState(unlockedEndings = twelve).freeRoamUnlocked)
    }

    @Test
    fun relayBreakerBus_requiresExact120AWithAuxLightsOff() {
        val base = GameState()
        assertFalse(DeadSignalRules.isRelayNominal(base))

        val solved = base.copy(
            breakers = base.breakers.map { sw ->
                sw.copy(isOn = sw.id in setOf("main", "aux", "repeat"))
            }
        )
        assertEquals(120, solved.totalBreakerAmps)
        assertTrue(DeadSignalRules.isRelayNominal(solved))

        val overloaded = base.copy(
            breakers = base.breakers.map { sw -> sw.copy(isOn = true) }
        )
        assertEquals(145, overloaded.totalBreakerAmps)
        assertFalse(DeadSignalRules.isRelayNominal(overloaded))
    }
}
