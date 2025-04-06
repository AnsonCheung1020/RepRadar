package com.example.repradar.ui

import android.widget.CalendarView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// Helper function to normalize a timestamp to midnight of that day
fun normalizeToMidnight(timestamp: Long): Long {
    val cal = Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    // Add one day to fix timezone offset issue
    return cal.timeInMillis + 86400000 // 24 * 60 * 60 * 1000 = one day in milliseconds
}

@Composable
fun CalendarViewComposable(
    modifier: Modifier = Modifier,
    todoViewModel: TodoViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val coroutineScope = rememberCoroutineScope()

    // Create a key that will be updated to force recomposition
    var refreshKey by remember { mutableStateOf(0) }

    // Fetch todos on first launch and whenever refreshKey changes
    LaunchedEffect(refreshKey) {
        todoViewModel.fetchTodos()
    }

    val todos = todoViewModel.todos

    // Calendar state
    val calendar = remember { Calendar.getInstance() }
    var currentMonth by remember { mutableStateOf(calendar.get(Calendar.MONTH)) }
    var currentYear by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var selectedDate by remember { mutableStateOf(calendar.timeInMillis) }

    // Determine dates with pending tasks
    val datesWithPendingTasks = remember(todos, refreshKey) {
        val datesMap = mutableMapOf<Long, Int>() // Map to store date -> count of tasks

        todos.filter { !it.done && it.userId == currentUserId }.forEach { todo ->
            // Normalize the dueDate to midnight for consistent comparison
            val normalizedDate = normalizeToMidnight(todo.dueDate)
            datesMap[normalizedDate] = (datesMap[normalizedDate] ?: 0) + 1
        }

        datesMap
    }

    // Get the selected date with time portion zeroed out for comparison
    val selectedDateNormalized = normalizeToMidnight(selectedDate)

    // For the selected date, get completed and pending tasks
    val completedTodosOnDate = remember(selectedDate, todos, refreshKey) {
        todos.filter { it.done && it.userId == currentUserId && it.completedAt != null }
            .filter {
                val completedDateNormalized = normalizeToMidnight(it.completedAt!!.toDate().time)
                selectedDateNormalized == completedDateNormalized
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
            .filter {
                val dueDateNormalized = normalizeToMidnight(it.dueDate)
                selectedDateNormalized == dueDateNormalized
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

    // Format for displaying dates
    val dateFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val selectedDateFormat = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())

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
            // Custom Calendar Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        calendar.set(currentYear, currentMonth, 1)
                        calendar.add(Calendar.MONTH, -1)
                        currentMonth = calendar.get(Calendar.MONTH)
                        currentYear = calendar.get(Calendar.YEAR)
                    }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                    }

                    Text(
                        text = dateFormat.format(Date().apply {
                            calendar.set(currentYear, currentMonth, 1)
                            time = calendar.timeInMillis
                        }),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(onClick = {
                        calendar.set(currentYear, currentMonth, 1)
                        calendar.add(Calendar.MONTH, 1)
                        currentMonth = calendar.get(Calendar.MONTH)
                        currentYear = calendar.get(Calendar.YEAR)
                    }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
                    }
                }

                // Day of week headers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                    daysOfWeek.forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Calendar grid
                val calendarDays = remember(currentMonth, currentYear) {
                    getDaysInMonth(currentYear, currentMonth)
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                ) {
                    items(calendarDays) { day ->
                        val isToday = isSameDay(day.timeInMillis, Calendar.getInstance().timeInMillis)
                        val isSelected = isSameDay(day.timeInMillis, selectedDate)

                        // Get the normalized day timestamp for comparison
                        val dayNormalized = normalizeToMidnight(day.timeInMillis)

                        val taskCount = datesWithPendingTasks[dayNormalized] ?: 0
                        val hasPendingTasks = taskCount > 0

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                                        hasPendingTasks -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (isToday) 1.dp else 0.dp,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedDate = day.timeInMillis
                                }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = day.get(Calendar.DAY_OF_MONTH).toString(),
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                        day.get(Calendar.MONTH) != currentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center
                                )

                                // Show a small dot indicator for number of tasks
                                if (taskCount > 0 && !isSelected) {
                                    Text(
                                        text = "·".repeat(minOf(taskCount, 3)),
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = MaterialTheme.typography.labelSmall.fontSize * 0.8,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pending Tasks", style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.width(16.dp))

                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Today", style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Selected date display
                Text(
                    text = selectedDateFormat.format(Date(selectedDate)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )

                if (pendingTodosOnDate.isNotEmpty()) {
                    Text(
                        text = "${pendingTodosOnDate.size} pending ${if (pendingTodosOnDate.size == 1) "task" else "tasks"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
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
                            text = "No pending tasks for this day.",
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

// Helper function to get all days in a month including padding days from previous/next months
fun getDaysInMonth(year: Int, month: Int): List<Calendar> {
    val result = mutableListOf<Calendar>()
    val calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    // Get the day of week for the first day of month (0 = Sunday, 1 = Monday, etc.)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1

    // Add padding days from previous month
    if (firstDayOfWeek > 0) {
        val prevMonthCal = calendar.clone() as Calendar
        prevMonthCal.add(Calendar.DAY_OF_MONTH, -firstDayOfWeek)
        for (i in 0 until firstDayOfWeek) {
            result.add(prevMonthCal.clone() as Calendar)
            prevMonthCal.add(Calendar.DAY_OF_MONTH, 1)
        }
    }

    // Add days of current month
    val numDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (i in 0 until numDaysInMonth) {
        result.add(calendar.clone() as Calendar)
        calendar.add(Calendar.DAY_OF_MONTH, 1)
    }

    // Add padding days from next month to complete the grid (assuming 6 rows of 7 days)
    val remainingCells = 42 - result.size
    for (i in 0 until remainingCells) {
        result.add(calendar.clone() as Calendar)
        calendar.add(Calendar.DAY_OF_MONTH, 1)
    }

    return result
}

// Helper function to check if two timestamps represent the same day
fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = timestamp1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = timestamp2 }

    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
            cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
}