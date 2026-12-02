package com.example.spindecisionwheel.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spindecisionwheel.ui.theme.Glyph
import com.example.spindecisionwheel.ui.theme.Palette
import com.example.spindecisionwheel.ui.theme.body
import com.example.spindecisionwheel.ui.theme.label

internal object AuroraCardDefaults {
    val padding = 16.dp
    val spacing = 12.dp
    val title = label
    val supporting = body.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium)
    val ink = Color(0xFFF5F4FF)
    val elevated = Color(0xFF1D2039)
    val radius = 22.dp
    val shape = RoundedCornerShape(radius)
    val iconSize = 64.dp
    val base = Color(0xFF13162C).copy(alpha = .75f)
    val frost = Color(0xFFBDA6FF)
    val lavender = Color(0xFFB57AF9)
    val mutedBlue = Color(0xFF628AC4)
}

@Composable
internal fun AuroraOrbitalCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Palette.accent,
    orbital: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed = interaction.collectIsPressedAsState()
    val press = animateFloatAsState(if (pressed.value) 1f else 0f, tween(110), label = "Card press")
    Box(
        modifier.graphicsLayer {
            val scale = 1f - .03f * press.value
            scaleX = scale
            scaleY = scale
        }.clip(AuroraCardDefaults.shape)
            .drawWithCache {
                val frost = Brush.linearGradient(
                    0f to AuroraCardDefaults.frost.copy(alpha = .13f),
                    .55f to AuroraCardDefaults.frost.copy(alpha = .025f),
                    1f to AuroraCardDefaults.mutedBlue.copy(alpha = .10f),
                    end = Offset(size.width, size.height),
                )
                val ambient = Brush.radialGradient(
                    listOf(accent.copy(alpha = if (orbital) .14f else .09f), Color.Transparent),
                    center = if (orbital) Offset(size.width / 2f, AuroraCardDefaults.padding.toPx() +
                        AuroraCardDefaults.iconSize.toPx() / 2f) else Offset(size.width * .10f, size.height / 2f),
                    radius = (size.width * if (orbital) .65f else .30f).coerceAtLeast(1f),
                )
                val rim = Brush.linearGradient(
                    0f to AuroraCardDefaults.lavender.copy(alpha = .50f),
                    .50f to Palette.border,
                    1f to Palette.cyan.copy(alpha = .35f),
                    end = Offset(size.width, size.height),
                )
                val stroke = Stroke(1.dp.toPx())
                val inset = stroke.width / 2f
                val radius = AuroraCardDefaults.radius.toPx() - inset
                val bounds = Size((size.width - stroke.width).coerceAtLeast(0f),
                    (size.height - stroke.width).coerceAtLeast(0f))
                val corner = Path().apply {
                    arcTo(Rect(inset, inset, inset + 2f * radius, inset + 2f * radius), 195f, 58f, true)
                }
                val cornerStroke = Stroke(1.25.dp.toPx(), cap = StrokeCap.Round)
                onDrawWithContent {
                    val progress = press.value
                    drawRect(AuroraCardDefaults.base)
                    drawRect(frost)
                    drawRect(ambient)
                    if (progress > 0f) drawRect(accent, alpha = .045f * progress)
                    drawRoundRect(rim, topLeft = Offset(inset, inset), size = bounds,
                        cornerRadius = CornerRadius(radius), style = stroke, alpha = .76f + .24f * progress)
                    if (orbital) drawPath(corner, accent, alpha = .44f + .24f * progress, style = cornerStroke)
                    drawContent()
                }
            }
            .clickable(interactionSource = interaction, indication = ripple(),
                role = Role.Button, onClick = onClick),
        content = content,
    )
}

@Composable
internal fun OrbitalCategoryIcon(icon: Int, accent: Color) {
    Box(Modifier.size(AuroraCardDefaults.iconSize).drawWithCache {
        val rim = Stroke(1.dp.toPx())
        val arc = Stroke(1.35.dp.toPx(), cap = StrokeCap.Round)
        val radius = size.minDimension / 2f - arc.width / 2f
        val orbitOrigin = size.center - Offset(radius, radius)
        val orbitSize = Size(2f * radius, 2f * radius)
        val glass = Brush.radialGradient(
            listOf(accent.copy(alpha = .19f), accent.copy(alpha = .035f), Color.Transparent),
            center = size.center * .82f, radius = size.minDimension * .64f,
        )
        val foundation = AuroraCardDefaults.elevated.copy(alpha = .86f)
        val ringColor = accent.copy(alpha = .22f)
        onDrawBehind {
            drawCircle(foundation)
            drawCircle(glass)
            drawCircle(ringColor, radius, style = rim)
            drawArc(accent, 206f, 57f, false, orbitOrigin, orbitSize, alpha = .68f, style = arc)
            drawArc(accent, 32f, 42f, false, orbitOrigin, orbitSize, alpha = .45f, style = arc)
        }
    }, contentAlignment = Alignment.Center) {
        Glyph(icon, size = 36, tint = Color.Unspecified)
    }
}
