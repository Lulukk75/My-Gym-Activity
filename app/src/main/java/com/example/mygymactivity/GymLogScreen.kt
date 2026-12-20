package com.example.mygymactivity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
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
fun GymLogScreen(onOpenProfile: () -> Unit, viewModel: WorkoutViewModel = viewModel()) {
    val sets by viewModel.sets.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    val groupedByDay = sets.groupBy {
        Instant.ofEpochMilli(it.timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Gym Activity") },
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
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
                    DayHeader(day)
                }
                items(daySets, key = { it.id }) { set ->
                    SetCard(set = set, onDelete = { viewModel.deleteSet(set) })
                }
            }
        }
    }

    if (showAddDialog) {
        AddSetDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { exercise, weight, reps ->
                viewModel.addSet(exercise, weight, reps)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun DayHeader(day: LocalDate) {
    Text(
        text = day.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
    )
}

@Composable
private fun SetCard(set: WorkoutSet, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(set.exercise, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${formatWeight(set.weightKg)} kg × ${set.reps} reps",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    Instant.ofEpochMilli(set.timestamp)
                        .atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("HH:mm")),
                    style = MaterialTheme.typography.bodySmall
                )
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
    onDismiss: () -> Unit,
    onConfirm: (exercise: String, weightKg: Double, reps: Int) -> Unit
) {
    var exercise by rememberSaveable { mutableStateOf("") }
    var weight by rememberSaveable { mutableStateOf("") }
    var reps by rememberSaveable { mutableStateOf("") }
    var exerciseExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val openUrl: (String) -> Unit = { url ->
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    val weightValue = weight.toDoubleOrNull()
    val repsValue = reps.toIntOrNull()
    val canSave = exercise.isNotBlank() && weightValue != null && repsValue != null && repsValue > 0

    val suggestions = ALL_EXERCISES.filter { it.contains(exercise, ignoreCase = true) }
    val menuOpen = exerciseExpanded && suggestions.isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log a set") },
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
                        suggestions.forEach { name ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                trailingIcon = {
                                    IconButton(onClick = { openUrl(youtubeSearchUrl(name)) }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Watch tutorial")
                                    }
                                },
                                onClick = {
                                    exercise = name
                                    exerciseExpanded = false
                                }
                            )
                        }
                    }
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
                onClick = { onConfirm(exercise, weightValue!!, repsValue!!) }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

fun formatWeight(kg: Double): String =
    if (kg % 1.0 == 0.0) kg.toLong().toString() else kg.toString()
