package com.khw.quranicvocab.ui.screens.home.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khw.quranicvocab.data.repo.SettingsRepository
import com.khw.quranicvocab.data.repo.VocabRepo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

data class HomeUiState(
    val learnedCount: Int = 0,
    val totalCount: Int = 0,
    val todayLearned: Int = 0,
    val todayPractice: Int = 0,
    val learnTarget: Int = 10,
    val practiceTarget: Int = 10,
    val streak: Int = 0
)

class HomeViewModel(
    private val repo: VocabRepo,
    private val settings: SettingsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            val total = repo.getTotalCount()
            val recent = repo.recentProgress(now)
            val streak = calculateStreak(recent, now)
            combine(
                repo.observeLearnedCount(),
                repo.observeDailyProgress(now),
                settings.settings
            ) { learned, progress, targets ->
                HomeUiState(
                    learnedCount = learned,
                    totalCount = total,
                    todayLearned = progress?.learnedCount ?: 0,
                    todayPractice = (progress?.practiceCount ?: 0) + (progress?.reviewCount ?: 0),
                    learnTarget = targets.learnTarget,
                    practiceTarget = targets.practiceTarget,
                    streak = streak
                )
            }.collect { _state.value = it }
        }
    }

    private fun calculateStreak(
        progress: List<com.khw.quranicvocab.data.model.DailyProgress>,
        now: Long
    ): Int {
        val activeDays = progress
            .filter {
                it.learnedCount > 0 || it.practiceCount > 0 || it.reviewCount > 0
            }
            .map { it.dateEpochDay }
            .toSet()
        val today = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
        var cursor = today
        if (cursor !in activeDays) cursor -= 1
        var streak = 0
        while (cursor in activeDays) {
            streak++
            cursor--
        }
        return streak
    }
}