package com.example.spindecisionwheel.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithCache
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

private data class CardStyle(val tile: Color, val tint: Color)
private val presetStyles = mapOf(
    "food" to CardStyle(Color(0xFF5C4063), Color(0xFFFBCBAA)),
    "movies" to CardStyle(Color(0xFF574364), Color(0xFFA3E7DA)),
    "date-ideas" to CardStyle(Color(0xFF684564), Color(0xFFF3AFCF)),
    "weekend-plans" to CardStyle(Color(0xFF5D4867), Color(0xFFFFCB78)),
    "group-picks" to CardStyle(Color(0xFF59436F), Color(0xFFBAA1F1)),
    "who-does-it" to CardStyle(Color(0xFF4F416A), Color(0xFFFFD484)),
)
private val presetRows = presets.chunked(2)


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
        delete = vm::delete
    )
}

@Composable
fun HomeContent(
    wheels: List<Wheel>,
    failure: Boolean,
    open: (String) -> Unit,
    create: () -> Unit,
    edit: (String) -> Unit,
    delete: (String) -> Unit
) {
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    Page {
        Column(Modifier.semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(R.string.home_brand), style = body.copy(
                fontWeight = FontWeight.Bold, letterSpacing = 2.4.sp), color = Palette.primary)
            Text(stringResource(R.string.home_title), style = large.copy(fontSize = 24.sp, lineHeight = 36.sp))
        }
        Spacer(Modifier.height(20.dp))
        FeaturePanel(stringResource(R.string.home_intro), stringResource(R.string.home_intro_help),
            artwork = R.drawable.art_orbit) {
            Action(stringResource(R.string.create_my_wheel), icon = R.drawable.ic_plus, light = true, onClick = create)
        }
        Spacer(Modifier.height(30.dp))
        Text(stringResource(R.string.presets), style = heading.copy(fontSize = 26.sp, lineHeight = 32.sp))
        Text(stringResource(R.string.presets_help), style = body, color = Palette.secondary)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            presetRows.forEach { row ->
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    row.forEach { wheel ->
                        PresetTile(wheel, presetStyles.getValue(wheel.id),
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
            OutlinedCard(onClick = create, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(16.dp), color = Palette.disabled) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Glyph(R.drawable.ic_plus, size = 26, tint = Palette.ink)
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(stringResource(R.string.create_first_wheel), style = label)
                        Text(stringResource(R.string.no_wheels), style = body, color = Palette.secondary)
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            wheels.forEach { wheel ->
                key(wheel.id) {
                    SavedWheelCard(wheel, { open(wheel.id) },
                        edit = { edit(wheel.id) }, delete = { deleteId = wheel.id })
                }
            }
        }
    }
    wheels.find { it.id == deleteId }?.let { wheel ->
        AlertDialog(onDismissRequest = { deleteId = null },
            title = { Text(stringResource(R.string.delete_title), style = heading) },
            text = { Text(stringResource(R.string.delete_message, wheel.name), style = body) },
            confirmButton = { TextButton(onClick = { delete(wheel.id); deleteId = null }) {
                Text(stringResource(R.string.delete), color = Palette.error)
            } },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

@Composable
private fun PresetTile(wheel: Wheel, style: CardStyle, modifier: Modifier, open: () -> Unit) {
    Surface(onClick = open, modifier = modifier, shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, style.tile.copy(alpha = .55f))) {
        Column(Modifier.fillMaxWidth().heightIn(min = 168.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFF221C2C), Color(0xFF191622))))
            .drawWithCache {
                val halo = Brush.radialGradient(listOf(style.tile.copy(alpha = .48f), Color.Transparent),
                    center = Offset(size.width / 2, size.height * .25f), radius = size.width * .78f)
                onDrawBehind { drawRect(halo) }
            }
            .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(Modifier.size(74.dp), shape = CircleShape,
                color = style.tile, border = BorderStroke(1.dp, style.tint.copy(alpha = .25f))) {
                Box(Modifier.fillMaxSize().background(
                    Brush.linearGradient(listOf(style.tint.copy(alpha = .20f), Color.Transparent))),
                    contentAlignment = Alignment.Center) {
                    Glyph(categoryArt(wheel.id), size = 72, tint = Color.Unspecified)
                }
            }
            Text(wheel.name, style = label.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center)
            val count = wheel.entries.size
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(pluralStringResource(R.plurals.option_count, count, count),
                    Modifier.weight(1f, fill = false), style = body, color = Palette.secondary,
                    textAlign = TextAlign.Center)
                Glyph(R.drawable.ic_next, size = 16, tint = style.tint)
            }
        }
    }
}

@Composable
private fun SavedWheelCard(wheel: Wheel, open: () -> Unit, edit: () -> Unit, delete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Surface(shape = RoundedCornerShape(18.dp), color = Palette.surface,
        border = BorderStroke(1.dp, Palette.border)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).clickable(onClick = open).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(44.dp), shape = RoundedCornerShape(12.dp), color = Palette.disabled) {
                Box(Modifier.fillMaxSize().background(Brush.linearGradient(
                    listOf(Color(0xFF6941C9), Color(0xFFA23680)))),
                    contentAlignment = Alignment.Center) {
                    Glyph(categoryArt(wheel.id), size = 28, tint = Color.Unspecified)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(wheel.name, style = label)
                Spacer(Modifier.height(2.dp))
                val count = wheel.entries.size
                Text(pluralStringResource(R.plurals.saved_value_count, count, count),
                    style = body, color = Palette.secondary)
            }
            Box {
                IconButton(onClick = { expanded = true }) {
                    Glyph(R.drawable.ic_more, stringResource(R.string.wheel_actions, wheel.name))
                }
                DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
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
