package com.example.project.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.project.DetailViewmodel
import kotlinx.coroutines.delay
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSessionScreen(
    viewModel: DetailViewmodel,
    navController: NavController
) {
    val ex by viewModel.selectedExercise.collectAsState()

    val bg = Brush.linearGradient(listOf(Color(0xFF070A12), Color(0xFF0B1020), Color(0xFF070A12)))
    val appBarBg = Color(0xFFF6F2F7)
    val titleColor = Color(0xFF0A0A0A)
    val subtitleColor = Color(0xFF4B4B4B)

    if (ex == null) {
        Box(Modifier.fillMaxSize().background(bg), contentAlignment = Alignment.Center) {
            Text("No exercise selected.", color = Color(0xFFEAF2FF))
        }
        return
    }

    // ---- Workout session state ----
    var totalSets by remember { mutableStateOf(4) }
    var completed by remember { mutableStateOf(List(totalSets) { false }) }

    // rest timer
    var selectedRest by remember { mutableStateOf(90) }
    var remaining by remember { mutableStateOf(selectedRest) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(totalSets) {
        completed = List(totalSets) { i -> completed.getOrNull(i) ?: false }
    }

    LaunchedEffect(running, remaining) {
        if (running) {
            while (running && remaining > 0) {
                delay(1000)
                remaining -= 1
            }
            if (remaining <= 0) running = false
        }
    }

    Scaffold(
        containerColor = Color(0xFF070A12),
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = appBarBg,
                    titleContentColor = titleColor,
                    navigationIconContentColor = titleColor
                ),
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(ex!!.name, fontWeight = FontWeight.SemiBold, color = titleColor)
                        Text("Session • Sets • Rest", style = MaterialTheme.typography.labelMedium, color = subtitleColor)
                    }
                },
                navigationIcon = {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Back", color = titleColor)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // Header card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1020)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Target", color = Color(0xFFEAF2FF), fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text(ex!!.reps, color = Color(0xFFB8C2E6))
                }
            }

            // Sets tracker
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1020)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sets", color = Color(0xFFEAF2FF), fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))

                        // ✅ FIXED "-" chip
                        PlusMinusChip(
                            symbol = "–",
                            symbolColor = Color(0xFF7C4DFF),
                            onClick = { totalSets = max(1, totalSets - 1) }
                        )

                        Spacer(Modifier.width(10.dp))

                        Text("$totalSets", color = Color(0xFFEAF2FF), fontWeight = FontWeight.SemiBold)

                        Spacer(Modifier.width(10.dp))

                        // ✅ FIXED "+" chip
                        PlusMinusChip(
                            symbol = "+",
                            symbolColor = Color(0xFF00E5FF),
                            onClick = { totalSets += 1 }
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    completed.forEachIndexed { index, done ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = done,
                                onCheckedChange = {
                                    completed = completed.toMutableList().also { list -> list[index] = it }
                                }
                            )
                            Text(
                                text = "Set ${index + 1}",
                                color = Color(0xFFB8C2E6),
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = { completed = List(totalSets) { false } },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("Reset Sets")
                    }
                }
            }

            // Rest Timer
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1020)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Rest Timer", color = Color(0xFFEAF2FF), fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RestChip("60s", selectedRest == 60) {
                            selectedRest = 60; remaining = 60; running = false
                        }
                        RestChip("90s", selectedRest == 90) {
                            selectedRest = 90; remaining = 90; running = false
                        }
                        RestChip("120s", selectedRest == 120) {
                            selectedRest = 120; remaining = 120; running = false
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = formatTime(remaining),
                        color = Color(0xFFEAF2FF),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { running = !running },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp)
                        ) { Text(if (running) "Pause" else "Start") }

                        OutlinedButton(
                            onClick = { running = false; remaining = selectedRest },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp)
                        ) { Text("Reset") }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlusMinusChip(
    symbol: String,
    symbolColor: Color,
    onClick: () -> Unit
) {
    AssistChip(
        onClick = onClick,
        label = {
            Text(
                text = symbol,
                fontWeight = FontWeight.Black,
                color = symbolColor
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = Color(0xFF101A36),
            labelColor = symbolColor
        )
    )
}


@Composable
private fun RestChip(text: String, selected: Boolean, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(text) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (selected) Color(0xFF2B2F55) else Color(0xFF101A36),
            labelColor = Color(0xFFEAF2FF)
        )
    )
}

private fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%d:%02d".format(m, s)
}
