package com.example.mygymactivity

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mygymactivity.data.BodyWeightEntry
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    hologramAnimated: Boolean,
    animationEnabled: Boolean,
    onAnimationEnabledChange: (Boolean) -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val heightCm by viewModel.heightCm.collectAsState()
    val entries by viewModel.entries.collectAsState()
    var heightText by rememberSaveable { mutableStateOf("") }
    var weightText by rememberSaveable { mutableStateOf("") }

    val heightValue = parseDecimal(heightText)
    val weightValue = parseDecimal(weightText)
    val latestWeight = entries.firstOrNull()?.weightKg
    val bmiValue = latestWeight?.let { bmi(heightCm, it) }

    BackHandler(onBack = onBack)

    Box(modifier = Modifier.fillMaxSize()) {
        HologramBackground(animated = hologramAnimated, modifier = Modifier.fillMaxSize())
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            topBar = {
                TopAppBar(
                    title = { Text("Profile") },
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("Height", style = MaterialTheme.typography.titleMedium)
                    if (heightCm > 0) {
                        Text(
                            "Current: ${formatWeight(heightCm)} cm",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it },
                            label = { Text("Height (cm)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            enabled = heightValue != null && heightValue > 0,
                            onClick = {
                                heightValue?.let { viewModel.setHeight(it) }
                                heightText = ""
                            }
                        ) {
                            Text("Save")
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = hologramCardColors(),
                        border = HologramCardBorder
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("BMI", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = when {
                                    bmiValue != null -> "%.1f (${bmiCategory(bmiValue)})".format(bmiValue)
                                    heightCm <= 0 -> "Enter your height to calculate BMI."
                                    else -> "Log a body weight to calculate BMI."
                                },
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                item {
                    Text(
                        "Body weight",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            enabled = weightValue != null && weightValue > 0,
                            onClick = {
                                weightValue?.let { viewModel.addBodyWeight(it) }
                                weightText = ""
                            }
                        ) {
                            Text("Add")
                        }
                    }
                }

                items(entries, key = { it.id }) { entry ->
                    BodyWeightCard(entry = entry, onDelete = { viewModel.deleteBodyWeight(entry) })
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Animated background", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Turn off to save battery.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(checked = animationEnabled, onCheckedChange = onAnimationEnabledChange)
                    }
                }
                item {
                    Text(
                        "Version ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BodyWeightCard(entry: BodyWeightEntry, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = hologramCardColors(),
        border = HologramCardBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${formatWeight(entry.weightKg)} kg",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    Instant.ofEpochMilli(entry.timestamp)
                        .atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm")),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete entry")
            }
        }
    }
}

private fun bmi(heightCm: Double, weightKg: Double): Double? {
    if (heightCm <= 0) return null
    val heightM = heightCm / 100.0
    return weightKg / (heightM * heightM)
}

private fun bmiCategory(bmi: Double): String = when {
    bmi < 18.5 -> "Underweight"
    bmi < 25.0 -> "Normal"
    bmi < 30.0 -> "Overweight"
    else -> "Obese"
}
