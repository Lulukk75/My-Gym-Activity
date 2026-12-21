package com.example.mygymactivity

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Small stick-figure illustration of an exercise, drawn with Compose Canvas (no image assets).
 * Names without a pose (custom exercises) get a generic dumbbell.
 */
@Composable
fun ExerciseIcon(exercise: String, modifier: Modifier = Modifier, iconSize: Dp = 36.dp) {
    val pose = POSES[exercise] ?: GENERIC_POSE
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .size(iconSize)
            .clip(shape)
            .background(HologramCyan.copy(alpha = 0.08f))
            .border(HologramCardBorder, shape)
            .semantics { contentDescription = "$exercise illustration" }
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val scale = size.minDimension / 100f
            val stroke = (size.minDimension * 0.055f).coerceAtLeast(1.2f)
            val bodyStyle = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val gearStyle = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val gearColor = HologramCyan.copy(alpha = 0.55f)

            fun toPath(points: List<Offset>) = Path().apply {
                points.forEachIndexed { i, p ->
                    val q = Offset(p.x * scale, p.y * scale)
                    if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y)
                }
            }

            // Floor
            drawLine(
                HologramCyan.copy(alpha = 0.25f),
                Offset(6f * scale, 95f * scale),
                Offset(94f * scale, 95f * scale),
                strokeWidth = stroke * 0.6f
            )
            pose.gear.forEach { drawPath(toPath(it), gearColor, style = gearStyle) }
            pose.rings.forEach {
                drawCircle(
                    gearColor,
                    radius = it.r * scale,
                    center = Offset(it.c.x * scale, it.c.y * scale),
                    style = gearStyle
                )
            }
            pose.body.forEach { drawPath(toPath(it), HologramCyan, style = bodyStyle) }
            drawCircle(
                HologramCyan,
                radius = 7f * scale,
                center = Offset(pose.head.x * scale, pose.head.y * scale),
                style = bodyStyle
            )
        }
    }
}

// ---- Pose data -------------------------------------------------------------------------------
// Coordinates are on a 100 x 100 grid, y grows downward, the floor is at y = 95.
// `body` lines are drawn bright, `gear` lines and `rings` (bars, plates, benches) dimmer.

private class Ring(val c: Offset, val r: Float)

private class Pose(
    val head: Offset,
    val body: List<List<Offset>>,
    val gear: List<List<Offset>> = emptyList(),
    val rings: List<Ring> = emptyList()
)

private fun o(x: Int, y: Int) = Offset(x.toFloat(), y.toFloat())

/** Polyline from x,y pairs. */
private fun l(vararg v: Int): List<Offset> = v.toList().chunked(2).map { o(it[0], it[1]) }

private fun ring(x: Int, y: Int, r: Int) = Ring(o(x, y), r.toFloat())

/** Barbell seen from the front: bar plus a plate at each end. */
private fun barbell(cx: Int, y: Int, halfWidth: Int) = listOf(
    l(cx - halfWidth, y, cx + halfWidth, y),
    l(cx - halfWidth, y - 6, cx - halfWidth, y + 6),
    l(cx + halfWidth, y - 6, cx + halfWidth, y + 6)
)

private fun standingFront() = listOf(
    l(50, 32, 50, 62),
    l(50, 62, 45, 78, 44, 94),
    l(50, 62, 55, 78, 56, 94)
)

private fun standingSide(x: Int = 44) = listOf(
    l(x, 32, x, 62),
    l(x, 62, x - 2, 78, x - 2, 94),
    l(x, 62, x + 3, 78, x + 4, 94)
)

/** Flat bench with the lifter lying on it (head left, feet right). */
private fun lyingOnBench() = listOf(
    l(28, 65, 62, 65),
    l(62, 65, 80, 60, 78, 92)
)

private val FLAT_BENCH = listOf(l(14, 72, 86, 72), l(18, 72, 18, 93), l(86, 72, 86, 93))

private val GENERIC_POSE = Pose(
    head = o(-50, -50), // off-canvas: no figure, just the dumbbell
    body = emptyList(),
    gear = listOf(
        l(30, 50, 70, 50),
        l(24, 36, 24, 64), l(32, 42, 32, 58),
        l(76, 36, 76, 64), l(68, 42, 68, 58)
    )
)

private val POSES: Map<String, Pose> = mapOf(
    // ---- Chest ----
    "Bench Press" to Pose(
        head = o(21, 65),
        body = lyingOnBench() + listOf(l(30, 65, 30, 50, 30, 36)),
        gear = FLAT_BENCH + barbell(30, 36, 10)
    ),
    "Incline Bench Press" to Pose(
        head = o(29, 43),
        body = listOf(
            l(36, 50, 60, 72), l(60, 72, 76, 66, 74, 93), l(36, 50, 36, 36, 36, 22)
        ),
        gear = listOf(l(32, 55, 56, 77), l(56, 77, 82, 77), l(58, 77, 58, 93), l(82, 77, 82, 93)) +
            barbell(36, 22, 10)
    ),
    "Decline Bench Press" to Pose(
        head = o(22, 66),
        body = listOf(
            l(30, 63, 62, 50), l(62, 50, 78, 52, 84, 66), l(30, 63, 30, 50, 30, 36)
        ),
        gear = listOf(l(22, 73, 70, 56), l(22, 73, 22, 93), l(70, 56, 70, 93)) + barbell(30, 36, 10)
    ),
    "Dumbbell Fly" to Pose(
        head = o(21, 65),
        body = lyingOnBench() + listOf(l(30, 65, 42, 50, 30, 38)),
        gear = FLAT_BENCH,
        rings = listOf(ring(30, 36, 4))
    ),
    "Push-Up" to Pose(
        head = o(23, 52),
        body = listOf(l(30, 58, 62, 75, 90, 91), l(30, 58, 30, 92))
    ),
    "Cable Crossover" to Pose(
        head = o(50, 24),
        body = listOf(
            l(50, 32, 50, 60),
            l(50, 60, 42, 76, 38, 94), l(50, 60, 60, 76, 64, 94),
            l(50, 35, 40, 42, 46, 54), l(50, 35, 60, 42, 54, 54)
        ),
        gear = listOf(l(8, 6, 46, 54), l(92, 6, 54, 54)),
        rings = listOf(ring(8, 6, 3), ring(92, 6, 3))
    ),
    "Chest Press Machine" to Pose(
        head = o(38, 24),
        body = listOf(
            l(38, 32, 38, 66), l(38, 66, 62, 66, 62, 93), l(38, 36, 55, 37, 72, 38)
        ),
        gear = listOf(l(30, 28, 30, 72), l(30, 72, 56, 72), l(72, 30, 72, 46))
    ),

    // ---- Back ----
    "Deadlift" to Pose(
        head = o(72, 32),
        body = listOf(l(40, 56, 65, 39), l(40, 56, 48, 76, 46, 93), l(65, 40, 61, 80)),
        rings = listOf(ring(61, 82, 12))
    ),
    "Pull-Up" to Pose(
        head = o(50, 24),
        body = listOf(
            l(50, 32, 50, 62), l(50, 62, 46, 78, 50, 92),
            l(44, 34, 56, 34), l(44, 34, 38, 22, 34, 8), l(56, 34, 62, 22, 66, 8)
        ),
        gear = listOf(l(22, 8, 78, 8))
    ),
    "Lat Pulldown" to Pose(
        head = o(42, 26),
        body = listOf(
            l(42, 34, 42, 66), l(42, 66, 66, 66, 66, 93), l(42, 38, 52, 46, 58, 28)
        ),
        gear = listOf(l(34, 74, 56, 74), l(50, 28, 68, 28), l(59, 6, 59, 28)),
        rings = listOf(ring(59, 5, 3))
    ),
    "Barbell Row" to Pose(
        head = o(77, 42),
        body = listOf(l(36, 52, 70, 44), l(36, 52, 44, 72, 40, 93), l(66, 46, 54, 56, 60, 64)),
        rings = listOf(ring(61, 69, 8))
    ),
    "Seated Cable Row" to Pose(
        head = o(34, 34),
        body = listOf(
            l(34, 42, 36, 70), l(36, 70, 56, 66, 76, 70), l(34, 46, 24, 54, 46, 58)
        ),
        gear = listOf(l(46, 58, 90, 52), l(80, 60, 80, 82), l(28, 78, 46, 78)),
        rings = listOf(ring(90, 52, 3))
    ),
    "Dumbbell Row" to Pose(
        head = o(28, 38),
        body = listOf(
            l(68, 48, 38, 42), l(68, 48, 74, 70, 74, 93), l(68, 48, 56, 64, 46, 64),
            l(38, 42, 34, 67), l(38, 42, 50, 50, 44, 58)
        ),
        gear = listOf(l(30, 68, 62, 68), l(32, 68, 32, 93), l(60, 68, 60, 93)),
        rings = listOf(ring(44, 61, 4))
    ),
    "T-Bar Row" to Pose(
        head = o(77, 42),
        body = listOf(l(36, 52, 70, 44), l(36, 52, 44, 72, 40, 93), l(66, 46, 58, 56, 62, 64)),
        gear = listOf(l(92, 92, 60, 64)),
        rings = listOf(ring(80, 85, 6))
    ),

    // ---- Shoulders ----
    "Overhead Press" to Pose(
        head = o(50, 24),
        body = standingFront() + listOf(l(50, 35, 38, 28, 38, 10), l(50, 35, 62, 28, 62, 10)),
        gear = barbell(50, 10, 14)
    ),
    "Dumbbell Shoulder Press" to Pose(
        head = o(50, 24),
        body = standingFront() + listOf(l(50, 35, 38, 28, 38, 12), l(50, 35, 62, 28, 62, 12)),
        rings = listOf(ring(38, 8, 4), ring(62, 8, 4))
    ),
    "Lateral Raise" to Pose(
        head = o(50, 24),
        body = standingFront() + listOf(l(50, 35, 68, 36, 86, 36), l(50, 35, 32, 36, 14, 36)),
        rings = listOf(ring(89, 36, 3), ring(11, 36, 3))
    ),
    "Front Raise" to Pose(
        head = o(44, 24),
        body = standingSide() + listOf(l(44, 35, 64, 35, 82, 35)),
        rings = listOf(ring(85, 35, 3))
    ),
    "Rear Delt Fly" to Pose(
        head = o(50, 36),
        body = listOf(
            l(50, 44, 50, 64),
            l(50, 64, 45, 80, 44, 94), l(50, 64, 55, 80, 56, 94),
            l(50, 47, 68, 52, 86, 56), l(50, 47, 32, 52, 14, 56)
        ),
        rings = listOf(ring(89, 57, 3), ring(11, 57, 3))
    ),
    "Face Pull" to Pose(
        head = o(40, 24),
        body = standingSide(40) + listOf(l(40, 35, 52, 36, 48, 26)),
        gear = listOf(l(92, 8, 92, 94), l(92, 26, 48, 26)),
        rings = listOf(ring(92, 26, 3))
    ),
    "Arnold Press" to Pose(
        head = o(50, 24),
        body = standingFront() + listOf(l(50, 35, 32, 36, 40, 16), l(50, 35, 68, 36, 60, 16)),
        rings = listOf(ring(41, 12, 4), ring(59, 12, 4))
    ),

    // ---- Legs ----
    "Squat" to Pose(
        head = o(48, 31),
        body = listOf(l(36, 70, 46, 40), l(36, 70, 62, 66, 52, 93), l(46, 42, 38, 52)),
        rings = listOf(ring(44, 40, 8))
    ),
    "Front Squat" to Pose(
        head = o(44, 31),
        body = listOf(l(36, 68, 42, 40), l(36, 68, 62, 64, 52, 93), l(42, 42, 54, 46)),
        rings = listOf(ring(54, 42, 8))
    ),
    "Leg Press" to Pose(
        head = o(18, 44),
        body = listOf(l(24, 50, 36, 68), l(36, 68, 62, 50, 80, 42)),
        gear = listOf(l(14, 52, 34, 76), l(34, 76, 50, 76), l(76, 32, 85, 50))
    ),
    "Romanian Deadlift" to Pose(
        head = o(75, 40),
        body = listOf(l(36, 50, 66, 43), l(36, 50, 40, 72, 42, 93), l(66, 44, 62, 70)),
        rings = listOf(ring(62, 76, 10))
    ),
    "Lunge" to Pose(
        head = o(50, 24),
        body = listOf(
            l(50, 32, 50, 58),
            l(50, 58, 68, 62, 68, 93), l(50, 58, 34, 82, 22, 92),
            l(50, 35, 52, 46, 50, 56)
        )
    ),
    "Leg Extension" to Pose(
        head = o(38, 24),
        body = listOf(
            l(38, 32, 38, 64), l(38, 64, 62, 64, 84, 52), l(38, 36, 48, 60)
        ),
        gear = listOf(l(28, 30, 28, 70), l(28, 70, 56, 70), l(81, 44, 88, 58))
    ),
    "Leg Curl" to Pose(
        head = o(19, 58),
        body = listOf(l(26, 60, 58, 62), l(58, 62, 80, 62, 70, 40)),
        gear = listOf(l(14, 70, 86, 70), l(18, 70, 18, 93), l(82, 70, 82, 93))
    ),
    "Calf Raise" to Pose(
        head = o(50, 22),
        body = listOf(
            l(50, 30, 50, 58), l(50, 58, 50, 76, 50, 86, 60, 92),
            l(50, 33, 52, 46, 52, 56)
        ),
        gear = listOf(l(74, 62, 74, 46), l(70, 50, 74, 46, 78, 50)),
        rings = listOf(ring(52, 59, 3))
    ),
    "Hip Thrust" to Pose(
        head = o(14, 54),
        body = listOf(
            l(20, 60, 50, 56), l(50, 56, 70, 60, 72, 93), l(22, 62, 36, 58, 46, 52)
        ),
        gear = listOf(l(8, 66, 34, 66), l(12, 66, 12, 93), l(32, 66, 32, 93)),
        rings = listOf(ring(50, 49, 7))
    ),

    // ---- Arms ----
    "Barbell Curl" to Pose(
        head = o(44, 24),
        body = standingSide() + listOf(l(44, 35, 46, 50, 62, 40)),
        rings = listOf(ring(62, 40, 5))
    ),
    "Dumbbell Curl" to Pose(
        head = o(50, 24),
        body = standingFront() + listOf(l(50, 35, 42, 52, 40, 38), l(50, 35, 58, 52, 60, 38)),
        rings = listOf(ring(40, 34, 4), ring(60, 34, 4))
    ),
    "Hammer Curl" to Pose(
        head = o(50, 24),
        body = standingFront() + listOf(l(50, 35, 42, 52, 40, 38), l(50, 35, 58, 52, 60, 38)),
        gear = listOf(l(40, 30, 40, 40), l(60, 30, 60, 40))
    ),
    "Triceps Pushdown" to Pose(
        head = o(44, 24),
        body = standingSide() + listOf(l(44, 36, 46, 50, 58, 62)),
        gear = listOf(l(66, 8, 58, 62), l(52, 62, 64, 62)),
        rings = listOf(ring(66, 6, 3))
    ),
    "Skull Crusher" to Pose(
        head = o(21, 65),
        body = lyingOnBench() + listOf(l(30, 65, 30, 40, 24, 52)),
        gear = FLAT_BENCH,
        rings = listOf(ring(24, 50, 4))
    ),
    "Overhead Triceps Extension" to Pose(
        head = o(46, 24),
        body = standingSide(46) + listOf(l(46, 35, 50, 12, 38, 22)),
        rings = listOf(ring(37, 26, 4))
    ),
    "Dips" to Pose(
        head = o(40, 22),
        body = listOf(
            l(40, 30, 42, 62), l(42, 62, 50, 78, 38, 88), l(40, 33, 46, 40, 40, 47)
        ),
        gear = listOf(l(28, 48, 56, 48), l(30, 48, 30, 94), l(56, 48, 56, 94))
    ),

    // ---- Core ----
    "Plank" to Pose(
        head = o(21, 60),
        body = listOf(l(28, 66, 60, 74, 90, 90), l(28, 66, 30, 90, 42, 90))
    ),
    "Crunch" to Pose(
        head = o(38, 58),
        body = listOf(
            l(46, 66, 60, 84), l(60, 84, 76, 66, 78, 88), l(48, 70, 38, 64, 42, 56)
        )
    ),
    "Hanging Leg Raise" to Pose(
        head = o(40, 24),
        body = listOf(
            l(42, 32, 44, 60), l(44, 60, 66, 61, 88, 60), l(42, 32, 52, 20, 54, 8)
        ),
        gear = listOf(l(30, 8, 78, 8))
    ),
    "Russian Twist" to Pose(
        head = o(26, 44),
        body = listOf(
            l(32, 52, 46, 76), l(46, 76, 68, 64, 86, 56), l(32, 54, 44, 60, 56, 66)
        ),
        rings = listOf(ring(59, 68, 4))
    ),
    "Ab Wheel Rollout" to Pose(
        head = o(78, 50),
        body = listOf(l(14, 88, 30, 90), l(30, 90, 71, 56), l(71, 56, 86, 84)),
        rings = listOf(ring(86, 86, 8))
    )
)
