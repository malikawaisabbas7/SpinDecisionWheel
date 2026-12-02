package com.example.spindecisionwheel.ui.wheel

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.spindecisionwheel.R
import com.example.spindecisionwheel.model.presets
import com.example.spindecisionwheel.ui.theme.*
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

private const val SPIN_DURATION_MS = 4800
private const val SHORT_SPIN_DURATION_MS = 1500
private val explicitSpinScale = object : MotionDurationScale {
    override val scaleFactor = 1f
}
private val spinEasing = CubicBezierEasing(.22f, 0f, .19f, 1f)

@Composable
fun WheelScreen(vm: WheelViewModel, back: () -> Unit, edit: (String) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val spin = state.spin
    var angle by remember(spin) { mutableFloatStateOf(state.angle) }
    var upcomingAngle by remember(spin) { mutableStateOf<Float?>(null) }
    val winner = state.winner
    var dismissedWinner by rememberSaveable { mutableStateOf<String?>(null) }
    val dismissed = winner != null && dismissedWinner == winner.id
    val showResult = winner != null && !dismissed
    var preparedResultId by remember(spin) { mutableStateOf<String?>(null) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(spin) {
        if (spin != null) {
            // Prepare after the rotation has started, before the result frame.
            delay(300)
            preparedResultId = spin.winnerId
            if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) {
                delay(250)
                upcomingAngle = spin.target % 360f
            }
        }
    }
    LaunchedEffect(spin, lifecycle) {
        if (spin != null) {
            dismissedWinner = null
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                val scale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
                val shortSpin = scale == 0f
                // On the short, motion-off path, leave the CPU to the animation.
                upcomingAngle = if (shortSpin) null else spin.target % 360f
                val duration = if (shortSpin) SHORT_SPIN_DURATION_MS else SPIN_DURATION_MS
                val startAngle = state.angle
                val distance = spin.target - startAngle
                val travel = if (shortSpin) 720f + distance % 360f else distance
                val elapsed = (SystemClock.elapsedRealtime() - spin.startedAtMillis) /
                    if (shortSpin) 1f else scale
                val elapsedAtBaseScale = elapsed.coerceIn(0f, duration.toFloat())
                val progress = Animatable(elapsedAtBaseScale / duration)
                angle = startAngle + travel * spinEasing.transform(progress.value)
                withContext(if (shortSpin) explicitSpinScale else kotlin.coroutines.EmptyCoroutineContext) {
                    progress.animateTo(1f, tween((duration - elapsedAtBaseScale).toInt(), easing = LinearEasing)) {
                        angle = startAngle + travel * spinEasing.transform(value)
                    }
                }
                vm.finish(spin)
            }
        }
    }
    val dismissResult = { dismissedWinner = winner?.id }
    BackHandler(enabled = showResult, onBack = dismissResult)
    Box(Modifier.fillMaxSize()) {
        Box(if (showResult) Modifier.clearAndSetSemantics { hideFromAccessibility() } else Modifier) {
            WheelContent(state, vm.isCustom, {
                if (spin == null) state.angle else angle
            }, dismissed, back, edit, vm::spin, upcomingAngle)
        }
        if (showResult) {
            Box(Modifier.fillMaxSize().safeDrawingPadding().background(Palette.scrim)
                .pointerInput(Unit) { detectTapGestures { dismissResult() } })
        }
        val slide = updateTransition(showResult, label = "Result slide")
        val hiddenFraction = slide.animateFloat(
            transitionSpec = {
                spring(stiffness = Spring.StiffnessMediumLow, visibilityThreshold = .003f)
            },
            label = "Result position",
        ) { visible -> if (visible) 0f else 1f }
        val drawResult = remember(hiddenFraction) { derivedStateOf { hiddenFraction.value < 1f } }
        val pendingLabel = state.wheel?.entries?.find { it.id == preparedResultId }?.label
        val sheetLabel = winner?.label ?: pendingLabel
        if (sheetLabel != null && (pendingLabel != null || slide.currentState || slide.targetState)) {
            Box(Modifier.align(Alignment.BottomCenter).safeDrawingPadding()
                .widthIn(max = 480.dp).fillMaxWidth()
                .graphicsLayer {
                    translationY = size.height * hiddenFraction.value
                }
                .drawWithContent { if (drawResult.value) drawContent() }
                .then(if (showResult) Modifier else Modifier.clearAndSetSemantics { hideFromAccessibility() })) {
                ResultSheetContent(sheetLabel, dismissResult, busy = state.busy,
                    failed = state.failed, announced = showResult)
            }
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
    upcomingAngle: Float? = null,
) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val wheel = state.wheel
    val spin = state.spin
    val winner = state.winner
    val showResult = winner != null && !dismissed
    var presentedPick by remember(wheel?.entries) {
        mutableStateOf(state.lastPick.takeUnless { showResult })
    }
    if (!showResult) SideEffect { presentedPick = state.lastPick }
    val compact = maxHeight < 540.dp
    val wheelWidth = minOf(maxWidth - 40.dp, (maxHeight * .60f).coerceIn(160.dp, 400.dp))
        .coerceAtLeast(1.dp)
    val hubSize = (wheelWidth * .26f).coerceIn(48.dp, 96.dp)
    Page(footer = {
        if (wheel != null && wheel.entries.isNotEmpty()) {
            AuroraPrimaryAction(
                title = stringResource(R.string.spin),
                enabled = state.canSpin && !showResult,
                icon = R.drawable.ic_spin,
                busyTitle = stringResource(R.string.spinning),
                busy = spin != null,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp).testTag("spin-action"),
                onClick = spinWheel,
            )
        }
    }) {
        Box(Modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
            Text(wheel?.name ?: stringResource(R.string.app_name),
                Modifier.fillMaxWidth().padding(horizontal = 52.dp), style = toolbarTitle,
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
        Spacer(Modifier.height(8.dp))
        if (state.loading) CircularProgressIndicator()
        if (wheel == null && !state.loading && !state.failed) Text(stringResource(R.string.wheel_missing), style = body)
        if (wheel != null && wheel.entries.isNotEmpty()) {
            var numbered by remember(wheel.entries) { mutableStateOf(false) }
            var legendExpanded by rememberSaveable(wheel.id) { mutableStateOf(false) }
            val count = wheel.entries.size
            if (!compact) {
                Row(Modifier.align(Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Glyph(categoryArt(wheel.id), size = 32, tint = Color.Unspecified)
                    Text(stringResource(R.string.spin_guide), style = label, color = Palette.secondary,
                        textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(8.dp))
            }
            Surface(Modifier.align(Alignment.CenterHorizontally), shape = CircleShape,
                color = Palette.surface, border = BorderStroke(1.dp, Palette.border)) {
                Text(pluralStringResource(R.plurals.wheel_count, count, count),
                    Modifier.padding(horizontal = 16.dp, vertical = 10.dp), style = label,
                    color = Palette.ink)
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.align(Alignment.CenterHorizontally).widthIn(max = wheelWidth).fillMaxWidth()
                .cosmicAuroraSpotlight().testTag("wheel-artwork"),
                contentAlignment = Alignment.Center) {
                val choices = wheel.entries.joinToString(", ") { it.label }
                WheelCanvas(wheel.entries, angle, hubSize, winner?.id,
                    Modifier.fillMaxWidth().semantics { contentDescription = choices },
                    settledAngle = state.angle, onNumberedModeChanged = { numbered = it },
                    upcomingAngle = upcomingAngle)
                val hubDescription = stringResource(R.string.spin_from_wheel)
                Box(Modifier.offset(y = 8.dp).sizeIn(minWidth = hubSize, minHeight = hubSize)
                        .widthIn(max = (wheelWidth * 0.42f).coerceAtLeast(hubSize))
                        .semantics { contentDescription = hubDescription }
                        .clickable(
                            interactionSource = null, indication = null,
                            enabled = state.canSpin && !showResult, role = Role.Button, onClick = spinWheel,
                        ))
            }
            if (numbered) {
                OutlinedButton(
                    onClick = { legendExpanded = !legendExpanded },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(stringResource(if (legendExpanded) R.string.hide_wheel_legend else R.string.show_wheel_legend))
                }
                if (legendExpanded) {
                    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                        color = Palette.surface, border = BorderStroke(1.dp, Palette.border)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            wheel.entries.forEachIndexed { index, entry ->
                                Text(stringResource(R.string.wheel_legend_entry, index + 1, entry.label),
                                    style = body, color = Palette.ink)
                            }
                        }
                    }
                }
            }
            val finalChoice = wheel.entries.singleOrNull()
            val lastPick = if (showResult) presentedPick else state.lastPick
            if (finalChoice != null || lastPick != null) Spacer(Modifier.height(12.dp))
            if (finalChoice != null) {
                ResultCard(stringResource(R.string.final_choice), finalChoice.label)
            } else if (lastPick != null) {
                ResultCard(stringResource(R.string.last_pick), lastPick.label, showLastPick = true)
            }
        }
        if (state.failed) {
            Spacer(Modifier.height(12.dp))
            Text(stringResource(if (wheel == null) R.string.storage_error else R.string.save_error),
                style = body, color = Palette.error)
        }
    }
}

@Composable
private fun ResultSheetContent(
    winnerLabel: String,
    dismiss: () -> Unit,
    busy: Boolean = false,
    failed: Boolean = false,
    announced: Boolean = true,
) {
    val title = stringResource(R.string.winner)
    val currentDismiss by rememberUpdatedState(dismiss)
    Surface(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
        .semantics {
            if (announced) {
                paneTitle = title
                dismiss { dismiss(); true }
            }
        }
        .pointerInput(Unit) { detectTapGestures {} },
        shape = RoundedCornerShape(30.dp), color = Palette.elevated,
        border = BorderStroke(1.dp, Palette.border)) {
        Column {
            Box(Modifier.fillMaxWidth().height(32.dp)
                .pointerInput(Unit) {
                    var distance = 0f
                    detectVerticalDragGestures(
                        onDragStart = { distance = 0f },
                        onDragEnd = { if (distance >= 40.dp.toPx()) currentDismiss() },
                    ) { change, amount ->
                        change.consume()
                        distance += amount
                    }
                }, contentAlignment = Alignment.Center) {
                Box(Modifier.size(width = 46.dp, height = 5.dp)
                    .background(Palette.secondary.copy(alpha = .55f), CircleShape))
            }
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ResultCard(stringResource(R.string.winner), winnerLabel, spotlight = true, announce = announced)
                if (failed) {
                    Text(stringResource(R.string.save_error), style = body, color = Palette.error)
                }
                Spacer(Modifier.height(4.dp))
                Action(stringResource(R.string.done), enabled = !busy, icon = R.drawable.ic_done,
                    minHeight = 58.dp, onClick = dismiss)
            }
        }
    }
}

@Composable
private fun ResultCard(
    title: String, value: String, spotlight: Boolean = false, showLastPick: Boolean = false,
    announce: Boolean = true,
) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        color = if (spotlight) Palette.elevated else Palette.background,
        border = if (spotlight) null else BorderStroke(1.dp, Palette.border)) {
        val fill = when {
            showLastPick -> Modifier.background(Brush.linearGradient(
                listOf(Palette.elevated, Palette.backgroundTertiary)))
            else -> Modifier
        }
        Column(Modifier.fillMaxWidth().then(fill).padding(16.dp).semantics(mergeDescendants = true) {
            if (announce) liveRegion = LiveRegionMode.Polite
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
                        Glyph(R.drawable.ic_result, size = 22, tint = Palette.cyan)
                    }
                }
                Column(Modifier.weight(1f), horizontalAlignment =
                    if (spotlight) Alignment.CenterHorizontally else Alignment.Start) {
                    Text(title, style = if (showLastPick) supportingText else label, color = Palette.secondary,
                        textAlign = if (spotlight) TextAlign.Center else null)
                    Spacer(Modifier.height(if (spotlight) 8.dp else 4.dp))
                    Text(value, style = when {
                        spotlight -> winnerText
                        showLastPick -> label
                        else -> large
                    },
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
            Box(Modifier.matchParentSize().background(Palette.scrim))
            ResultSheetContent(winner.label, {})
        }
    }
}
