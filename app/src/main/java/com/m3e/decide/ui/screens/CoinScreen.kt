package com.m3e.decide.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3e.decide.data.CoinSide
import com.m3e.decide.data.DecideEngine
import com.m3e.decide.data.DecideStore
import com.m3e.decide.data.DecisionKind
import com.m3e.decide.data.DecisionRecord
import com.m3e.decide.haptics.DecideHaptics
import com.m3e.decide.ui.components.CtaButton
import com.m3e.decide.ui.components.PageHeader
import com.m3e.decide.ui.theme.CoinPresetSpec
import com.m3e.decide.ui.theme.LocalStrings
import com.m3e.decide.ui.theme.PulseCurveShapes
import com.m3e.decide.util.RememberShakeEffect
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CoinCounts = listOf(1, 2, 3)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CoinScreen(
    isPageActive: Boolean,
    shakeToRoll: Boolean,
    isOledActive: Boolean,
    historyCount: Int,
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var presetId by remember { mutableStateOf(strings.coinPresets.first().id) }
    val activePreset = remember(strings, presetId) {
        strings.coinPresets.firstOrNull { it.id == presetId } ?: strings.coinPresets.first()
    }

    var coinCount by remember { mutableIntStateOf(1) }
    var sides by remember { mutableStateOf(listOf(CoinSide.HEADS)) }
    var isFlipping by remember { mutableStateOf(false) }
    var crestIndex by remember { mutableIntStateOf(0) }

    var headsTotal by remember { mutableIntStateOf(0) }
    var tailsTotal by remember { mutableIntStateOf(0) }

    // Per-coin rotation angles so 2-3 coins settle onto distinct target parities cleanly
    val flipProgress = remember { Animatable(1f) }
    var startAngles by remember { mutableStateOf(listOf(0f, 0f, 0f)) }
    var targetAngles by remember { mutableStateOf(listOf(0f, 0f, 0f)) }
    var currentAngles by remember { mutableStateOf(listOf(0f, 0f, 0f)) }

    val crestShapes = remember {
        listOf(
            MaterialShapes.Sunny,
            MaterialShapes.Cookie9Sided,
            MaterialShapes.Flower,
            MaterialShapes.Clover8Leaf
        )
    }

    fun selectCoinCount(newCount: Int) {
        if (isFlipping || newCount == coinCount) return
        DecideHaptics.lightTick(context)
        coinCount = newCount
        val rolled = DecideEngine.flipCoins(newCount)
        sides = rolled
        val snapped = List(3) { idx ->
            if (idx < rolled.size && rolled[idx] == CoinSide.TAILS) 180f else 0f
        }
        startAngles = snapped
        targetAngles = snapped
        currentAngles = snapped
    }

    fun performFlip() {
        if (isFlipping) return
        val outcome = DecideEngine.flipCoins(coinCount)
        val initialAngles = List(3) { idx ->
            if (idx < sides.size && sides[idx] == CoinSide.TAILS) 180f else 0f
        }
        val extraTurnsBase = 5 + DecideEngine.defaultRandom.nextInt(2)
        val finalTargets = List(3) { idx ->
            val targetSide = outcome.getOrElse(idx) { CoinSide.HEADS }
            val turns = extraTurnsBase + idx
            val parity = if (targetSide == CoinSide.TAILS) 180f else 0f
            turns * 360f + parity
        }

        startAngles = initialAngles
        targetAngles = finalTargets

        scope.launch {
            isFlipping = true
            crestIndex = (crestIndex + 1) % crestShapes.size
            DecideHaptics.coinFlick(context)
            try {
                flipProgress.snapTo(0f)
                flipProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 880,
                        easing = CubicBezierEasing(0.18f, 0.78f, 0.24f, 1.0f)
                    )
                )
                sides = outcome
                currentAngles = finalTargets
                headsTotal += outcome.count { it == CoinSide.HEADS }
                tailsTotal += outcome.count { it == CoinSide.TAILS }
                DecideHaptics.coinLand(context)

                val resultSummary = if (coinCount == 1) {
                    if (outcome.first() == CoinSide.HEADS) activePreset.headsLabel else activePreset.tailsLabel
                } else {
                    val hCount = outcome.count { it == CoinSide.HEADS }
                    val tCount = outcome.size - hCount
                    "$hCount ${activePreset.headsShort} · $tCount ${activePreset.tailsShort}"
                }
                val detailText = if (coinCount > 1) {
                    outcome.joinToString(" · ") {
                        if (it == CoinSide.HEADS) activePreset.headsShort else activePreset.tailsShort
                    }
                } else {
                    activePreset.chipLabel
                }

                DecideStore.addRecord(
                    DecisionRecord(
                        id = UUID.randomUUID().toString(),
                        kind = DecisionKind.COIN,
                        title = "${coinCount}×${strings.tabCoin}",
                        resultText = resultSummary,
                        detail = detailText,
                        timestampMs = System.currentTimeMillis()
                    )
                )
            } finally {
                isFlipping = false
            }
        }
    }

    RememberShakeEffect(enabled = isPageActive && shakeToRoll && !isFlipping) {
        performFlip()
    }

    val scrollState = rememberScrollState()
    val cardBg = if (isOledActive) Color.Black else cs.surfaceContainerLow
    val cardBorder = if (isOledActive) BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f)) else null

    val latestSummary = if (sides.size == 1) {
        if (sides.first() == CoinSide.HEADS) activePreset.headsLabel else activePreset.tailsLabel
    } else {
        val hCount = sides.count { it == CoinSide.HEADS }
        val tCount = sides.size - hCount
        "$hCount ${activePreset.headsLabel} · $tCount ${activePreset.tailsLabel}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(bottom = 84.dp)
    ) {
        PageHeader(
            title = strings.tabCoin,
            crestShapes = crestShapes,
            crestIndex = crestIndex,
            crestIcon = Icons.Rounded.MonetizationOn,
            trailingAction = {
                Box {
                    IconButton(onClick = {
                        DecideHaptics.lightTick(context)
                        onOpenHistory()
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = strings.historyTitle,
                            tint = cs.onSurfaceVariant
                        )
                    }
                    if (historyCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 10.dp, end = 10.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(cs.primary)
                        )
                    }
                }
            }
        )

        // Preset Face Labels
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(strings.coinPresets, key = { it.id }) { preset ->
                val selected = preset.id == activePreset.id
                FilterChip(
                    selected = selected,
                    onClick = {
                        if (!isFlipping) {
                            DecideHaptics.lightTick(context)
                            presetId = preset.id
                        }
                    },
                    label = {
                        Text(
                            text = preset.chipLabel,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = cs.primaryContainer,
                        selectedLabelColor = cs.onPrimaryContainer
                    )
                )
            }
        }

        // Coin Count Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.coinCountLabel,
                style = MaterialTheme.typography.labelLarge,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(end = 4.dp)
            )
            CoinCounts.forEach { count ->
                val selected = count == coinCount
                Surface(
                    shape = CircleShape,
                    color = if (selected) cs.secondaryContainer else cs.surfaceContainerHigh,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { selectCoinCount(count) }
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) cs.onSecondaryContainer else cs.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Coin Flip Stage Card
        Surface(
            shape = PulseCurveShapes.CardRound,
            color = cardBg,
            border = cardBorder,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isFlipping) { performFlip() }
                    .padding(vertical = 30.dp, horizontal = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val prog = flipProgress.value
                val jumpArc = if (isFlipping) -sin(prog * PI).toFloat() * 40f * density else 0f
                val jumpScale = if (isFlipping) 1f + sin(prog * PI).toFloat() * 0.14f else 1f

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val gap = if (coinCount == 3) 12.dp else 16.dp
                    val desired = when (coinCount) {
                        1 -> 178.dp
                        2 -> 124.dp
                        else -> 92.dp
                    }
                    val coinSize = minOf(desired, (maxWidth - gap * (coinCount - 1)) / coinCount)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (idx in 0 until coinCount) {
                            val sA = startAngles.getOrElse(idx) { 0f }
                            val tA = targetAngles.getOrElse(idx) { 0f }
                            val angle = if (isFlipping) {
                                sA + (tA - sA) * prog
                            } else {
                                if (sides.getOrElse(idx) { CoinSide.HEADS } == CoinSide.TAILS) 180f else 0f
                            }

                            CoinDisc(
                                angleDeg = angle,
                                coinSize = coinSize,
                                preset = activePreset,
                                density = density,
                                jumpY = jumpArc,
                                jumpScale = jumpScale
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = null,
                        tint = if (shakeToRoll) cs.primary else cs.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = strings.coinTapToFlipHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Result & Tally Card
        Surface(
            shape = PulseCurveShapes.CardRound,
            color = cardBg,
            border = cardBorder,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.coinResultTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                    Text(
                        text = latestSummary,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (headsTotal + tailsTotal > 0) {
                        Text(
                            text = strings.coinSessionStats(headsTotal, tailsTotal),
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = cs.primary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = headsTotal + tailsTotal > 0) {
                    TextButton(
                        onClick = {
                            DecideHaptics.lightTick(context)
                            headsTotal = 0
                            tailsTotal = 0
                        },
                        enabled = !isFlipping
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(strings.coinResetStats)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        CtaButton(
            text = strings.btnFlipCoin,
            icon = Icons.Rounded.MonetizationOn,
            loading = isFlipping,
            onClick = { performFlip() },
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CoinDisc(
    angleDeg: Float,
    coinSize: Dp,
    preset: CoinPresetSpec,
    density: Float,
    jumpY: Float,
    jumpScale: Float
) {
    val cs = MaterialTheme.colorScheme
    val isHeadsVisible = cos(angleDeg * PI / 180.0) >= 0.0

    val outerBg = if (isHeadsVisible) cs.primaryContainer else cs.tertiaryContainer
    val rimColor = if (isHeadsVisible) cs.primary else cs.tertiary
    val emblemBg = if (isHeadsVisible) cs.primary else cs.tertiary
    val emblemFg = if (isHeadsVisible) cs.onPrimary else cs.onTertiary
    val emblemShape = if (isHeadsVisible) {
        MaterialShapes.Cookie12Sided.toShape()
    } else {
        MaterialShapes.Clover8Leaf.toShape()
    }
    val glyphText = if (isHeadsVisible) preset.headsShort else preset.tailsShort

    Surface(
        shape = CircleShape,
        color = outerBg,
        border = BorderStroke(3.dp, rimColor),
        modifier = Modifier
            .requiredSize(coinSize)
            .graphicsLayer {
                rotationX = angleDeg
                translationY = jumpY
                scaleX = jumpScale
                scaleY = jumpScale
                cameraDistance = 14f * density
            }
    ) {
        // Counter-rotate inner face when past 90deg so the back side reads right-side up
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (!isHeadsVisible) {
                        rotationX = 180f
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(coinSize * 0.72f)
                    .clip(emblemShape)
                    .background(emblemBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = glyphText,
                    fontSize = (coinSize.value * 0.30f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = emblemFg,
                    maxLines = 1
                )
            }
        }
    }
}
