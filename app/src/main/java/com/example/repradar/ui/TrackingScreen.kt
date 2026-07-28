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
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.navigation.NavGraph.Companion.findStartDestination

// remember is used in Jetpack Compose to store state that survives reompositions of a composable function -> used inside a composable function
@Composable
fun TrackingScreen(navController: NavController, workoutLogId: String, firestoreRepository: FirestoreRepository = get(), userName: String, trackingViewModel: TrackingViewModel) {
    val time = trackingViewModel.time
    var workoutLog by remember { mutableStateOf<GymRecord?>(null) }
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var showAddSetDialog by remember { mutableStateOf(false) }
    var currentExerciseId by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val username = userName
// navigate to "progress" and at the same time remove TrackingScreen from back stack to avoid overlapping of screens
    if (workoutLogId == "default") {
        // LaunchedEffect will ensure the navigation logic will only executed once
        LaunchedEffect(Unit) {
            navController.navigate("progress") {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            }
        }
        return
    }

    fun reloadWorkoutLog() {
        coroutineScope.launch {
            workoutLog = firestoreRepository.getGymRecord(workoutLogId)
        }
    }

    LaunchedEffect(workoutLogId) {
        reloadWorkoutLog()
    }




    if (showAddExerciseDialog) {
        AddExerciseDialog(
            onDismiss = { showAddExerciseDialog = false },
            onSave = { exerciseName ->
                coroutineScope.launch {
                    val newExercise = Exercise(name = exerciseName, sets = listOf())
                    firestoreRepository.addExercise(workoutLogId, newExercise)
                    reloadWorkoutLog() // Update state
                    showAddExerciseDialog = false
                }
            }
        )
    }

    if (showAddSetDialog) {
        AddSetDialog(
            onDismiss = { showAddSetDialog = false },
            onSave = { weight, reps, setType ->
                coroutineScope.launch {
                    val newSet = ExerciseSet(
                        id = firestoreRepository.generateUniqueId(),
                        weight = weight,
                        reps = reps,
                        setType = setType)
                    firestoreRepository.addSet(workoutLogId, currentExerciseId, newSet)
                    reloadWorkoutLog() // Update state
                    showAddSetDialog = false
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
                    text = "Welcome Back, $username",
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
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
            , horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = String.format("%02d:%02d", time / 60, time % 60),
                    style = MaterialTheme.typography.displayLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(horizontalArrangement = Arrangement.SpaceEvenly) {
                    Button(onClick = { trackingViewModel.startStopwatch() }) {
                        Text("Start")
                    }
                    Spacer(modifier = Modifier.width(8.dp))

                    Button(onClick = { trackingViewModel.stopStopwatch() }) {
                        Text("Stop")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = { trackingViewModel.resetStopwatch() }) {
                        Text("Reset")
                    }
                }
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
                                Row {
                                    IconButton(onClick = {
                                        currentExerciseId = exercise.id
                                        showAddSetDialog = true
                                    }) {
                                        Icon(Icons.Default.Add, "Add set")
                                    }
                                    IconButton(onClick = {
                                        coroutineScope.launch {
                                            firestoreRepository.deleteExercise(workoutLogId, exercise.id)
                                            reloadWorkoutLog()
                                        }
                                    }) {
                                        Icon(Icons.Default.Delete, "Delete exercise")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Warm-up Sets
                            ExerciseSetSection(
                                title = "Warm-up set",
                                sets = exercise.sets.filter { it.setType == SetType.WARM_UP },
                                onDeleteSet = { setId ->
                                    coroutineScope.launch {
                                        firestoreRepository.deleteSet(
                                            workoutLogId = workoutLogId,
                                            exerciseId = exercise.id,
                                            setId = setId
                                        )
                                        reloadWorkoutLog()
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Working Sets
                            ExerciseSetSection(
                                title = "Working set",
                                sets = exercise.sets.filter { it.setType != SetType.WARM_UP },
                                onDeleteSet = { setId ->
                                    coroutineScope.launch {
                                        firestoreRepository.deleteSet(
                                            workoutLogId = workoutLogId,
                                            exerciseId = exercise.id,
                                            setId = setId
                                        )
                                        reloadWorkoutLog()
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Working Sets

                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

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
    onSave: (Double, Int, SetType) -> Unit
) {
    var weight by remember { mutableStateOf("") }
    var reps by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedSetType by remember { mutableStateOf(SetType.WARM_UP) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    TextField(
                        value = selectedSetType.name,
                        onValueChange = {}, // as we change by scrolling but not inputting
                        readOnly = true,
                        label = { Text("Set Type") },
                        trailingIcon = {
                            IconButton(onClick = { expanded = !expanded }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        SetType.values().forEach { setType ->
                            DropdownMenuItem( //make each setTyoe as the option in dropdown menu
                                onClick = {
                                    selectedSetType = setType
                                    expanded = false
                                },
                                text = { Text(setType.name) }
                            )
                        }
                    }
                }
                errorMessage?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    try {
                        val weightDouble = weight.toDouble()
                        val repsInt = reps.toInt()
                        onSave(weightDouble, repsInt, selectedSetType)
                        onDismiss()
                    } catch (e: NumberFormatException) {
                        errorMessage = "Please enter valid numbers for weight and reps"
                    }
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
fun ExerciseSetSection(title: String, sets: List<ExerciseSet>, onDeleteSet: (String) -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        sets.forEach { set ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weight: ${set.weight} lbs",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Reps: ${set.reps}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Row {
                    IconButton(onClick = { onDeleteSet(set.id) }) {
                        Icon(Icons.Default.Delete, "Delete set")
                    }
                }
            }
        }
    }
}