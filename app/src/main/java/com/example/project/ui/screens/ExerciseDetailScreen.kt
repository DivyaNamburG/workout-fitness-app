package com.example.project.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.project.DetailViewmodel
import com.example.project.R
import com.example.project.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    viewModel: DetailViewmodel,
    navController: NavController
) {
    val ex by viewModel.selectedExercise.collectAsState()
    val imagesState by viewModel.exerciseImages.collectAsState()

    val bg = Brush.linearGradient(
        listOf(Color(0xFF070A12), Color(0xFF0B1020), Color(0xFF070A12))
    )

    // Top bar
    val appBarBg = Color(0xFFF6F2F7)
    val titleColor = Color(0xFF0A0A0A)
    val subtitleColor = Color(0xFF4B4B4B)

    // Theme
    val neonBorder = Brush.linearGradient(listOf(Color(0xFF7C4DFF), Color(0xFF00E5FF)))
    val cardBg = Color(0xFF0B1020)
    val titleText = Color(0xFFEAF2FF)
    val bodyText = Color(0xFFB8C2E6)
    val hintText = Color(0xFF9AA4C7)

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
                            text = ex?.name ?: "Exercise",
                            fontWeight = FontWeight.SemiBold,
                            color = titleColor
                        )
                        Text(
                            text = "Image • Reps • Details",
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
            if (ex == null) {
                Text("No exercise selected.", color = titleText)
                return@Box
            }

            val cleanDesc = remember(ex?.description) {
                val raw = ex?.description.orEmpty()
                HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
                    .replace("\u00A0", " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .ifBlank { "No description available." }
            }

            val imgShape = RoundedCornerShape(26.dp)

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {

                // 🔥 IMAGE SECTION (high-contrast, max 2 images)
                when (val s = imagesState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(imgShape)
                                .background(Color(0xFF111830))
                        )
                    }

                    is UiState.Success -> {
                        val images: List<String> = remember(s.data) {
                            val raw = (s.data as? List<*>) ?: emptyList<Any?>()

                            raw.asSequence()
                                .filterIsInstance<String>()
                                .map { it.trim() }
                                .filter { it.isNotBlank() }
                                .map { it.substringBefore("?").substringBefore("#") }
                                .distinctBy { canonicalImageKey(it) }
                                .take(2) // ✅ max 2 images
                                .toList()
                        }

                        if (images.isEmpty()) {
                            DefaultImageCard(shape = imgShape, border = neonBorder)
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(images, key = { it }) { url ->
                                    ImageCard(
                                        url = url,
                                        shape = imgShape,
                                        border = neonBorder
                                    )
                                }
                            }
                        }
                    }

                    is UiState.Error,
                    is UiState.Empty -> {
                        DefaultImageCard(shape = imgShape, border = neonBorder)
                    }
                }


                NeonChip(text = ex!!.reps)


                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1429)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .padding(1.dp)
                            .background(neonBorder, RoundedCornerShape(22.dp))
                            .padding(1.dp)
                            .background(cardBg, RoundedCornerShape(22.dp))
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Description", fontWeight = FontWeight.SemiBold, color = titleText)
                            Spacer(Modifier.height(8.dp))
                            Text(cleanDesc, color = bodyText)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Tip: Maintain control and steady breathing.",
                                color = hintText,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                GradientButton(
                    text = "Start Workout",
                    onClick = { navController.navigate("workout_session") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}



@Composable
private fun ImageCard(
    url: String,
    shape: RoundedCornerShape,
    border: Brush
) {
    Box(
        modifier = Modifier
            .width(340.dp)
            .height(210.dp)
            .background(border, shape)
            .padding(1.dp)
            // ✅ make base slightly lighter than pure dark
            .background(Color(0xFF121A33), shape)
            .clip(shape)
    ) {
        AsyncImage(
            model = url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            // ✅ slightly brighter
            alpha = 1f,
            placeholder = androidx.compose.ui.res.painterResource(id = R.drawable.default_exercise),
            error = androidx.compose.ui.res.painterResource(id = R.drawable.default_exercise),
            fallback = androidx.compose.ui.res.painterResource(id = R.drawable.default_exercise)
        )


        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color.White.copy(alpha = 0.18f))
        )


        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.12f)
                        )
                    )
                )
        )
    }
}


@Composable
private fun DefaultImageCard(
    shape: RoundedCornerShape,
    border: Brush
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .background(border, shape)
            .padding(1.dp)
            .background(Color(0xFF0B1020), shape)
            .clip(shape)
    ) {
        Image(
            painter = androidx.compose.ui.res.painterResource(id = R.drawable.default_exercise),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )


        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color.White.copy(alpha = 0.06f))
        )
    }
}



@Composable
private fun NeonChip(text: String) {
    val shape = RoundedCornerShape(14.dp)
    val border = Brush.linearGradient(listOf(Color(0xFF7C4DFF), Color(0xFF00E5FF)))

    Box(
        modifier = Modifier
            .wrapContentWidth()
            .height(42.dp)
            .background(border, shape)
            .padding(1.dp)
            .background(Color(0xFF0B1020), shape)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFFEAF2FF),
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    val gradient = Brush.linearGradient(listOf(Color(0xFF7C4DFF), Color(0xFF00E5FF)))

    Button(
        onClick = onClick,
        modifier = modifier.height(54.dp),
        shape = shape,
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient, shape),
            contentAlignment = Alignment.Center
        ) {
            Text(text, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A0A0A))
        }
    }
}



private fun canonicalImageKey(url: String): String {
    val clean = url.trimEnd('/')
    val file = clean.substringAfterLast('/').lowercase()

    return file
        .replace(Regex("""\(\d+\)"""), "")
        .replace(Regex("""[-_]\d+(?=\.)"""), "")
        .trim()
}
