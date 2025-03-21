package com.example.repradar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

// ------------------------------
// Screen1: Main to-do list screen
// ------------------------------
@Composable
fun Screen1(
    navController: NavController,
    todayTodos: List<TodoItem>,
    userName: String,
    onAddTodo: (TodoItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    // Filtered list based on search query
    val filteredTodos = todayTodos.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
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
            WelcomeBar(userName = userName, modifier = Modifier
                .requiredWidth(width = 360.dp)
                .requiredHeight(height = 54.dp))

        }

        // Search Bar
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
            // The + button to add a new todo
            IconButton(onClick = {
                // Navigate to AddTodoScreen
                navController.navigate("add_todo")
            }) {
                Icon(Icons.Default.Add, contentDescription = "Add new task")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Today's To-Do List Title
        Text(
            text = "Today's Tasks",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Display filtered tasks in a LazyColumn
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(filteredTodos) { todo ->
                TodoItemCard(todo)
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

// ------------------------------
// A single to-do item card
// ------------------------------
@Composable
fun TodoItemCard(todo: TodoItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                todo.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                todo.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
            Text(
                todo.time,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// ------------------------------
// Preview just for Screen1 alone
// (Requires a mock NavController & list)
// ------------------------------
@Preview(showBackground = true)
@Composable
fun Screen1Preview() {
    val mockNavController = rememberNavController()
    val mockTodos = listOf(
        TodoItem("Buy Groceries", "Milk, eggs, and bread", "10:00 AM"),
        TodoItem("Workout", "Go to the gym for 1 hour", "12:00 PM")
    )

    Screen1(
        navController = mockNavController,
        todayTodos = mockTodos,
        userName = "Pearl"

    ) { /* do nothing in preview */ }
}

