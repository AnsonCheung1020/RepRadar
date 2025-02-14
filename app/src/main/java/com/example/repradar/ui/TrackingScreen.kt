package com.example.repradar.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay

@Composable
fun TrackingScreen() {
    var timeRunning by remember { mutableStateOf(false) }
    var time by remember { mutableStateOf(0L) }

    LaunchedEffect(timeRunning) {
        if (timeRunning) {
            while (true) {
                delay(1000L)
                time++
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top Bar
        item {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Menu, "Menu")
                    }
                    Text(
                        text = "Welcome Back, Pearl",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Add, "Add")
                    }
                }


            Spacer(modifier = Modifier.height(24.dp))
        }
        // Timer Section
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                FilledTonalButton(
                    onClick = { timeRunning = !timeRunning },
                    modifier = Modifier.fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (timeRunning) "Press to stop the timer" else "Press to start the timer",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = String.format("%02d:%02d", time / 60, time % 60),
                    style = MaterialTheme.typography.displayLarge
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
        // Exercise Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Dumbbell Press",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.MoreVert, "More options")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Warm-up Sets
                    ExerciseSetSection(
                        title = "Warm-up set",
                        sets = getWarmupSets()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Working Sets
                    ExerciseSetSection(
                        title = "Working Set",
                        sets = getWorkingSets()
                    )
                }
            }
        }
    }
}
@Composable
fun ExerciseSetSection(
    title: String,
    sets: List<ExerciseSet>
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            IconButton(onClick = { }) {
                Icon(Icons.Default.Add, "Add set")
            }
        }

        sets.forEachIndexed { index, set ->
            ExerciseSetItem(set = set, index = index)
        }
    }
}

@Composable
fun ExerciseSetItem(
    set: ExerciseSet,
    index: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (set.isWorkingSet) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.titleMedium
                )
            } else {
                Icon(
                    Icons.Default.FitnessCenter,
                    contentDescription = "Exercise",
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = "${set.weight}lbs",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "${set.reps} reps",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

data class ExerciseSet(
    val weight: String,
    val reps: Int,
    val isWorkingSet: Boolean = false
)

fun getWarmupSets() = listOf(
    ExerciseSet("20", 20),
    ExerciseSet("40", 10)
)

fun getWorkingSets() = listOf(
    ExerciseSet("70", 10, true),
    ExerciseSet("80", 10, true),
    ExerciseSet("70", 10, true)
)