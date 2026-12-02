package com.example.spindecisionwheel.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spindecisionwheel.R

@Composable
internal fun FeaturePanel(
    title: String,
    description: String,
    artwork: @Composable () -> Unit,
    action: (@Composable () -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth().auroraPanel(24.dp)
        .padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, Modifier.weight(1f), style = heading.copy(fontSize = 24.sp, lineHeight = 30.sp,
                fontWeight = FontWeight.Bold))
            artwork()
        }
        Text(description, style = body, color = Palette.secondary)
        action?.invoke()
    }
}

internal fun Modifier.auroraPanel(radius: Dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return clip(shape).background(Palette.homeHero).border(1.dp, Palette.glassBorder, shape)
}

internal val heading = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)
internal val label = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
internal val body = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
internal val large = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
internal val toolbarTitle = heading.copy(fontSize = 20.sp, lineHeight = 26.sp)
internal val inputText = body.copy(fontSize = 16.sp, lineHeight = 24.sp)
internal val winnerText = large.copy(fontSize = 32.sp, lineHeight = 38.sp)
internal val supportingText = body.copy(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)

@Composable
internal fun Page(
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().background(Palette.background).safeDrawingPadding().cosmicAuroraBackground().imePadding(),
        contentAlignment = Alignment.TopCenter) {
        CompositionLocalProvider(LocalContentColor provides Palette.ink) {
            Column(Modifier.widthIn(max = 560.dp).fillMaxSize()) {
                if (header != null) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
                        header()
                    }
                    HorizontalDivider(color = Palette.border.copy(alpha = .38f))
                }
                Column(
                    Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
                    content = content,
                )
                footer?.invoke()
            }
        }
    }
}

@Composable
internal fun Header(title: String, backLabel: String, back: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = back) { Glyph(R.drawable.ic_back, backLabel) }
        Text(title, Modifier.weight(1f), style = toolbarTitle)
        trailing()
    }
}

@Composable
internal fun Glyph(@DrawableRes icon: Int, description: String? = null, size: Int = 24, tint: Color = Palette.primary) {
    Icon(painterResource(icon), description, Modifier.size(size.dp), tint = tint)
}

@Composable
internal fun AuroraPrimaryAction(
    title: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    busyTitle: String? = null,
    busy: Boolean = false,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = animateFloatAsState(if (pressed) .97f else 1f, tween(110), label = "Action press")
    val ink = if (enabled) Color.Black else Palette.secondary
    Surface(
        onClick = onClick, enabled = enabled, interactionSource = interaction,
        modifier = modifier.fillMaxWidth().graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
        shape = RoundedCornerShape(18.dp),
        color = Palette.elevated,
        border = BorderStroke(1.dp, if (enabled) Palette.primary.copy(alpha = .42f) else Palette.border),
    ) {
        Row(Modifier.fillMaxWidth().then(if (enabled) Modifier.background(Palette.primaryAction) else Modifier)
            .heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = ink, strokeWidth = 2.dp)
            else if (icon != null) Glyph(icon, size = 20, tint = ink)
            Box(contentAlignment = Alignment.Center) {
                val visible = if (busy) busyTitle ?: title else title
                if (busyTitle != null) {
                    Text(if (busy) title else busyTitle, Modifier.alpha(0f).clearAndSetSemantics {},
                        style = label, textAlign = TextAlign.Center)
                }
                Text(visible, style = label, color = ink, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
internal fun Action(
    title: String, enabled: Boolean = true, outline: Boolean = false,
    @DrawableRes icon: Int? = null, loading: Boolean = false, pill: Boolean = false,
    modifier: Modifier = Modifier, minHeight: Dp = if (pill) 56.dp else 52.dp,
    auroraOutline: Boolean = false,
    onClick: () -> Unit,
) {
    val shape = if (pill) CircleShape else RoundedCornerShape(if (auroraOutline) 18.dp else 16.dp)
    val bounds = modifier.fillMaxWidth().heightIn(min = minHeight)
    val contents: @Composable RowScope.() -> Unit = {
        if (loading) {
            CircularProgressIndicator(Modifier.size(16.dp), color = LocalContentColor.current,
                strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
        } else if (icon != null) {
            Glyph(icon, size = 20, tint = LocalContentColor.current)
            Spacer(Modifier.width(8.dp))
        }
        Text(title, style = body.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
    if (outline && auroraOutline) {
        OutlinedButton(onClick, bounds, enabled = enabled, shape = shape,
            border = BorderStroke(1.dp, if (enabled) Palette.accent.copy(alpha = .55f) else Palette.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Palette.surface.copy(alpha = .64f), contentColor = Palette.primary),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), content = contents)
    } else if (outline) {
        OutlinedButton(onClick, bounds, enabled = enabled, shape = shape,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), content = contents)
    } else {
        Button(onClick, bounds, enabled = enabled, shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Palette.primary,
                contentColor = Palette.onPrimary,
                disabledContainerColor = Palette.elevated,
                disabledContentColor = Palette.secondary), content = contents)
    }
}
