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

data class WorkoutLog(
    val title: String,
    val duration: String,
    val exercises: Int,
    val date: String,
    val imageID: Int
)

@Composable
fun AnalyticsScreen() {
    var searchQuery by remember { mutableStateOf("") }
    var workoutLogs by remember {
        mutableStateOf(
            listOf(
                WorkoutLog("Push Day", "60-75minutes", 5, "2025-2-08", R.drawable.push),
                WorkoutLog("Pull Day", "60-75minutes", 5, "2025-2-09", R.drawable.pull),
                WorkoutLog("Leg Day", "60-75minutes", 5, "2025-2-10", R.drawable.leg),
            )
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
                    text = "Welcome Back, Pearl",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium
                )
                IconButton(onClick = { }) {
                    Icon(Icons.Default.Add, "Add")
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
                IconButton(onClick = {
                    val newLog = WorkoutLog(
                        title = "New Log",
                        duration = "60-75minutes",
                        exercises = 5,
                        date = "2025-2-11",
                        imageID = R.drawable.push
                    )
                    workoutLogs = workoutLogs + newLog
                }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add new workout log",
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        items(
            items = workoutLogs.filter {
                it.title.contains(searchQuery, ignoreCase = true)
            },
            key = { it.title }
        ) { log ->
            WorkoutLogItem(log = log)
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun WorkoutLogItem(log: WorkoutLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp)) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = log.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = log.date,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Duration: ${log.duration}")
                Text("Exercises: ${log.exercises}")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Image(
                painter = painterResource(id = log.imageID),
                contentDescription = "image",
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }
    }
}