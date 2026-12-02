package com.example.spindecisionwheel.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spindecisionwheel.R
import com.example.spindecisionwheel.model.Entry
import com.example.spindecisionwheel.ui.theme.*
import com.example.spindecisionwheel.ui.wheel.WheelPreview
import com.example.spindecisionwheel.ui.wheel.segmentColor

@Composable
fun WheelEditorScreen(vm: WheelEditorViewModel, back: () -> Unit, saved: (SavedWheel) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val requestBack = { if (!state.saving) back() }
    BackHandler(onBack = requestBack)
    LaunchedEffect(state.savedWheel) { state.savedWheel?.let(saved) }
    WheelEditorContent(state, vm.editing, requestBack, vm::save, vm::name, vm::option, vm::removeOption, vm::addOption)
}

@Composable
private fun WheelEditorContent(
    state: EditorState,
    editing: Boolean,
    requestBack: () -> Unit,
    save: (Boolean) -> Unit,
    nameChanged: (String) -> Unit,
    optionChanged: (String, String) -> Unit,
    removeOption: (String) -> Unit,
    addOption: () -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val ime = WindowInsets.ime
    val optionIds = state.options.map(Entry::id)
    val focus = remember(optionIds) { optionIds.map { FocusRequester() } }
    var revealOption by remember { mutableIntStateOf(-1) }
    var focusNewOption by remember { mutableStateOf(false) }
    val validationRequester = remember { BringIntoViewRequester() }
    var saveAttempts by remember { mutableIntStateOf(0) }
    val requestSave = { open: Boolean -> saveAttempts++; save(open) }
    val draftChoices = remember(state.options) {
        state.options.mapNotNull { entry ->
            entry.label.trim().takeIf(String::isNotEmpty)?.let { entry.copy(label = it) }
        }
    }
    val validation = when {
        state.options.size > MAX_OPTIONS -> R.string.too_many_options
        state.validated && (state.name.isBlank() || state.options.count { it.label.isNotBlank() } < 2) ->
            R.string.editor_validation
        else -> null
    }
    Page(header = {
        Header(stringResource(if (editing) R.string.edit_wheel else R.string.create_wheel),
            stringResource(R.string.back), requestBack) {
            TextButton(onClick = { requestSave(false) }, enabled = state.ready && !state.saving) {
                Text(stringResource(R.string.save))
            }
        }
    }, footer = {
        if (state.ready) {
            AuroraPrimaryAction(stringResource(if (editing) R.string.save_wheel else R.string.save_open_wheel),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp).testTag("editor-save"),
                enabled = !state.saving, icon = R.drawable.ic_done, onClick = { requestSave(!editing) })
        }
    }) {
        if (validation != null) {
            LaunchedEffect(validation, saveAttempts) {
                if (saveAttempts > 0) validationRequester.bringIntoView()
            }
            Surface(Modifier.fillMaxWidth().bringIntoViewRequester(validationRequester)
                .semantics { liveRegion = LiveRegionMode.Polite }, color = Palette.elevated,
                shape = RoundedCornerShape(14.dp)) {
                Text(stringResource(validation), Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    color = Palette.error, style = body)
            }
            Spacer(Modifier.height(12.dp))
        }
        if (state.loading) CircularProgressIndicator()
        if (state.ready) {
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Palette.elevated,
                unfocusedContainerColor = Palette.surface,
                unfocusedBorderColor = Palette.border,
            )
            Column(Modifier.fillMaxWidth().auroraPanel(22.dp).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.editor_preview_title), style = label)
                if (draftChoices.size >= 2) {
                    val previewSize = if (ime.getBottom(density) > 0) 104.dp else 148.dp
                    Text(pluralStringResource(R.plurals.wheel_count, draftChoices.size, draftChoices.size),
                        style = supportingText, color = Palette.secondary)
                    WheelPreview(draftChoices, previewSize, Modifier.width(previewSize).semantics {
                        contentDescription = draftChoices.joinToString(", ") { it.label }
                    }, labels = true)
                } else {
                    Text(stringResource(R.string.editor_preview_empty), style = body, color = Palette.secondary)
                }
            }
            Spacer(Modifier.height(16.dp))
            val nameLabel = stringResource(R.string.wheel_name)
            Text(nameLabel, Modifier.clearAndSetSemantics {}, style = label)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(state.name, nameChanged,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = nameLabel },
                singleLine = true, enabled = !state.saving,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focus.firstOrNull()?.requestFocus() }),
                placeholder = { Text(stringResource(R.string.wheel_name_example)) },
                shape = RoundedCornerShape(20.dp), colors = fieldColors,
                textStyle = inputText)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.wheel_values), Modifier.weight(1f), style = label)
                Text(stringResource(R.string.option_limit, state.options.size, MAX_OPTIONS),
                    style = body, color = Palette.secondary)
            }
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.options.forEachIndexed { index, entry ->
                    key(entry.id) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val fieldRequester = remember { BringIntoViewRequester() }
                            LaunchedEffect(revealOption, index) {
                                if (index == revealOption) {
                                    if (focusNewOption) {
                                        focus[index].requestFocus()
                                        keyboard?.show()
                                    }
                                    fieldRequester.bringIntoView()
                                    revealOption = -1
                                }
                            }
                            val colorIndex = draftChoices.indexOfFirst { it.id == entry.id }
                            Surface(shape = CircleShape, color = if (colorIndex < 0) Palette.elevated
                                else segmentColor(colorIndex).copy(alpha = .24f)) {
                                Box(Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp)
                                    .clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                                    Text("${index + 1}", Modifier.padding(horizontal = 7.dp), style = label)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            val optionLabel = stringResource(R.string.option_number, index + 1)
                            OutlinedTextField(entry.label, { optionChanged(entry.id, it) },
                                modifier = Modifier.weight(1f).heightIn(min = 58.dp)
                                    .focusRequester(focus[index])
                                    .bringIntoViewRequester(fieldRequester)
                                    .semantics { contentDescription = optionLabel },
                                singleLine = true,
                                enabled = !state.saving,
                                textStyle = inputText,
                                keyboardOptions = KeyboardOptions(imeAction =
                                    if (index == state.options.lastIndex) ImeAction.Done else ImeAction.Next),
                                keyboardActions = KeyboardActions(
                                    onNext = { focus.getOrNull(index + 1)?.requestFocus() },
                                    onDone = { keyboard?.hide() },
                                ),
                                placeholder = { Text(optionLabel) },
                                shape = RoundedCornerShape(14.dp), colors = fieldColors)
                            IconButton(onClick = { removeOption(entry.id) },
                                enabled = !state.saving && state.options.size > 2) {
                                Glyph(R.drawable.ic_remove, stringResource(R.string.remove_option, index + 1),
                                    size = 20, tint = LocalContentColor.current)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Action(stringResource(R.string.add_option), enabled = !state.saving && state.options.size < MAX_OPTIONS,
                outline = true, icon = R.drawable.ic_plus, minHeight = 54.dp, auroraOutline = true, onClick = {
                    focusNewOption = ime.getBottom(density) > 0
                    revealOption = state.options.size
                    addOption()
                })
        }
        if (state.failed) {
            Text(stringResource(if (state.ready) R.string.save_error else R.string.storage_error),
                style = body, color = Palette.error)
        }
    }
}

@Preview(name = "New wheel", widthDp = 393, heightDp = 852)
@Composable
private fun WheelEditorPreview() {
    SpinDecisionWheelTheme {
        WheelEditorContent(
            EditorState(options = List(4) { Entry(it.toString(), "") }, loading = false, ready = true),
            false, {}, {}, {}, { _, _ -> }, {}, {},
        )
    }
}
