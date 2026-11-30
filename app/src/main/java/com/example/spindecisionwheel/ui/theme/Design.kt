package com.example.spindecisionwheel.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    @DrawableRes artwork: Int = R.drawable.art_celebrate,
    artworkAbove: Boolean = false,
    action: (@Composable () -> Unit)? = null,
) {
    val panelColors = if (artworkAbove) {
        listOf(Color(0xFF4A3298), Color(0xFF8145BD), Color(0xFFAD3C7C))
    } else {
        listOf(Color(0xFF34338F), Color(0xFF7435D2), Color(0xFFBD2F85))
    }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
        .background(Brush.linearGradient(panelColors))
        .padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val illustration: @Composable () -> Unit = {
            Box(Modifier.size(52.dp).clip(CircleShape).background(Color.White.copy(alpha = .13f)),
                contentAlignment = Alignment.Center) {
                Glyph(artwork, size = 34, tint = Color.Unspecified)
            }
        }
        if (artworkAbove) {
            Glyph(artwork, size = 46, tint = Color.Unspecified)
            Text(title, style = heading.copy(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold))
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(title, Modifier.weight(1f), style = heading.copy(fontSize = 24.sp, lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold))
                Spacer(Modifier.width(12.dp))
                illustration()
            }
        }
        Text(description, style = body, color = Palette.ink)
        action?.invoke()
    }
}

internal val heading = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold)
internal val label = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
internal val body = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
internal val large = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)

@Composable
internal fun Page(
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().background(Palette.background).safeDrawingPadding().imePadding(),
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
        Text(title, Modifier.weight(1f), style = heading)
        trailing()
    }
}

@Composable
internal fun Glyph(@DrawableRes icon: Int, description: String? = null, size: Int = 24, tint: Color = Palette.primary) {
    Icon(painterResource(icon), description, Modifier.size(size.dp), tint = tint)
}

@Composable
internal fun Action(
    title: String, enabled: Boolean = true, outline: Boolean = false,
    @DrawableRes icon: Int? = null, light: Boolean = false, loading: Boolean = false, pill: Boolean = false,
    modifier: Modifier = Modifier, minHeight: Dp = if (pill) 56.dp else 52.dp,
    onClick: () -> Unit,
) {
    val shape = if (pill) CircleShape else RoundedCornerShape(16.dp)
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
    if (outline) {
        OutlinedButton(onClick, bounds, enabled = enabled, shape = shape,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), content = contents)
    } else {
        Button(onClick, bounds, enabled = enabled, shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (light) Color(0xFFF3EDFF) else Palette.primary,
                contentColor = Palette.onPrimary,
                disabledContainerColor = Palette.disabled,
                disabledContentColor = Palette.secondary), content = contents)
    }
}
