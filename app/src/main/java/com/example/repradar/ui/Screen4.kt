package com.example.repradar.ui

import android.widget.CalendarView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import java.util.*

@Composable
fun CalendarViewComposable(
    modifier: Modifier = Modifier,
    todoViewModel: TodoViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    // Step 1: Get today's date as default selectedDate
    val today = remember {
        val cal = Calendar.getInstance()
        "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }
    var selectedDate by remember { mutableStateOf(today) }

    // Step 2: Force recomposition on initial load
    val forceRecomposition = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        forceRecomposition.value = true
    }

    // Step 3: Read todos
    val todos = todoViewModel.todos

    // Step 4: Filter completed todos matching selected date
    val completedTodosOnDate = remember(selectedDate, todos, forceRecomposition.value) {
        todos.filter { it.done && it.completedAt != null }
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


    // Step 5: Display UI with scrolling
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
                        val calendar = Calendar.getInstance()
                        date = calendar.timeInMillis // ✅ Pre-select today's date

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
            items(completedTodosOnDate, key = { it.hashCode() }) { todo ->
                TodoItemCard(todo)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
