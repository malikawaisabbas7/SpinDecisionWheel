package com.example.spindecisionwheel.ui.wheel

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spindecisionwheel.R
import com.example.spindecisionwheel.model.presets
import com.example.spindecisionwheel.ui.theme.*

private const val SPIN_DURATION_MS = 4800
private val spinEasing = CubicBezierEasing(.12f, .72f, .28f, 1f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WheelScreen(vm: WheelViewModel, back: () -> Unit, edit: (String) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val spin = state.spin
    val progress = remember(spin) { Animatable(0f) }
    val winner = state.winner
    var dismissed by rememberSaveable(winner?.id) { mutableStateOf(false) }
    val showResult = winner != null && !dismissed
    LaunchedEffect(spin) {
        if (spin != null) {
            val elapsed = (SystemClock.elapsedRealtime() - spin.startedAtMillis)
                .coerceIn(0, SPIN_DURATION_MS.toLong()).toInt()
            progress.snapTo(elapsed.toFloat() / SPIN_DURATION_MS)
            progress.animateTo(1f, tween(SPIN_DURATION_MS - elapsed, easing = LinearEasing))
            vm.finish(spin)
        }
    }
    WheelContent(state, vm.isCustom, {
        state.angle + ((spin?.target ?: state.angle) - state.angle) * spinEasing.transform(progress.value)
    }, dismissed, back, edit, vm::spin)
    if (winner != null && showResult) {
        ModalBottomSheet(onDismissRequest = { dismissed = true },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            dragHandle = null,
            sheetMaxWidth = 480.dp,
            scrimColor = Color(0xAD070613),
            containerColor = Color.Transparent) {
            ResultSheetContent(state, winner.label) { dismissed = true }
        }
    }
}

@Composable
private fun WheelContent(
    state: WheelState,
    isCustom: Boolean,
    angle: () -> Float,
    dismissed: Boolean,
    back: () -> Unit,
    edit: (String) -> Unit,
    spinWheel: () -> Unit,
) {
    val wheel = state.wheel
    val spin = state.spin
    val winner = state.winner
    val showResult = winner != null && !dismissed
    var choiceIndex by rememberSaveable(wheel?.id, wheel?.entries?.size) { mutableStateOf(-1) }
    Page {
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
            Text(wheel?.name ?: stringResource(R.string.app_name),
                Modifier.fillMaxWidth().padding(horizontal = 52.dp), style = heading,
                textAlign = TextAlign.Center)
            IconButton(onClick = back, modifier = Modifier.align(Alignment.CenterStart)) {
                Glyph(R.drawable.ic_back, stringResource(R.string.back))
            }
            if (isCustom && wheel != null) {
                IconButton(onClick = { edit(wheel.id) }, enabled = spin == null && !state.busy,
                    modifier = Modifier.align(Alignment.CenterEnd)) {
                    Glyph(R.drawable.ic_edit, stringResource(R.string.edit_wheel), tint = LocalContentColor.current)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (state.loading) CircularProgressIndicator()
        if (wheel == null && !state.loading && !state.failed) Text(stringResource(R.string.wheel_missing), style = body)
        if (wheel != null && wheel.entries.isNotEmpty()) {
            val screenHeight = LocalConfiguration.current.screenHeightDp
            val wheelWidth = (screenHeight * 0.55f).coerceIn(150f, 326f).dp
            val hubSize = (wheelWidth * .26f).coerceIn(52.dp, 84.dp)
            val count = wheel.entries.size
            if (screenHeight >= 500) {
                Column(Modifier.align(Alignment.CenterHorizontally),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Glyph(categoryArt(wheel.id), size = 56, tint = Color.Unspecified)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.spin_guide), style = label, color = Palette.secondary,
                        textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(16.dp))
            }
            val readChoices = stringResource(R.string.read_wheel_choices)
            Surface(Modifier.align(Alignment.CenterHorizontally), shape = CircleShape,
                color = Palette.surface, border = BorderStroke(1.dp, Palette.border)) {
                Row(Modifier.heightIn(min = 48.dp)
                    .clickable(enabled = spin == null && !showResult, onClickLabel = readChoices,
                        role = Role.Button) { choiceIndex = 0 }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(pluralStringResource(R.plurals.wheel_count, count, count), style = label,
                        color = Palette.ink)
                    Glyph(R.drawable.ic_next, size = 14, tint = Palette.secondary)
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.align(Alignment.CenterHorizontally).widthIn(max = wheelWidth).fillMaxWidth(),
                contentAlignment = Alignment.Center) {
                val choices = wheel.entries.joinToString(", ") { it.label }
                WheelCanvas(wheel.entries, angle, hubSize, winner?.id,
                    Modifier.fillMaxWidth().semantics { contentDescription = choices })
                val hubDescription = stringResource(R.string.spin_from_wheel)
                Button(onClick = spinWheel, enabled = state.canSpin && !showResult,
                    modifier = Modifier.offset(y = 8.dp).sizeIn(minWidth = hubSize, minHeight = hubSize)
                        .widthIn(max = (wheelWidth * 0.42f).coerceAtLeast(hubSize))
                        .semantics { contentDescription = hubDescription },
                    shape = CircleShape, contentPadding = PaddingValues(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent)) {}
            }
            val finalChoice = wheel.entries.singleOrNull()
            val controlGap = if (winner == null && finalChoice == null) {
                (20f + (screenHeight - 640).coerceAtLeast(0) * .45f).coerceAtMost(92f).dp
            } else if (screenHeight >= 700) 36.dp else 20.dp
            Spacer(Modifier.height(controlGap))
            when {
                finalChoice != null -> {
                    ResultCard(stringResource(R.string.final_choice), finalChoice.label)
                    Spacer(Modifier.height(12.dp))
                    Action(stringResource(R.string.spin), enabled = false, icon = R.drawable.ic_dice,
                        minHeight = 64.dp, onClick = spinWheel)
                }
                winner != null && dismissed -> {
                    ResultCard(stringResource(R.string.last_pick), winner.label, showLastPick = true)
                    Spacer(Modifier.height(12.dp))
                    Action(stringResource(R.string.spin), enabled = state.canSpin,
                        icon = R.drawable.ic_dice, minHeight = 64.dp, onClick = spinWheel)

                }
                else -> Action(stringResource(if (spin == null) R.string.spin else R.string.spinning),
                    enabled = state.canSpin && !showResult,
                    icon = R.drawable.ic_dice, loading = spin != null, minHeight = 64.dp, onClick = spinWheel)
            }
        }
        if (state.failed) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(if (wheel == null) R.string.storage_error else R.string.save_error),
                style = body, color = Palette.error)
        }
    }
    val entries = wheel?.entries.orEmpty()
    val choice = entries.getOrNull(choiceIndex)
    if (choice != null) {
        AlertDialog(
            onDismissRequest = { choiceIndex = -1 },
            title = { Text(stringResource(R.string.wheel_choice_position, choiceIndex + 1, entries.size)) },
            text = { Text(choice.label, Modifier.heightIn(max = 240.dp)
                .verticalScroll(rememberScrollState()), style = MaterialTheme.typography.bodyLarge) },
            dismissButton = {
                TextButton(onClick = { choiceIndex = -1 }) { Text(stringResource(R.string.close_choices)) }
            },
            confirmButton = {
                TextButton(onClick = { choiceIndex = (choiceIndex + 1) % entries.size }) {
                    Text(stringResource(R.string.next_choice))
                }
            },
        )
    }
}

@Composable
private fun ResultSheetContent(
    state: WheelState,
    winnerLabel: String,
    dismiss: () -> Unit,
) {
    Surface(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
        shape = RoundedCornerShape(30.dp), color = Color(0xFF241C31),
        border = BorderStroke(1.dp, Color(0xFF51435E))) {
        Column {
            Box(Modifier.fillMaxWidth().height(32.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(width = 46.dp, height = 5.dp)
                    .background(Palette.secondary.copy(alpha = .55f), CircleShape))
            }
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ResultCard(stringResource(R.string.winner), winnerLabel, spotlight = true)
                if (state.failed) {
                    Text(stringResource(R.string.save_error), style = body, color = Palette.error)
                }
                Spacer(Modifier.height(4.dp))
                Action(stringResource(R.string.done), enabled = !state.busy, icon = R.drawable.ic_done,
                    minHeight = 58.dp, onClick = dismiss)
            }
        }
    }
}

@Composable
private fun ResultCard(title: String, value: String, spotlight: Boolean = false, showLastPick: Boolean = false) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        color = if (spotlight) Color(0xFF241C31) else Palette.background,
        border = if (spotlight) null else BorderStroke(1.dp, Palette.border)) {
        val fill = when {
            showLastPick -> Modifier.background(Brush.linearGradient(
                listOf(Color(0xFF30254B), Color(0xFF172E48))))
            else -> Modifier
        }
        Column(Modifier.fillMaxWidth().then(fill).padding(16.dp).semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        }, horizontalAlignment = if (spotlight) Alignment.CenterHorizontally else Alignment.Start) {
            if (spotlight) {
                Glyph(R.drawable.art_winner, size = 74, tint = Color.Unspecified)
                Spacer(Modifier.height(14.dp))
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (showLastPick) {
                    Box(Modifier.size(44.dp).background(Palette.surface, CircleShape),
                        contentAlignment = Alignment.Center) {
                        Glyph(R.drawable.ic_result, size = 22, tint = Color(0xFFFFCA76))
                    }
                }
                Column(Modifier.weight(1f), horizontalAlignment =
                    if (spotlight) Alignment.CenterHorizontally else Alignment.Start) {
                    Text(title, style = label, color = Palette.secondary,
                        textAlign = if (spotlight) TextAlign.Center else null)
                    Spacer(Modifier.height(if (spotlight) 8.dp else 4.dp))
                    Text(value, style = if (spotlight) large.copy(fontSize = 36.sp, lineHeight = 42.sp) else large,
                        color = Palette.ink,
                        textAlign = if (spotlight) TextAlign.Center else null)
                }
            }
        }
    }
}

@Preview(name = "Spinner", widthDp = 393, heightDp = 852)
@Composable
private fun SpinnerPreview() {
    SpinDecisionWheelTheme {
        WheelContent(WheelState(wheel = presets.first(), loading = false),
            false, { 0f }, false, {}, {}, {})
    }
}

@Preview(name = "Result sheet", widthDp = 393, heightDp = 852)
@Composable
private fun ResultSheetPreview() {
    val wheel = presets.first()
    val winner = wheel.entries.first()
    val state = WheelState(wheel = wheel, loading = false, winnerId = winner.id)
    SpinDecisionWheelTheme {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            WheelContent(state, false, { -30f }, false, {}, {}, {})
            Box(Modifier.matchParentSize().background(Color(0xAD070613)))
            ResultSheetContent(state, winner.label, {})
        }
    }
}
