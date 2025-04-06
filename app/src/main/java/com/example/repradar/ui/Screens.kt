package com.example.repradar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import androidx.navigation.NavController
import androidx.navigation.compose.composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.repradar.settings.UserSettings
import com.example.repradar.ui.TodoViewModel
import androidx.compose.ui.Alignment
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

// ------------------------------
// Data class representing a To-Do item (Firestore-compatible)
// ------------------------------
data class TodoItem(
    val title: String = "",
    val description: String = "",
    val time: String = "",
    val done: Boolean = false,
    val userId: String = "",
    val id: String = "",
    val completedAt: Timestamp? = null,
    val dueDate: Long = Calendar.getInstance().timeInMillis // Default to current time
)

// ------------------------------
// HomeScreen with NavHost & ViewModel
// ------------------------------
@Composable
fun HomeScreen(
    userSettings: UserSettings = UserSettings(),
    userName: String = "User"
) {
    val navController = rememberNavController()
    val todoViewModel: TodoViewModel = viewModel()

    NavHost(navController = navController, startDestination = "screen1") {
        composable("screen1") {
            Screen1(
                navController = navController,
                userName = userName,
                todoViewModel = todoViewModel
            )
        }

        composable("add_todo") {
            AddTodoScreen(
                navController = navController,
                todoViewModel = todoViewModel
            )
        }

        composable("calendar") {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WelcomeBar(userName = userName)

                Spacer(modifier = Modifier.height(16.dp))

                CalendarViewComposable(
                    modifier = Modifier.weight(1f),
                    todoViewModel = todoViewModel
                )
            }
        }
    }
}

// ------------------------------
// Add-todo screen with time dropdown
// ------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTodoScreen(
    navController: NavController,
    todoViewModel: TodoViewModel = viewModel()
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    // Date selection state
    val calendar = remember { Calendar.getInstance() }
    var selectedDate by remember { mutableStateOf(calendar.timeInMillis) }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val timeOptions = remember {
        buildList {
            for (hour in 0..23) {
                add(String.format("%02d:00", hour))
                add(String.format("%02d:30", hour))
            }
        }
    }
    var expanded by remember { mutableStateOf(false) }

    // Date picker dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        // Add one day to correct the timezone offset
                        selectedDate = it + 86400000 // Add 24 hours
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Add a New Task",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Date selection field
        OutlinedTextField(
            // Adjust the display date by adding one day to the selected date
            value = dateFormatter.format(Date(selectedDate + 86400000)), // Add 24 hours (86,400,000 ms)
            onValueChange = { },
            readOnly = true,
            label = { Text("Date") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Select date",
                    modifier = Modifier.clickable { showDatePicker = true }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Time Dropdown
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            TextField(
                value = time,
                onValueChange = {},
                readOnly = true,
                label = { Text("Time") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                timeOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            time = option
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = { navController.popBackStack() }) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    if (title.isNotEmpty() && description.isNotEmpty() && time.isNotEmpty()) {
                        isSaving = true

                        // Add an extra day to the dueDate before normalizing to fix the "day-before" issue
                        val adjustedDate = selectedDate + 86400000 // Add 24 hours (one day) to fix timezone offset
                        val normalizedDate = todoViewModel.normalizeDate(adjustedDate)

                        val newTodo = TodoItem(
                            title = title,
                            description = description,
                            time = time,
                            dueDate = normalizedDate
                        )

                        todoViewModel.addTodo(newTodo)
                        navController.popBackStack()
                    }
                },
                enabled = !isSaving && title.isNotEmpty() && description.isNotEmpty() && time.isNotEmpty()
            ) {
                Text(if (isSaving) "Saving..." else "Save")
            }
        }
    }
}

// ------------------------------
// Preview (only shows static UI)
// ------------------------------
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}

// ------------------------------
// Optional calendar screen
// ------------------------------
@Composable
fun CalendarScreen(userName: String = "User", todoViewModel: TodoViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        WelcomeBar(userName = userName)

        Spacer(modifier = Modifier.height(16.dp))

        CalendarViewComposable(
            modifier = Modifier.fillMaxWidth(),
            todoViewModel = todoViewModel
        )
    }
}