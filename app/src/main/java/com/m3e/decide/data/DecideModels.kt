package com.m3e.decide.data

import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import java.util.Random

enum class ThemeMode { SYSTEM, DARK }

enum class AppLanguage { SYSTEM, ZH, EN }

enum class PulseColorSeed { ORION, OCEAN, FOREST, SUNSET, DYNAMIC }

enum class DieType(val sides: Int, val label: String) {
    D4(4, "D4"),
    D6(6, "D6"),
    D8(8, "D8"),
    D10(10, "D10"),
    D12(12, "D12"),
    D20(20, "D20")
}

enum class DecisionKind { WHEEL, DICE, COIN }

enum class CoinSide { HEADS, TAILS }

data class WheelItem(
    val id: String,
    val label: String,
    val weight: Int = 1
) {
    fun clampedWeight(): Int = weight.coerceIn(1, 5)

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("label", label)
        put("weight", clampedWeight())
    }

    companion object {
        fun fromJson(obj: JSONObject): WheelItem = WheelItem(
            id = obj.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
            label = obj.optString("label").ifBlank { "?" },
            weight = obj.optInt("weight", 1).coerceIn(1, 5)
        )
    }
}

data class WheelConfig(
    val id: String,
    val title: String,
    val items: List<WheelItem>,
    val isBuiltIn: Boolean = false
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("isBuiltIn", isBuiltIn)
        put("items", JSONArray().apply { items.forEach { put(it.toJson()) } })
    }

    companion object {
        fun fromJson(obj: JSONObject): WheelConfig {
            val arr = obj.optJSONArray("items")
            val parsed = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        arr.optJSONObject(i)?.let { add(WheelItem.fromJson(it)) }
                    }
                }
            }
            return WheelConfig(
                id = obj.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                title = obj.optString("title").ifBlank { "Wheel" },
                items = parsed,
                isBuiltIn = obj.optBoolean("isBuiltIn", false)
            )
        }
    }
}

data class DecisionRecord(
    val id: String,
    val kind: DecisionKind,
    val title: String,
    val resultText: String,
    val detail: String,
    val timestampMs: Long
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("kind", kind.name)
        put("title", title)
        put("resultText", resultText)
        put("detail", detail)
        put("timestampMs", timestampMs)
    }

    companion object {
        fun fromJson(obj: JSONObject): DecisionRecord = DecisionRecord(
            id = obj.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
            kind = runCatching { DecisionKind.valueOf(obj.optString("kind")) }
                .getOrDefault(DecisionKind.WHEEL),
            title = obj.optString("title"),
            resultText = obj.optString("resultText"),
            detail = obj.optString("detail"),
            timestampMs = obj.optLong("timestampMs", System.currentTimeMillis())
        )
    }
}

/**
 * Pure decision math for weighted spin wheels and locked/unlocked polyhedral dice.
 */
object DecideEngine {
    val defaultRandom: Random by lazy { SecureRandom() }

    /**
     * Returns `[startDeg, sweepDeg]` pairs in `[0f, 360f]` relative to 12 o'clock (top = -90° in Canvas coordinates).
     */
    fun sliceRanges(items: List<WheelItem>): List<Pair<Float, Float>> {
        if (items.isEmpty()) return emptyList()
        val totalWeight = items.sumOf { it.clampedWeight() }.coerceAtLeast(1)
        val result = ArrayList<Pair<Float, Float>>(items.size)
        var cursor = 0f
        for (i in items.indices) {
            val sweep = if (i == items.lastIndex) {
                (360f - cursor).coerceAtLeast(0f)
            } else {
                360f * items[i].clampedWeight() / totalWeight.toFloat()
            }
            result.add(cursor to sweep)
            cursor += sweep
        }
        return result
    }

    fun pickWeightedIndex(items: List<WheelItem>, random: Random = defaultRandom): Int {
        if (items.isEmpty()) return -1
        val total = items.sumOf { it.clampedWeight() }
        if (total <= 0) return 0
        var target = random.nextInt(total)
        for (i in items.indices) {
            val w = items[i].clampedWeight()
            if (target < w) return i
            target -= w
        }
        return items.lastIndex
    }

    /**
     * Computes which slice index sits directly under the fixed 12-o'clock top pointer
     * when the wheel is rotated clockwise by [rotationDeg] degrees.
     */
    fun sliceIndexAtRotation(items: List<WheelItem>, rotationDeg: Float): Int {
        if (items.isEmpty()) return -1
        val ranges = sliceRanges(items)
        val pointerLocal = (((-rotationDeg) % 360f) + 360f) % 360f
        for (i in ranges.indices) {
            val (start, sweep) = ranges[i]
            val end = start + sweep
            if (pointerLocal >= start && (pointerLocal < end || i == ranges.lastIndex)) {
                return i
            }
        }
        return ranges.lastIndex
    }

    /**
     * Computes a strictly increasing clockwise target angle starting from [currentRotationDeg]
     * that completes at least [extraFullTurns] full turns and lands strictly inside the interior
     * `[0.18, 0.82]` of [targetIndex] so border ambiguity never happens.
     */
    fun computeWheelTargetAngle(
        currentRotationDeg: Float,
        items: List<WheelItem>,
        targetIndex: Int,
        extraFullTurns: Int = 6,
        random: Random = defaultRandom
    ): Float {
        if (items.isEmpty()) return currentRotationDeg
        val safeIdx = targetIndex.coerceIn(0, items.lastIndex)
        val (start, sweep) = sliceRanges(items)[safeIdx]
        val fraction = 0.18f + random.nextFloat() * 0.64f
        val localTarget = start + sweep * fraction
        val desiredMod = (((-localTarget) % 360f) + 360f) % 360f
        val currentMod = ((currentRotationDeg % 360f) + 360f) % 360f
        var delta = desiredMod - currentMod
        if (delta <= 0f) delta += 360f
        val turns = extraFullTurns.coerceAtLeast(1)
        return currentRotationDeg + turns * 360f + delta
    }

    fun rollDice(
        count: Int,
        dieType: DieType,
        lockedIndices: Set<Int> = emptySet(),
        existingValues: List<Int> = emptyList(),
        random: Random = defaultRandom
    ): List<Int> {
        val safeCount = count.coerceIn(1, 12)
        return List(safeCount) { index ->
            if (index in lockedIndices && index in existingValues.indices) {
                existingValues[index].coerceIn(1, dieType.sides)
            } else {
                random.nextInt(dieType.sides) + 1
            }
        }
    }

    fun flipCoins(count: Int, random: Random = defaultRandom): List<CoinSide> {
        val safeCount = count.coerceIn(1, 5)
        return List(safeCount) {
            if (random.nextBoolean()) CoinSide.HEADS else CoinSide.TAILS
        }
    }
}
