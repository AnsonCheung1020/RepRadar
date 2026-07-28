package com.example.repradar.ui
import com.example.repradar.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx. compose. foundation. Image
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Box
import androidx. compose. ui. res. painterResource
import androidx.navigation.NavController
import com. example. repradar. repository. FirestoreRepository
import com.google.firebase.firestore.PropertyName
import org.koin.androidx.compose.get
import com.google.firebase.auth.FirebaseAuth

// not working in immediately seeing the new added progress
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(progressViewModel: ProgressViewModel, navController: NavHostController, firestoreRepository: FirestoreRepository = get()) {
    val progressEntries by progressViewModel.progressEntries.collectAsState()
    val updates = remember { mutableStateListOf<ProgressEntry>() }
    val coroutineScope = rememberCoroutineScope()
    val firebaseAuth = FirebaseAuth.getInstance()
    val userId = firebaseAuth.currentUser?.uid ?: ""

    LaunchedEffect(Unit) {
        progressViewModel.refresh()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("addProgress") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Progress")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Custom app bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Progress",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Image(
                            painter = painterResource(R.drawable.logo),
                            contentDescription = "icon",
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), thickness = 1.dp)

                if (progressEntries.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No progress entries yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(progressEntries) { entry ->
                            ProgressEntryItem(
                                entry = entry,
                                onDelete = { id ->
                                    progressViewModel.deleteProgressEntries(id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
// later for uploading photo
@Composable
fun ProgressPhotoCapture(navController: NavController, viewModel: ProgressViewModel){
    CameraScreen(
        onNavigateBack = {navController.popBackStack()},
        onPhotoTaken = { photoUri ->
            navController.navigate("progress/add?photoUri=${photoUri}")

        }

    )


}
@Composable
fun defaultState(navController: NavHostController){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,

            ) {
            Button(
                onClick = { navController.navigate("addProgress") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                ),
                modifier = Modifier
                    .width(150.dp)
                    .height(40.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = "Add Progress",
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Progress", color = MaterialTheme.colorScheme.onSecondary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProgressScreen(
    navController: NavHostController,
    onSave: (ProgressData) -> Unit
) {
    var weight by rememberSaveable { mutableStateOf("0") }
    var oneRepMax by remember { mutableStateOf(OneRepMax()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Progress") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Current Weight: $weight kg",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { navController.navigate("camera") },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.PhotoCamera, "Image")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Image")
                    }
                }

                Button(
                    onClick = {
                        val progressData = ProgressData(weight.toIntOrNull()?: 0 , OneRepMax())
                        onSave(progressData)
                        navController.navigate("oneRepMax") },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Add, "One Rep Max")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("One Rep Max")
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Centered Keypad
            Column(
                modifier = Modifier
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "ENTER WEIGHT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                CustomNumericKeypad(
                    onDigitPressed = { digit ->
                        weight = if (weight == "0") digit.toString()
                        else weight + digit
                    },
                    onCancel = {
                        weight = if (weight.length > 1) {
                            weight.dropLast(1)
                        } else "0"
                    }
                )
            }

            Spacer(modifier = Modifier.weight(1f))


        }
    }

}

@Composable
fun CustomNumericKeypad(onDigitPressed: (Int) -> Unit, onCancel:() -> Unit) {
    Column(
        modifier = Modifier.width(240.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (row in 0..2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 1..3) {
                    val number = row * 3 + col
                    NumericKeypadButton(number, onDigitPressed)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = { onCancel() },
                modifier = Modifier.size(64.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("C", style = MaterialTheme.typography.headlineMedium)
            }

            Spacer(modifier = Modifier.width(12.dp))
            NumericKeypadButton(0, onDigitPressed)
            Spacer(modifier = Modifier.size(96.dp))
        }
    }
}

@Composable
fun NumericKeypadButton(digit: Int, onDigitPressed: (Int) -> Unit) {
    Button(
        onClick = { onDigitPressed(digit) },
        modifier = Modifier.size(64.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Text(
            text = digit.toString(),
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneRepMaxScreen(
    navController: NavHostController,
    initialValues: OneRepMax,
    onSave: (OneRepMax) -> Unit
) {
    var bench by rememberSaveable { mutableStateOf(initialValues.bench.toString()) }
    var squat by rememberSaveable { mutableStateOf(initialValues.squat.toString()) }
    var deadlift by rememberSaveable { mutableStateOf(initialValues.deadlift.toString()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("One Rep Max") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MaxExerciseInput("Bench Press", bench) { bench = it }
                MaxExerciseInput("Squat", squat) { squat = it }
                MaxExerciseInput("Deadlift", deadlift) { deadlift = it }
            }

            Button(
                onClick = {
                    val newOneRepMax = OneRepMax(
                        bench = bench.toIntOrNull() ?: 0,
                        squat = squat.toIntOrNull() ?: 0,
                        deadlift = deadlift.toIntOrNull() ?: 0
                    )
                    onSave(newOneRepMax) // Update ViewModel
                    navController.navigate("progress")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Save", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaxExerciseInput(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = value,
                onValueChange = { if (it.all { c -> c.isDigit() }) onValueChange(it) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.width(100.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))
            Text("kg", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
@Composable
fun ProgressEntryItem(
    entry: ProgressEntry,
    onDelete: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            // Header with date and delete button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.date,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(
                    onClick = { onDelete(entry.id) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    )
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
            )

            // Weight section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(

                    text = "Body Weight",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${entry.weight} kg",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // One Rep Max section
            Text(
                text = "One Rep Max",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
            )

            // One Rep Max details in a surface
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    MaxExerciseRow("Bench Press", entry.oneRepMax.bench)
                    Divider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
                    MaxExerciseRow("Squat", entry.oneRepMax.squat)
                    Divider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
                    MaxExerciseRow("Deadlift", entry.oneRepMax.deadlift)
                }
            }
        }
    }
}

@Composable
private fun MaxExerciseRow(
    exercise: String,
    weight: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = exercise,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
        Text(
            text = "$weight kg",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}




data class ProgressEntry(
    val id: String = "",
    val date: String = "",
    val weight: Int = 0,
    val hasImage: Boolean = false,
    val imageUrl: String? = null,
    val oneRepMax: OneRepMax = OneRepMax()
)

data class ProgressData(
    val weight: Int,
    val oneRepMax: OneRepMax
)

data class OneRepMax(
    val bench: Int = 0,
    val squat: Int = 0,
    val deadlift: Int = 0
)


/* remark
we cannot see the add button in progressScreen when it is fully occupied by the progress log (like 3, still can see when there are only 2 logs )?

The issue occurs because the defaultState composable (which contains the add button) is placed after the LazyColumn in the else block. When there are many progress logs, the LazyColumn takes up all available space, pushing the add button off the screen.

solution: use floating button instead.

 */


