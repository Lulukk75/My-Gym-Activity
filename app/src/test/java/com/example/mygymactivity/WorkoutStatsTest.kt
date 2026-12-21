package com.example.mygymactivity

import com.example.mygymactivity.data.WorkoutSet
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class WorkoutStatsTest {
    private fun set(id: Long, exercise: String, kg: Double, reps: Int, time: Long, sets: Int = 1) =
        WorkoutSet(id = id, exercise = exercise, weightKg = kg, setCount = sets, reps = reps, timestamp = time)

    @Test
    fun oneRepMax_singleRepIsTheWeightItself() {
        assertEquals(100.0, estimatedOneRepMax(100.0, 1), 0.001)
        assertEquals(100.0 * (1 + 10 / 30.0), estimatedOneRepMax(100.0, 10), 0.001)
    }

    @Test
    fun volume_multipliesWeightSetsAndReps() {
        val sets = listOf(set(1, "Squat", 50.0, 10, 1, sets = 3), set(2, "Squat", 20.0, 5, 2))
        assertEquals(50.0 * 3 * 10 + 20.0 * 5, totalVolumeKg(sets), 0.001)
    }

    @Test
    fun pr_firstEverLiftIsNotARecord() {
        assertEquals(emptyMap<Long, String>(), personalRecordLabels(listOf(set(1, "Bench Press", 60.0, 8, 100))))
    }

    @Test
    fun pr_heavierWeightIsFlagged_lighterAndEqualAreNot() {
        val sets = listOf(
            set(1, "Bench Press", 60.0, 8, 100),
            set(2, "Bench Press", 70.0, 5, 200),
            set(3, "Bench Press", 70.0, 5, 300),
            set(4, "Bench Press", 50.0, 5, 400)
        )
        assertEquals(mapOf(2L to "Weight PR"), personalRecordLabels(sets))
    }

    @Test
    fun pr_moreRepsAtSameWeightIsAOneRepMaxRecord() {
        val sets = listOf(set(1, "Row", 40.0, 8, 100), set(2, "Row", 40.0, 12, 200))
        assertEquals(mapOf(2L to "1RM PR"), personalRecordLabels(sets))
    }

    @Test
    fun pr_matchesExerciseNamesIgnoringCaseAndSpaces_andKeepsExercisesSeparate() {
        val sets = listOf(
            set(1, "Squat", 80.0, 5, 100),
            set(2, " squat ", 90.0, 5, 200),
            set(3, "Deadlift", 120.0, 5, 300)
        )
        assertEquals(mapOf(2L to "Weight PR"), personalRecordLabels(sets))
    }

    @Test
    fun pr_orderIsByTimeNotByListOrder() {
        // The app lists newest first; the heavier set at t=200 beats the one at t=100.
        val sets = listOf(set(2, "Squat", 90.0, 5, 200), set(1, "Squat", 80.0, 5, 100))
        assertEquals(mapOf(2L to "Weight PR"), personalRecordLabels(sets))
    }

    private val today = LocalDate.of(2026, 12, 21) // a Monday

    @Test
    fun streak_emptyIsZero() {
        assertEquals(StreakInfo(0, 0, 0), computeStreaks(emptySet(), today, DayOfWeek.MONDAY))
    }

    @Test
    fun streak_countsConsecutiveDaysEndingToday() {
        val days = setOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(5))
        val s = computeStreaks(days, today, DayOfWeek.MONDAY)
        assertEquals(3, s.currentDays)
        assertEquals(3, s.bestDays)
    }

    @Test
    fun streak_notTrainedYetTodayKeepsStreakAlive() {
        val days = setOf(today.minusDays(1), today.minusDays(2))
        assertEquals(2, computeStreaks(days, today, DayOfWeek.MONDAY).currentDays)
    }

    @Test
    fun streak_missingAFullDayBreaksIt_butBestIsKept() {
        val days = setOf(today.minusDays(2), today.minusDays(3), today.minusDays(4))
        val s = computeStreaks(days, today, DayOfWeek.MONDAY)
        assertEquals(0, s.currentDays)
        assertEquals(3, s.bestDays)
    }

    @Test
    fun weeks_consecutiveWeeksWithAnyWorkout() {
        // today = Mon 21 Dec. Weeks start Mon: 21 Dec, 14 Dec, 7 Dec; 30 Nov skipped.
        val days = setOf(today, today.minusDays(7), today.minusDays(14), today.minusDays(28))
        assertEquals(3, computeStreaks(days, today, DayOfWeek.MONDAY).currentWeeks)
    }

    @Test
    fun weeks_noWorkoutYetThisWeekStillCountsLastWeek() {
        val days = setOf(today.minusDays(3), today.minusDays(10)) // Fri 18 Dec, Fri 11 Dec
        assertEquals(2, computeStreaks(days, today, DayOfWeek.MONDAY).currentWeeks)
    }

    @Test
    fun weeks_respectsFirstDayOfWeek() {
        // Sun 20 Dec and Mon 21 Dec: one week if weeks start Sunday, two if they start Monday.
        val days = setOf(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 21))
        assertEquals(1, computeStreaks(days, today, DayOfWeek.SUNDAY).currentWeeks)
        assertEquals(2, computeStreaks(days, today, DayOfWeek.MONDAY).currentWeeks)
    }
}
