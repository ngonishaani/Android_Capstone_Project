package com.example.capstone.ui.Screens

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.capstone.triviaViewModel

@Composable
fun DetailsScreen(modifier: Modifier = Modifier, triviaViewModel: triviaViewModel) {
    val context = LocalContext.current
    val state by triviaViewModel.state.collectAsState()
    val trivia = state.selectedTrivia

    if (trivia == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No question selected", color = Color.Gray)
        }
        return
    }

    val cleanQuestion = trivia.question?.decodeHtml() ?: "N/A"
    val correctAnswer = trivia.correct_answer?.decodeHtml() ?: "N/A"
    val wrongAnswers  = trivia.incorrect_answers?.map { it.decodeHtml() } ?: emptyList()
    val allAnswers    = remember(trivia.question) { (wrongAnswers + correctAnswer).shuffled() }
    val isFavorite    = triviaViewModel.isFavorite(trivia)

    val difficultyColor = when (trivia.difficulty?.lowercase()) {
        "easy"   -> Color(0xFF2D9E5F)
        "medium" -> Color(0xFFF4A261)
        "hard"   -> Color(0xFFE63946)
        else     -> Color.Gray
    }

    Column(modifier = modifier.fillMaxSize().background(Color(0xFFF5F7FF)).verticalScroll(rememberScrollState())) {

        // Header
        Box(
            modifier = Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(navy, indigo))).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = { triviaViewModel.toggleFavorite(trivia) }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                            tint = if (isFavorite) Color(0xFFFF6B6B) else Color.White
                        )
                    }
                    IconButton(onClick = {
                        val shareText = "🧠 Can you answer this?\n\n$cleanQuestion\n\nAnswer: $correctAnswer"
                        val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, shareText) }
                        context.startActivity(Intent.createChooser(intent, "Share question"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                    }
                }
                Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(gold), contentAlignment = Alignment.Center) {
                    Text("?", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = navy)
                }
                Spacer(Modifier.height(12.dp))
                Text("Quiz Time!", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {

            // Meta chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetaChip(trivia.difficulty?.replaceFirstChar { it.uppercase() } ?: "", difficultyColor)
                MetaChip(trivia.category ?: "", indigo)
                MetaChip(trivia.type?.replace("-", " ")?.replaceFirstChar { it.uppercase() } ?: "", Color(0xFF8B5CF6))
            }

            Spacer(Modifier.height(16.dp))

            // Question card
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(3.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("QUESTION", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(cleanQuestion, fontSize = 17.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1A1A2E), lineHeight = 26.sp)
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Choose your answer:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
            Spacer(Modifier.height(10.dp))

            // Answer options
            allAnswers.forEachIndexed { index, answer ->
                AnswerOption(
                    label      = "${'A' + index}",
                    answer     = answer,
                    isCorrect  = answer == correctAnswer,
                    isSelected = answer == state.selectedAnswer,
                    isRevealed = state.answerRevealed,
                    onClick    = { if (!state.answerRevealed) triviaViewModel.selectAnswer(answer) }
                )
                Spacer(Modifier.height(10.dp))
            }

            // Result banner
            if (state.answerRevealed) {
                ResultBanner(
                    isCorrect     = state.selectedAnswer == correctAnswer,
                    correctAnswer = correctAnswer,
                    onNext        = { triviaViewModel.resetAnswer() }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AnswerOption(label: String, answer: String, isCorrect: Boolean, isSelected: Boolean, isRevealed: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(
        targetValue = when { !isRevealed -> Color.White; isCorrect -> Color(0xFFE8F5E9); isSelected -> Color(0xFFFFEBEE); else -> Color.White },
        animationSpec = tween(400), label = "answer_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when { !isRevealed && isSelected -> indigo; isRevealed && isCorrect -> Color(0xFF2D9E5F); isRevealed && isSelected -> Color(0xFFE63946); else -> Color(0xFFDDE3FF) },
        animationSpec = tween(400), label = "answer_border"
    )
    val labelBg by animateColorAsState(
        targetValue = when { isRevealed && isCorrect -> Color(0xFF2D9E5F); isRevealed && isSelected -> Color(0xFFE63946); isSelected -> indigo; else -> navy },
        animationSpec = tween(400), label = "label_bg"
    )
    val emoji = when { !isRevealed -> ""; isCorrect -> " ✓"; isSelected -> " ✗"; else -> "" }

    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bgColor).border(1.5.dp, borderColor, RoundedCornerShape(14.dp)).clickable(enabled = !isRevealed) { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(labelBg), contentAlignment = Alignment.Center) {
            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = "$answer$emoji",
            fontSize = 15.sp,
            fontWeight = if (isRevealed && isCorrect) FontWeight.Bold else FontWeight.Normal,
            color = when { isRevealed && isCorrect -> Color(0xFF1B5E20); isRevealed && isSelected -> Color(0xFFB71C1C); else -> Color(0xFF1A1A2E) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ResultBanner(isCorrect: Boolean, correctAnswer: String, onNext: () -> Unit) {
    val bgGrad = if (isCorrect) listOf(Color(0xFF43A047), Color(0xFF2D9E5F)) else listOf(Color(0xFFE53935), Color(0xFFE63946))
    Spacer(Modifier.height(8.dp))
    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Brush.horizontalGradient(bgGrad)).padding(20.dp)) {
        Column {
            Text(if (isCorrect) "🎉 Correct!" else "❌ Not quite…", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            if (!isCorrect) {
                Spacer(Modifier.height(6.dp))
                Text("The correct answer is:", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                Spacer(Modifier.height(4.dp))
                Text(correctAnswer, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(Modifier.height(14.dp))
            Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.25f), contentColor = Color.White), shape = RoundedCornerShape(10.dp)) {
                Text("Try Again →", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MetaChip(label: String, color: Color) {
    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(label, fontSize = 11.sp, color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun DetailRow(label: String, value: String, valueColor: Color = Color(0xFF1A1A2E)) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.sp, color = Color.Gray, modifier = Modifier.width(90.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}