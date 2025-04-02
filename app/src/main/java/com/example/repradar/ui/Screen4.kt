package com.example.repradar.ui

import android.widget.CalendarView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarViewComposable(
    modifier: Modifier = Modifier,
    todoViewModel: TodoViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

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

    // Fetch todos on first launch
    LaunchedEffect(Unit) {
        todoViewModel.fetchTodos()
    }

    val todos = todoViewModel.todos

    val completedTodosOnDate = remember(selectedDate, todos) {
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

    LazyColumn(
        modifier = modifier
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
                text = "Selected Date: $selectedDate"
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Finished To-dos:")
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (completedTodosOnDate.isEmpty()) {
            item {
                Text(text = "No tasks completed on this day.")
            }
        } else {
            items(completedTodosOnDate, key = { it.id }) { todo ->
                TodoItemCard(todo)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
