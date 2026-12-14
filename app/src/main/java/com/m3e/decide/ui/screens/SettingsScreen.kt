package com.m3e.decide.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3e.decide.BuildConfig
import com.m3e.decide.data.AppLanguage
import com.m3e.decide.data.PulseColorSeed
import com.m3e.decide.data.ThemeMode
import com.m3e.decide.haptics.DecideHaptics
import com.m3e.decide.ui.components.OrionConnectedGroup
import com.m3e.decide.ui.components.OrionRow
import com.m3e.decide.ui.components.OrionSection
import com.m3e.decide.ui.components.OrionToggle
import com.m3e.decide.ui.components.PageHeader
import com.m3e.decide.ui.components.springClick
import com.m3e.decide.ui.components.tonal
import com.m3e.decide.ui.theme.LocalStrings
import com.m3e.decide.ui.theme.paletteScheme

private val OrionPurple = Color(0xFFA855F7)
private val OrionSky = Color(0xFF0EA5E9)
private val StaticPalettes = listOf(
    PulseColorSeed.ORION,
    PulseColorSeed.OCEAN,
    PulseColorSeed.FOREST,
    PulseColorSeed.SUNSET
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    hapticsEnabled: Boolean,
    shakeToRoll: Boolean,
    noRepeatMode: Boolean,
    themeMode: ThemeMode,
    isOled: Boolean,
    isOledActive: Boolean,
    colorSeed: PulseColorSeed,
    appLanguage: AppLanguage,
    historyCount: Int,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleShake: (Boolean) -> Unit,
    onToggleNoRepeat: (Boolean) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleOled: (Boolean) -> Unit,
    onSelectSeed: (PulseColorSeed) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onClearHistory: () -> Unit,
    onResetDefaultWheels: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    var crestIdx by remember { mutableIntStateOf(0) }

    val crestShapes = remember {
        listOf(
            MaterialShapes.Clover8Leaf,
            MaterialShapes.Gem,
            MaterialShapes.Cookie7Sided,
            MaterialShapes.Puffy
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(bottom = 86.dp)
    ) {
        PageHeader(
            title = strings.tabSettings,
            crestShapes = crestShapes,
            crestIndex = crestIdx,
            crestIcon = Icons.Rounded.Settings
        )

        // Section 1: Interaction & Haptics
        OrionSection(
            title = strings.sectionInteraction,
            accentColor = cs.primary,
            isOledActive = isOledActive
        ) {
            OrionToggle(
                icon = Icons.Rounded.Vibration,
                accentColor = cs.primary,
                title = strings.settingHaptics,
                checked = hapticsEnabled,
                isOledActive = isOledActive,
                onCheckedChange = {
                    DecideHaptics.toggleSwitch(context, it, force = true)
                    onToggleHaptics(it)
                    crestIdx = (crestIdx + 1) % crestShapes.size
                }
            )
            OrionToggle(
                icon = Icons.Rounded.Vibration,
                accentColor = cs.primary,
                title = strings.settingShakeToRoll,
                checked = shakeToRoll,
                isOledActive = isOledActive,
                onCheckedChange = {
                    DecideHaptics.toggleSwitch(context, it)
                    onToggleShake(it)
                }
            )
            OrionToggle(
                icon = Icons.Rounded.FilterNone,
                accentColor = cs.primary,
                title = strings.settingNoRepeat,
                checked = noRepeatMode,
                isOledActive = isOledActive,
                onCheckedChange = {
                    DecideHaptics.toggleSwitch(context, it)
                    onToggleNoRepeat(it)
                }
            )
        }

        // Section 2: Appearance (Orion-Store ThemePicker + Split-Circle PalettePicker + Material You + OLED + Language)
        OrionSection(
            title = strings.sectionAppearance,
            accentColor = OrionPurple,
            isOledActive = isOledActive
        ) {
            OrionThemePicker(
                themeMode = themeMode,
                isOled = isOled,
                isOledActive = isOledActive,
                colorSeed = colorSeed,
                onSelectThemeMode = {
                    DecideHaptics.lightTick(context)
                    onSelectThemeMode(it)
                }
            )

            OrionPalettePicker(
                colorSeed = colorSeed,
                themeMode = themeMode,
                isOled = isOled,
                isOledActive = isOledActive,
                onSelectSeed = {
                    DecideHaptics.lightTick(context)
                    onSelectSeed(it)
                    crestIdx = (crestIdx + 1) % crestShapes.size
                }
            )

            OrionToggle(
                icon = Icons.Rounded.AutoAwesome,
                accentColor = OrionPurple,
                title = strings.settingDynamicColor,
                checked = colorSeed == PulseColorSeed.DYNAMIC,
                isOledActive = isOledActive,
                onCheckedChange = { enabled ->
                    DecideHaptics.toggleSwitch(context, enabled)
                    onSelectSeed(if (enabled) PulseColorSeed.DYNAMIC else PulseColorSeed.ORION)
                    crestIdx = (crestIdx + 1) % crestShapes.size
                }
            )

            OrionToggle(
                icon = Icons.Rounded.Contrast,
                accentColor = OrionPurple,
                title = strings.settingOled,
                checked = isOled,
                isOledActive = isOledActive,
                onCheckedChange = {
                    DecideHaptics.toggleSwitch(context, it)
                    onToggleOled(it)
                }
            )

            OrionRow(
                icon = Icons.Rounded.Language,
                accentColor = OrionPurple,
                title = strings.settingLanguage,
                isOledActive = isOledActive,
                trailing = {
                    OrionConnectedGroup(
                        items = AppLanguage.entries,
                        selected = appLanguage,
                        label = { strings.languageLabel(it) },
                        onSelect = {
                            DecideHaptics.lightTick(context)
                            onSelectLanguage(it)
                        },
                        modifier = Modifier.width(178.dp)
                    )
                }
            )
        }

        // Section 3: Data
        OrionSection(
            title = strings.sectionData,
            accentColor = OrionSky,
            isOledActive = isOledActive
        ) {
            OrionRow(
                icon = Icons.Rounded.DeleteSweep,
                accentColor = OrionSky,
                title = strings.settingClearHistory,
                isOledActive = isOledActive,
                onClick = {
                    DecideHaptics.lightTick(context)
                    onClearHistory()
                },
                trailing = {
                    Text(
                        text = strings.historyCountUnit(historyCount),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = tonal(OrionSky).second
                    )
                }
            )
            OrionRow(
                icon = Icons.Rounded.Restore,
                accentColor = OrionSky,
                title = strings.settingResetDefaults,
                isOledActive = isOledActive,
                onClick = {
                    DecideHaptics.lightTick(context)
                    onResetDefaultWheels()
                }
            )
            OrionRow(
                icon = Icons.Rounded.Info,
                accentColor = OrionSky,
                title = strings.settingVersion,
                isOledActive = isOledActive,
                trailing = {
                    Text(
                        text = BuildConfig.VERSION_NAME,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = tonal(OrionSky).second
                    )
                }
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionThemePicker(
    themeMode: ThemeMode,
    isOled: Boolean,
    isOledActive: Boolean,
    colorSeed: PulseColorSeed,
    onSelectThemeMode: (ThemeMode) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val sysDark = isSystemInDarkTheme()
    val containerBg = if (isOledActive) Color.Black else cs.surfaceContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(containerBg)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ThemeMode.entries.forEach { mode ->
            val on = themeMode == mode
            val previewDark = if (mode == ThemeMode.SYSTEM) sysDark else true
            val previewScheme = paletteScheme(colorSeed, previewDark, isOled && previewDark)
            val corner = if (on) 18.dp else 12.dp
            val ringWidth = if (on) 2.5.dp else 1.dp
            val ringColor = if (on) cs.primary else cs.outlineVariant.copy(alpha = 0.6f)

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .springClick(RoundedCornerShape(corner)) {
                            if (!on) onSelectThemeMode(mode)
                        }
                        .border(ringWidth, ringColor, RoundedCornerShape(corner))
                        .background(previewScheme.surface)
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(previewScheme.surfaceContainerHigh)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(previewScheme.primaryContainer)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(previewScheme.tertiaryContainer)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.72f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(previewScheme.onSurface.copy(alpha = 0.45f))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(CircleShape)
                            .background(previewScheme.primary)
                    )

                    if (on) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(cs.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = cs.onPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.themeModeLabel(mode),
                    style = if (on) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                    color = if (on) cs.primary else cs.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OrionPalettePicker(
    colorSeed: PulseColorSeed,
    themeMode: ThemeMode,
    isOled: Boolean,
    isOledActive: Boolean,
    onSelectSeed: (PulseColorSeed) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val sysDark = isSystemInDarkTheme()
    val previewDark = themeMode == ThemeMode.DARK || sysDark
    val containerBg = if (isOledActive) Color.Black else cs.surfaceContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(containerBg)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StaticPalettes.forEach { seed ->
            val sc = paletteScheme(seed, previewDark, isOled && previewDark)
            val on = colorSeed == seed
            val swatchShape = if (on) MaterialShapes.Cookie9Sided.toShape() else CircleShape

            Column(
                modifier = Modifier.width(64.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .springClick(swatchShape) { onSelectSeed(seed) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(sc.primary)
                        )
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(sc.secondaryContainer)
                            )
                            Box(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(sc.tertiary)
                            )
                        }
                    }

                    if (on) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(sc.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = sc.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.colorSeedLabel(seed),
                    style = if (on) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                    color = if (on) cs.primary else cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
