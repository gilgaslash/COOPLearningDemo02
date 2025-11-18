package com.example.cooplearningdemon02

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds // <-- ADDED: Need this for simple second calculation

/**
 * This composable function displays the UI for the water reminder.
 * It's designed to be shown as a dialog or a "little window" that
 * appears over your main application content.
 *
 * @param onDismissRequest A lambda function to be called when the user
 * taps the button or clicks outside the dialog.
 * @param onSnooze A lambda function that takes the snooze time in **milliseconds (Long)**
 * and should be called when a snooze option is selected.
 */
@Composable
fun WaterReminderWindow(
    onDismissRequest: () -> Unit,
    onSnooze: (Long) -> Unit // Long accepts milliseconds
) {
    // State for managing the snooze dropdown menu expansion
    var expanded by remember { mutableStateOf(false) }

    // List of snooze options: (milliseconds: Long, display_text: String)
    val snoozeOptions = remember {
        listOf(
            // secs
            3.seconds.inWholeMilliseconds to "3 sec",
            5.seconds.inWholeMilliseconds to "5 sec",
            // mins
            1.minutes.inWholeMilliseconds to "1 min",
            3.minutes.inWholeMilliseconds to "3 min",
            5.minutes.inWholeMilliseconds to "5 min",
            10.minutes.inWholeMilliseconds to "10 min",
        )
    }

    // A Dialog is a standard Composable that appears over other content.
    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth(0.9f), // Use 90% of the screen width
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Title of the reminder
                Text(
                    text = "Time to Hydrate!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Body text of the reminder
                Text(
                    text = "It's time for a drink! Take a moment to enjoy a cup of water.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // --- Action Buttons (Got it & Snooze) ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Go it button
                    OutlinedButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "Got it!")
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // 2. Snooze Dropdown Menu
                    Box(modifier = Modifier.wrapContentSize(Alignment.TopStart).weight(1f)) {
                        Button(onClick = { expanded = true }) {
                            Text("Snooze")
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            snoozeOptions.forEach { (timeMillis, displayText) ->
                                DropdownMenuItem(
                                    text = { Text(displayText) },
                                    onClick = {
                                        onSnooze(timeMillis)
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


//@Preview(showBackground = true, widthDp = 320, heightDp = 480)
//@Composable
//fun PreviewWaterReminderWindow() {
//    // Wraps the preview in a theme to get Material styling
//    MaterialTheme {
//        WaterReminderWindow(
//            onDismissRequest = {},
//            onSnooze = {}
//        )
//    }
//}