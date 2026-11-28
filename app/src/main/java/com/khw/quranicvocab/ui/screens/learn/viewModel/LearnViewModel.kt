package com.khw.quranicvocab.ui.screens.learn.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khw.quranicvocab.data.model.Vocab
import com.khw.quranicvocab.data.repo.SettingsRepository
import com.khw.quranicvocab.data.repo.VocabRepo
import com.khw.quranicvocab.domain.SpacedReviewScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LearnUiState(
    val vocabs: List<Vocab> = emptyList(),
    val index: Int = 0,
    val revealed: Boolean = false,
    val learnedCount: Int = 0,
    val totalTarget: Int = 10,
    val loading: Boolean = true,
    val complete: Boolean = false
) {
    val current: Vocab?
        get() = vocabs.getOrNull(index)
}

class LearnViewModel(
    private val repo: VocabRepo,
    private val settings: SettingsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(LearnUiState())
    val state: StateFlow<LearnUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settings.settings.collect { learningSettings ->
                _state.update {
                    it.copy(totalTarget = learningSettings.learnTarget)
                }
            }
        }
        start()
    }

    fun start() {
        viewModelScope.launch {
            val target = settings.settings.value.learnTarget
            val learned = repo.getLearnedCount()
            val vocabs = repo.getNewVocabs(target)
            _state.value = LearnUiState(
                vocabs = vocabs,
                learnedCount = learned,
                totalTarget = target,
                loading = false,
                complete = vocabs.isEmpty()
            )
        }
    }

    fun reveal() {
        _state.update { it.copy(revealed = true) }
    }

    fun repeatCard() {
        _state.update { it.copy(revealed = false) }
    }

    fun markDone() {
        val current = _state.value.current ?: return
        val now = System.currentTimeMillis()
        val schedule = SpacedReviewScheduler.successful(0, now)
        viewModelScope.launch {
            repo.recordReview(
                id = current.id,
                correct = true,
                dueAtEpochMillis = schedule.dueAtEpochMillis,
                repetitions = schedule.repetitions,
                nowEpochMillis = now,
                wasLearned = false
            )
            repo.recordActivity(now, learnedDelta = 1)
            _state.update { state ->
                val nextIndex = state.index + 1
                val complete = nextIndex >= state.vocabs.size
                state.copy(
                    index = nextIndex,
                    revealed = false,
                    learnedCount = state.learnedCount + 1,
                    complete = complete
                )
            }
        }
    }
}
