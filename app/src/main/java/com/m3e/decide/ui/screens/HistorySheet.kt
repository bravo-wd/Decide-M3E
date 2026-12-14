package com.m3e.decide.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3e.decide.data.DecisionKind
import com.m3e.decide.data.DecisionRecord
import com.m3e.decide.haptics.DecideHaptics
import com.m3e.decide.ui.components.EmptyState
import com.m3e.decide.ui.components.TonalIcon
import com.m3e.decide.ui.components.pulseSegmentedShape
import com.m3e.decide.ui.theme.LocalStrings
import com.m3e.decide.ui.theme.PulseCurveShapes
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryFilter { ALL, WHEEL, DICE, COIN }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HistorySheet(
    records: List<DecisionRecord>,
    onDismiss: () -> Unit,
    onDeleteRecord: (DecisionRecord) -> Unit,
    onRestoreRecord: (DecisionRecord) -> Unit,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val cs = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filter by remember { mutableStateOf(HistoryFilter.ALL) }
    var recentlyDeleted by remember { mutableStateOf<DecisionRecord?>(null) }

    LaunchedEffect(recentlyDeleted?.id) {
        val current = recentlyDeleted ?: return@LaunchedEffect
        delay(3200L)
        if (recentlyDeleted?.id == current.id) {
            recentlyDeleted = null
        }
    }

    val filtered = remember(records, filter) {
        when (filter) {
            HistoryFilter.ALL -> records
            HistoryFilter.WHEEL -> records.filter { it.kind == DecisionKind.WHEEL }
            HistoryFilter.DICE -> records.filter { it.kind == DecisionKind.DICE }
            HistoryFilter.COIN -> records.filter { it.kind == DecisionKind.COIN }
        }
    }

    val timeFormat = remember { SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()) }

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
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.historyTitle,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = cs.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (records.isNotEmpty()) {
                    TextButton(onClick = {
                        DecideHaptics.lightTick(context)
                        recentlyDeleted = null
                        onClearAll()
                    }) {
                        Text(strings.historyClear, color = cs.error)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    HistoryFilter.ALL to strings.historyAll,
                    HistoryFilter.WHEEL to strings.historyWheel,
                    HistoryFilter.DICE to strings.historyDice,
                    HistoryFilter.COIN to strings.historyCoin
                ).forEach { (itemFilter, label) ->
                    FilterChip(
                        selected = filter == itemFilter,
                        onClick = {
                            DecideHaptics.lightTick(context)
                            filter = itemFilter
                        },
                        label = { Text(label) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cs.primaryContainer,
                            selectedLabelColor = cs.onPrimaryContainer
                        )
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyState(
                    icon = Icons.Rounded.History,
                    title = strings.historyEmptyTitle,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 420.dp)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    itemsIndexed(filtered, key = { _, rec -> rec.id }) { idx, rec ->
                        val itemShape = pulseSegmentedShape(idx, filtered.size)
                        val dismissState = rememberSwipeToDismissBoxState()

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            onDismiss = { direction ->
                                if (direction == SwipeToDismissBoxValue.EndToStart) {
                                    DecideHaptics.lightTick(context)
                                    recentlyDeleted = rec
                                    onDeleteRecord(rec)
                                }
                            },
                            backgroundContent = {
                                val bg by animateColorAsState(
                                    targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                                        cs.errorContainer
                                    } else {
                                        cs.surfaceContainerHighest
                                    },
                                    label = "hist_swipe_bg"
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(itemShape)
                                        .background(bg)
                                        .padding(end = 20.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = cs.onErrorContainer
                                    )
                                }
                            }
                        ) {
                            Surface(
                                shape = itemShape,
                                color = cs.surfaceContainerHighest,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val (kindIcon, kindAccent) = when (rec.kind) {
                                        DecisionKind.WHEEL -> Icons.Rounded.DonutLarge to cs.primary
                                        DecisionKind.DICE -> Icons.Rounded.Casino to cs.tertiary
                                        DecisionKind.COIN -> Icons.Rounded.MonetizationOn to cs.secondary
                                    }
                                    TonalIcon(
                                        icon = kindIcon,
                                        accentColor = kindAccent
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rec.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = cs.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = rec.resultText,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = cs.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (rec.detail.isNotBlank()) {
                                            Text(
                                                text = rec.detail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = cs.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = timeFormat.format(Date(rec.timestampMs)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Inline Undo banner inside the ModalBottomSheet window so it is never hidden behind the sheet
            AnimatedVisibility(
                visible = recentlyDeleted != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                recentlyDeleted?.let { pending ->
                    Surface(
                        shape = PulseCurveShapes.CardRound,
                        color = cs.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.historyDeleted,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = cs.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = {
                                    DecideHaptics.lightTick(context)
                                    onRestoreRecord(pending)
                                    recentlyDeleted = null
                                },
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = cs.primary,
                                    contentColor = cs.onPrimary
                                )
                            ) {
                                Text(strings.btnUndo, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
