package com.example.cooplearningdemon02

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.cooplearningdemon02.ui.theme.COOPLearningDemon02Theme
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.minutes // New import for easy time calculation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            COOPLearningDemon02Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WaterReminderScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterReminderScreen(modifier: Modifier = Modifier) {
    // State to control the visibility of the dialog
    var showDialog by remember { mutableStateOf(false) }

    // State for the user-defined reminder interval (in minutes), initialized to 20
    var reminderIntervalMinutes by remember { mutableStateOf(67) }

    // State to hold the duration of a snooze timer (in milliseconds).
    // Set to 0L when no snooze is active.
    var snoozeTimeMillis by remember { mutableStateOf(0L) }

    // List of available interval options for the dropdown
    val intervalOptions = remember { listOf(1, 5, 10, 15, 21, 33, 67) }

    // State for managing the dropdown menu expansion
    var expanded by remember { mutableStateOf(false) }

    // Derived state for the regular delay in milliseconds.
    val regularDelayMillis = remember(reminderIntervalMinutes) {
        val minutes = if (reminderIntervalMinutes > 0) reminderIntervalMinutes else 1
        // Simplified time calculation using Kotlin's Duration extension
        minutes.toLong().minutes.inWholeMilliseconds
    }

    // LaunchedEffect reacts to changes in both the regular delay and the snooze state.
    LaunchedEffect(regularDelayMillis, snoozeTimeMillis) {
        // If a snooze is active, use the snooze time first.
        if (snoozeTimeMillis > 0L) {
            delay(snoozeTimeMillis)
            snoozeTimeMillis = 0L // Snooze is over, reset it
            showDialog = true // Show the dialog immediately after snooze
        }

        // Run the regular timer loop
        if (regularDelayMillis > 0) {
            while (true) {
                // Wait for the user-defined interval
                delay(regularDelayMillis)

                // Show the dialog
                showDialog = true
            }
        }
    }

    // Function to handle the snooze action from the dialog
    val onSnooze: (Long) -> Unit = { milliseconds ->
        showDialog = false // Hide the current dialog
        snoozeTimeMillis = milliseconds // Set the snooze time in Long (milliseconds)
    }

    // --- UI ---
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Water Reminder App",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(24.dp))

        // --- Dropdown Selector for Interval ---
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            OutlinedTextField(
                // Display the currently selected value
                readOnly = true,
                value = "$reminderIntervalMinutes minutes",
                onValueChange = { /* Read only */ },
                label = { Text("Reminder Interval") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
                modifier = Modifier.menuAnchor()
            )

            // The dropdown menu itself
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                intervalOptions.forEach { selectionOption ->
                    DropdownMenuItem(
                        text = { Text("$selectionOption minutes") },
                        onClick = {
                            reminderIntervalMinutes = selectionOption
                            expanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Display the current effective interval
        Text(
            text = "Current Reminder: Every $reminderIntervalMinutes minutes.",
            style = MaterialTheme.typography.bodyLarge
        )
        // Display if the snooze is active
        if (snoozeTimeMillis > 0L) {
            Text(
                text = "Snooze active: Reminder will reappear shortly.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }


        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "You will be reminded to drink water at the set interval."
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Button to manually test the reminder dialog
        Button(onClick = { showDialog = true }) {
            Text("If you would like to test the reminder without waiting any further please click this button to test the reminder instantly without waiting.")
        }
    }

    // --- Dialog ---
    if (showDialog) {
        WaterReminderWindow(
            onDismissRequest = {
                // Set showDialog to false when the user dismisses the dialog
                showDialog = false
            },
            onSnooze = onSnooze
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//fun WaterReminderScreenPreview() {
//    COOPLearningDemon02Theme {
//        WaterReminderScreen()
//    }
//}