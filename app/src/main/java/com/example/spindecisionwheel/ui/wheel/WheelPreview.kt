package com.example.spindecisionwheel.ui.wheel

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.example.spindecisionwheel.model.Entry

@Composable
internal fun WheelPreview(entries: List<Entry>, size: Dp, modifier: Modifier = Modifier, labels: Boolean = false) {
    WheelCanvas(entries, { 0f }, size * .26f, null, modifier, showLabels = labels, compact = true)
}
