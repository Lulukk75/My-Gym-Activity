package com.example.mygymactivity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.platform.LocalContext
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mygymactivity.data.WorkoutSet
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymLogScreen(
    onOpenProfile: () -> Unit,
    hologramAnimated: Boolean,
    viewModel: WorkoutViewModel = viewModel()
) {
    val sets by viewModel.sets.collectAsState()
    val restSeconds by viewModel.restSeconds.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingSet by remember { mutableStateOf<WorkoutSet?>(null) }
    // Wall-clock end of the running rest countdown; saved so rotation does not reset it.
    var restEndsAt by rememberSaveable { mutableStateOf<Long?>(null) }

    val groupedByDay = sets.groupBy {
        Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
    }
    val prLabels = remember(sets) { personalRecordLabels(sets) }
    val trainedDays = remember(sets) { trainingDays(sets) }
    val today = LocalDate.now()

    Box(modifier = Modifier.fillMaxSize()) {
        HologramBackground(animated = hologramAnimated, modifier = Modifier.fillMaxSize())
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                TopAppBar(
                    title = { Text("My Gym Activity") },
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent
                    ),
                    actions = {
                        IconButton(onClick = onOpenProfile) {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Log a set")
                }
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding)) {
            RestTimerCard(
                durationSec = restSeconds,
                onDurationChange = viewModel::setRestSeconds,
                endsAt = restEndsAt,
                onStart = { restEndsAt = System.currentTimeMillis() + restSeconds * 1000L },
                onStop = { restEndsAt = null },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (sets.isNotEmpty()) {
                    item(key = "streaks") {
                        StreakCalendarCard(trainedDays = trainedDays, today = today)
                    }
                }
                if (sets.isEmpty()) {
                    item {
                        Text(
                            "No workouts logged yet. Tap + to record a set.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                groupedByDay.forEach { (day, daySets) ->
                    item(key = "header-$day") {
                        DayHeader(day, totalVolumeKg(daySets))
                    }
                    daySets.groupBy { it.exercise }.forEach { (exercise, exerciseSets) ->
                        item(key = "exercise-$day-$exercise") {
                            ExerciseHeader(exercise, exerciseSets.sumOf { it.setCount })
                        }
                        items(exerciseSets, key = { it.id }) { set ->
                            SetCard(
                                set = set,
                                prLabel = prLabels[set.id],
                                onEdit = { editingSet = set },
                                onDelete = { viewModel.deleteSet(set) }
                            )
                        }
                    }
                }
            }
            }
        }
    }

    // Newest set first, because the list is sorted by timestamp descending.
    val lastSetFor: (String) -> WorkoutSet? = { name ->
        sets.firstOrNull { it.exercise.trim().equals(name.trim(), ignoreCase = true) }
    }

    if (showAddDialog) {
        AddSetDialog(
            editing = null,
            lastSetFor = lastSetFor,
            onDismiss = { showAddDialog = false },
            onConfirm = { exercise, weight, setCount, reps ->
                viewModel.addSet(exercise, weight, setCount, reps)
                showAddDialog = false
                if (restSeconds > 0) restEndsAt = System.currentTimeMillis() + restSeconds * 1000L
            }
        )
    }

    editingSet?.let { original ->
        AddSetDialog(
            editing = original,
            lastSetFor = lastSetFor,
            onDismiss = { editingSet = null },
            onConfirm = { exercise, weight, setCount, reps ->
                viewModel.updateSet(original, exercise, weight, setCount, reps)
                editingSet = null
            }
        )
    }
}

@Composable
private fun DayHeader(day: LocalDate, volumeKg: Double) {
    Column(modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)) {
        Text(
            text = day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Volume: ${"%,.0f".format(volumeKg)} kg",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ExerciseHeader(exercise: String, totalSets: Int) {
    Row(
        modifier = Modifier.padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ExerciseIcon(exercise, iconSize = 32.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$exercise · $totalSets ${if (totalSets == 1) "set" else "sets"} that day",
            style = MaterialTheme.typography.titleSmall,
            color = HologramCyan
        )
    }
}

@Composable
private fun SetCard(set: WorkoutSet, prLabel: String?, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit),
        colors = hologramCardColors(),
        border = HologramCardBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${formatWeight(set.weightKg)} kg · ${set.setCount} × ${set.reps}",
                    style = MaterialTheme.typography.titleSmall
                )
                if (prLabel != null) {
                    Text(
                        "🏆 $prLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = HologramCyan
                    )
                }
                Text(
                    Instant.ofEpochMilli(set.timestamp)
                        .atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("HH:mm")),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit set")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete set")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSetDialog(
    editing: WorkoutSet?,
    lastSetFor: (String) -> WorkoutSet?,
    onDismiss: () -> Unit,
    onConfirm: (exercise: String, weightKg: Double, setCount: Int, reps: Int) -> Unit
) {
    var exercise by rememberSaveable { mutableStateOf(editing?.exercise.orEmpty()) }
    var weight by rememberSaveable { mutableStateOf(editing?.let { formatWeight(it.weightKg) }.orEmpty()) }
    var setCount by rememberSaveable { mutableStateOf(editing?.setCount?.toString().orEmpty()) }
    var reps by rememberSaveable { mutableStateOf(editing?.reps?.toString().orEmpty()) }
    var prefilledFrom by remember { mutableStateOf<WorkoutSet?>(null) }
    var exerciseExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val openUrl: (String) -> Unit = { url ->
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No app available to open the tutorial link", Toast.LENGTH_SHORT).show()
        }
    }

    val weightValue = parseDecimal(weight)
    val setCountValue = setCount.toIntOrNull()
    val repsValue = reps.toIntOrNull()
    val canSave = exercise.isNotBlank() && weightValue != null && weightValue >= 0 &&
        setCountValue != null && setCountValue > 0 && repsValue != null && repsValue > 0

    val suggestionGroups = EXERCISES_BY_MUSCLE
        .mapValues { (_, names) -> names.filter { it.contains(exercise, ignoreCase = true) } }
        .filterValues { it.isNotEmpty() }
    val menuOpen = exerciseExpanded && suggestionGroups.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editing != null) "Edit set" else "Log a set") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = menuOpen,
                    onExpandedChange = { exerciseExpanded = it }
                ) {
                    OutlinedTextField(
                        value = exercise,
                        onValueChange = {
                            exercise = it
                            exerciseExpanded = true
                        },
                        label = { Text("Exercise") },
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOpen) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { exerciseExpanded = false }
                    ) {
                        suggestionGroups.forEach { (muscle, names) ->
                            Text(
                                muscle,
                                style = MaterialTheme.typography.labelMedium,
                                color = HologramCyan,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                            names.forEach { name ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    leadingIcon = { ExerciseIcon(name, iconSize = 32.dp) },
                                    trailingIcon = {
                                        IconButton(onClick = { openUrl(youtubeSearchUrl(name)) }) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "Watch tutorial")
                                        }
                                    },
                                    onClick = {
                                        exercise = name
                                        exerciseExpanded = false
                                        // Prefill from the last time, but never overwrite what the user typed.
                                        if (editing == null && weight.isBlank() && setCount.isBlank() && reps.isBlank()) {
                                            lastSetFor(name)?.let { last ->
                                                weight = formatWeight(last.weightKg)
                                                setCount = last.setCount.toString()
                                                reps = last.reps.toString()
                                                prefilledFrom = last
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                prefilledFrom?.let { last ->
                    Text(
                        "Filled in from your last ${last.exercise} set. Change anything you like.",
                        style = MaterialTheme.typography.bodySmall,
                        color = HologramCyan
                    )
                }
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = setCount,
                    onValueChange = { setCount = it },
                    label = { Text("Sets") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Reps") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = { onConfirm(exercise, weightValue!!, setCountValue!!, repsValue!!) }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

fun parseDecimal(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()

fun formatWeight(kg: Double): String =
    if (kg % 1.0 == 0.0) kg.toLong().toString() else kg.toString()
