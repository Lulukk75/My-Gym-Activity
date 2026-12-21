package com.example.mygymactivity

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.ceil

/** Choices for the rest timer. 0 means the timer is off and never starts by itself. */
val REST_DURATION_OPTIONS = listOf(0, 60, 90, 120)
const val DEFAULT_REST_SECONDS = 90

/**
 * In-app rest timer. [endsAt] is the wall-clock end time in epoch millis, or null when no
 * countdown is running. The caller owns that state so it survives rotation.
 *
 * The timer only runs while the app process is alive. There is no notification or alarm.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestTimerCard(
    durationSec: Int,
    onDurationChange: (Int) -> Unit,
    endsAt: Long?,
    onStart: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(endsAt) {
        if (endsAt == null) return@LaunchedEffect
        while (true) {
            now = System.currentTimeMillis()
            if (now >= endsAt) break
            delay(200)
        }
        // Skip the buzz if the countdown finished long ago (for example, restored after a restart).
        if (now - endsAt < 3_000) vibrateRestOver(context)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = hologramCardColors(),
        border = HologramCardBorder
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            when {
                endsAt != null && now < endsAt -> {
                    val remaining = ceil((endsAt - now) / 1000.0).toInt()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Rest  ${formatClock(remaining)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = HologramCyan,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onStop) { Text("Skip") }
                    }
                }
                endsAt != null -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Rest over. Next set!",
                            style = MaterialTheme.typography.titleMedium,
                            color = HologramCyan,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onStop) { Text("OK") }
                    }
                }
                else -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Rest timer",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f)
                        )
                        if (durationSec > 0) {
                            TextButton(onClick = onStart) { Text("Start") }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        REST_DURATION_OPTIONS.forEach { option ->
                            FilterChip(
                                selected = option == durationSec,
                                onClick = { onDurationChange(option) },
                                label = { Text(if (option == 0) "Off" else "${option}s") }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatClock(totalSeconds: Int): String =
    "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)

private fun vibrateRestOver(context: Context) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        context.getSystemService(Vibrator::class.java)
    }
    if (vibrator != null && vibrator.hasVibrator()) {
        vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 350, 150, 350), -1))
    }
}
