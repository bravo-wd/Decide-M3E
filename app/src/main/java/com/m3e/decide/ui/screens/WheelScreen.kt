package com.m3e.decide.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3e.decide.data.DecideEngine
import com.m3e.decide.data.DecideStore
import com.m3e.decide.data.DecisionKind
import com.m3e.decide.data.DecisionRecord
import com.m3e.decide.data.WheelConfig
import com.m3e.decide.data.WheelItem
import com.m3e.decide.haptics.DecideHaptics
import com.m3e.decide.ui.components.CtaButton
import com.m3e.decide.ui.components.PageHeader
import com.m3e.decide.ui.theme.LocalStrings
import com.m3e.decide.ui.theme.PulseCurveShapes
import com.m3e.decide.ui.theme.isLight
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private data class SliceColorPair(val fill: Color, val onFill: Color)

private val LightWheelPalette = listOf(
    SliceColorPair(Color(0xFFE1E0FF), Color(0xFF1A1966)), // Soft Indigo
    SliceColorPair(Color(0xFFCDE8FF), Color(0xFF002B42)), // Sky Blue
    SliceColorPair(Color(0xFFCCFE82), Color(0xFF213600)), // Expressive Lime
    SliceColorPair(Color(0xFFFFD9DF), Color(0xFF4A0C1D)), // Rose Pink
    SliceColorPair(Color(0xFFFFE0B2), Color(0xFF422600)), // Warm Apricot
    SliceColorPair(Color(0xFFBDF5DB), Color(0xFF003320)), // Mint Sage
    SliceColorPair(Color(0xFFF0D9FF), Color(0xFF361254)), // Lilac
    SliceColorPair(Color(0xFFFFE5A8), Color(0xFF3E2C00))  // Honey
)

private val DarkWheelPalette = listOf(
    SliceColorPair(Color(0xFF34358A), Color(0xFFEAE9FF)),
    SliceColorPair(Color(0xFF144A6E), Color(0xFFD6EEFF)),
    SliceColorPair(Color(0xFF335418), Color(0xFFD9FFAF)),
    SliceColorPair(Color(0xFF6B2337), Color(0xFFFFD9E2)),
    SliceColorPair(Color(0xFF664212), Color(0xFFFFE4BE)),
    SliceColorPair(Color(0xFF14543B), Color(0xFFC5FAE0)),
    SliceColorPair(Color(0xFF532875), Color(0xFFF2DCFF)),
    SliceColorPair(Color(0xFF5C4710), Color(0xFFFFEAA8))
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WheelScreen(
    wheels: List<WheelConfig>,
    selectedWheelId: String,
    noRepeatMode: Boolean,
    isOledActive: Boolean,
    historyCount: Int,
    onSelectWheel: (String) -> Unit,
    onSaveWheel: (WheelConfig) -> Unit,
    onDeleteWheel: (String) -> Unit,
    onOpenHistory: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()

    val currentWheel = remember(wheels, selectedWheelId) {
        wheels.firstOrNull { it.id == selectedWheelId } ?: wheels.first()
    }

    // Track eliminated item IDs per wheel when noRepeatMode is enabled
    val eliminatedMap = remember { mutableStateMapOf<String, Set<String>>() }
    val pendingEliminateMap = remember { mutableStateMapOf<String, String?>() }
    val eliminatedIds = eliminatedMap[currentWheel.id].orEmpty()

    val activeItems = remember(currentWheel, noRepeatMode, eliminatedIds) {
        if (!noRepeatMode || eliminatedIds.isEmpty()) {
            currentWheel.items
        } else {
            val remaining = currentWheel.items.filterNot { it.id in eliminatedIds }
            if (remaining.size >= 2) remaining else currentWheel.items
        }
    }

    // Reset stale pending/eliminated state when noRepeatMode turns off
    LaunchedEffect(noRepeatMode) {
        if (!noRepeatMode) {
            pendingEliminateMap.clear()
            eliminatedMap.clear()
        }
    }

    val rotationAnim = remember { Animatable(0f) }
    val pointerKickAnim = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastWinner by remember(currentWheel.id) { mutableStateOf<Pair<WheelItem, SliceColorPair>?>(null) }
    var crestIndex by remember { mutableIntStateOf(0) }

    var editingWheel by remember { mutableStateOf<WheelConfig?>(null) }
    var isCreatingNew by remember { mutableStateOf(false) }

    val crestShapes = remember {
        listOf(
            MaterialShapes.Sunny,
            MaterialShapes.Clover8Leaf,
            MaterialShapes.Cookie9Sided,
            MaterialShapes.Burst
        )
    }

    val palette = if (cs.isLight) LightWheelPalette else DarkWheelPalette
    val sliceColors = remember(activeItems.size, cs.isLight) {
        List(activeItems.size) { idx ->
            // Prevent adjacent first/last collision if size % palette.size == 1
            val colorIdx = if (idx == activeItems.lastIndex && idx > 0 && idx % palette.size == 0) {
                1
            } else {
                idx % palette.size
            }
            palette[colorIdx]
        }
    }

    // Observe rotation crossings for crisp wideband LRA ticks and mechanical pointer kick
    LaunchedEffect(activeItems) {
        var prevIndex = DecideEngine.sliceIndexAtRotation(activeItems, rotationAnim.value)
        var lastTickTime = 0L
        snapshotFlow { rotationAnim.value }
            .distinctUntilChanged()
            .collect { deg ->
                val cur = DecideEngine.sliceIndexAtRotation(activeItems, deg)
                if (cur != prevIndex && cur >= 0) {
                    prevIndex = cur
                    val now = android.os.SystemClock.uptimeMillis()
                    if (now - lastTickTime >= 22L) {
                        val dt = (now - lastTickTime).coerceAtLeast(22L)
                        lastTickTime = now
                        val speedFactor = (140f / dt.toFloat()).coerceIn(0.15f, 1f)
                        DecideHaptics.wheelTick(context, speedFactor)
                    }
                    scope.launch {
                        pointerKickAnim.snapTo(-18f)
                        pointerKickAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            }
    }

    fun launchSpin(extraVelocityTurns: Int = 0) {
        if (isSpinning) return
        val pendingId = pendingEliminateMap.remove(currentWheel.id)
        if (noRepeatMode && pendingId != null) {
            val updated = (eliminatedMap[currentWheel.id].orEmpty()) + pendingId
            val remCount = currentWheel.items.count { it.id !in updated }
            if (remCount < 2) {
                eliminatedMap[currentWheel.id] = emptySet()
                onShowToast(strings.poolExhaustedReset)
            } else {
                eliminatedMap[currentWheel.id] = updated
            }
        }

        val currentEliminated = eliminatedMap[currentWheel.id].orEmpty()
        val itemsForSpin = if (noRepeatMode && currentEliminated.isNotEmpty()) {
            val rem = currentWheel.items.filterNot { it.id in currentEliminated }
            if (rem.size < 2) {
                eliminatedMap[currentWheel.id] = emptySet()
                onShowToast(strings.poolExhaustedReset)
                currentWheel.items
            } else {
                rem
            }
        } else {
            currentWheel.items
        }
        if (itemsForSpin.isEmpty()) return

        val pickedIdx = DecideEngine.pickWeightedIndex(itemsForSpin)
        if (pickedIdx !in itemsForSpin.indices) return
        val winner = itemsForSpin[pickedIdx]
        val paletteIdx = if (pickedIdx == itemsForSpin.lastIndex && pickedIdx > 0 && pickedIdx % palette.size == 0) 1 else pickedIdx % palette.size
        val winnerColor = palette[paletteIdx]

        val startDeg = rotationAnim.value
        val turns = (5 + DecideEngine.defaultRandom.nextInt(3) + extraVelocityTurns).coerceIn(5, 9)
        val targetDeg = DecideEngine.computeWheelTargetAngle(
            currentRotationDeg = startDeg,
            items = itemsForSpin,
            targetIndex = pickedIdx,
            extraFullTurns = turns
        )
        val durationMs = 3600 + DecideEngine.defaultRandom.nextInt(700)

        scope.launch {
            isSpinning = true
            crestIndex = (crestIndex + 1) % crestShapes.size
            try {
                rotationAnim.animateTo(
                    targetValue = targetDeg,
                    animationSpec = tween(
                        durationMillis = durationMs,
                        easing = CubicBezierEasing(0.10f, 0.88f, 0.18f, 1.0f)
                    )
                )
                lastWinner = winner to winnerColor
                DecideHaptics.wheelWin(context)
                DecideStore.addRecord(
                    DecisionRecord(
                        id = UUID.randomUUID().toString(),
                        kind = DecisionKind.WHEEL,
                        title = currentWheel.title,
                        resultText = winner.label,
                        detail = if (winner.clampedWeight() > 1) "${winner.clampedWeight()}x" else "",
                        timestampMs = System.currentTimeMillis()
                    )
                )
                if (noRepeatMode) {
                    // Defer removing this slice until the next spin starts so the pointer stays on the winning slice
                    pendingEliminateMap[currentWheel.id] = winner.id
                }
            } finally {
                isSpinning = false
            }
        }
    }

    val scrollState = rememberScrollState()
    val cardBg = if (isOledActive) Color.Black else cs.surfaceContainerLow
    val cardBorder = if (isOledActive) BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.55f)) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(bottom = 84.dp)
    ) {
        PageHeader(
            title = strings.tabWheel,
            crestShapes = crestShapes,
            crestIndex = crestIndex,
            crestIcon = Icons.Rounded.DonutLarge,
            trailingAction = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        DecideHaptics.lightTick(context)
                        isCreatingNew = false
                        editingWheel = currentWheel
                    }, enabled = !isSpinning) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = strings.btnEditWheel,
                            tint = cs.onSurfaceVariant
                        )
                    }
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
            }
        )

        // Preset Wheel Selector Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(wheels, key = { it.id }) { wheel ->
                val selected = wheel.id == currentWheel.id
                FilterChip(
                    selected = selected,
                    onClick = {
                        if (!isSpinning) {
                            DecideHaptics.lightTick(context)
                            onSelectWheel(wheel.id)
                        }
                    },
                    label = {
                        Text(
                            text = wheel.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = cs.primaryContainer,
                        selectedLabelColor = cs.onPrimaryContainer
                    )
                )
            }

            item {
                FilterChip(
                    selected = false,
                    onClick = {
                        if (!isSpinning) {
                            DecideHaptics.lightTick(context)
                            isCreatingNew = true
                            editingWheel = WheelConfig(
                                id = UUID.randomUUID().toString(),
                                title = "",
                                items = listOf(
                                    WheelItem(UUID.randomUUID().toString(), ""),
                                    WheelItem(UUID.randomUUID().toString(), "")
                                ),
                                isBuiltIn = false
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(strings.btnNewWheel) },
                    shape = CircleShape
                )
            }
        }

        // Elimination pool status row if active
        if (noRepeatMode && (eliminatedIds.isNotEmpty() || pendingEliminateMap[currentWheel.id] != null)) {
            val pendingCount = if (pendingEliminateMap[currentWheel.id] != null && pendingEliminateMap[currentWheel.id] !in eliminatedIds) 1 else 0
            val remaining = (currentWheel.items.count { it.id !in eliminatedIds } - pendingCount).coerceAtLeast(0)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.poolRemaining(remaining, currentWheel.items.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.primary
                )
                TextButton(
                    onClick = {
                        DecideHaptics.lightTick(context)
                        eliminatedMap[currentWheel.id] = emptySet()
                        pendingEliminateMap.remove(currentWheel.id)
                    },
                    enabled = !isSpinning,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(strings.btnResetPool, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Main Spin Wheel Hero Card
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
                    .padding(vertical = 18.dp, horizontal = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(296.dp),
                    contentAlignment = Alignment.Center
                ) {
                    var cumulativeDrag by remember { mutableStateOf(0f) }

                    SpinWheelCanvas(
                        items = activeItems,
                        sliceColors = sliceColors,
                        rotationDeg = rotationAnim.value,
                        rimColor = cs.surfaceContainerHighest,
                        dividerColor = cs.surface,
                        modifier = Modifier
                            .size(278.dp)
                            .align(Alignment.BottomCenter)
                            .pointerInput(isSpinning, activeItems) {
                                if (isSpinning) return@pointerInput
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val minHubRadiusPx = 30.dp.toPx()
                                detectDragGestures(
                                    onDragStart = { cumulativeDrag = 0f },
                                    onDragEnd = {
                                        if (cumulativeDrag > 22f) {
                                            launchSpin(extraVelocityTurns = if (cumulativeDrag > 90f) 2 else 0)
                                        }
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val prevX = change.position.x - dragAmount.x - cx
                                        val prevY = change.position.y - dragAmount.y - cy
                                        val curX = change.position.x - cx
                                        val curY = change.position.y - cy
                                        // Ignore near-center touches where angle jumps rapidly
                                        if (kotlin.math.hypot(curX, curY) < minHubRadiusPx) return@detectDragGestures
                                        val a1 = atan2(prevY, prevX)
                                        val a2 = atan2(curY, curX)
                                        var dDeg = ((a2 - a1) * (180.0 / PI)).toFloat()
                                        if (dDeg > 180f) dDeg -= 360f
                                        if (dDeg < -180f) dDeg += 360f
                                        // One-way clockwise ratchet: disallow counter-clockwise rotation
                                        if (dDeg > 0f) {
                                            cumulativeDrag += dDeg
                                            scope.launch {
                                                rotationAnim.snapTo(rotationAnim.value + dDeg)
                                            }
                                        }
                                    }
                                )
                            }
                    )

                    // 12 o'clock spring-animated M3E pointer
                    WheelPointer(
                        kickDeg = pointerKickAnim.value,
                        fillColor = cs.primary,
                        strokeColor = cs.surface,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = 2.dp)
                    )

                    // Center Cookie9Sided spin hub button
                    val hubColor = cs.surfaceContainerLowest
                    val hubTextColor = cs.primary
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 111.dp)
                            .size(56.dp)
                            .clip(MaterialShapes.Cookie9Sided.toShape())
                            .background(hubColor)
                            .clickable(enabled = !isSpinning) {
                                DecideHaptics.navClick(context)
                                launchSpin()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.spinGoShort,
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            fontWeight = FontWeight.ExtraBold,
                            color = hubTextColor
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.wheelTapOrSwipe,
                    style = MaterialTheme.typography.labelMedium,
                    color = cs.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Winner Result Card
        AnimatedVisibility(
            visible = lastWinner != null,
            enter = fadeIn() + scaleIn(initialScale = 0.94f)
        ) {
            lastWinner?.let { (item, colorPair) ->
                Surface(
                    shape = PulseCurveShapes.CardRound,
                    color = cardBg,
                    border = BorderStroke(
                        1.dp,
                        if (isOledActive) cs.outline.copy(alpha = 0.45f) else cs.primary.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(MaterialShapes.Clover4Leaf.toShape())
                                .background(colorPair.fill),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(colorPair.onFill)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.wheelResultTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onSurfaceVariant
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.headlineSmallEmphasized,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                DecideHaptics.lightTick(context)
                                launchSpin()
                            },
                            enabled = !isSpinning
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = strings.btnSpinAgain,
                                tint = cs.primary
                            )
                        }
                    }
                }
            }
        }

        // Primary CTA Button
        CtaButton(
            text = if (lastWinner != null) strings.btnSpinAgain else strings.btnSpin,
            icon = Icons.Rounded.DonutLarge,
            loading = isSpinning,
            onClick = {
                DecideHaptics.navClick(context)
                launchSpin()
            },
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }

    editingWheel?.let { target ->
        WheelEditorSheet(
            initialWheel = target,
            isNew = isCreatingNew,
            canDelete = !isCreatingNew && wheels.size > 1,
            onDismiss = { editingWheel = null },
            onSave = { updated ->
                onSaveWheel(updated)
                eliminatedMap[updated.id] = emptySet()
                pendingEliminateMap.remove(updated.id)
                editingWheel = null
            },
            onDelete = {
                onDeleteWheel(target.id)
                editingWheel = null
                onShowToast(strings.wheelDeleted)
            }
        )
    }
}

@Composable
private fun SpinWheelCanvas(
    items: List<WheelItem>,
    sliceColors: List<SliceColorPair>,
    rotationDeg: Float,
    rimColor: Color,
    dividerColor: Color,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val textSizePx = with(density) { 14.dp.toPx() }
    val ranges = remember(items) { DecideEngine.sliceRanges(items) }

    val textPaint = remember(textSizePx) {
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = textSizePx
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
    }

    Canvas(modifier = modifier) {
        val diameter = size.minDimension
        val radius = diameter / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val wheelRadius = radius - 6.dp.toPx()
        val topLeft = Offset(center.x - wheelRadius, center.y - wheelRadius)
        val arcSize = Size(wheelRadius * 2f, wheelRadius * 2f)

        // Subtle flat M3E outer rim
        drawCircle(
            color = rimColor,
            radius = radius,
            center = center
        )

        rotate(degrees = rotationDeg, pivot = center) {
            for (i in items.indices) {
                val (startRel, sweep) = ranges[i]
                val colorPair = sliceColors[i % sliceColors.size]
                val canvasStart = startRel - 90f

                drawArc(
                    color = colorPair.fill,
                    startAngle = canvasStart,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = arcSize
                )

                // Crisp divider radial line
                val rad = (canvasStart * PI / 180.0).toFloat()
                drawLine(
                    color = dividerColor,
                    start = center,
                    end = Offset(
                        center.x + wheelRadius * cos(rad),
                        center.y + wheelRadius * sin(rad)
                    ),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Inner ring divider & outer wheel stroke
            drawCircle(
                color = dividerColor,
                radius = wheelRadius,
                center = center,
                style = Stroke(width = 2.5.dp.toPx())
            )

            // Draw slice labels along bisectors
            for (i in items.indices) {
                val (startRel, sweep) = ranges[i]
                val colorPair = sliceColors[i % sliceColors.size]
                val midAngle = startRel + sweep / 2f - 90f
                val maxLabelWidth = wheelRadius * 0.56f
                textPaint.color = colorPair.onFill.toArgb()
                val rawLabel = if (items[i].clampedWeight() > 1) {
                    "${items[i].label} ·${items[i].clampedWeight()}x"
                } else {
                    items[i].label
                }
                val ellipsized = TextUtils.ellipsize(
                    rawLabel,
                    textPaint,
                    maxLabelWidth,
                    TextUtils.TruncateAt.END
                ).toString()

                val nativeCanvas = drawContext.canvas.nativeCanvas
                nativeCanvas.save()
                nativeCanvas.rotate(midAngle, center.x, center.y)
                val fontMetrics = textPaint.fontMetrics
                val textY = center.y - (fontMetrics.ascent + fontMetrics.descent) / 2f
                nativeCanvas.drawText(
                    ellipsized,
                    center.x + wheelRadius * 0.86f,
                    textY,
                    textPaint
                )
                nativeCanvas.restore()
            }
        }
    }
}

@Composable
private fun WheelPointer(
    kickDeg: Float,
    fillColor: Color,
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 28.dp, height = 32.dp)
            .graphicsLayer {
                rotationZ = kickDeg
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.2f)
            }
    ) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w / 2f, h)
            lineTo(w * 0.12f, h * 0.28f)
            quadraticTo(w / 2f, -h * 0.05f, w * 0.88f, h * 0.28f)
            close()
        }
        drawPath(path = path, color = strokeColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
        drawPath(path = path, color = fillColor)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WheelEditorSheet(
    initialWheel: WheelConfig,
    isNew: Boolean,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (WheelConfig) -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember(initialWheel.id) { mutableStateOf(initialWheel.title) }
    val draftItems = remember(initialWheel.id) {
        mutableStateListOf<WheelItem>().apply { addAll(initialWheel.items) }
    }
    var validationError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = PulseCurveShapes.SheetTop,
        containerColor = cs.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isNew) strings.editorNewTitle else strings.editorEditTitle,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = cs.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (canDelete) {
                    TextButton(onClick = {
                        DecideHaptics.lightTick(context)
                        onDelete()
                    }) {
                        Text(
                            text = strings.editorDeleteWheel,
                            color = cs.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(strings.editorWheelName) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(draftItems, key = { _, item -> item.id }) { idx, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = item.label,
                            onValueChange = { newText ->
                                validationError = false
                                draftItems[idx] = item.copy(label = newText)
                            },
                            placeholder = { Text("${strings.editorItemPlaceholder} ${idx + 1}") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )

                        // Cycle weight 1x -> 2x -> 3x -> 1x
                        Surface(
                            shape = CircleShape,
                            color = if (item.weight > 1) cs.primaryContainer else cs.surfaceContainerHigh,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    DecideHaptics.lightTick(context)
                                    val nextW = when (item.weight) {
                                        1 -> 2
                                        2 -> 3
                                        else -> 1
                                    }
                                    draftItems[idx] = item.copy(weight = nextW)
                                }
                        ) {
                            Text(
                                text = "${item.clampedWeight()}x",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (item.weight > 1) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (draftItems.size > 2) {
                                    DecideHaptics.lightTick(context)
                                    draftItems.removeAt(idx)
                                }
                            },
                            enabled = draftItems.size > 2
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = if (draftItems.size > 2) cs.error else cs.outlineVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        DecideHaptics.lightTick(context)
                        draftItems.add(WheelItem(UUID.randomUUID().toString(), ""))
                    },
                    enabled = draftItems.size < 16
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.editorAddItem)
                }

                if (validationError) {
                    Text(
                        text = strings.editorNeedTwoItems,
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.error
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            CtaButton(
                text = strings.editorSave,
                onClick = {
                    val cleaned = draftItems
                        .map { it.copy(label = it.label.trim()) }
                        .filter { it.label.isNotEmpty() }
                    if (cleaned.size < 2) {
                        validationError = true
                        return@CtaButton
                    }
                    DecideHaptics.navClick(context)
                    val safeTitle = title.trim().ifEmpty {
                        if (strings.isEnglish) "Custom Wheel" else "自定义转盘"
                    }
                    onSave(
                        initialWheel.copy(
                            title = safeTitle,
                            items = cleaned
                        )
                    )
                }
            )
        }
    }
}
