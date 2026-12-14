package com.m3e.decide.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.m3e.decide.ui.components.PageHeader
import com.m3e.decide.ui.components.SectionTitle
import com.m3e.decide.ui.components.TonalIcon
import com.m3e.decide.ui.components.pulseSegmentedShapes
import com.m3e.decide.ui.theme.LocalStrings

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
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

    val itemColors = ListItemDefaults.colors(
        containerColor = if (isOledActive) Color.Black else cs.surfaceContainerLow
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(bottom = 84.dp)
    ) {
        PageHeader(
            title = strings.tabSettings,
            crestShapes = crestShapes,
            crestIndex = crestIdx,
            crestIcon = Icons.Rounded.Settings
        )

        // Section 1: Interaction & Haptics
        SectionTitle(strings.sectionInteraction)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            SegmentedListItem(
                onClick = {
                    val next = !hapticsEnabled
                    DecideHaptics.toggleSwitch(context, next, force = true)
                    onToggleHaptics(next)
                    crestIdx = (crestIdx + 1) % crestShapes.size
                },
                shapes = pulseSegmentedShapes(0, 3),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.Vibration, cs.primary) },
                trailingContent = {
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = {
                            DecideHaptics.toggleSwitch(context, it, force = true)
                            onToggleHaptics(it)
                            crestIdx = (crestIdx + 1) % crestShapes.size
                        }
                    )
                }
            ) {
                Text(strings.settingHaptics, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            SegmentedListItem(
                onClick = {
                    val next = !shakeToRoll
                    DecideHaptics.toggleSwitch(context, next)
                    onToggleShake(next)
                },
                shapes = pulseSegmentedShapes(1, 3),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.Vibration, cs.tertiary) },
                trailingContent = {
                    Switch(
                        checked = shakeToRoll,
                        onCheckedChange = {
                            DecideHaptics.toggleSwitch(context, it)
                            onToggleShake(it)
                        }
                    )
                }
            ) {
                Text(strings.settingShakeToRoll, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            SegmentedListItem(
                onClick = {
                    val next = !noRepeatMode
                    DecideHaptics.toggleSwitch(context, next)
                    onToggleNoRepeat(next)
                },
                shapes = pulseSegmentedShapes(2, 3),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.FilterNone, cs.secondary) },
                trailingContent = {
                    Switch(
                        checked = noRepeatMode,
                        onCheckedChange = {
                            DecideHaptics.toggleSwitch(context, it)
                            onToggleNoRepeat(it)
                        }
                    )
                }
            ) {
                Text(strings.settingNoRepeat, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // Section 2: Appearance
        SectionTitle(strings.sectionAppearance)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            SegmentedListItem(
                onClick = {
                    val next = if (themeMode == ThemeMode.SYSTEM) ThemeMode.DARK else ThemeMode.SYSTEM
                    DecideHaptics.lightTick(context)
                    onSelectThemeMode(next)
                },
                shapes = pulseSegmentedShapes(0, 4),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.DarkMode, cs.primary) },
                trailingContent = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = mode == themeMode
                            Surface(
                                shape = CircleShape,
                                color = if (selected) cs.primaryContainer else cs.surfaceContainerHighest,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        DecideHaptics.lightTick(context)
                                        onSelectThemeMode(mode)
                                    }
                            ) {
                                Text(
                                    text = strings.themeModeLabel(mode),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            ) {
                Text(strings.settingThemeMode, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            SegmentedListItem(
                onClick = {},
                shapes = pulseSegmentedShapes(1, 4),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.Palette, cs.primary) }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.settingColorSeed, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PulseColorSeed.entries.forEach { seed ->
                            val selected = seed == colorSeed
                            val swatch = when (seed) {
                                PulseColorSeed.ORION -> Color(0xFF4C4ECD)
                                PulseColorSeed.OCEAN -> Color(0xFF006591)
                                PulseColorSeed.FOREST -> Color(0xFF196D33)
                                PulseColorSeed.DYNAMIC -> cs.tertiary
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (selected) cs.primaryContainer else cs.surfaceContainerHighest,
                                border = if (selected) BorderStroke(1.dp, cs.primary) else null,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        DecideHaptics.lightTick(context)
                                        onSelectSeed(seed)
                                        crestIdx = (crestIdx + 1) % crestShapes.size
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                    )
                                    Text(
                                        text = strings.colorSeedLabel(seed),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SegmentedListItem(
                onClick = {
                    val next = !isOled
                    DecideHaptics.toggleSwitch(context, next)
                    onToggleOled(next)
                },
                shapes = pulseSegmentedShapes(2, 4),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.Contrast, cs.secondary) },
                trailingContent = {
                    Switch(
                        checked = isOled,
                        onCheckedChange = {
                            DecideHaptics.toggleSwitch(context, it)
                            onToggleOled(it)
                        }
                    )
                }
            ) {
                Text(strings.settingOled, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            SegmentedListItem(
                onClick = {},
                shapes = pulseSegmentedShapes(3, 4),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.Language, cs.tertiary) },
                trailingContent = {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = lang == appLanguage
                            Surface(
                                shape = CircleShape,
                                color = if (selected) cs.primaryContainer else cs.surfaceContainerHighest,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        DecideHaptics.lightTick(context)
                                        onSelectLanguage(lang)
                                    }
                            ) {
                                Text(
                                    text = strings.languageLabel(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            ) {
                Text(strings.settingLanguage, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // Section 3: Data
        SectionTitle(strings.sectionData)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            SegmentedListItem(
                onClick = {
                    DecideHaptics.lightTick(context)
                    onClearHistory()
                },
                shapes = pulseSegmentedShapes(0, 3),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.DeleteSweep, cs.error) },
                trailingContent = {
                    Text(
                        text = strings.historyCountUnit(historyCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = cs.onSurfaceVariant
                    )
                }
            ) {
                Text(strings.settingClearHistory, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            SegmentedListItem(
                onClick = {
                    DecideHaptics.lightTick(context)
                    onResetDefaultWheels()
                },
                shapes = pulseSegmentedShapes(1, 3),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.Restore, cs.primary) }
            ) {
                Text(strings.settingResetDefaults, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            SegmentedListItem(
                onClick = {},
                shapes = pulseSegmentedShapes(2, 3),
                colors = itemColors,
                leadingContent = { TonalIcon(Icons.Rounded.Info, cs.secondary) },
                trailingContent = {
                    Text(
                        text = BuildConfig.VERSION_NAME,
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurfaceVariant
                    )
                }
            ) {
                Text(strings.settingVersion, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
