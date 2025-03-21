package com.example.repradar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ExerciseSet(
    val weight: String,
    val reps: Int,
    val isWorkingSet: Boolean = false
)

@Composable
fun ExerciseSetSection(
    title: String,
    sets: List<ExerciseSet>
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            IconButton(onClick = { }) {
                Icon(Icons.Default.Add, "Add set")
            }
        }

        sets.forEachIndexed { index, set ->
            ExerciseSetItem(set = set, index = index)
        }
    }
}

@Composable
fun ExerciseSetItem(
    set: ExerciseSet,
    index: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (set.isWorkingSet) {
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.titleMedium
                )
            } else {
                Icon(
                    Icons.Default.FitnessCenter,
                    contentDescription = "Exercise",
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = "${set.weight}lbs",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "${set.reps} reps",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

fun getWarmupSets() = listOf(
    ExerciseSet("20", 20),
    ExerciseSet("40", 10)
)

fun getWorkingSets() = listOf(
    ExerciseSet("70", 10, true),
    ExerciseSet("80", 10, true),
    ExerciseSet("70", 10, true)
)