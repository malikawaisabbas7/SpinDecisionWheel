package com.example.spindecisionwheel.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spindecisionwheel.R
import com.example.spindecisionwheel.model.Entry
import com.example.spindecisionwheel.ui.theme.*

@Composable
fun WheelEditorScreen(vm: WheelEditorViewModel, back: () -> Unit, saved: (String) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val requestBack = { if (!state.saving) back() }
    BackHandler(onBack = requestBack)
    LaunchedEffect(state.savedId) { state.savedId?.let(saved) }
    WheelEditorContent(state, vm.editing, requestBack, vm::save, vm::name, vm::option, vm::removeOption, vm::addOption)
}

@Composable
private fun WheelEditorContent(
    state: EditorState,
    editing: Boolean,
    requestBack: () -> Unit,
    save: () -> Unit,
    nameChanged: (String) -> Unit,
    optionChanged: (String, String) -> Unit,
    removeOption: (String) -> Unit,
    addOption: () -> Unit,
) {
    val validation = when {
        state.options.size > MAX_OPTIONS -> R.string.too_many_options
        state.validated && (state.name.isBlank() || state.options.count { it.label.isNotBlank() } < 2) ->
            R.string.editor_validation
        else -> null
    }
    Page(header = {
        Header(stringResource(if (editing) R.string.edit_wheel else R.string.create_wheel),
            stringResource(R.string.back), requestBack) {
            TextButton(onClick = save, enabled = state.ready && !state.saving) {
                Text(stringResource(R.string.save))
            }
        }
    }, footer = {
        if (validation != null) {
            Surface(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                color = Color(0xFFE9E1EC)) {
                Text(stringResource(validation), Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    color = Color(0xFF4B263D), style = body)
            }
        }
    }) {
        if (state.loading) CircularProgressIndicator()
        if (state.ready) {
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF2B2439),
                unfocusedContainerColor = Color(0xFF1D1924),
                unfocusedBorderColor = Palette.border,
            )
            FeaturePanel(stringResource(R.string.editor_intro), stringResource(R.string.editor_intro_help),
                artwork = R.drawable.art_editor_stars, artworkAbove = true)
            Spacer(Modifier.height(24.dp))
            val nameLabel = stringResource(R.string.wheel_name)
            Text(nameLabel, Modifier.clearAndSetSemantics {}, style = label)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(state.name, nameChanged,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = nameLabel },
                singleLine = true, enabled = !state.saving,
                placeholder = { Text(stringResource(R.string.wheel_name_example)) },
                shape = RoundedCornerShape(20.dp), colors = fieldColors,
                textStyle = TextStyle(fontSize = 16.sp, lineHeight = 24.sp))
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
                            Surface(shape = CircleShape, color = Palette.disabled) {
                                Box(Modifier.sizeIn(minWidth = 36.dp, minHeight = 36.dp)
                                    .clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
                                    Text("${index + 1}", Modifier.padding(horizontal = 7.dp), style = label)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            val optionLabel = stringResource(R.string.option_number, index + 1)
                            OutlinedTextField(entry.label, { optionChanged(entry.id, it) },
                                modifier = Modifier.weight(1f).heightIn(min = 58.dp)
                                    .semantics { contentDescription = optionLabel },
                                singleLine = true,
                                enabled = !state.saving,
                                placeholder = { Text(optionLabel) },
                                shape = RoundedCornerShape(20.dp), colors = fieldColors)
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
                outline = true, icon = R.drawable.ic_plus, minHeight = 54.dp, onClick = addOption)
            Spacer(Modifier.height(16.dp))
            Action(stringResource(if (editing) R.string.save_wheel else R.string.save_open_wheel),
                enabled = !state.saving, icon = R.drawable.ic_done, minHeight = 58.dp, onClick = save)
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
