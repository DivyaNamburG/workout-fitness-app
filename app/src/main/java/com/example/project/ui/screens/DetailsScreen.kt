package com.example.project.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import androidx.navigation.NavController
import com.example.project.DetailViewmodel
import com.example.project.ExerciseUi
import com.example.project.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    viewModel: DetailViewmodel,
    navController: NavController
) {
    val mvi by viewModel.mviState.collectAsState()
    val uiState by viewModel.exercises.collectAsState()

    val bg = Brush.linearGradient(
        listOf(
            Color(0xFF070A12),
            Color(0xFF0B1020),
            Color(0xFF070A12)
        )
    )

    val appBarBg = Color(0xFFF6F2F7)
    val titleColor = Color(0xFF0A0A0A)
    val subtitleColor = Color(0xFF4B4B4B)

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
                        Text(
                            text = mvi.selectedCategory?.name ?: "Exercises",
                            fontWeight = FontWeight.SemiBold,
                            color = titleColor
                        )
                        Text(
                            text = "Tap a card to expand • View details for image & reps",
                            style = MaterialTheme.typography.labelMedium,
                            color = subtitleColor
                        )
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(padding)
                .padding(16.dp)
        ) {
            AnimatedContent(targetState = uiState, label = "details_state") { state ->
                when (state) {
                    is UiState.Loading -> {
                        DetailsShimmerList(count = 10)
                    }

                    is UiState.Success -> {
                        val exercises = state.data
                        if (exercises.isEmpty()) {
                            EmptyNeonState(
                                title = "No exercises found",
                                subtitle = "Try another category."
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 28.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                // ✅ FIX: stable keys prevent “reused item slot” issues that look like duplicates
                                items(
                                    items = exercises,
                                    key = { it.id } // if you don't have id: "${it.categoryId}_${it.name}"
                                ) { ex ->
                                    ExerciseNeonCard(
                                        exercise = ex,
                                        onViewDetails = {
                                            viewModel.selectExercise(ex)
                                            navController.navigate("exercise_detail")
                                        }
                                    )
                                }
                            }
                        }
                    }

                    is UiState.Error -> {
                        EmptyNeonState(
                            title = "Something went wrong",
                            subtitle = "Go back and try again."
                        )
                    }

                    is UiState.Empty -> {
                        EmptyNeonState(
                            title = "No exercises found",
                            subtitle = "Try another category."
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseNeonCard(
    exercise: ExerciseUi,
    onViewDetails: () -> Unit
) {
    // ✅ FIX: keep expanded state tied to THIS exercise (prevents “expanded jumping”)
    var expanded by rememberSaveable(exercise.id) { mutableStateOf(false) }
    // if no id: rememberSaveable(exercise.name)

    val shape = RoundedCornerShape(22.dp)
    val border = Brush.linearGradient(listOf(Color(0xFF7C4DFF), Color(0xFF00E5FF)))

    val cleanDesc = remember(exercise.description) {
        val raw = exercise.description.orEmpty()
        val text = HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
        text.replace("\u00A0", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
    val safeDesc = cleanDesc.ifBlank { "No description available." }

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1429)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(1.dp)
                .background(border, shape)
                .padding(1.dp)
                .background(Color(0xFF0B1020), shape)
                .clickable { expanded = !expanded }
                .padding(16.dp)
                .heightIn(min = 170.dp)
                .animateContentSize()
        ) {
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFEAF2FF)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = safeDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB8C2E6),
                minLines = 4,
                maxLines = if (expanded) Int.MAX_VALUE else 4
            )

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF00E5FF).copy(alpha = 0.85f))
                )
                Text(
                    text = if (expanded) "Tap to collapse" else "Tap to expand",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF9AA4C7)
                )
            }

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onViewDetails,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("View details")
            }
        }
    }
}

@Composable
private fun DetailsShimmerList(count: Int) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(count) { DetailsShimmerRow() }
    }
}

@Composable
private fun DetailsShimmerRow() {
    val infinite = rememberInfiniteTransition(label = "details_shimmer")
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "t"
    )

    val shimmer = Brush.linearGradient(
        listOf(
            Color(0xFF111830),
            Color(0xFF1B2A55),
            Color(0xFF111830)
        ),
        start = androidx.compose.ui.geometry.Offset(x = -600f + 1200f * t, y = 0f),
        end = androidx.compose.ui.geometry.Offset(x = 0f + 1200f * t, y = 600f)
    )

    Box(
        Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(shimmer)
    )
}

@Composable
private fun EmptyNeonState(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFEAF2FF)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF9AA4C7)
        )
    }
    @Composable
    fun NeonSearchField(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        placeholder: String = "Search"
    ) {
        val shape = RoundedCornerShape(18.dp)
        val border = Brush.linearGradient(listOf(Color(0xFF7C4DFF), Color(0xFF00E5FF)))

        TextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color(0xFF9AA4C7)
                )
            },
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color(0xFFEAF2FF),
                unfocusedTextColor = Color(0xFFEAF2FF),
                focusedContainerColor = Color(0xFF101A36),
                unfocusedContainerColor = Color(0xFF101A36),
                disabledContainerColor = Color(0xFF101A36),
                cursorColor = Color(0xFF00E5FF),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            ),
            modifier = modifier
                .background(border, shape)
                .padding(1.dp)
                .background(Color(0xFF0B1020), shape)
                .clip(shape)
        )
    }
}
