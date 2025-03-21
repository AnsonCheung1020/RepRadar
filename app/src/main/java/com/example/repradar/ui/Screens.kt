//package com.example.repradar.ui
//
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.foundation.layout.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp

//
//@Composable
//fun HomeScreen(
//    userSettings: UserSettings = UserSettings(),
//    userName: String = "User"
//) {
//    Logo()
//    WelcomeBar(userName = userName)
//    KeyboardPicker(
//        modifier = Modifier
//            .fillMaxWidth()
//            .wrapContentWidth(Alignment.CenterHorizontally)
//            .offset(y = 140.dp)
//    )
//    SearchBar(
//        modifier = Modifier
//            .fillMaxHeight()
//            .wrapContentHeight(Alignment.CenterVertically)
//    )
//}
//
//@Composable
//fun CalendarScreen(
//    userName: String = "User"
//) {
//    Logo()
//    WelcomeBar(userName = userName)
//    CalendarViewComposable(
//        modifier = Modifier
//            .fillMaxWidth()
//            .fillMaxHeight()
//            .wrapContentHeight(Alignment.CenterVertically)
//            .wrapContentWidth(Alignment.CenterHorizontally)
//    )
//}

package com.example.repradar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.*
import androidx.navigation.NavController
import androidx.navigation.compose.composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import com.example.repradar.settings.UserSettings


// ------------------------------
// Data class representing a To-Do item
// ------------------------------
data class TodoItem(
    val title: String,
    val description: String,
    val time: String
)

// ------------------------------
// HomeScreen with NavHost
// ------------------------------
@Composable
fun HomeScreen(userSettings: UserSettings = UserSettings(),
    userName: String = "User") {
    // Create a NavController instance


    val navController = rememberNavController()

    // Maintain a list of todos in a state variable
    var todos by remember {
        mutableStateOf(
            listOf(
                TodoItem("Buy Groceries", "Milk, eggs, and bread", "10:00 AM"),
                TodoItem("Workout", "Go to the gym for 1 hour", "12:00 PM"),
                TodoItem("Meeting with Team", "Discuss project updates", "3:00 PM"),
                TodoItem("Read Book", "Read 20 pages of a novel", "6:00 PM"),
                TodoItem("Dinner with Family", "Restaurant reservation", "8:00 PM"),
                TodoItem("Morning Run", "Run 5km around the park", "6:30 AM"),
                TodoItem("Email Clients", "Send updates to all clients", "9:00 AM"),
                TodoItem("Code Review", "Review PRs and suggest improvements", "11:00 AM"),
                TodoItem("Lunch Break", "Healthy meal with a smoothie", "1:00 PM"),
                TodoItem("Write Blog", "Compose a new blog post about Compose", "2:00 PM"),
                TodoItem("Yoga Session", "Relaxing yoga for flexibility", "4:30 PM"),
                TodoItem("Grocery Restock", "Buy vegetables and fruits", "5:30 PM"),
                TodoItem("Call Mom", "Check in and catch up on life", "7:00 PM"),
                TodoItem("Netflix & Chill", "Watch the latest TV series", "9:30 PM"),
                TodoItem("Plan Tomorrow", "Create a to-do list for the next day", "10:30 PM"),
                TodoItem("Meditation", "5-minute mindfulness session", "11:00 PM"),
                TodoItem("Hydration Reminder", "Drink at least 8 glasses of water", "Throughout the day"),
                TodoItem("Fix Bug #102", "Resolve UI glitch in the settings screen", "2:30 PM"),
                TodoItem("Design Mockups", "Create wireframes for new app feature", "5:00 PM"),
                TodoItem("Car Wash", "Clean the car and vacuum the interior", "3:30 PM"),
                TodoItem("Online Course", "Complete a module in the Kotlin course", "8:00 AM"),
                TodoItem("Submit Report", "Finalize and submit the quarterly report", "9:45 AM"),
                TodoItem("Team Standup", "Daily sync with the development team", "10:15 AM"),
                TodoItem("Practice Guitar", "Learn a new chord progression", "7:30 PM"),
                TodoItem("Cook Dinner", "Try a new recipe for tonight", "8:15 PM"),
                TodoItem("Update Resume", "Add recent projects and skills", "11:45 AM")
            )
        )
    }

    // NavHost defines all the "routes" for your app
    NavHost(navController = navController, startDestination = "screen1") {
        // 1) Main list screen
        composable("screen1") {
            Screen1(
                navController = navController,
                todayTodos = todos,
                userName = userName,
            ) { newTodo ->
                // Add new item to the existing list
                todos = todos + newTodo
            }
        }
        // 2) Add-todo screen
        composable("add_todo") {
            AddTodoScreen(navController) { newTodo ->
                todos = todos + newTodo
            }
        }
    }
}

// ------------------------------
// AddTodoScreen for creating a new to-do item
// ------------------------------
@Composable
fun AddTodoScreen(
    navController: NavController,
    onTodoAdded: (TodoItem) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }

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

        TextField(
            value = time,
            onValueChange = { time = it },
            label = { Text("Time") },
            modifier = Modifier.fillMaxWidth()
        )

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
                    // Validate fields before adding
                    if (title.isNotEmpty() && description.isNotEmpty() && time.isNotEmpty()) {
                        onTodoAdded(TodoItem(title, description, time))
                        // Navigate back to Screen1
                        navController.popBackStack()
                    }
                }
            ) {
                Text("Save")
            }
        }
    }
}

// ------------------------------
// Preview for the entire NavHost
// ------------------------------
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}



@Composable
fun CalendarScreen(userName: String = "User") {
    CalendarViewComposable(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .wrapContentHeight(Alignment.CenterVertically)
            .wrapContentWidth(Alignment.CenterHorizontally)
    )
}
