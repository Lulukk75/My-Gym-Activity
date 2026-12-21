package com.example.mygymactivity

import com.example.mygymactivity.data.WorkoutSet
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale

/** Epley estimate of the heaviest weight you could lift once. A single rep is its own 1RM. */
fun estimatedOneRepMax(weightKg: Double, reps: Int): Double =
    if (reps <= 1) weightKg else weightKg * (1 + reps / 30.0)

/** Total weight moved: weight x sets x reps, summed. */
fun totalVolumeKg(sets: List<WorkoutSet>): Double =
    sets.sumOf { it.weightKg * it.setCount * it.reps }

/**
 * Finds the sets that beat everything logged earlier for the same exercise.
 * Returns set id -> label ("Weight PR" or "1RM PR").
 *
 * The first time an exercise is logged is never a PR, because there is nothing to beat.
 * Exercises are matched ignoring case and surrounding spaces.
 */
fun personalRecordLabels(sets: List<WorkoutSet>): Map<Long, String> {
    val labels = HashMap<Long, String>()
    val bestWeight = HashMap<String, Double>()
    val bestOneRepMax = HashMap<String, Double>()

    for (set in sets.sortedWith(compareBy({ it.timestamp }, { it.id }))) {
        val key = set.exercise.trim().lowercase()
        val oneRepMax = estimatedOneRepMax(set.weightKg, set.reps)
        val previousWeight = bestWeight[key]
        val previousOneRepMax = bestOneRepMax[key]

        if (previousWeight != null && previousOneRepMax != null) {
            when {
                set.weightKg > previousWeight -> labels[set.id] = "Weight PR"
                oneRepMax > previousOneRepMax -> labels[set.id] = "1RM PR"
            }
        }
        bestWeight[key] = maxOf(previousWeight ?: 0.0, set.weightKg)
        bestOneRepMax[key] = maxOf(previousOneRepMax ?: 0.0, oneRepMax)
    }
    return labels
}

fun trainingDays(sets: List<WorkoutSet>): Set<LocalDate> =
    sets.map { Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault()).toLocalDate() }.toSet()

data class StreakInfo(
    /** Consecutive training days ending today (or yesterday, if you have not trained yet today). */
    val currentDays: Int,
    val bestDays: Int,
    /** Consecutive weeks with at least one workout, ending this week (or last week). */
    val currentWeeks: Int
)

fun computeStreaks(
    trainedDays: Set<LocalDate>,
    today: LocalDate,
    firstDayOfWeek: DayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek
): StreakInfo {
    if (trainedDays.isEmpty()) return StreakInfo(0, 0, 0)

    // Today without a workout yet does not break the streak; it only breaks once a full day is missed.
    var cursor = if (today in trainedDays) today else today.minusDays(1)
    var currentDays = 0
    while (cursor in trainedDays) {
        currentDays++
        cursor = cursor.minusDays(1)
    }

    var bestDays = 0
    var run = 0
    var previous: LocalDate? = null
    for (day in trainedDays.sorted()) {
        run = if (previous != null && previous.plusDays(1) == day) run + 1 else 1
        bestDays = maxOf(bestDays, run)
        previous = day
    }

    fun weekStart(day: LocalDate): LocalDate = day.with(TemporalAdjusters.previousOrSame(firstDayOfWeek))
    val trainedWeeks = trainedDays.map { weekStart(it) }.toSet()
    var week = weekStart(today)
    if (week !in trainedWeeks) week = week.minusWeeks(1)
    var currentWeeks = 0
    while (week in trainedWeeks) {
        currentWeeks++
        week = week.minusWeeks(1)
    }

    return StreakInfo(currentDays, bestDays, currentWeeks)
}
