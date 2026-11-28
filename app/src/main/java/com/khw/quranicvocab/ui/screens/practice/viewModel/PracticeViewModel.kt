package com.khw.quranicvocab.ui.screens.practice.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khw.quranicvocab.data.model.Vocab
import com.khw.quranicvocab.data.repo.VocabRepo
import com.khw.quranicvocab.domain.SpacedReviewScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.random.Random

data class PracticeUiState(
    val vocabs: List<Vocab> = emptyList(),
    val options: List<String> = emptyList(),
    val index: Int = 0,
    val selectedAnswer: String? = null,
    val checked: Boolean = false,
    val correct: Boolean = false,
    val complete: Boolean = false,
    val unavailable: Boolean = false,
    val loading: Boolean = true,
    val reviewMode: Boolean = false
) {
    val current: Vocab?
        get() = vocabs.getOrNull(index)
}

class PracticeViewModel(
    private val repo: VocabRepo
) : ViewModel() {
    private val _state = MutableStateFlow(PracticeUiState())
    val state: StateFlow<PracticeUiState> = _state.asStateFlow()
    private var initializedMode: Boolean? = null

    fun initialize(reviewMode: Boolean) {
        if (initializedMode == reviewMode) return
        initializedMode = reviewMode
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val all = repo.getAll().first()
            val session = if (reviewMode) {
                repo.getDueVocabs(now, 10)
            } else {
                repo.getPracticeVocabs(10)
            }
            val distinctMeanings = all.map { it.meanings.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
            if (session.isEmpty()) {
                _state.value = PracticeUiState(
                    loading = false,
                    complete = true,
                    reviewMode = reviewMode
                )
            } else if (distinctMeanings.size < 2) {
                _state.value = PracticeUiState(
                    loading = false,
                    unavailable = true,
                    reviewMode = reviewMode
                )
            } else {
                val first = session.first()
                _state.value = PracticeUiState(
                    vocabs = session,
                    options = buildOptions(first, distinctMeanings),
                    loading = false,
                    reviewMode = reviewMode
                )
            }
        }
    }

    fun select(answer: String) {
        if (_state.value.checked) return
        _state.update { it.copy(selectedAnswer = answer) }
    }

    fun check() {
        val state = _state.value
        val current = state.current ?: return
        val selected = state.selectedAnswer ?: return
        if (state.checked) return
        val correct = selected == current.meanings
        val now = System.currentTimeMillis()
        val schedule = if (correct) {
            SpacedReviewScheduler.successful(current.repetitions, now)
        } else {
            SpacedReviewScheduler.failed(now)
        }
        viewModelScope.launch {
            repo.recordReview(
                id = current.id,
                correct = correct,
                dueAtEpochMillis = schedule.dueAtEpochMillis,
                repetitions = schedule.repetitions,
                nowEpochMillis = now,
                wasLearned = current.status
            )
            repo.recordActivity(
                nowEpochMillis = now,
                practiceDelta = 1,
                reviewDelta = if (state.reviewMode) 1 else 0
            )
        }
        _state.update { it.copy(checked = true, correct = correct) }
    }

    fun next() {
        val state = _state.value
        if (!state.checked || !state.correct) return
        val nextIndex = state.index + 1
        val nextVocab = state.vocabs.getOrNull(nextIndex)
        if (nextVocab == null) {
            _state.update {
                it.copy(complete = true, checked = false, selectedAnswer = null)
            }
            return
        }
        viewModelScope.launch {
            val meanings = repo.getAll().first()
                .map { it.meanings.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
            _state.update {
                it.copy(
                    index = nextIndex,
                    options = buildOptions(nextVocab, meanings),
                    selectedAnswer = null,
                    checked = false,
                    correct = false
                )
            }
        }
    }

    fun retry() {
        _state.update {
            it.copy(selectedAnswer = null, checked = false, correct = false)
        }
    }

    private fun buildOptions(
        vocab: Vocab,
        allMeanings: List<String>
    ): List<String> {
        val distractors = allMeanings
            .filter { it != vocab.meanings }
            .shuffled(Random(vocab.id.toLong() + allMeanings.size))
            .take(3)
        return (distractors + vocab.meanings).shuffled(Random(vocab.id.toLong()))
    }
}