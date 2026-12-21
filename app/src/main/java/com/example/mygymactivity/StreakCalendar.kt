package com.example.mygymactivity

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

/** Streak numbers plus a month grid with the days you trained highlighted. */
@Composable
fun StreakCalendarCard(
    trainedDays: Set<LocalDate>,
    today: LocalDate,
    modifier: Modifier = Modifier
) {
    val locale = Locale.getDefault()
    val firstDayOfWeek = WeekFields.of(locale).firstDayOfWeek
    val streaks = computeStreaks(trainedDays, today, firstDayOfWeek)
    var monthOffset by rememberSaveable { mutableIntStateOf(0) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val month = YearMonth.from(today).plusMonths(monthOffset.toLong())

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = hologramCardColors(),
        border = HologramCardBorder
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StreakStat(streaks.currentDays, "day streak")
                StreakStat(streaks.currentWeeks, "week streak")
                StreakStat(streaks.bestDays, "best streak")
            }

            Text(
                if (expanded) "Tap to hide calendar" else "Tap to show calendar",
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )

            if (expanded) {

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { monthOffset-- }) { Text("‹") }
                Text(
                    month.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                // Future months hold no workouts, so don't let the user page past the current one.
                TextButton(onClick = { monthOffset++ }, enabled = monthOffset < 0) { Text("›") }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                for (i in 0 until 7) {
                    Text(
                        firstDayOfWeek.plus(i.toLong()).getDisplayName(TextStyle.NARROW, locale),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val leadingBlanks = (month.atDay(1).dayOfWeek.value - firstDayOfWeek.value + 7) % 7
            val cellCount = leadingBlanks + month.lengthOfMonth()
            val rows = (cellCount + 6) / 7
            for (row in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val dayNumber = row * 7 + col - leadingBlanks + 1
                        Box(
                            modifier = Modifier.weight(1f).aspectRatio(1f).padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (dayNumber in 1..month.lengthOfMonth()) {
                                val date = month.atDay(dayNumber)
                                DayCell(
                                    number = dayNumber,
                                    trained = date in trainedDays,
                                    isToday = date == today
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun StreakStat(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), style = MaterialTheme.typography.titleLarge, color = HologramCyan)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun DayCell(number: Int, trained: Boolean, isToday: Boolean) {
    var cell = Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape)
    if (trained) cell = cell.background(HologramCyan)
    if (isToday) cell = cell.border(1.5.dp, HologramCyan, CircleShape)
    Box(modifier = cell, contentAlignment = Alignment.Center) {
        Text(
            number.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = if (trained) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground
        )
    }
}
