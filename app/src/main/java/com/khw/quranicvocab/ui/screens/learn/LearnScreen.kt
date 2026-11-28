package com.khw.quranicvocab.ui.screens.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.khw.quranicvocab.ui.composables.ProgressCircleQ
import com.khw.quranicvocab.ui.composables.VocabularyFlashcard
import com.khw.quranicvocab.ui.screens.learn.viewModel.LearnUiState
import com.khw.quranicvocab.ui.screens.learn.viewModel.LearnViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    navController: NavController,
    viewModel: LearnViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val canLearn = !state.loading && !state.complete && state.current != null
    var showLeaveConfirmation by rememberSaveable { mutableStateOf(false) }
    fun requestLeave() {
        if (canLearn) {
            showLeaveConfirmation = true
        } else {
            navController.popBackStack()
        }
    }

    BackHandler(enabled = canLearn) {
        showLeaveConfirmation = true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text("Learn") },
                navigationIcon = {
                    IconButton(onClick = ::requestLeave) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (canLearn) {
                LearnActions(
                    onDone = viewModel::markDone,
                    onRepeat = viewModel::repeatCard
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.loading -> LoadingState("Preparing your words")
                state.complete || state.current == null -> CompletedState(
                    learnedCount = state.learnedCount,
                    onBack = navController::popBackStack
                )
                else -> LearnContent(state, viewModel)
            }
        }
    }

    if (showLeaveConfirmation) {
        LeaveLearnSessionDialog(
            onStay = { showLeaveConfirmation = false },
            onLeave = {
                showLeaveConfirmation = false
                navController.popBackStack()
            }
        )
    }
}

@Composable
private fun LeaveLearnSessionDialog(
    onStay: () -> Unit,
    onLeave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onStay,
        title = { Text("Leave learning session?") },
        text = { Text("Your completed words are saved, but the current session will end.") },
        confirmButton = {
            TextButton(onClick = onLeave) {
                Text(
                    text = "Leave",
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onStay) {
                Text("Keep learning")
            }
        }
    )
}

@Composable
private fun LearnContent(
    state: LearnUiState,
    viewModel: LearnViewModel
) {
    val current = state.current ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProgressCircleQ(
            current = state.index,
            total = state.vocabs.size
        )
        Text(
            "Word ${state.index + 1} of ${state.vocabs.size}",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = if (state.revealed) {
                "How well did you remember it?"
            } else {
                "Recall it before you flip"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
            modifier = Modifier.padding(top = 2.dp)
        )

        AnimatedContent(
            targetState = current,
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()).togetherWith(
                    slideOutHorizontally { -it } + fadeOut()
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 20.dp),
            label = "learn_card_transition"
        ) { vocab ->
            VocabularyFlashcard(
                vocab = vocab,
                isFlipped = state.revealed,
                onFlip = {
                    if (state.revealed) {
                        viewModel.repeatCard()
                    } else {
                        viewModel.reveal()
                    }
                },
                modifier = Modifier.widthIn(max = 620.dp)
            )
        }
    }
}

@Composable
private fun LearnActions(
    onDone: () -> Unit,
    onRepeat: () -> Unit
) {
    Surface(tonalElevation = 3.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onRepeat,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Repeat")
                }
                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("I knew it")
                }
            }
        }
    }
}

@Composable
private fun LoadingState(message: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
        Text(message, Modifier.padding(top = 16.dp))
    }
}

@Composable
private fun CompletedState(
    learnedCount: Int,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Goal complete",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
        Text(
            "$learnedCount words learned",
            Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge
        )
        Button(
            onClick = onBack,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Back to Home")
        }
    }
}
