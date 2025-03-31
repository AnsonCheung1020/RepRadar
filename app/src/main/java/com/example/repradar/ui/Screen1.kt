@file:OptIn(ExperimentalMaterial3Api::class)
package com.example.repradar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.ui.text.style.TextDecoration


import com.example.repradar.ui.TodoViewModel

@Composable
fun Screen1(
    navController: NavController,
    userName: String,
    todoViewModel: TodoViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    val todos = todoViewModel.todos

    val filteredTodos = todos
        .filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                    it.description.contains(searchQuery, ignoreCase = true)
        }
        .sortedBy {
            try {
                val parts = it.time.split(":")
                val hour = parts[0].toIntOrNull() ?: 0
                val minute = parts[1].toIntOrNull() ?: 0
                hour * 60 + minute
            } catch (e: Exception) {
                Int.MAX_VALUE // Push invalid or empty times to the bottom
            }
        }


    Column(modifier = Modifier.padding(16.dp)) {
        // Top Row: Welcome Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WelcomeBar(
                userName = userName,
                modifier = Modifier
                    .requiredWidth(360.dp)
                    .requiredHeight(54.dp)
            )
        }

        // Search Bar + Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                },
                placeholder = { Text("Search todo...") },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                )
            )
            IconButton(onClick = {
                navController.navigate("add_todo")
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add new task")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Today's Tasks",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredTodos, key = { it.hashCode() }) { todo ->
                val dismissState = rememberDismissState()

                // Handle swipe actions
                if (dismissState.isDismissed(DismissDirection.EndToStart)) {
                    todoViewModel.deleteTodo(todo)
                } else if (dismissState.isDismissed(DismissDirection.StartToEnd) && !todo.done) {
                    todoViewModel.markTodoDone(todo)
                }

                // Disable swipe right if already done
                val allowedDirections = if (todo.done) {
                    setOf(DismissDirection.EndToStart) // only allow delete
                } else {
                    setOf(DismissDirection.StartToEnd, DismissDirection.EndToStart)
                }

                SwipeToDismiss(
                    state = dismissState,
                    directions = allowedDirections,
                    background = {
                        val direction = dismissState.dismissDirection
                        val bgColor = when (direction) {
                            DismissDirection.StartToEnd -> Color(0xFF81C784)
                            DismissDirection.EndToStart -> Color(0xFFE57373)
                            else -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(bgColor)
                                .padding(horizontal = 20.dp),
                            contentAlignment = if (direction == DismissDirection.StartToEnd)
                                Alignment.CenterStart else Alignment.CenterEnd
                        ) {
                            Text(
                                text = if (direction == DismissDirection.StartToEnd) "✓ Done" else "🗑 Delete",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    },
                    dismissContent = {
                        TodoItemCard(todo)
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

    }
}

@Composable
fun TodoItemCard(todo: TodoItem) {
    val background = if (todo.done) Color(0xFFE0E0E0) else Color(0xFFF5F5F5)
    val textDecoration = if (todo.done) TextDecoration.LineThrough else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = background),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                todo.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textDecoration = textDecoration
            )
            Text(
                todo.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textDecoration = textDecoration
            )
            Text(
                todo.time,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                textDecoration = textDecoration
            )
        }
    }
}
