// app/src/main/java/com/example/repradar/ui/TrackingScreen.kt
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
import androidx.navigation.NavController
import com.example.repradar.model.Exercise
import com.example.repradar.model.ExerciseSet
import com.example.repradar.model.GymRecord
import com.example.repradar.model.SetType
import com.example.repradar.repository.FirestoreRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.get
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun TrackingScreen(navController: NavController, workoutLogId: String, firestoreRepository: FirestoreRepository = get()) {
    var timeRunning by remember { mutableStateOf(false) }
    var time by remember { mutableStateOf(0L) }
    var workoutLog by remember { mutableStateOf<GymRecord?>(null) }
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showAddSetDialog by remember { mutableStateOf(false) }
    var currentExerciseId by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    fun reloadWorkoutLog() {
        coroutineScope.launch {
            workoutLog = firestoreRepository.getGymRecord(workoutLogId)
        }
    }

    LaunchedEffect(workoutLogId) {
        reloadWorkoutLog()
    }

    LaunchedEffect(timeRunning) {
        if (timeRunning) {
            while (true) {
                delay(1000L)
                time++
            }
        }
    }

    if (showAddExerciseDialog) {
        AddExerciseDialog(
            onDismiss = { showAddExerciseDialog = false },
            onSave = { exerciseName ->
                coroutineScope.launch {
                    val newExercise = Exercise(name = exerciseName, sets = listOf())
                    firestoreRepository.addExercise(workoutLogId, newExercise)
                    reloadWorkoutLog() // Update state
                }
            }
        )
    }

    if (showAddSetDialog) {
        AddSetDialog(
            onDismiss = { showAddSetDialog = false },
            onSave = { weight, reps ->
                coroutineScope.launch {
                    val newSet = ExerciseSet(weight = weight.toDouble(), reps = reps, setType = SetType.REGULAR_SET)
                    firestoreRepository.addSet(workoutLogId, currentExerciseId, newSet)
                    reloadWorkoutLog() // Update state
                }
            }
        )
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
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, "Back")
                }
                Text(
                    text = "Welcome Back, Pearl",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium
                )
                Row {
                    IconButton(onClick = { showAddExerciseDialog = true }) {
                        Icon(Icons.Default.Add, "Add")
                    }
                    IconButton(onClick = { reloadWorkoutLog() }) {
                        Icon(Icons.Default.Refresh, "Reload")
                    }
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
            workoutLog?.let { log ->
                log.exercises.forEach { exercise ->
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
                                    exercise.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = {
                                    currentExerciseId = exercise.id
                                    showAddSetDialog = true
                                }) {
                                    Icon(Icons.Default.Add, "Add set")
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Warm-up Sets
                            ExerciseSetSection(
                                title = "Warm-up set",
                                sets = exercise.sets.filter { it.setType == SetType.WARM_UP }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Working Sets
                            ExerciseSetSection(
                                title = "Working Set",
                                sets = exercise.sets.filter { it.setType == SetType.REGULAR_SET }
                            )
                        }
                    }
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
            IconButton(onClick = { /* Add set logic */ }) {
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
            Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.titleMedium
            )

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

@Composable
fun AddExerciseDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var exerciseName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Add New Exercise") },
        text = {
            Column {
                TextField(
                    value = exerciseName,
                    onValueChange = { exerciseName = it },
                    label = { Text("Exercise Name") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(exerciseName)
                    onDismiss()
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddSetDialog(
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Add New Set") },
        text = {
            Column {
                TextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (lbs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("Reps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(weight.toInt(), reps.toInt())
                    onDismiss()
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}