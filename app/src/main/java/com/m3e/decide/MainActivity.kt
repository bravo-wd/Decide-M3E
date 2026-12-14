package com.m3e.decide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.m3e.decide.data.DecideStore
import com.m3e.decide.haptics.DecideHaptics
import com.m3e.decide.ui.components.MorphBlob
import com.m3e.decide.ui.screens.CoinScreen
import com.m3e.decide.ui.screens.DiceScreen
import com.m3e.decide.ui.screens.HistorySheet
import com.m3e.decide.ui.screens.SettingsScreen
import com.m3e.decide.ui.screens.WheelScreen
import com.m3e.decide.ui.theme.DecideTheme
import com.m3e.decide.ui.theme.LocalStrings
import com.m3e.decide.ui.theme.PulseCurveShapes
import com.m3e.decide.ui.theme.isLight
import com.m3e.decide.util.WindowPrefs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class OrionToastState(
    val id: Int,
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowPrefs.preferHighRefreshRate(this)
        DecideStore.init(this)

        setContent {
            val colorSeed by DecideStore.colorSeed.collectAsState()
            val themeMode by DecideStore.themeMode.collectAsState()
            val isOled by DecideStore.isOled.collectAsState()
            val appLanguage by DecideStore.appLanguage.collectAsState()

            DecideTheme(
                colorSeed = colorSeed,
                themeMode = themeMode,
                isOled = isOled,
                appLanguage = appLanguage
            ) {
                val view = LocalView.current
                val isLightTheme = MaterialTheme.colorScheme.isLight
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = isLightTheme
                    controller.isAppearanceLightNavigationBars = isLightTheme
                }

                DecideAppShell()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DecideAppShell() {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()

    val wheels by DecideStore.wheels.collectAsState()
    val selectedWheelId by DecideStore.selectedWheelId.collectAsState()
    val history by DecideStore.history.collectAsState()
    val hapticsEnabled by DecideStore.hapticsEnabled.collectAsState()
    val shakeToRoll by DecideStore.shakeToRoll.collectAsState()
    val noRepeatMode by DecideStore.noRepeatMode.collectAsState()
    val themeMode by DecideStore.themeMode.collectAsState()
    val isOled by DecideStore.isOled.collectAsState()
    val isOledActive = isOled && !MaterialTheme.colorScheme.isLight
    val colorSeed by DecideStore.colorSeed.collectAsState()
    val appLanguage by DecideStore.appLanguage.collectAsState()

    var showHistorySheet by remember { mutableStateOf(false) }

    var toastCounter by remember { mutableIntStateOf(0) }
    var activeToast by remember { mutableStateOf<OrionToastState?>(null) }

    fun showToast(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        toastCounter += 1
        activeToast = OrionToastState(
            id = toastCounter,
            message = message,
            actionLabel = actionLabel,
            onAction = onAction
        )
    }

    LaunchedEffect(activeToast?.id) {
        val current = activeToast ?: return@LaunchedEffect
        val duration = if (current.actionLabel != null) 2800L else 1500L
        delay(duration)
        if (activeToast?.id == current.id) {
            activeToast = null
        }
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 4 })
    val activePage by remember { derivedStateOf { pagerState.currentPage } }
    var dockVisible by remember { mutableStateOf(true) }

    LaunchedEffect(activePage) {
        dockVisible = true
    }

    val density = LocalDensity.current
    val hideTriggerPx = with(density) { 26.dp.toPx() }
    val showTriggerPx = with(density) { 18.dp.toPx() }
    val bottomInsetPx = WindowInsets.navigationBars.getBottom(density)

    val dockDrop by animateFloatAsState(
        targetValue = if (dockVisible) 0f else 1f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "dock_drop"
    )
    val toastBottomPadding by animateDpAsState(
        targetValue = if (dockVisible) 68.dp else 16.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "toast_pad"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(hideTriggerPx, showTriggerPx) {
                    awaitPointerEventScope {
                        var accX = 0f
                        var accY = 0f
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val active = event.changes.firstOrNull { it.pressed }
                            if (active == null) {
                                accX = 0f
                                accY = 0f
                            } else {
                                val delta = active.positionChange()
                                accX += delta.x
                                accY += delta.y
                                val absX = kotlin.math.abs(accX)
                                val absY = kotlin.math.abs(accY)
                                if (absY > absX * 1.4f) {
                                    if (accY <= -hideTriggerPx) {
                                        dockVisible = false
                                        accX = 0f
                                        accY = 0f
                                    } else if (accY >= showTriggerPx) {
                                        dockVisible = true
                                        accX = 0f
                                        accY = 0f
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 3,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> WheelScreen(
                        wheels = wheels,
                        selectedWheelId = selectedWheelId,
                        noRepeatMode = noRepeatMode,
                        isOledActive = isOledActive,
                        historyCount = history.size,
                        onSelectWheel = { DecideStore.selectWheel(it) },
                        onSaveWheel = { DecideStore.saveWheel(it) },
                        onDeleteWheel = { DecideStore.deleteWheel(it) },
                        onOpenHistory = { showHistorySheet = true },
                        onShowToast = { showToast(it) }
                    )

                    1 -> DiceScreen(
                        isPageActive = activePage == 1 && !showHistorySheet,
                        shakeToRoll = shakeToRoll,
                        isOledActive = isOledActive,
                        historyCount = history.size,
                        onOpenHistory = { showHistorySheet = true }
                    )

                    2 -> CoinScreen(
                        isPageActive = activePage == 2 && !showHistorySheet,
                        shakeToRoll = shakeToRoll,
                        isOledActive = isOledActive,
                        historyCount = history.size,
                        onOpenHistory = { showHistorySheet = true }
                    )

                    3 -> SettingsScreen(
                        hapticsEnabled = hapticsEnabled,
                        shakeToRoll = shakeToRoll,
                        noRepeatMode = noRepeatMode,
                        themeMode = themeMode,
                        isOled = isOled,
                        isOledActive = isOledActive,
                        colorSeed = colorSeed,
                        appLanguage = appLanguage,
                        historyCount = history.size,
                        onToggleHaptics = { DecideStore.setHapticsEnabled(it) },
                        onToggleShake = { DecideStore.setShakeToRoll(it) },
                        onToggleNoRepeat = { DecideStore.setNoRepeatMode(it) },
                        onSelectThemeMode = { DecideStore.setThemeMode(it) },
                        onToggleOled = { DecideStore.setOledMode(it) },
                        onSelectSeed = { DecideStore.setColorSeed(it) },
                        onSelectLanguage = { DecideStore.setAppLanguage(it) },
                        onClearHistory = {
                            DecideStore.clearHistory()
                            showToast(strings.historyCleared)
                        },
                        onResetDefaultWheels = {
                            DecideStore.resetDefaultWheels(!strings.isEnglish)
                            showToast(strings.resetDefaultsDone)
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = activeToast != null,
                enter = slideInVertically(MaterialTheme.motionScheme.fastSpatialSpec()) { it + 64 },
                exit = ExitTransition.None,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = toastBottomPadding)
            ) {
                activeToast?.let { toast ->
                    OrionMessageToast(
                        toast = toast,
                        isOledActive = isOledActive,
                        onDismiss = { activeToast = null }
                    )
                }
            }

            OrionPillNavDock(
                activePage = activePage,
                isOledActive = isOledActive,
                onSelectPage = { target ->
                    DecideHaptics.navClick(context)
                    dockVisible = true
                    scope.launch { pagerState.animateScrollToPage(target) }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 10.dp)
                    .graphicsLayer {
                        translationY = dockDrop * (size.height + bottomInsetPx + 36.dp.toPx())
                        alpha = (1f - dockDrop * 1.25f).coerceIn(0f, 1f)
                    }
            )
        }
    }

    if (showHistorySheet) {
        HistorySheet(
            records = history,
            onDismiss = { showHistorySheet = false },
            onDeleteRecord = { rec ->
                DecideStore.removeRecord(rec.id)
            },
            onRestoreRecord = { rec ->
                DecideStore.restoreRecord(rec)
            },
            onClearAll = {
                DecideStore.clearHistory()
                showToast(strings.historyCleared)
            }
        )
    }
}

private data class OrionTabSpec(
    val index: Int,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionPillNavDock(
    activePage: Int,
    isOledActive: Boolean,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val tabs = remember(strings) {
        listOf(
            OrionTabSpec(0, strings.tabWheel, Icons.Rounded.DonutLarge),
            OrionTabSpec(1, strings.tabDice, Icons.Rounded.Casino),
            OrionTabSpec(2, strings.tabCoin, Icons.Rounded.MonetizationOn),
            OrionTabSpec(3, strings.tabSettings, Icons.Rounded.Settings)
        )
    }
    val fxColor = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val fxFade = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val spWeight = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val spExpand = MaterialTheme.motionScheme.fastSpatialSpec<androidx.compose.ui.unit.IntSize>()

    Surface(
        shape = CircleShape,
        color = if (isOledActive) Color.Black else cs.surfaceContainerHigh,
        shadowElevation = if (isOledActive) 0.dp else 8.dp,
        border = if (isOledActive) {
            BorderStroke(1.dp, cs.outline.copy(alpha = 0.5f))
        } else null,
        modifier = modifier.width(260.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(5.dp)
                .fillMaxWidth()
                .height(38.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            tabs.forEach { tab ->
                val selected = activePage == tab.index
                val slotWeight by animateFloatAsState(
                    targetValue = if (selected) 1.84f else 1f,
                    animationSpec = spWeight,
                    label = "pill_w"
                )
                val bg by animateColorAsState(
                    targetValue = if (selected) cs.secondaryContainer else Color.Transparent,
                    animationSpec = fxColor,
                    label = "pill_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) cs.onSecondaryContainer else cs.onSurfaceVariant,
                    animationSpec = fxColor,
                    label = "pill_fg"
                )
                val interaction = remember { MutableInteractionSource() }

                Row(
                    modifier = Modifier
                        .weight(slotWeight)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(bg)
                        .indication(interaction, ripple(bounded = true))
                        .selectable(
                            selected = selected,
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelectPage(tab.index) }
                        )
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    OrionNavIcon(
                        icon = tab.icon,
                        label = tab.label,
                        selected = selected,
                        tint = fg
                    )
                    AnimatedVisibility(
                        visible = selected,
                        enter = expandHorizontally(spExpand) + fadeIn(fxFade),
                        exit = shrinkHorizontally(spExpand) + fadeOut(fxFade)
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = fg,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionNavIcon(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    tint: Color
) {
    val pop = remember { Animatable(1f) }
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    LaunchedEffect(selected) {
        if (selected) {
            pop.snapTo(0.75f)
            pop.animateTo(1f, spec)
        }
    }

    Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier
            .size(18.dp)
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionMessageToast(
    toast: OrionToastState,
    isOledActive: Boolean,
    onDismiss: () -> Unit
) {
    val shapes = remember { listOf(MaterialShapes.Sunny, MaterialShapes.Cookie6Sided) }

    Surface(
        shape = PulseCurveShapes.CardRound,
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(
            1.dp,
            if (isOledActive) {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MorphBlob(
                shapes = shapes,
                index = toast.id % shapes.size,
                size = 34.dp,
                color = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(17.dp)
                )
            }

            Text(
                text = toast.message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            toast.actionLabel?.let { label ->
                val context = LocalContext.current
                FilledTonalButton(
                    onClick = {
                        DecideHaptics.lightTick(context)
                        toast.onAction?.invoke()
                        onDismiss()
                    },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = label,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
