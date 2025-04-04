package com.example.repradar.ui

import android.widget.CalendarView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch
import androidx.compose.runtime.snapshots.SnapshotStateList

@Composable
fun CalendarViewComposable(
    modifier: Modifier = Modifier,
    todoViewModel: TodoViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val coroutineScope = rememberCoroutineScope()

    // Create a key that will be updated to force recomposition
    var refreshKey by remember { mutableStateOf(0) }

    // Helper to format date
    fun getFormattedDate(cal: Calendar): String {
        return "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    // Initialize selectedDate with today's date
    val today = remember { Calendar.getInstance() }
    var selectedDate by remember { mutableStateOf(getFormattedDate(today)) }

    // Fetch todos on first launch and whenever refreshKey changes
    LaunchedEffect(refreshKey) {
        todoViewModel.fetchTodos()
    }

    val todos = todoViewModel.todos

    // Use the refreshKey in the remember key to ensure these are recalculated when a task is marked done
    val completedTodosOnDate = remember(selectedDate, todos, refreshKey) {
        todos.filter { it.done && it.userId == currentUserId && it.completedAt != null }
            .filter {
                val cal = Calendar.getInstance().apply {
                    time = it.completedAt!!.toDate()
                }
                getFormattedDate(cal) == selectedDate
            }
            .sortedBy {
                try {
                    val parts = it.time.split(":")
                    val hour = parts[0].toIntOrNull() ?: 0
                    val minute = parts[1].toIntOrNull() ?: 0
                    hour * 60 + minute
                } catch (e: Exception) {
                    Int.MAX_VALUE
                }
            }
    }

    val pendingTodosOnDate = remember(selectedDate, todos, refreshKey) {
        todos.filter { !it.done && it.userId == currentUserId }
            .sortedBy {
                try {
                    val parts = it.time.split(":")
                    val hour = parts[0].toIntOrNull() ?: 0
                    val minute = parts[1].toIntOrNull() ?: 0
                    hour * 60 + minute
                } catch (e: Exception) {
                    Int.MAX_VALUE
                }
            }
    }

    Card(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                AndroidView(
                    factory = { context ->
                        CalendarView(context).apply {
                            setOnDateChangeListener { _, year, month, dayOfMonth ->
                                selectedDate = "%04d-%02d-%02d".format(year, month + 1, dayOfMonth)
                            }
                        }
                    },
                    update = { calendarView ->
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val date = sdf.parse(selectedDate)
                        if (date != null) {
                            calendarView.date = date.time
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Selected Date: $selectedDate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            // Completed Tasks Section
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Completed Tasks",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                Divider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
            }

            if (completedTodosOnDate.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(
                            text = "No tasks completed on this day.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(completedTodosOnDate, key = { it.id + refreshKey }) { todo ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = true,
                                onCheckedChange = null,
                                enabled = false
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = todo.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = todo.description,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = todo.time,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Pending Tasks Section
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Pending Tasks",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                Divider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
            }

            if (pendingTodosOnDate.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(
                            text = "No pending tasks for today.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(pendingTodosOnDate, key = { it.id + refreshKey }) { todo ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = false,
                                onCheckedChange = { isChecked ->
                                    if (isChecked) {
                                        coroutineScope.launch {
                                            // Mark the task as done
                                            todoViewModel.markTodoDone(todo)

                                            // Wait a bit for the database to update
                                            kotlinx.coroutines.delay(500)

                                            // Increment refreshKey to trigger recomposition
                                            refreshKey++
                                        }
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = todo.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = todo.description,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = todo.time,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}