package com.example.project.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.project.DetailViewmodel
import com.example.project.UiState

@OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    navController: NavController,
    viewModel: DetailViewmodel
) {
    // refresh once on enter
    LaunchedEffect(viewModel) { viewModel.refreshWorkout() }

    val uiState by viewModel.categories.collectAsState()
    var query by remember { mutableStateOf("") }

    // chip filter (optional)
    var chip by remember { mutableStateOf<ChipFilter>(ChipFilter.All) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = viewModel.isLoading,
        onRefresh = { viewModel.refreshWorkout() }
    )

    val listState = rememberLazyListState()

    // subtle parallax effect based on scroll
    val scrollOffset by remember {
        derivedStateOf { listState.firstVisibleItemScrollOffset }
    }
    val titleTranslate = (-scrollOffset * 0.12f).coerceIn(-32f, 0f)

    val bg = Brush.linearGradient(
        listOf(
            Color(0xFF070A12),
            Color(0xFF0B1020),
            Color(0xFF070A12)
        )
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.graphicsLayer {
                    translationY = titleTranslate
                    // small fade on scroll
                    alpha = (1f - (scrollOffset / 1200f)).coerceIn(0.85f, 1f)
                },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Workout Atlas", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Pick a category • tap to explore",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                .pullRefresh(pullRefreshState)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {

                NeonSearchField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                QuickChips(
                    selected = chip,
                    onSelect = { chip = it }
                )

                Spacer(Modifier.height(12.dp))

                AnimatedContent(targetState = uiState, label = "categories_state") { state ->
                    when (state) {
                        is UiState.Loading -> {
                            ShimmerListPlaceholder(count = 8)
                        }

                        is UiState.Success -> {
                            val categories = state.data

                            val filtered = categories
                                .asSequence()
                                .filter { c ->
                                    val name = c.name.orEmpty()
                                    if (query.isBlank()) true
                                    else name.contains(query, ignoreCase = true)
                                }
                                .filter { c ->
                                    // chip-based grouping (simple heuristic)
                                    val name = c.name.orEmpty().lowercase()
                                    when (chip) {
                                        ChipFilter.All -> true
                                        ChipFilter.Strength -> name in setOf(
                                            "arms", "legs", "abs", "chest", "back", "shoulders", "calves"
                                        )
                                        ChipFilter.Cardio -> name.contains("cardio")
                                        ChipFilter.Popular -> name in setOf("arms", "legs", "abs", "chest", "back")
                                    }
                                }
                                .toList()

                            if (filtered.isEmpty()) {
                                EmptyNeonState(
                                    title = "No matches",
                                    subtitle = "Try another keyword or chip."
                                )
                            } else {
                                LazyColumn(
                                    state = listState,
                                    contentPadding = PaddingValues(bottom = 28.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(filtered) { cat ->
                                        val name = cat.name ?: "Unnamed"
                                        CategoryNeonCard(
                                            name = name,
                                            onClick = {
                                                viewModel.selectCategory(cat)
                                                navController.navigate("details")
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        is UiState.Error -> {
                            EmptyNeonState(
                                title = "Something went wrong",
                                subtitle = "Pull to refresh or try again."
                            )
                        }

                        is UiState.Empty -> {
                            EmptyNeonState(
                                title = "No categories found",
                                subtitle = "Pull to refresh."
                            )
                        }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = viewModel.isLoading,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

private enum class ChipFilter { All, Popular, Strength, Cardio }

@Composable
private fun QuickChips(
    selected: ChipFilter,
    onSelect: (ChipFilter) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        item { NeonChip("All", selected == ChipFilter.All) { onSelect(ChipFilter.All) } }
        item { NeonChip("🔥 Popular", selected == ChipFilter.Popular) { onSelect(ChipFilter.Popular) } }
        item { NeonChip("💪 Strength", selected == ChipFilter.Strength) { onSelect(ChipFilter.Strength) } }
        item { NeonChip("⚡ Cardio", selected == ChipFilter.Cardio) { onSelect(ChipFilter.Cardio) } }
    }
}

@Composable
private fun NeonChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(999.dp)
    val border = Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF)))

    val bg by animateColorAsState(
        targetValue = if (selected) Color(0xFF101A36) else Color(0xFF0B1020),
        animationSpec = tween(220),
        label = "chip_bg"
    )

    Box(
        modifier = Modifier
            .clip(shape)
            .background(border)
            .padding(1.dp)
            .background(bg, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = Color(0xFFEAF2FF)
        )
    }
}

@Composable
fun NeonSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search categories"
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
                color = Color(0xFF9AA4C7) // ✅ visible on dark
            )
        },
        colors = TextFieldDefaults.colors(
            // ✅ Typed text color (THIS fixes your problem)
            focusedTextColor = Color(0xFFEAF2FF),
            unfocusedTextColor = Color(0xFFEAF2FF),

            // ✅ Dark container so it looks like your theme
            focusedContainerColor = Color(0xFF101A36),
            unfocusedContainerColor = Color(0xFF101A36),
            disabledContainerColor = Color(0xFF101A36),

            // ✅ Cursor visible
            cursorColor = Color(0xFF00E5FF),

            // ✅ Remove default underline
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


@Composable
private fun CategoryNeonCard(
    name: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val glowAlpha by animateFloatAsState(
        targetValue = if (pressed) 1f else 0.65f,
        animationSpec = tween(220),
        label = "glow_alpha"
    )

    val shape = RoundedCornerShape(22.dp)
    val border = Brush.linearGradient(
        listOf(
            Color(0xFF00E5FF).copy(alpha = glowAlpha),
            Color(0xFF7C4DFF).copy(alpha = glowAlpha)
        )
    )

    val accent = categoryAccent(name)

    Card(
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1429))
    ) {
        Row(
            modifier = Modifier
                .padding(1.dp)
                .background(border, shape)
                .padding(1.dp)
                .background(Color(0xFF0B1020), shape)
                .padding(16.dp)
                .animateContentSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Accent bar
            Box(
                Modifier
                    .width(6.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent)
            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFEAF2FF) // near-white for visibility
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Tap to view exercises",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF9AA4C7) // muted secondary text
                )

            }

            // Tiny indicator dot
            Box(
                Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(accent.copy(alpha = 0.85f))
            )
        }
    }
}

private fun categoryAccent(name: String): Color {
    return when (name.trim().lowercase()) {
        "arms" -> Color(0xFF00E5FF)
        "legs" -> Color(0xFF7C4DFF)
        "abs" -> Color(0xFFFF4081)
        "chest" -> Color(0xFFFF9100)
        "back" -> Color(0xFF00E676)
        "shoulders" -> Color(0xFF40C4FF)
        "calves" -> Color(0xFFB388FF)
        "cardio" -> Color(0xFF69F0AE)
        else -> Color(0xFF5C6BC0)
    }
}

@Composable
fun ShimmerListPlaceholder(count: Int) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(count) { ShimmerCardRow() }
    }
}

@Composable
private fun ShimmerCardRow() {
    val infinite = rememberInfiniteTransition(label = "shimmer")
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
            .height(78.dp)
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
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
