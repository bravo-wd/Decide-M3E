package com.m3e.decide.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.m3e.decide.data.DecideEngine
import com.m3e.decide.data.DecideStore
import com.m3e.decide.data.DecisionKind
import com.m3e.decide.data.DecisionRecord
import com.m3e.decide.data.DieType
import com.m3e.decide.haptics.DecideHaptics
import com.m3e.decide.ui.components.CtaButton
import com.m3e.decide.ui.components.OrionConnectedGroup
import com.m3e.decide.ui.components.OrionHeaderAction
import com.m3e.decide.ui.components.OrionStatHero
import com.m3e.decide.ui.components.PageHeader
import com.m3e.decide.ui.components.springClick
import com.m3e.decide.ui.theme.LocalStrings
import com.m3e.decide.ui.theme.PulseCurveShapes
import com.m3e.decide.util.RememberShakeEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

private val DiceCounts = listOf(1, 2, 3, 4, 6)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DiceScreen(
    isPageActive: Boolean,
    shakeToRoll: Boolean,
    isOledActive: Boolean,
    historyCount: Int,
    onOpenHistory: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    var dieType by remember { mutableStateOf(DieType.D6) }
    var dieCount by remember { mutableIntStateOf(2) }
    var values by remember { mutableStateOf(listOf(5, 3)) }
    var lockedIndices by remember { mutableStateOf(emptySet<Int>()) }
    var isRolling by remember { mutableStateOf(false) }
    var crestIndex by remember { mutableIntStateOf(0) }

    val tumbleScale = remember { Animatable(1f) }
    val tumbleTilt = remember { Animatable(0f) }

    val crestShapes = remember {
        listOf(
            MaterialShapes.Cookie6Sided,
            MaterialShapes.Gem,
            MaterialShapes.Flower,
            MaterialShapes.Clover4Leaf
        )
    }

    fun selectDieType(newType: DieType) {
        if (isRolling || newType == dieType) return
        DecideHaptics.lightTick(context)
        dieType = newType
        lockedIndices = emptySet()
        values = DecideEngine.rollDice(dieCount, newType)
    }

    fun selectDieCount(newCount: Int) {
        if (isRolling || newCount == dieCount) return
        DecideHaptics.lightTick(context)
        dieCount = newCount
        lockedIndices = lockedIndices.filter { it < newCount }.toSet()
        values = List(newCount) { i ->
            if (i in values.indices) values[i].coerceIn(1, dieType.sides)
            else DecideEngine.defaultRandom.nextInt(dieType.sides) + 1
        }
    }

    fun toggleLock(idx: Int) {
        if (isRolling) return
        val willLock = idx !in lockedIndices
        lockedIndices = if (willLock) lockedIndices + idx else lockedIndices - idx
        DecideHaptics.diceLock(context, willLock)
    }

    fun performRoll() {
        if (isRolling) return
        if (dieCount - lockedIndices.count { it < dieCount } <= 0) {
            lockedIndices = emptySet()
        }

        val currentLocked = lockedIndices
        val existingSnapshot = values
        val targetValues = DecideEngine.rollDice(
            count = dieCount,
            dieType = dieType,
            lockedIndices = currentLocked,
            existingValues = existingSnapshot
        )

        scope.launch {
            isRolling = true
            crestIndex = (crestIndex + 1) % crestShapes.size
            DecideHaptics.diceTumble(context, dieCount - currentLocked.size)
            try {
                val frameCount = 7
                for (step in 0 until frameCount) {
                    values = List(dieCount) { i ->
                        if (i in currentLocked && i in existingSnapshot.indices) {
                            existingSnapshot[i]
                        } else {
                            DecideEngine.defaultRandom.nextInt(dieType.sides) + 1
                        }
                    }
                    val tiltSign = if (step % 2 == 0) 1f else -1f
                    launch {
                        tumbleScale.snapTo(if (step % 2 == 0) 0.90f else 1.07f)
                        tumbleTilt.snapTo(tiltSign * (14f - step * 1.5f))
                    }
                    delay(58L + step * 8L)
                }

                values = targetValues
                launch {
                    tumbleTilt.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                    )
                }
                tumbleScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                )

                val sum = targetValues.sum()
                DecideStore.addRecord(
                    DecisionRecord(
                        id = UUID.randomUUID().toString(),
                        kind = DecisionKind.DICE,
                        title = "${dieCount}×${dieType.label}",
                        resultText = sum.toString(),
                        detail = if (dieCount > 1) targetValues.joinToString(" + ") else dieType.label,
                        timestampMs = System.currentTimeMillis()
                    )
                )
            } finally {
                isRolling = false
            }
        }
    }

    RememberShakeEffect(enabled = isPageActive && shakeToRoll && !isRolling) {
        performRoll()
    }

    val scrollState = rememberScrollState()
    val cardBg = if (isOledActive) Color.Black else cs.surfaceContainer
    val cardBorder = if (isOledActive) BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f)) else null
    val sum = values.sum()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(bottom = 86.dp)
    ) {
        PageHeader(
            title = strings.tabDice,
            crestShapes = crestShapes,
            crestIndex = crestIndex,
            crestIcon = Icons.Rounded.Casino,
            trailingAction = {
                OrionHeaderAction(
                    icon = Icons.Rounded.History,
                    contentDescription = strings.historyTitle,
                    showDot = historyCount > 0,
                    onClick = {
                        DecideHaptics.lightTick(context)
                        onOpenHistory()
                    }
                )
            }
        )

        // Die Type Selector (4 / 6 / 8 / 10 / 12 connected bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.dieTypeLabel,
                style = MaterialTheme.typography.labelLarge,
                color = cs.onSurfaceVariant
            )
            OrionConnectedGroup(
                items = DieType.entries,
                selected = dieType,
                label = { it.sides.toString() },
                enabled = !isRolling,
                onSelect = { selectDieType(it) },
                modifier = Modifier.weight(1f)
            )
        }

        // Dice Count Selector (Orion Connected ToggleGroup)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.dieCountLabel,
                style = MaterialTheme.typography.labelLarge,
                color = cs.onSurfaceVariant
            )
            OrionConnectedGroup(
                items = DiceCounts,
                selected = dieCount,
                label = { it.toString() },
                enabled = !isRolling,
                onSelect = { selectDieCount(it) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))

        // Dice Stage Card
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
                    .padding(vertical = 22.dp, horizontal = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val desiredTileSize = when (dieCount) {
                    1 -> 124.dp
                    2 -> 108.dp
                    3, 4 -> 96.dp
                    else -> 86.dp
                }
                val columns = when (dieCount) {
                    1 -> 1
                    2, 4 -> 2
                    else -> 3
                }
                val rows = values.chunked(columns)

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val gap = if (columns == 3) 12.dp else 14.dp
                    val dieTileSize = minOf(
                        desiredTileSize,
                        (maxWidth - gap * (columns - 1)) / columns
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(gap),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        var globalIndex = 0
                        rows.forEach { rowValues ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rowValues.forEach { faceValue ->
                                    val idx = globalIndex++
                                    val locked = idx in lockedIndices
                                    val tileModifier = if (locked) {
                                        Modifier
                                    } else {
                                        Modifier.graphicsLayer {
                                            scaleX = tumbleScale.value
                                            scaleY = tumbleScale.value
                                            rotationZ = tumbleTilt.value * (if (idx % 2 == 0) 1f else -1f)
                                        }
                                    }
                                    DieTile(
                                        value = faceValue,
                                        dieType = dieType,
                                        tileSize = dieTileSize,
                                        locked = locked,
                                        onClick = { toggleLock(idx) },
                                        modifier = tileModifier
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.diceTapToLockHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                    if (shakeToRoll) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Vibration,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = strings.shakeHint,
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.primary
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Orion-Store StatHero Result Summary + RvSystem Watermark & Badges
        OrionStatHero(
            caption = strings.diceTotalLabel,
            value = sum.toString(),
            detail = if (dieCount > 1) values.joinToString(" + ") else null,
            watermarkIcon = Icons.Rounded.Casino,
            badges = buildList {
                add("${dieCount}×${dieType.label}")
                if (lockedIndices.isNotEmpty()) {
                    add(strings.diceLockedBadge(lockedIndices.size))
                }
            },
            accentColor = cs.primary,
            isOledActive = isOledActive,
            trailing = {
                AnimatedVisibility(visible = lockedIndices.isNotEmpty()) {
                    FilledTonalIconButton(
                        onClick = {
                            DecideHaptics.diceLock(context, false)
                            lockedIndices = emptySet()
                        },
                        enabled = !isRolling,
                        shapes = IconButtonDefaults.shapes()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = strings.btnUnlockAll
                        )
                    }
                }
            }
        )

        Spacer(Modifier.height(14.dp))

        CtaButton(
            text = strings.btnRoll,
            icon = Icons.Rounded.Casino,
            loading = isRolling,
            onClick = {
                DecideHaptics.navClick(context)
                performRoll()
            },
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DieTile(
    value: Int,
    dieType: DieType,
    tileSize: Dp,
    locked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val shape: Shape = when (dieType) {
        DieType.D4 -> MaterialShapes.Triangle.toShape()
        DieType.D6 -> RoundedCornerShape(24.dp)
        DieType.D8 -> MaterialShapes.Diamond.toShape()
        DieType.D10 -> MaterialShapes.Cookie6Sided.toShape()
        DieType.D12 -> MaterialShapes.Pentagon.toShape()
    }

    val containerColor = if (locked) cs.primaryContainer else cs.surfaceContainerHighest
    val contentColor = if (locked) cs.onPrimaryContainer else cs.onSurface

    Box(
        modifier = modifier
            .size(tileSize)
            .springClick(shape = shape, onClick = onClick)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        if (locked) {
            Surface(
                shape = shape,
                color = Color.Transparent,
                border = BorderStroke(2.5.dp, cs.primary),
                modifier = Modifier.matchParentSize()
            ) {}
        }

        if (dieType == DieType.D6) {
            D6PipFace(
                value = value.coerceIn(1, 6),
                pipColor = contentColor,
                accentColor = cs.primary,
                modifier = Modifier
                    .matchParentSize()
                    .padding(tileSize * 0.21f)
            )
        } else {
            val d4OpticalTopPad = if (dieType == DieType.D4) tileSize * 0.14f else 0.dp
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = d4OpticalTopPad)
            ) {
                Text(
                    text = value.toString(),
                    style = if (tileSize >= 100.dp) {
                        MaterialTheme.typography.headlineLargeEmphasized
                    } else {
                        MaterialTheme.typography.headlineSmallEmphasized
                    }.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.ExtraBold,
                    color = contentColor
                )
                Text(
                    text = dieType.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.65f)
                )
            }
        }

        if (locked) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(cs.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = cs.onPrimary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun D6PipFace(
    value: Int,
    pipColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w / 2f, h / 2f)
        val tl = Offset(0f, 0f)
        val tr = Offset(w, 0f)
        val ml = Offset(0f, h / 2f)
        val mr = Offset(w, h / 2f)
        val bl = Offset(0f, h)
        val br = Offset(w, h)

        val baseRadius = (size.minDimension * 0.145f).coerceAtLeast(3.dp.toPx())
        val oneRadius = baseRadius * 1.45f

        val spots = when (value) {
            1 -> listOf(c)
            2 -> listOf(tr, bl)
            3 -> listOf(tr, c, bl)
            4 -> listOf(tl, tr, bl, br)
            5 -> listOf(tl, tr, c, bl, br)
            else -> listOf(tl, tr, ml, mr, bl, br)
        }

        spots.forEach { pos ->
            drawCircle(
                color = if (value == 1) accentColor else pipColor,
                radius = if (value == 1) oneRadius else baseRadius,
                center = pos
            )
        }
    }
}
