package com.synergeticsciences.mathquiz.presentation.quiz

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.synergeticsciences.mathquiz.ui.theme.CorrectGreen
import com.synergeticsciences.mathquiz.ui.theme.IncorrectRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    onQuizComplete: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(Unit) {
        if (uiState.questions.isEmpty()) {
            viewModel.startQuiz()
        }
    }
    
    LaunchedEffect(uiState.isRoundOver) {
        if (uiState.isRoundOver) {
            onQuizComplete()
        }
    }
    
    var showPauseDialog by remember { mutableStateOf(false) }
    
    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = {
                showPauseDialog = false
                viewModel.resumeQuiz()
            },
            title = { Text("Quiz Paused") },
            text = { Text("Take a break! Resume when you're ready.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPauseDialog = false
                        viewModel.resumeQuiz()
                    }
                ) {
                    Text("Resume")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPauseDialog = false
                        viewModel.resetQuiz()
                        onNavigateBack()
                    }
                ) {
                    Text("Quit")
                }
            }
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Quiz", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = uiState.questionNumber,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (uiState.isPaused) {
                                viewModel.resumeQuiz()
                            } else {
                                viewModel.pauseQuiz()
                                showPauseDialog = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (uiState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (uiState.isPaused) "Resume" else "Pause"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.showFeedback) {
                FeedbackOverlay(isCorrect = uiState.lastAnswerCorrect)
            }
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Score
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Score",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${uiState.score}/${uiState.questions.size}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Timer
                uiState.currentQuestion?.let { question ->
                    CircularTimerIndicator(
                        remainingTimeMs = uiState.remainingTimeMs,
                        totalTimeMs = question.timeAllowedMs,
                        modifier = Modifier.size(160.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(48.dp))
                
                // Question
                uiState.currentQuestion?.let { question ->
                    Text(
                        text = question.getQuestionText(),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                
                Spacer(modifier = Modifier.height(48.dp))
                
                // Answer Input
                OutlinedTextField(
                    value = uiState.userInput,
                    onValueChange = viewModel::updateUserInput,
                    label = { Text("Your Answer") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { viewModel.submitAnswer() }
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        textAlign = TextAlign.Center
                    ),
                    singleLine = true,
                    enabled = !uiState.isPaused && !uiState.showFeedback
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.skipQuestion() },
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isPaused && !uiState.showFeedback
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Skip")
                    }
                    
                    Button(
                        onClick = { viewModel.submitAnswer() },
                        modifier = Modifier.weight(1f),
                        enabled = !uiState.isPaused && !uiState.showFeedback && uiState.userInput.isNotBlank()
                    ) {
                        Text("Submit")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Progress Bar
                LinearProgressIndicator(
                    progress = { uiState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(MaterialTheme.shapes.small),
                )
            }
        }
    }
}

@Composable
fun CircularTimerIndicator(
    remainingTimeMs: Long,
    totalTimeMs: Long,
    modifier: Modifier = Modifier
) {
    val progress = if (totalTimeMs > 0) remainingTimeMs.toFloat() / totalTimeMs else 0f
    val seconds = (remainingTimeMs / 1000).toInt()
    
    val color = when {
        progress > 0.5f -> MaterialTheme.colorScheme.primary
        progress > 0.25f -> Color(0xFFFF9800) // Orange
        else -> Color(0xFFF44336) // Red
    }
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize(),
            color = color,
            strokeWidth = 12.dp,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = seconds.toString(),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = "seconds",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FeedbackOverlay(isCorrect: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isCorrect) CorrectGreen.copy(alpha = 0.2f)
                else IncorrectRed.copy(alpha = 0.2f)
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = true,
            enter = scaleIn(animationSpec = tween(300)) + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(if (isCorrect) CorrectGreen else IncorrectRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = if (isCorrect) "Correct" else "Incorrect",
                    modifier = Modifier.size(80.dp),
                    tint = Color.White
                )
            }
        }
    }
}

