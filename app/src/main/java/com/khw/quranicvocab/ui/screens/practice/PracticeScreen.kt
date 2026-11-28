package com.khw.quranicvocab.ui.screens.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.khw.quranicvocab.ui.composables.VocabularyFlashcard
import com.khw.quranicvocab.ui.screens.practice.viewModel.PracticeUiState
import com.khw.quranicvocab.ui.screens.practice.viewModel.PracticeViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    navController: NavController,
    reviewMode: Boolean = false,
    viewModel: PracticeViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(reviewMode) {
        viewModel.initialize(reviewMode)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(if (reviewMode) "Review" else "Practice") },
                navigationIcon = {
                    IconButton(onClick = navController::popBackStack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (!state.loading && !state.complete && !state.unavailable && state.current != null) {
                PracticeAction(
                    checked = state.checked,
                    correct = state.correct,
                    canCheck = state.selectedAnswer != null,
                    onCheck = viewModel::check,
                    onNext = viewModel::next,
                    onRetry = viewModel::retry
                )
            }
        }
    ) { innerPadding ->
        when {
            state.loading -> CenteredState(innerPadding, "Preparing practice")
            state.complete -> MessageState(
                innerPadding = innerPadding,
                message = if (reviewMode) "No more reviews due" else "Practice complete",
                buttonText = "Back to Home",
                onBack = navController::popBackStack
            )
            state.unavailable -> MessageState(
                innerPadding = innerPadding,
                message = "Practice needs at least two different meanings",
                buttonText = "Back",
                onBack = navController::popBackStack
            )
            else -> PracticeContent(
                innerPadding = innerPadding,
                reviewMode = reviewMode,
                state = state,
                onSelect = viewModel::select
            )
        }
    }
}

@Composable
private fun PracticeContent(
    innerPadding: PaddingValues,
    reviewMode: Boolean,
    state: PracticeUiState,
    onSelect: (String) -> Unit
) {
    val current = state.current ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (reviewMode) {
                "Review ${state.index + 1} of ${state.vocabs.size}"
            } else {
                "Practice ${state.index + 1} of ${state.vocabs.size}"
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        VocabularyFlashcard(
            vocab = current,
            isFlipped = state.checked,
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .height(260.dp)
        )
        Spacer(Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .selectableGroup()
        ) {
            state.options.forEach { answer ->
                val selected = answer == state.selectedAnswer
                val answerIsCorrect = state.checked && answer == current.meanings
                val answerIsIncorrect = state.checked && selected && !state.correct
                val borderColor = when {
                    answerIsCorrect -> MaterialTheme.colorScheme.primary
                    answerIsIncorrect -> MaterialTheme.colorScheme.error
                    selected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outlineVariant
                }

                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, borderColor),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = when {
                            answerIsCorrect ->
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            answerIsIncorrect ->
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surface
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selected,
                                enabled = !state.checked,
                                onClick = { onSelect(answer) },
                                role = Role.RadioButton
                            )
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = null,
                            enabled = !state.checked
                        )
                        Text(
                            text = answer,
                            modifier = Modifier.padding(start = 10.dp),
                            fontWeight = if (answerIsCorrect) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            }
                        )
                    }
                }
            }
        }

        if (state.checked) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (state.correct) "Correct" else "Not quite — try again",
                color = if (state.correct) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PracticeAction(
    checked: Boolean,
    correct: Boolean,
    canCheck: Boolean,
    onCheck: () -> Unit,
    onNext: () -> Unit,
    onRetry: () -> Unit
) {
    Surface(tonalElevation = 3.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                !checked -> Button(
                    onClick = onCheck,
                    enabled = canCheck,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Check")
                }
                correct -> Button(
                    onClick = onNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Next")
                }
                else -> OutlinedButton(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Try again")
                }
            }
        }
    }
}

@Composable
private fun CenteredState(
    innerPadding: PaddingValues,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        CircularProgressIndicator()
        Text(message, Modifier.padding(top = 16.dp))
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun MessageState(
    innerPadding: PaddingValues,
    message: String,
    buttonText: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Text(
            message,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        Button(
            onClick = onBack,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text(buttonText)
        }
        Spacer(Modifier.weight(1f))
    }
}
