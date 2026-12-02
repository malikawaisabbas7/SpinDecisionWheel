package com.example.spindecisionwheel.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spindecisionwheel.R
import com.example.spindecisionwheel.model.Wheel
import com.example.spindecisionwheel.model.presets
import com.example.spindecisionwheel.ui.theme.*
import com.example.spindecisionwheel.ui.wheel.WheelPreview

private val presetRows = presets.chunked(2)
private val categoryAccents = mapOf(
    "food" to Color(0xFFFFCC96),
    "movies" to Color(0xFFC7ADFF),
    "date-ideas" to Color(0xFFF5A4D5),
    "weekend-plans" to Color(0xFFFFE0A0),
    "group-picks" to Color(0xFF8DE6F7),
    "who-does-it" to Color(0xFFA2E5CD),
)


@Composable
fun HomeScreen(vm: HomeViewModel, open: (String) -> Unit, create: () -> Unit, edit: (String) -> Unit) {
    val wheels by vm.wheels.collectAsStateWithLifecycle()
    val failure by vm.failure.collectAsStateWithLifecycle()
    HomeContent(
        wheels = wheels,
        failure = failure,
        open = open,
        create = create,
        edit = edit,
        delete = vm::delete,
    )
}

@Composable
fun HomeContent(
    wheels: List<Wheel>,
    failure: Boolean,
    open: (String) -> Unit,
    create: () -> Unit,
    edit: (String) -> Unit,
    delete: (String) -> Unit,
) {
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    Page {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.home_brand), style = body.copy(
                    fontWeight = FontWeight.Bold, letterSpacing = 2.4.sp), color = Palette.primary)
                Text(stringResource(R.string.home_title), style = large)
            }
        }
        Spacer(Modifier.height(20.dp))
        FeaturePanel(stringResource(R.string.home_intro), stringResource(R.string.home_intro_help),
            artwork = { WheelPreview(presets.first().entries, 80.dp, Modifier.width(80.dp)) }) {
            AuroraPrimaryAction(stringResource(R.string.create_my_wheel), icon = R.drawable.ic_plus, onClick = create)
        }
        Spacer(Modifier.height(30.dp))
        Text(stringResource(R.string.presets), style = heading)
        Text(stringResource(R.string.presets_help), style = body, color = Palette.secondary)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(AuroraCardDefaults.spacing)) {
            presetRows.forEach { row ->
                Row(Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(AuroraCardDefaults.spacing)) {
                    row.forEach { wheel ->
                        PresetTile(wheel,
                            Modifier.weight(1f).fillMaxHeight()) { open(wheel.id) }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.my_wheels), style = heading)
                Text(stringResource(R.string.my_wheels_help), style = body, color = Palette.secondary)
            }
            FilledTonalIconButton(onClick = create) {
                Glyph(R.drawable.ic_plus, stringResource(R.string.create_my_wheel),
                    tint = LocalContentColor.current)
            }
        }
        Spacer(Modifier.height(8.dp))
        if (failure) {
            Text(stringResource(R.string.storage_error), style = body, color = Palette.error)
        } else if (wheels.isEmpty()) {
            AuroraOrbitalCard(onClick = create, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(AuroraCardDefaults.padding), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(16.dp), color = AuroraCardDefaults.elevated) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.ic_plus, size = 26, tint = Palette.ink)
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(stringResource(R.string.create_first_wheel), style = AuroraCardDefaults.title,
                            color = AuroraCardDefaults.ink)
                        Text(stringResource(R.string.no_wheels), style = AuroraCardDefaults.supporting,
                            color = Palette.secondary)
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(AuroraCardDefaults.spacing)) {
            wheels.forEach { wheel ->
                key(wheel.id) {
                    SavedWheelCard(wheel, { open(wheel.id) },
                        edit = { edit(wheel.id) }, delete = { deleteId = wheel.id })
                }
            }
        }
    }
    wheels.find { it.id == deleteId }?.let { wheel ->
        AlertDialog(onDismissRequest = { deleteId = null }, containerColor = Palette.elevated,
            title = { Text(stringResource(R.string.delete_title), style = heading) },
            text = { Text(stringResource(R.string.delete_message, wheel.name), style = body) },
            confirmButton = { TextButton(onClick = { delete(wheel.id); deleteId = null }) {
                Text(stringResource(R.string.delete), color = Palette.error)
            } },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

@Composable
private fun PresetTile(wheel: Wheel, modifier: Modifier, open: () -> Unit) {
    val accent = categoryAccents.getValue(wheel.id)
    AuroraOrbitalCard(onClick = open, modifier = modifier, accent = accent, orbital = true) {
        Column(Modifier.fillMaxWidth().padding(AuroraCardDefaults.padding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            OrbitalCategoryIcon(categoryArt(wheel.id), accent)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(wheel.name, style = AuroraCardDefaults.title, color = AuroraCardDefaults.ink,
                    minLines = 2, textAlign = TextAlign.Center)
            }
            val count = wheel.entries.size
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(pluralStringResource(R.plurals.option_count, count, count),
                    Modifier.weight(1f, fill = false), style = AuroraCardDefaults.supporting, color = Palette.secondary,
                    textAlign = TextAlign.Center)
                Glyph(R.drawable.ic_next, size = 16, tint = Palette.secondary)
            }
        }
    }
}

@Composable
private fun SavedWheelCard(wheel: Wheel, open: () -> Unit, edit: () -> Unit, delete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    AuroraOrbitalCard(onClick = open, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(AuroraCardDefaults.padding),
            verticalAlignment = Alignment.CenterVertically) {
            WheelPreview(wheel.entries, 52.dp, Modifier.width(52.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(wheel.name, style = AuroraCardDefaults.title, color = AuroraCardDefaults.ink)
                Spacer(Modifier.height(2.dp))
                val count = wheel.entries.size
                Text(pluralStringResource(R.plurals.saved_value_count, count, count),
                    style = AuroraCardDefaults.supporting, color = Palette.secondary)
            }
            Box {
                IconButton(onClick = { expanded = true }) {
                    Glyph(R.drawable.ic_more, stringResource(R.string.wheel_actions, wheel.name))
                }
                DropdownMenu(expanded, onDismissRequest = { expanded = false }, containerColor = Palette.elevated) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.edit)) },
                        onClick = { expanded = false; edit() })
                    DropdownMenuItem(text = { Text(stringResource(R.string.delete)) },
                        onClick = { expanded = false; delete() })
                }
            }
        }
    }
}

@Preview(name = "Home", widthDp = 393, heightDp = 852)
@Composable
private fun HomeScreenPreview() {
    SpinDecisionWheelTheme {
        HomeContent(
            wheels = emptyList(),
            failure = false,
            open = {},
            create = {},
            edit = {},
            delete = {}
        )
    }
}
