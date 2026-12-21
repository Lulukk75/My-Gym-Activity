package com.example.mygymactivity

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val HologramCyan = Color(0xFF4DE8FF)
private val HologramDeep = Color(0xFF020B14)
private val HologramMid = Color(0xFF06202E)

val HologramCardBorder = BorderStroke(1.dp, HologramCyan.copy(alpha = 0.35f))

@Composable
fun hologramCardColors(): CardColors =
    CardDefaults.cardColors(
        containerColor = Color(0xFF0B2A3A).copy(alpha = 0.85f),
        contentColor = Color(0xFFD8F8FF)
    )

private class Vec3(val x: Float, val y: Float, val z: Float)
private class Edge(val a: Vec3, val b: Vec3)

private fun cylinderEdges(x0: Float, x1: Float, radius: Float, sides: Int): List<Edge> {
    val edges = mutableListOf<Edge>()
    val ringA = List(sides) { i ->
        val t = 2 * PI.toFloat() * i / sides
        Vec3(x0, radius * cos(t), radius * sin(t))
    }
    val ringB = List(sides) { i ->
        val t = 2 * PI.toFloat() * i / sides
        Vec3(x1, radius * cos(t), radius * sin(t))
    }
    for (i in 0 until sides) {
        val next = (i + 1) % sides
        edges += Edge(ringA[i], ringA[next])
        edges += Edge(ringB[i], ringB[next])
        edges += Edge(ringA[i], ringB[i])
    }
    return edges
}

private fun dumbbellEdges(): List<Edge> {
    val edges = mutableListOf<Edge>()
    edges += cylinderEdges(-1.1f, 1.1f, 0.12f, 8)
    for (side in listOf(-1f, 1f)) {
        edges += cylinderEdges(side * 0.75f, side * 0.95f, 0.8f, 12)
        edges += cylinderEdges(side * 0.97f, side * 1.12f, 0.55f, 12)
        edges += cylinderEdges(side * 1.12f, side * 1.3f, 0.2f, 8)
    }
    return edges
}

private const val STATIC_TIME = 0.15f

@Composable
fun HologramBackground(animated: Boolean, modifier: Modifier = Modifier) {
    val edges = remember { dumbbellEdges() }

    Box(modifier = modifier) {
        if (animated) {
            val transition = rememberInfiniteTransition(label = "hologram")
            val time by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing), RepeatMode.Restart),
                label = "hologramTime"
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawHologram(edges, time, flicker = 0.9f + 0.1f * sin(2 * PI.toFloat() * time * 37f))
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawHologram(edges, STATIC_TIME, flicker = 1f)
            }
        }
    }
}

private fun DrawScope.drawHologram(edges: List<Edge>, time: Float, flicker: Float) {
    drawRect(Brush.verticalGradient(listOf(HologramDeep, HologramMid, HologramDeep)))
    drawFloorGrid(time, flicker)
    drawProjectorRings(time, flicker)
    drawDumbbell(edges, time, flicker)
    drawScanlines(time)
}

private fun DrawScope.drawFloorGrid(time: Float, flicker: Float) {
    val horizonY = size.height * 0.62f
    val vanishing = Offset(size.width / 2f, horizonY)
    val gridAlpha = 0.16f * flicker

    val columns = 14
    for (i in -columns..columns) {
        val bottomX = size.width / 2f + i * size.width * 0.16f
        drawLine(
            color = HologramCyan.copy(alpha = gridAlpha),
            start = vanishing,
            end = Offset(bottomX, size.height),
            strokeWidth = 1f
        )
    }

    val rows = 9
    for (i in 0 until rows) {
        val progress = ((i + time * 3f * rows / 3f) % rows) / rows
        val eased = progress * progress
        val y = horizonY + (size.height - horizonY) * eased
        drawLine(
            color = HologramCyan.copy(alpha = gridAlpha * (0.3f + eased)),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f
        )
    }
}

private fun DrawScope.drawProjectorRings(time: Float, flicker: Float) {
    val center = Offset(size.width / 2f, size.height * 0.66f)
    val baseRadius = size.width * 0.32f
    for (i in 0 until 3) {
        val phase = (time * 3f + i / 3f) % 1f
        val radius = baseRadius * (0.55f + 0.5f * phase)
        drawOval(
            color = HologramCyan.copy(alpha = 0.35f * (1f - phase) * flicker),
            topLeft = Offset(center.x - radius, center.y - radius * 0.28f),
            size = Size(radius * 2f, radius * 0.56f),
            style = Stroke(width = 2f)
        )
    }
}

private fun DrawScope.drawDumbbell(edges: List<Edge>, time: Float, flicker: Float) {
    val yaw = 2 * PI.toFloat() * time
    val pitch = 0.35f + 0.08f * sin(2 * PI.toFloat() * time * 2f)
    val cosY = cos(yaw)
    val sinY = sin(yaw)
    val cosP = cos(pitch)
    val sinP = sin(pitch)

    val cameraDistance = 4f
    val focal = size.width * 1.1f
    val center = Offset(size.width / 2f, size.height * 0.4f + 14f * sin(2 * PI.toFloat() * time * 3f))

    class Projected(val point: Offset, val depth: Float)

    fun project(v: Vec3): Projected {
        val x1 = v.x * cosY + v.z * sinY
        val z1 = -v.x * sinY + v.z * cosY
        val y2 = v.y * cosP - z1 * sinP
        val z2 = v.y * sinP + z1 * cosP
        val scale = focal / (cameraDistance + z2)
        return Projected(Offset(center.x + x1 * scale, center.y + y2 * scale), z2)
    }

    for (edge in edges) {
        val a = project(edge.a)
        val b = project(edge.b)
        val nearness = (1f - ((a.depth + b.depth) / 2f + 1.3f) / 2.6f).coerceIn(0f, 1f)
        val alpha = (0.25f + 0.6f * nearness) * flicker
        drawLine(HologramCyan.copy(alpha = alpha * 0.18f), a.point, b.point, strokeWidth = 7f)
        drawLine(HologramCyan.copy(alpha = alpha), a.point, b.point, strokeWidth = 1.6f)
    }
}

private fun DrawScope.drawScanlines(time: Float) {
    val spacing = 4.dp.toPx()
    var y = 0f
    while (y < size.height) {
        drawLine(
            color = Color.Black.copy(alpha = 0.18f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f
        )
        y += spacing
    }

    val bandHeight = size.height * 0.12f
    val bandTop = (time * 3f % 1f) * (size.height + bandHeight) - bandHeight
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, HologramCyan.copy(alpha = 0.10f), Color.Transparent),
            startY = bandTop,
            endY = bandTop + bandHeight
        ),
        topLeft = Offset(0f, bandTop),
        size = Size(size.width, bandHeight)
    )
}
