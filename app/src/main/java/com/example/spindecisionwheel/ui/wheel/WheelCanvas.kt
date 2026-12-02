package com.example.spindecisionwheel.ui.wheel

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spindecisionwheel.model.Entry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

private val violet = Color(0xFF974CFF)
private val orchid = Color(0xFFD75BFF)
private val cyan = Color(0xFF39EBFF)
private val sapphire = Color(0xFF587BFF)
private val lavender = Color(0xFFE2C4FF)
private val deepIndigo = Color(0xFF100D32)
private val segmentColors = listOf(orchid, cyan, sapphire, violet, orchid, cyan, violet, sapphire)
internal fun segmentColor(index: Int): Color = segmentColors[index % segmentColors.size]
private val accentColors = listOf(cyan, orchid, lavender, sapphire)

@Composable
fun WheelCanvas(
    entries: List<Entry>,
    rotation: () -> Float,
    hubSize: Dp,
    winnerId: String?,
    modifier: Modifier = Modifier,
    settledAngle: Float = 0f,
    onNumberedModeChanged: (Boolean) -> Unit = {},
    showLabels: Boolean = true,
    compact: Boolean = false,
    upcomingAngle: Float? = null,
) {
    // Settling tests the same text layouts against a new angle. Retain those
    // measurements so opening the result does less text shaping.
    val measurer = rememberTextMeasurer(cacheSize = if (compact) 24 else 96)
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val fonts = LocalFontFamilyResolver.current
    val currentRotation = rememberUpdatedState(rotation)
    var dimensions by remember { mutableStateOf(IntSize.Zero) }
    val entryIds = remember(entries) { entries.map(Entry::id) }
    val victory = animateFloatAsState(if (winnerId == null) 0f else 1f, tween(220), label = "Victory glow")
    val artwork = remember(entryIds, hubSize, density, direction, dimensions, compact) {
        with(density) {
            val size = Size(dimensions.width.toFloat(), dimensions.height.toFloat())
            val radius = size.minDimension * .45f
            if (entryIds.isEmpty() || radius < 4.dp.toPx()) return@with null
            val axleOffset = if (compact) radius * .05f else 8.dp.toPx()
            val axle = Offset(size.width / 2f, size.height / 2f + axleOffset)
            val outer = radius * .855f
            val inner = radius * .375f
            val sweep = 360f / entryIds.size
            val gap = minOf(2.2f, sweep * .085f)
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

            val segments = entryIds.mapIndexed { index, id ->
                val start = -90f + sweep * index
                val middle = start + sweep / 2
                val color = segmentColor(index)
                val path = if (entryIds.size == 1) Path().apply {
                    fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
                    addOval(circle(axle, outer))
                    addOval(circle(axle, inner))
                } else roundedSector(axle, inner, outer, start + gap, sweep - 2 * gap)
                val face = Brush.radialGradient(
                    listOf(deepIndigo, color.copy(alpha = .72f), color, lavender.copy(alpha = .89f)),
                    center = axle, radius = outer)
                val reflection = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = .38f), Color.Transparent, deepIndigo.copy(alpha = .47f)),
                    start = polar(axle, outer, middle - minOf(70f, sweep * .43f)),
                    end = polar(axle, inner * .86f, middle + minOf(70f, sweep * .43f)))
                val faceLayer: DrawScope.() -> Unit = {
                    drawPath(path, Color(0xFF06041A), style = Stroke(radius * .023f))
                    drawPath(path, face)
                    drawPath(path, reflection)
                    drawPath(path, color.copy(alpha = .70f), style = Stroke(radius * .008f))
                }
                val glowLayer: DrawScope.(Float) -> Unit = { strength ->
                    val gold = Color(0xFFFFD58B)
                    drawPath(path, gold, alpha = .22f * strength, style = Stroke(radius * .045f))
                    drawPath(path, gold, alpha = .11f * strength)
                    drawPath(path, gold, alpha = .93f * strength, style = Stroke(radius * .013f))
                }
                SegmentArtwork(id, faceLayer, glowLayer,
                    polar(axle, (inner + outer) / 2, middle), axle, middle)
            }
            val railRadius = radius * .937f
            val railTopLeft = axle - Offset(railRadius, railRadius)
            val railSize = Size(railRadius * 2, railRadius * 2)
            val jewelRadius = radius * .03f
            // Rasterize stable artwork only when its inputs change. Rotation then
            // composites textures instead of redrawing the glass paths and shaders.
            fun rasterize(draw: DrawScope.() -> Unit): ImageBitmap {
                val bitmap = ImageBitmap(size.width.toInt(), size.height.toInt())
                CanvasDrawScope().draw(density, direction, Canvas(bitmap), size, draw)
                return bitmap
            }
            val segmentsBitmap = rasterize { segments.forEach { it.face(this) } }
            val rimBitmap = rasterize {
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
            }
            val hubBitmap = rasterize {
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
            WheelArtwork(rimBitmap, segmentsBitmap, hubBitmap, axle.y / size.height, segments,
                segments.associate { it.id to it.glow }, inner, outer, sweep, gap)
        }
    }
    val fittedLabels = remember(entries, artwork, measurer, density, showLabels) {
        if (!showLabels || artwork == null) emptyList() else entries.map { entry ->
            measurer.fitWheelLabel(entry.label, artwork.inner, artwork.outer, artwork.sweep,
                artwork.gap, with(density) { 2.dp.toPx() })
        }
    }
    val numbered = fittedLabels.any { it == null }
    SideEffect { onNumberedModeChanged(numbered) }
    val labelArtwork = artwork?.takeIf { showLabels }
    fun renderLabels(art: WheelArtwork, angle: Float, textMeasurer: TextMeasurer): ImageBitmap =
        art.let {
            val size = Size(it.segments.width.toFloat(), it.segments.height.toFloat())
            val bitmap = ImageBitmap(it.segments.width, it.segments.height)
            CanvasDrawScope().draw(density, direction, Canvas(bitmap), size) {
                val halfway = (it.inner + it.outer) / 2f
                val wedgeWidth = 2f * halfway *
                    sin(Math.toRadians((it.sweep / 2f - it.gap).coerceIn(1f, 90f).toDouble())).toFloat()
                val numberStyle = floatingLabelStyle(
                    minOf(12.sp.toPx(), wedgeWidth * .57f, (it.outer - it.inner) * .55f).toSp(),
                    1.5.dp.toPx(),
                )
                it.labels.forEachIndexed { index, segment ->
                    val label = fittedLabels[index].takeUnless { numbered }
                    val radialAngle = segment.angle + angle
                    var placement = label?.let { fitted ->
                        bestWheelLabelPlacement(fitted, radialAngle, it.inner, it.outer, it.sweep, it.gap)
                    }
                    if (placement != null && placement.angle != 0f) {
                        val horizontal = textMeasurer.fitWheelLabel(entries[index].label, it.inner, it.outer,
                            it.sweep, it.gap, 2.dp.toPx(), horizontalAngle = radialAngle)
                        if (horizontal != null) placement = WheelLabelPlacement(
                            horizontal.layout, checkNotNull(horizontal.horizontalRadius), 0f,
                        )
                    }
                    val text = placement?.layout ?: textMeasurer.measure((index + 1).toString(),
                        style = numberStyle)
                    val center = placement?.let { polar(segment.axle, it.radius, segment.angle) } ?: segment.center
                    rotate((placement?.angle ?: 0f) - angle, center) {
                        val position = center - Offset(text.size.width / 2f, text.size.height / 2f)
                        drawText(text, color = deepIndigo, topLeft = position,
                            drawStyle = Stroke(1.dp.toPx()))
                        drawText(text, topLeft = position)
                    }
                }
            }
            bitmap
        }
    var prepared by remember(labelArtwork, fittedLabels, fonts, density, direction) {
        mutableStateOf<Pair<Float, ImageBitmap>?>(null)
    }
    val requestedAngle = upcomingAngle ?: settledAngle
    LaunchedEffect(labelArtwork, fittedLabels, fonts, density, direction, requestedAngle) {
        if (labelArtwork != null && upcomingAngle != null) {
            // The target is already selected. Prepare only its labels, off the
            // UI thread, with a text measurer owned by this worker.
            val bitmap = withContext(Dispatchers.Default) {
                val worker = TextMeasurer(fonts, density, direction, cacheSize = 96)
                renderLabels(labelArtwork, requestedAngle, worker)
            }
            prepared = requestedAngle to bitmap
        }
    }
    val matchingLabels = prepared?.takeIf { it.first == settledAngle }?.second
    val labels = remember(labelArtwork, settledAngle, density, direction, fittedLabels, matchingLabels) {
        matchingLabels ?: labelArtwork?.let { renderLabels(it, settledAngle, measurer) }
    }
    Box(modifier.aspectRatio(1f).onSizeChanged { dimensions = it }) {
        if (artwork != null) {
            Spacer(Modifier.matchParentSize().drawBehind { drawImage(artwork.rim) })
            Spacer(Modifier.matchParentSize()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(.5f, artwork.pivotY)
                    rotationZ = currentRotation.value()
                }
                .drawBehind {
                    drawImage(artwork.segments)
                    artwork.highlights[winnerId]?.invoke(this, victory.value)
                    labels?.let { drawImage(it) }
                })
            Spacer(Modifier.matchParentSize().drawBehind { drawImage(artwork.hub) })
        }
    }
}

private data class SegmentArtwork(
    val id: String,
    val face: DrawScope.() -> Unit,
    val glow: DrawScope.(Float) -> Unit,
    val center: Offset,
    val axle: Offset,
    val angle: Float,
)

private data class WheelArtwork(
    val rim: ImageBitmap,
    val segments: ImageBitmap,

    val hub: ImageBitmap,
    val pivotY: Float,
    val labels: List<SegmentArtwork>,
    val highlights: Map<String, DrawScope.(Float) -> Unit>,
    val inner: Float,
    val outer: Float,
    val sweep: Float,
    val gap: Float,
)

private fun floatingLabelStyle(size: TextUnit, shadowRadius: Float) = TextStyle(
    color = Color.White,
    fontSize = size,
    fontWeight = FontWeight.SemiBold,
    textAlign = TextAlign.Center,
    shadow = Shadow(Color.Black.copy(alpha = .98f), Offset(0f, shadowRadius / 2), shadowRadius),
)

private data class FittedWheelLabel(
    val layout: TextLayoutResult,
    val halfWidth: Float,
    val halfHeight: Float,
    val radialRadius: Float?,
    val tangentRadius: Float?,
    val horizontalRadius: Float?,
)

private data class WheelLabelPlacement(val layout: TextLayoutResult, val radius: Float, val angle: Float)

private fun bestWheelLabelPlacement(
    label: FittedWheelLabel, radialAngle: Float, inner: Float, outer: Float, sweep: Float, gap: Float,
): WheelLabelPlacement {
    val radial = uprightLabelAngle(radialAngle)
    val tangent = uprightLabelAngle(radialAngle + 90f)
    val useRadial = label.radialRadius != null &&
        (label.tangentRadius == null || kotlin.math.abs(radial) <= kotlin.math.abs(tangent))
    val fallbackAngle = if (useRadial) radial else tangent
    val fallbackRadius = if (useRadial) label.radialRadius else label.tangentRadius
    val edgeSlope = labelEdgeSlope(sweep, gap)
    // Try both sides of horizontal, then retain the known-safe radial or tangent layout.
    for (degrees in 0..kotlin.math.abs(fallbackAngle).toInt() step 5) {
        val angle = degrees.toFloat()
        labelRadius(label.halfWidth, label.halfHeight, angle - radialAngle, inner, outer, edgeSlope)
            ?.let { return WheelLabelPlacement(label.layout, it, angle) }
        if (degrees != 0) {
            labelRadius(label.halfWidth, label.halfHeight, -angle - radialAngle, inner, outer, edgeSlope)
                ?.let { return WheelLabelPlacement(label.layout, it, -angle) }
        }
    }
    return WheelLabelPlacement(label.layout, checkNotNull(fallbackRadius), fallbackAngle)
}

internal fun uprightLabelAngle(angle: Float): Float = ((angle + 90f) % 180f + 180f) % 180f - 90f

private fun labelEdgeSlope(sweep: Float, gap: Float): Float =
    tan(Math.toRadians((sweep / 2 - gap - minOf(2f, sweep * .10f))
        .coerceIn(1f, 89f).toDouble())).toFloat()

internal fun labelRadius(
    halfWidth: Float, halfHeight: Float, angle: Float,
    inner: Float, outer: Float, edgeSlope: Float,
): Float? {
    val radians = Math.toRadians(angle.toDouble())
    val cosine = cos(radians).toFloat()
    val sine = sin(radians).toFloat()
    var nearest = inner
    var farthest = outer
    for (xSign in -1..1 step 2) {
        for (ySign in -1..1 step 2) {
            val x = xSign * halfWidth
            val y = ySign * halfHeight
            val radial = x * cosine - y * sine
            val sideways = x * sine + y * cosine
            nearest = maxOf(nearest, maxOf(inner, kotlin.math.abs(sideways) / edgeSlope) - radial)
            farthest = minOf(farthest, sqrt((outer * outer - sideways * sideways).coerceAtLeast(0f)) - radial)
        }
    }
    return if (nearest <= farthest) ((inner + outer) / 2f).coerceIn(nearest, farthest) else null
}

private fun TextMeasurer.fitWheelLabel(
    label: String,
    inner: Float,
    outer: Float,
    sweep: Float,
    gap: Float,
    padding: Float,
    horizontalAngle: Float? = null,
): FittedWheelLabel? {
    val words = label.trim().split(Regex("\\s+"))
    val oneLine = words.joinToString(" ")
    // Check the padded text rectangle against both arcs and the nearer radial edge.
    val halfAngle = Math.toRadians((sweep / 2 - gap - minOf(2f, sweep * .10f))
        .coerceIn(1f, 89f).toDouble())
    val edgeSlope = labelEdgeSlope(sweep, gap)
    val maxWidth = maxOf(outer - inner, 2f * outer * sin(halfAngle).toFloat())
        .minus(2 * padding).toInt()
    if (maxWidth < 1) return null
    val splitPoints = (1 until oneLine.length).filter { oneLine[it] == ' ' || oneLine[it - 1] == '-' }
        .sortedBy { kotlin.math.abs(it * 2 - oneLine.length) }
    val styles = (16 downTo 12).map { floatingLabelStyle(it.sp, padding / 2) } +
        floatingLabelStyle(12.sp, padding / 2).copy(
            textGeometricTransform = TextGeometricTransform(scaleX = .88f),
        )
    for (style in styles) {
        fun fit(value: String, lines: Int): FittedWheelLabel? {
            val text = measure(value, style, softWrap = false, maxLines = lines,
                constraints = Constraints(maxWidth = maxWidth))
            val halfWidth = text.size.width / 2f + padding
            val halfHeight = text.size.height / 2f + padding
            if (text.hasVisualOverflow) return null
            if (horizontalAngle != null) {
                val radius = labelRadius(halfWidth, halfHeight, -horizontalAngle, inner, outer, edgeSlope)
                    ?: return null
                return FittedWheelLabel(text, halfWidth, halfHeight, null, null, radius)
            }
            val radial = labelRadius(halfWidth, halfHeight, 0f, inner, outer, edgeSlope)
            val tangent = labelRadius(halfWidth, halfHeight, 90f, inner, outer, edgeSlope)
            return if (radial != null || tangent != null)
                FittedWheelLabel(text, halfWidth, halfHeight, radial, tangent, null) else null
        }
        fit(oneLine, 1)?.let { return it }
        // Explicit breaks keep the two lines balanced and avoid breaking a word.
        for (split in splitPoints) {
            fit(oneLine.substring(0, split) + "\n" + oneLine.substring(split).trimStart(), 2)?.let { return it }
        }
    }
    return null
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
