package com.khw.quranicvocab.ui.screens.profile.viewModel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.khw.quranicvocab.data.repo.SettingsRepository
import kotlinx.coroutines.flow.update

data class ProfileUiState(
    val learnTarget: Int = 10,
    val practiceTarget: Int = 10,
    val isEditing: Boolean = false
)

class ProfileViewModel(
    private val settings: SettingsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(
        ProfileUiState(
            learnTarget = settings.settings.value.learnTarget,
            practiceTarget = settings.settings.value.practiceTarget
        )
    )
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    fun setEditing(editing: Boolean) {
        _state.update { it.copy(isEditing = editing) }
    }

    fun updateLearnTarget(value: Int) {
        if (value in 1..100) {
            _state.update { it.copy(learnTarget = value) }
        }
    }

    fun updatePracticeTarget(value: Int) {
        if (value in 1..100) {
            _state.update { it.copy(practiceTarget = value) }
        }
    }

    fun save() {
        settings.update(_state.value.learnTarget, _state.value.practiceTarget)
        _state.update { it.copy(isEditing = false) }
    }
}