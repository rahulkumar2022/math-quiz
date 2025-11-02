package com.synergeticsciences.mathquiz.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.synergeticsciences.mathquiz.domain.model.AppTheme
import com.synergeticsciences.mathquiz.domain.model.Difficulty
import com.synergeticsciences.mathquiz.domain.model.DivisionMode
import com.synergeticsciences.mathquiz.domain.model.Operation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val userSettings by viewModel.userSettings.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            userSettings?.let { settings ->
                // Difficulty Section
                SettingSection(title = "Difficulty") {
                    Difficulty.entries.forEach { difficulty ->
                        FilterChip(
                            selected = settings.difficulty == difficulty,
                            onClick = { viewModel.updateDifficulty(difficulty) },
                            label = { Text(difficulty.displayName) },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
                
                Divider()
                
                // Time Per Question
                SettingSection(title = "Time per Question") {
                    var sliderValue by remember(settings.timePerQuestionSeconds) {
                        mutableFloatStateOf(settings.timePerQuestionSeconds.toFloat())
                    }
                    
                    Column {
                        Text(
                            text = "${sliderValue.toInt()} seconds",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Slider(
                            value = sliderValue,
                            onValueChange = { sliderValue = it },
                            onValueChangeFinished = {
                                viewModel.updateTimePerQuestion(sliderValue.toInt())
                            },
                            valueRange = 5f..30f,
                            steps = 24
                        )
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("5s", style = MaterialTheme.typography.bodySmall)
                            Text("30s", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                
                Divider()
                
                // Operations Section
                SettingSection(title = "Enabled Operations") {
                    Operation.entries.forEach { operation ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = operation.symbol,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = operation.displayName,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            Switch(
                                checked = settings.enabledOperations.contains(operation),
                                onCheckedChange = { viewModel.toggleOperation(operation) }
                            )
                        }
                    }
                }
                
                Divider()
                
                // Division Mode
                SettingSection(title = "Division Mode") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DivisionMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.divisionMode == mode,
                                onClick = { viewModel.updateDivisionMode(mode) },
                                label = {
                                    Text(
                                        when (mode) {
                                            DivisionMode.INTEGER_ONLY -> "Integer Only"
                                            DivisionMode.ALLOW_DECIMALS -> "Allow Decimals"
                                        }
                                    )
                                },
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }
                        Text(
                            text = if (settings.divisionMode == DivisionMode.INTEGER_ONLY) {
                                "Division questions will have exact whole number answers"
                            } else {
                                "Division questions may have decimal answers (rounded to 2 places)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Divider()
                
                // Theme Section
                SettingSection(title = "Theme") {
                    AppTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = settings.theme == theme,
                            onClick = { viewModel.updateTheme(theme) },
                            label = { Text(theme.displayName) },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
                
                Divider()
                
                // Sound & Vibration
                SettingSection(title = "Feedback") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Sound Effects", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = { viewModel.toggleSound() }
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vibration", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.vibrationEnabled,
                            onCheckedChange = { viewModel.toggleVibration() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

