package com.example.repradar.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.example.repradar.R
import com.example.repradar.model.GymRecord
import com.example.repradar.repository.FirestoreRepository
import kotlinx.coroutines.launch
import org.koin.androidx.compose.get
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.repradar.navigation.NavRoutes
import androidx.compose.foundation.clickable
import com.google.firebase.auth.FirebaseAuth

@Composable // to transform these composable function into UI
fun AnalyticsScreen(firestoreRepository: FirestoreRepository = get(), navController: NavController = rememberNavController(), userId: String, userName: String, trackingViewModel: TrackingViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    val workoutLogs = remember { mutableStateListOf<GymRecord>() }
    var showDialog by remember { mutableStateOf(false) }

    // Replace with your actual user ID retrieval (e.g., Firebase Auth)
    // use



    val time = trackingViewModel.time

    var groupedLogs by remember {mutableStateOf<Map<String, List<GymRecord>>>(emptyMap())}
    val coroutineScope = rememberCoroutineScope()
    var expandedCategory by remember {mutableStateOf<String?>(null)}

    val firebaseAuth = FirebaseAuth.getInstance()
    val userId = firebaseAuth.currentUser?.uid ?: ""

    var selectedTrainingType by remember {mutableStateOf<String?>(null)}






    fun refreshWorkoutLogs() {
        coroutineScope.launch {
            try {
                val updatedLogs = firestoreRepository.getUserRecords(userId)
                workoutLogs.clear()
                workoutLogs.addAll(updatedLogs)
                println("Logs refreshed: ${updatedLogs.size} records found")
            } catch (e: Exception) {
                println("Error refreshing logs: ${e.message}")
            }
        }
    }


// at the start of the composable UI
    LaunchedEffect(Unit) {
        refreshWorkoutLogs()
    }

    if (showDialog) {
        AddRecordDialog(
            onDismiss = { showDialog = false },
            onSave = { newRecord ->
                coroutineScope.launch {
                    // "is" is a keyword for type checking
                    try {
                        val result = firestoreRepository.addGymRecord(newRecord)
                        if (result is FirestoreRepository.Resource.Success) {
                            println("Record added successfully: ${result.data}")
                            refreshWorkoutLogs()
                        } else if (result is FirestoreRepository.Resource.Error) {
                            println("Error adding record: ${result.message}")
                        }
                    } catch (e: Exception) {
                        println("Exception adding record: ${e.message}")
                    }
                }
            },
            userId = userId // Pass userId to AddRecordDialog
        )
    }

    LazyColumn(modifier = Modifier.padding(16.dp)) {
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
                    text = "Welcome Back, $userName",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium
                )
                IconButton(onClick = { showDialog = true }) {
                    Icon(Icons.Default.Add, "Add")
                }
                IconButton(onClick = { refreshWorkoutLogs() }) {
                    Icon(Icons.Default.Refresh, "Refresh")
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    placeholder = { Text("Search workouts...") },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    )
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        items(
            items = workoutLogs.filter {
                it.trainingType.contains(searchQuery, ignoreCase = true)
            },
            key = { it.id }
        ) { log ->
            WorkoutLogItem(
                log = log,
                onDelete = { recordId ->
                    coroutineScope.launch {
                        try {
                            val result = firestoreRepository.deleteRecord(recordId)
                            if (result is FirestoreRepository.Resource.Success) {
                                println("Record deleted successfully")
                                refreshWorkoutLogs() // Refresh the list
                            } else if (result is FirestoreRepository.Resource.Error) {
                                println("Error deleting record: ${result.message}")
                            }
                        } catch (e: Exception) {
                            println("Exception deleting record: ${e.message}")
                        }
                    }
                },
                onClick = {
                    navController.navigate(NavRoutes.Tracking.createRoute(log.id))
                }, time = time
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
// add provided in the JetPackCompose
@Composable
fun AddRecordDialog(
    onDismiss: () -> Unit,
    onSave: (GymRecord) -> Unit,
    userId: String
) {
    var trainingType by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Add New Record") },
        text = {
            Column {
                TextField(
                    value = trainingType,
                    onValueChange = { trainingType = it },
                    label = { Text("Training Type") }
                )
                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = duration,
                    onValueChange = {duration = it},
                    label = {Text("Duration (expected)")},
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)

                )
                errorMessage?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    try {
                        val durationLong = duration.toLong()
                        val newRecord = GymRecord(
                            userId = userId,
                            trainingType = trainingType,
                            duration = durationLong,
                            exercises = listOf()
                        )
                        onSave(newRecord)
                        onDismiss()
                    } catch (e: NumberFormatException) {
                        errorMessage = "Please enter a valid number for duration"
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
// the data class is GymRecord
@Composable
fun WorkoutLogItem(log: GymRecord, onDelete: (String) -> Unit, onClick: () -> Unit, time: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp)) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = log.trainingType,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = log.date.toDate().toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Duration: ${if (time/60 <1) 0 else time/60} minutes")
                Text("Exercises: ${log.exercises.size}")
            }
            Spacer(modifier = Modifier.width(16.dp))
            IconButton(onClick = { onDelete(log.id) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

// now only push pull leg -> we need self input