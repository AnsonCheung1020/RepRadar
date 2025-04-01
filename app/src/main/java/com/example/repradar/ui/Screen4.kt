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
import java.util.*

@Composable
fun CalendarViewComposable(
    modifier: Modifier = Modifier,
    todoViewModel: TodoViewModel = viewModel(LocalContext.current as ComponentActivity)
) {
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    // Step 1: Get today’s date as a string
    val calendar = Calendar.getInstance()
    val today = remember {
        "%04d-%02d-%02d".format(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    var selectedDate by remember { mutableStateOf("") }  // initially empty, will be set in LaunchedEffect

    // Step 2: Trigger initial state and fetch data
    LaunchedEffect(Unit) {
        selectedDate = today // ✅ Force recomposition with today as default
        todoViewModel.fetchTodos()
    }

    // Step 3: Read todos from ViewModel
    val todos = todoViewModel.todos

    // Step 4: Filter completed todos for the selected date and current user
    val completedTodosOnDate = remember(selectedDate, todos) {
        todos.filter { it.done && it.userId == currentUserId && it.completedAt != null }
            .filter {
                val cal = Calendar.getInstance().apply { time = it.completedAt!!.toDate() }
                val todoDate = "%04d-%02d-%02d".format(
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.DAY_OF_MONTH)
                )
                todoDate == selectedDate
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

    // Step 5: UI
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
                        val cal = Calendar.getInstance()
                        date = cal.timeInMillis // ✅ Show today by default

                        setOnDateChangeListener { _, year, month, dayOfMonth ->
                            selectedDate = "%04d-%02d-%02d".format(year, month + 1, dayOfMonth)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (selectedDate.isNotEmpty()) "Selected Date: $selectedDate" else "No date selected"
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
