package com.example.spindecisionwheel.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private val deepIndigo = Color(0xFF14112E)
private val cosmicViolet = Color(0xFF39216B)
private val auroraPurple = Color(0xFF7135C7)
private val electricCyan = Color(0xFF167DAE)
private val neonLavender = Color(0xFFB57AF9)

internal fun Modifier.cosmicAuroraBackground() = drawWithCache {
    val width = size.width
    val height = size.height
    fun point(x: Float, y: Float) = Offset(width * x, height * y)

    val foundation = Brush.linearGradient(
        0f to Palette.background, .52f to deepIndigo, 1f to Palette.background,
        end = point(.76f, 1f),
    )
    val violetLight = Brush.radialGradient(
        listOf(auroraPurple.copy(alpha = .35f), cosmicViolet.copy(alpha = .15f), Color.Transparent),
        center = point(.06f, .08f),
        radius = (width * .85f).coerceAtLeast(1f),
    )
    val cyanLight = Brush.radialGradient(
        listOf(electricCyan.copy(alpha = .25f), Color.Transparent),
        center = point(.96f, .93f),
        radius = (width * .78f).coerceAtLeast(1f),
    )

    val upperEdge = Path().apply {
        moveTo(-width * .04f, height * .34f)
        cubicTo(width * .23f, height * .31f, width * .46f, height * .15f, width * .53f, -height * .03f)
    }
    val upperShape = Path().apply {
        addPath(upperEdge)
        lineTo(-width * .04f, -height * .03f)
        close()
    }
    val lowerEdge = Path().apply {
        moveTo(width * 1.04f, height * .65f)
        cubicTo(width * .79f, height * .68f, width * .57f, height * .88f, width * .49f, height * 1.03f)
    }
    val lowerShape = Path().apply {
        addPath(lowerEdge)
        lineTo(width * 1.04f, height * 1.03f)
        close()
    }
    val upperFill = Brush.linearGradient(
        listOf(cosmicViolet.copy(alpha = .24f), auroraPurple.copy(alpha = .035f)),
        point(0f, 0f), point(.50f, .30f),
    )
    val lowerFill = Brush.linearGradient(
        listOf(electricCyan.copy(alpha = .23f), electricCyan.copy(alpha = .025f)),
        point(1f, 1f), point(.59f, .72f),
    )
    val upperRim = Brush.linearGradient(
        listOf(Color.Transparent, neonLavender.copy(alpha = .23f), Color.Transparent),
        point(0f, .34f), point(.53f, 0f),
    )
    val lowerRim = Brush.linearGradient(
        listOf(Color.Transparent, Palette.cyan.copy(alpha = .19f), Color.Transparent),
        point(1f, .65f), point(.49f, 1f),
    )
    val rimStroke = Stroke(.8.dp.toPx())
    val orbitStroke = Stroke(.6.dp.toPx())
    val orbitColor = neonLavender.copy(alpha = .055f)
    val orbitSizes = listOf(Size(width * 1.20f, height * .60f), Size(width * 1.32f, height * .68f))

    onDrawBehind {
        if (width <= 0f || height <= 0f) return@onDrawBehind
        drawRect(foundation)
        drawRect(violetLight)
        drawRect(cyanLight)
        drawPath(upperShape, upperFill)
        drawPath(lowerShape, lowerFill)
        drawPath(upperEdge, upperRim, style = rimStroke)
        drawPath(lowerEdge, lowerRim, style = rimStroke)
        for (orbit in orbitSizes) {
            drawArc(
                orbitColor, startAngle = 18f, sweepAngle = 85f, useCenter = false,
                topLeft = point(-.32f, -.30f) - Offset(orbit.width / 2f, orbit.height / 2f),
                size = orbit, style = orbitStroke,
            )
            drawArc(
                orbitColor, startAngle = 193f, sweepAngle = 87f, useCenter = false,
                topLeft = point(1.22f, 1.17f) - Offset(orbit.width / 2f, orbit.height / 2f),
                size = orbit, style = orbitStroke,
            )
        }
    }
}

internal fun Modifier.cosmicAuroraSpotlight() = drawWithCache {
    val radius = size.minDimension * .59f
    val glow = Brush.radialGradient(
        listOf(auroraPurple.copy(alpha = .25f), Color.Transparent),
        center = Offset(size.width / 2f, size.height / 2f),
        radius = radius.coerceAtLeast(1f),
    )
    onDrawBehind { drawCircle(glow, radius) }
}
