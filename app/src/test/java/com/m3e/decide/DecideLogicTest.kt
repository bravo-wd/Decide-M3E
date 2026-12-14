package com.m3e.decide

import com.m3e.decide.data.CoinSide
import com.m3e.decide.data.DecideEngine
import com.m3e.decide.data.DecisionKind
import com.m3e.decide.data.DecisionRecord
import com.m3e.decide.data.DieType
import com.m3e.decide.data.WheelConfig
import com.m3e.decide.data.WheelItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

class DecideLogicTest {

    @Test
    fun pickWeightedIndex_handlesEmptySingleAndWeightedDistribution() {
        val rng = Random(42L)
        assertEquals(-1, DecideEngine.pickWeightedIndex(emptyList(), rng))

        val single = listOf(WheelItem("a", "Only", weight = 3))
        assertEquals(0, DecideEngine.pickWeightedIndex(single, rng))

        val items = listOf(
            WheelItem("a", "Light", weight = 1),
            WheelItem("b", "Heavy", weight = 4)
        )
        var heavyHits = 0
        val trials = 1000
        repeat(trials) {
            if (DecideEngine.pickWeightedIndex(items, rng) == 1) heavyHits++
        }
        assertTrue("Expected Heavy (~80%) to hit much more than Light, got $heavyHits", heavyHits in 700..900)
    }

    @Test
    fun computeWheelTargetAngle_landsStrictlyInsideChosenWeightedSlice() {
        val rng = Random(12345L)
        val items = listOf(
            WheelItem("1", "A", weight = 1),
            WheelItem("2", "B", weight = 3),
            WheelItem("3", "C", weight = 2),
            WheelItem("4", "D", weight = 1),
            WheelItem("5", "E", weight = 5)
        )
        var currentAngle = 17.5f
        for (trial in 0 until 120) {
            val chosen = trial % items.size
            val turns = 5 + (trial % 4)
            val targetAngle = DecideEngine.computeWheelTargetAngle(
                currentRotationDeg = currentAngle,
                items = items,
                targetIndex = chosen,
                extraFullTurns = turns,
                random = rng
            )
            assertTrue(
                "Target angle should advance by >= $turns turns",
                targetAngle >= currentAngle + turns * 360f
            )
            val landed = DecideEngine.sliceIndexAtRotation(items, targetAngle)
            assertEquals(
                "Trial $trial at angle $targetAngle should land on slice $chosen",
                chosen,
                landed
            )
            currentAngle = targetAngle
        }
    }

    @Test
    fun sliceRanges_sumExactlyTo360Degrees() {
        val items = listOf(
            WheelItem("1", "A", weight = 1),
            WheelItem("2", "B", weight = 2),
            WheelItem("3", "C", weight = 5)
        )
        val ranges = DecideEngine.sliceRanges(items)
        assertEquals(3, ranges.size)
        val totalSweep = ranges.sumOf { it.second.toDouble() }
        assertEquals(360.0, totalSweep, 0.001)
        assertEquals(0f, ranges.first().first, 0.001f)
    }

    @Test
    fun rollDice_respectsBoundsAndLockedIndicesForAllDieTypes() {
        val rng = Random(99L)
        for (dieType in DieType.entries) {
            repeat(50) {
                val rolled = DecideEngine.rollDice(
                    count = 6,
                    dieType = dieType,
                    lockedIndices = setOf(1, 4),
                    existingValues = listOf(1, 2, 1, 1, dieType.sides, 1),
                    random = rng
                )
                assertEquals(6, rolled.size)
                assertEquals(2.coerceIn(1, dieType.sides), rolled[1])
                assertEquals(dieType.sides, rolled[4])
                assertTrue(rolled.all { it in 1..dieType.sides })
            }
        }
    }

    @Test
    fun jsonSerialization_roundTripsWheelConfigAndDecisionRecord() {
        val wheel = WheelConfig(
            id = "w_custom",
            title = "Dinner",
            isBuiltIn = false,
            items = listOf(
                WheelItem("i1", "Sushi", weight = 2),
                WheelItem("i2", "Tacos", weight = 3)
            )
        )
        val parsedWheel = WheelConfig.fromJson(wheel.toJson())
        assertEquals(wheel, parsedWheel)

        val record = DecisionRecord(
            id = "rec_1",
            kind = DecisionKind.DICE,
            title = "2×D12",
            resultText = "19",
            detail = "11 + 8",
            timestampMs = 1765432100000L
        )
        val parsedRecord = DecisionRecord.fromJson(record.toJson())
        assertEquals(record, parsedRecord)

        val coinRecord = DecisionRecord(
            id = "rec_2",
            kind = DecisionKind.COIN,
            title = "3×Coin",
            resultText = "2 H · 1 T",
            detail = "H · T · H",
            timestampMs = 1765432200000L
        )
        val parsedCoin = DecisionRecord.fromJson(coinRecord.toJson())
        assertEquals(coinRecord, parsedCoin)
    }

    @Test
    fun dieTypes_matchSupportedPolyhedra() {
        assertEquals(listOf(4, 6, 8, 10, 12), DieType.entries.map { it.sides })
    }

    @Test
    fun flipCoins_clampsCountAndBalancesHeadsTails() {
        val rng = Random(2026L)
        assertEquals(1, DecideEngine.flipCoins(0, rng).size)
        assertEquals(5, DecideEngine.flipCoins(99, rng).size)

        var heads = 0
        val trials = 1000
        repeat(trials) {
            if (DecideEngine.flipCoins(1, rng).first() == CoinSide.HEADS) heads++
        }
        assertTrue("Expected roughly balanced coin flips around 500, got $heads", heads in 430..570)
    }
}
