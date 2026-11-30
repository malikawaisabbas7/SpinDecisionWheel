package com.example.spindecisionwheel.ui.wheel

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spindecisionwheel.model.Entry
import kotlin.math.cos
import kotlin.math.sin

private val violet = Color(0xFF974CFF)
private val orchid = Color(0xFFD75BFF)
private val cyan = Color(0xFF39EBFF)
private val sapphire = Color(0xFF587BFF)
private val lavender = Color(0xFFE2C4FF)
private val deepIndigo = Color(0xFF100D32)
private val segmentColors = listOf(orchid, cyan, sapphire, violet, orchid, cyan, violet, sapphire)
private val accentColors = listOf(cyan, orchid, lavender, sapphire)

@Composable
fun WheelCanvas(
    entries: List<Entry>,
    rotation: () -> Float,
    hubSize: Dp,
    winnerId: String?,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer(cacheSize = 24)
    val segmentLayer = rememberGraphicsLayer()
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    Spacer(modifier.aspectRatio(1f).drawWithCache {
        val radius = size.minDimension * .45f
        if (entries.isEmpty() || radius < 4.dp.toPx()) return@drawWithCache onDrawBehind {}
        val axle = Offset(size.width / 2f, size.height / 2f + 8.dp.toPx())
        val outer = radius * .855f
        val inner = radius * .375f
        val sweep = 360f / entries.size
        val hub = (hubSize.toPx() / 2f).coerceAtMost(inner * .76f)
        val rimTopLeft = axle - Offset(radius, radius)
        val rimSize = Size(radius * 2, radius * 2)
        val rimMetal = Brush.sweepGradient(
            listOf(sapphire, deepIndigo, violet, cyan, deepIndigo, lavender, sapphire), axle)
        val aura = Brush.radialGradient(
            0f to Color.Transparent, .77f to Color.Transparent,
            .89f to violet.copy(alpha = .28f), 1f to Color.Transparent,
            center = axle, radius = radius * 1.10f)
        val hubFill = Brush.linearGradient(
            listOf(orchid, Color(0xFF41259B), deepIndigo, Color(0xFF1369AC), cyan),
            start = axle - Offset(hub, hub), end = axle + Offset(hub, hub))
        val glint = Brush.radialGradient(listOf(Color.White.copy(alpha = .53f), Color.Transparent),
            center = axle - Offset(hub * .48f, hub * .55f), radius = hub * .88f)
        val crest = sparkle(axle, hub * .49f)
        val pointerTop = axle.y - radius * 1.04f
        val pointerTip = axle.y - outer * .91f
        val pointerHalfWidth = radius * .115f
        val pointer = Path().apply {
            moveTo(axle.x - pointerHalfWidth, pointerTop + radius * .034f)
            quadraticTo(axle.x, pointerTop - radius * .065f, axle.x + pointerHalfWidth, pointerTop + radius * .034f)
            quadraticTo(axle.x + pointerHalfWidth * 1.08f, pointerTop + radius * .05f, axle.x + pointerHalfWidth * .91f, pointerTop + radius * .082f)
            lineTo(axle.x + radius * .016f, pointerTip - radius * .012f)
            quadraticTo(axle.x, pointerTip + radius * .023f, axle.x - radius * .016f, pointerTip - radius * .012f)
            close()
        }
        val pointerFill = Brush.verticalGradient(listOf(Color.White, lavender, violet, deepIndigo, orchid, Color.White),
            startY = pointerTop, endY = pointerTip)
        val jewel = Offset(axle.x, pointerTop + radius * .096f)
        val jewelFill = Brush.radialGradient(listOf(Color.White, lavender, violet),
            center = jewel - Offset(radius * .009f, radius * .009f), radius = radius * .038f)

        val segments = entries.mapIndexed { index, entry ->
            val start = -90f + sweep * index
            val middle = start + sweep / 2
            val color = segmentColors[index % segmentColors.size]
            val gap = minOf(2.2f, sweep * .085f)
            val path = if (entries.size == 1) Path().apply {
                fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                addOval(circle(axle, outer))
                addOval(circle(axle, inner))
            } else roundedSector(axle, inner, outer, start + gap, sweep - 2 * gap)
            val at = polar(axle, (inner + outer) / 2, middle)
            val face = Brush.radialGradient(
                listOf(deepIndigo, color.copy(alpha = .72f), color, lavender.copy(alpha = .89f)),
                center = axle, radius = outer)
            val reflection = Brush.linearGradient(
                listOf(Color.White.copy(alpha = .38f), Color.Transparent, deepIndigo.copy(alpha = .47f)),
                start = polar(axle, outer, middle - minOf(70f, sweep * .43f)),
                end = polar(axle, inner * .86f, middle + minOf(70f, sweep * .43f)))
            val labelWidth = ((outer - inner) * .83f).toInt().coerceAtLeast(1)
            val labelHeight = (at - axle).getDistance() *
                sin(Math.toRadians((sweep * .35f).coerceAtMost(65f).toDouble())).toFloat() * 2
            val fullText = measurer.measure(entry.label,
                style = TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                constraints = Constraints(maxWidth = labelWidth), maxLines = 2)
            val text = if (!fullText.hasVisualOverflow && fullText.size.height <= labelHeight) fullText
            else measurer.measure((index + 1).toString(),
                style = TextStyle(color = Color.White, fontSize = 12.dp.toSp(), fontWeight = FontWeight.Bold))
            val upright = if (middle > 90f && middle < 270f) middle + 180f else middle
            val textOrigin = at - Offset(text.size.width / 2f, text.size.height / 2f)
            val winner = entry.id == winnerId
            // The drawing closure captures only precomputed path, brushes and text layout.
            val drawSegment: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit = {
                drawPath(path, Color(0xFF06041A), style = Stroke(radius * .023f))
                drawPath(path, face)
                drawPath(path, reflection)
                drawPath(path, color.copy(alpha = .70f), style = Stroke(radius * .008f))
                if (winner) {
                    drawPath(path, color.copy(alpha = .32f), style = Stroke(radius * .048f))
                    drawPath(path, Color.White.copy(alpha = .18f))
                    drawPath(path, Color.White.copy(alpha = .95f), style = Stroke(radius * .013f))
                }
                rotate(upright, at) {
                    drawRoundRect(deepIndigo.copy(alpha = .69f),
                        textOrigin - Offset(3.dp.toPx(), 2.dp.toPx()),
                        Size(text.size.width + 6.dp.toPx(), text.size.height + 4.dp.toPx()),
                        androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()))
                    drawText(text, topLeft = textOrigin)
                }
            }
            drawSegment
        }
        val railRadius = radius * .937f
        val railTopLeft = axle - Offset(railRadius, railRadius)
        val railSize = Size(railRadius * 2, railRadius * 2)
        val jewelRadius = radius * .03f
        val layerSize = IntSize(size.width.toInt(), size.height.toInt())
        var recordSegments = true
        onDrawBehind {
            if (recordSegments) {
                segmentLayer.record(density, direction, layerSize) {
                    segments.forEach { drawSegment -> drawSegment() }
                }
                recordSegments = false
            }
            drawCircle(aura, radius * 1.10f, axle)
            drawCircle(deepIndigo, radius, axle)
            drawCircle(rimMetal, radius * .96f, axle, style = Stroke(radius * .078f))
            drawArc(rimMetal, -165f, 338f, false, rimTopLeft, rimSize, style = Stroke(radius * .009f))
            drawCircle(Color(0xFF28265A), radius * .886f, axle, style = Stroke(radius * .024f))
            for (index in 0 until 12) {
                val color = accentColors[index % accentColors.size]
                val start = index * 30f + 5f
                drawArc(color.copy(alpha = .26f), start, 15f, false, railTopLeft, railSize,
                    style = Stroke(radius * .034f))
                drawArc(color, start, 15f, false, railTopLeft, railSize,
                    style = Stroke(radius * .013f))
            }
            rotate(rotation(), axle) { drawLayer(segmentLayer) }
            drawCircle(deepIndigo, inner * .94f, axle)
            drawCircle(rimMetal, inner * .80f, axle, style = Stroke(radius * .027f))
            drawCircle(lavender.copy(alpha = .42f), inner * .95f, axle, style = Stroke(radius * .007f))
            drawCircle(hubFill, hub, axle)
            drawCircle(glint, hub, axle)
            drawCircle(hubFill, hub, axle, style = Stroke(radius * .014f))
            drawPath(crest, Color(0xFFFFF0FF))
            drawPath(pointer, violet.copy(alpha = .27f), style = Stroke(radius * .044f))
            drawPath(pointer, pointerFill)
            drawPath(pointer, lavender, style = Stroke(radius * .010f))
            drawCircle(deepIndigo, jewelRadius * 1.23f, jewel)
            drawCircle(jewelFill, jewelRadius, jewel)
        }
    })
}

private fun polar(center: Offset, radius: Float, angle: Float): Offset {
    val radians = Math.toRadians(angle.toDouble())
    return center + Offset(cos(radians).toFloat() * radius, sin(radians).toFloat() * radius)
}

private fun circle(center: Offset, radius: Float) = Rect(center, radius)

private fun roundedSector(center: Offset, inner: Float, outer: Float, start: Float, sweep: Float): Path {
    val end = start + sweep
    val round = minOf(5f, sweep * .17f)
    val inset = (outer - inner) * .13f
    val first = polar(center, outer, start + round)
    val outerEnd = polar(center, outer, end)
    val innerEnd = polar(center, inner, end)
    val innerStart = polar(center, inner, start)
    val outerStart = polar(center, outer, start)
    return Path().apply {
        moveTo(first.x, first.y)
        arcTo(circle(center, outer), start + round, sweep - round * 2, false)
        val endOuterBevel = polar(center, outer - inset, end)
        quadraticTo(outerEnd.x, outerEnd.y, endOuterBevel.x, endOuterBevel.y)
        val endInnerBevel = polar(center, inner + inset, end)
        lineTo(endInnerBevel.x, endInnerBevel.y)
        val innerArcStart = polar(center, inner, end - round)
        quadraticTo(innerEnd.x, innerEnd.y, innerArcStart.x, innerArcStart.y)
        arcTo(circle(center, inner), end - round, -(sweep - round * 2), false)
        val startInnerBevel = polar(center, inner + inset, start)
        quadraticTo(innerStart.x, innerStart.y, startInnerBevel.x, startInnerBevel.y)
        val startOuterBevel = polar(center, outer - inset, start)
        lineTo(startOuterBevel.x, startOuterBevel.y)
        quadraticTo(outerStart.x, outerStart.y, first.x, first.y)
        close()
    }
}

private fun sparkle(center: Offset, radius: Float) = Path().apply {
    val pinch = radius * .19f
    moveTo(center.x, center.y - radius)
    quadraticTo(center.x + pinch, center.y - pinch, center.x + radius, center.y)
    quadraticTo(center.x + pinch, center.y + pinch, center.x, center.y + radius)
    quadraticTo(center.x - pinch, center.y + pinch, center.x - radius, center.y)
    quadraticTo(center.x - pinch, center.y - pinch, center.x, center.y - radius)
    close()
}
