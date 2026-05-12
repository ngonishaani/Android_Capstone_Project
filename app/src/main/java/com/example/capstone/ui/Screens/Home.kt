package com.example.capstone.ui.Screens

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.capstone.data.model.triviaItem
import com.example.capstone.mvi.SortOrder
import com.example.capstone.mvi.UiState
import com.example.capstone.triviaViewModel
import kotlinx.coroutines.delay

val navy      = Color(0xFF1E2761)
val indigo    = Color(0xFF3D5A99)
val gold      = Color(0xFFF9C74F)
val lightBlue = Color(0xFFCADCFC)
val errorRed  = Color(0xFFE63946)
val cardBg    = Color(0xFFF0F4FF)

fun String.decodeHtml(): String = this
    .replace("&quot;", "\"")
    .replace("&#039;", "'")
    .replace("&amp;",  "&")
    .replace("&lt;",   "<")
    .replace("&gt;",   ">")

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(navy, indigo))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(100.dp).scale(scale).clip(CircleShape).background(gold),
                contentAlignment = Alignment.Center
            ) {
                Text("?", color = navy, fontSize = 52.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(24.dp))
            Text("Animal Trivia Quiz", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text("Loading…", fontSize = 14.sp, color = lightBlue)
        }
    }
}

@OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    triviaViewModel: triviaViewModel,
    navController: NavController
) {
    val state by triviaViewModel.state.collectAsState()
    var showSortSheet by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = triviaViewModel.isLoading,
        onRefresh  = { triviaViewModel.refreshHomeScreen() }
    )

    Box(modifier = modifier.fillMaxSize().background(Color(0xFFF5F7FF))) {
        Column(modifier = Modifier.fillMaxSize().pullRefresh(pullRefreshState)) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(navy, indigo)))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(72.dp).clip(CircleShape).background(gold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("?", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = navy)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Animal Trivia Quiz", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(Modifier.height(4.dp))
                    Text("Select a question to start the quiz", fontSize = 13.sp, color = lightBlue)
                }
            }

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { triviaViewModel.updateSearchQuery(it) },
                placeholder = { Text("Search questions or categories…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = indigo,
                    unfocusedBorderColor = Color(0xFFCDD5FF),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                val difficulties = listOf(null, "easy", "medium", "hard")
                items(difficulties) { diff ->
                    val selected = state.difficultyFilter == diff
                    val label = diff?.replaceFirstChar { it.uppercase() } ?: "All"
                    FilterChip(
                        selected = selected,
                        onClick = { triviaViewModel.updateDifficultyFilter(diff) },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = indigo,
                            selectedLabelColor = Color.White
                        )
                    )
                }
                item {
                    AssistChip(
                        onClick = { showSortSheet = true },
                        label = { Text("Sort ▾", fontSize = 12.sp) }
                    )
                }
            }

            when (val uiState = state.uiState) {
                is UiState.Loading -> LoadingState()
                is UiState.Error   -> ErrorState(uiState.message) { triviaViewModel.refreshHomeScreen() }
                is UiState.Empty   -> EmptyState { triviaViewModel.refreshHomeScreen() }
                is UiState.Success -> {
                    val list = state.filteredTrivia
                    if (list.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No questions match your search", color = Color.Gray, textAlign = TextAlign.Center)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 4.dp)) {
                            items(list, key = { it.question ?: it.hashCode() }) { item ->
                                TriviaCard(
                                    item = item,
                                    isFavorite = triviaViewModel.isFavorite(item),
                                    onFavoriteClick = { triviaViewModel.toggleFavorite(item) },
                                    onClick = {
                                        triviaViewModel.selectTrivia(item)
                                        triviaViewModel.refreshDetailsScreen()
                                        navController.navigate("Details")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        PullRefreshIndicator(
            refreshing = triviaViewModel.isLoading,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            backgroundColor = Color.White,
            contentColor = indigo
        )
    }

    if (showSortSheet) {
        ModalBottomSheet(onDismissRequest = { showSortSheet = false }) {
            Column(Modifier.padding(16.dp)) {
                Text("Sort by", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(bottom = 12.dp))
                SortOrder.values().forEach { order ->
                    val label = when (order) {
                        SortOrder.DEFAULT         -> "Default"
                        SortOrder.DIFFICULTY_ASC  -> "Difficulty: Easy → Hard"
                        SortOrder.DIFFICULTY_DESC -> "Difficulty: Hard → Easy"
                        SortOrder.CATEGORY        -> "Category A–Z"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { triviaViewModel.updateSortOrder(order); showSortSheet = false }.padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = state.sortOrder == order,
                            onClick = { triviaViewModel.updateSortOrder(order); showSortSheet = false },
                            colors = RadioButtonDefaults.colors(selectedColor = indigo)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(label, fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun TriviaCard(item: triviaItem, isFavorite: Boolean, onFavoriteClick: () -> Unit, onClick: () -> Unit) {
    val context = LocalContext.current
    val difficultyColor = when (item.difficulty?.lowercase()) {
        "easy"   -> Color(0xFF2D9E5F)
        "medium" -> Color(0xFFF4A261)
        "hard"   -> Color(0xFFE63946)
        else     -> Color.Gray
    }
    val favColor by animateColorAsState(
        targetValue = if (isFavorite) Color(0xFFE63946) else Color.Gray,
        animationSpec = tween(300), label = "fav_color"
    )

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(navy), contentAlignment = Alignment.Center) {
                Text("?", color = gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.question?.decodeHtml() ?: "",
                    fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1A1A2E),
                    maxLines = 3, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(difficultyColor.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(item.difficulty?.replaceFirstChar { it.uppercase() } ?: "", fontSize = 11.sp, color = difficultyColor, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(item.category ?: "", fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            IconButton(onClick = {
                val shareText = "🧠 Trivia:\n${item.question?.decodeHtml()}\n\nAnswer: ${item.correct_answer?.decodeHtml()}"
                val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText) }
                context.startActivity(Intent.createChooser(intent, "Share via"))
            }) {
                Icon(Icons.Default.Share, contentDescription = "Share", tint = indigo, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                    tint = favColor, modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun LoadingState() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier.size(80.dp).scale(scale).clip(CircleShape).background(navy),
                contentAlignment = Alignment.Center
            ) {
                Text("?", color = gold, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(20.dp))
            Text("Loading questions…", color = indigo, fontSize = 15.sp)
        }
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Box(modifier = Modifier.size(80.dp).clip(CircleShape).background(errorRed.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                Text("✕", fontSize = 36.sp, color = errorRed, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(16.dp))
            Text("Something went wrong", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = navy)
            Spacer(Modifier.height(8.dp))
            Text(message, fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Check your internet connection or try again later.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = indigo), shape = RoundedCornerShape(12.dp)) {
                Text("Try Again", color = Color.White)
            }
        }
    }
}

@Composable
private fun EmptyState(onRefresh: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Text("🐾", fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text("No questions yet!", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = navy)
            Spacer(Modifier.height(8.dp))
            Text("Pull down or tap refresh to load your trivia questions.", fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRefresh, colors = ButtonDefaults.buttonColors(containerColor = indigo), shape = RoundedCornerShape(12.dp)) {
                Text("Refresh", color = Color.White)
            }
        }
    }
}