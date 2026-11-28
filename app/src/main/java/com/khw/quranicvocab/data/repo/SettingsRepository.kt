package com.khw.quranicvocab.data.repo

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LearningSettings(
    val learnTarget: Int = 10,
    val practiceTarget: Int = 10
)

class SettingsRepository(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "quranic_vocab_settings",
        Context.MODE_PRIVATE
    )

    private val initial = LearningSettings(
        learnTarget = preferences.getInt(KEY_LEARN_TARGET, 10).coerceAtLeast(1),
        practiceTarget = preferences.getInt(KEY_PRACTICE_TARGET, 10).coerceAtLeast(1)
    )

    private val _settings = MutableStateFlow(initial)
    val settings: StateFlow<LearningSettings> = _settings.asStateFlow()

    fun update(learnTarget: Int, practiceTarget: Int) {
        val safeLearnTarget = learnTarget.coerceIn(1, 100)
        val safePracticeTarget = practiceTarget.coerceIn(1, 100)
        preferences.edit()
            .putInt(KEY_LEARN_TARGET, safeLearnTarget)
            .putInt(KEY_PRACTICE_TARGET, safePracticeTarget)
            .apply()
        _settings.value = LearningSettings(safeLearnTarget, safePracticeTarget)
    }

    private companion object {
        const val KEY_LEARN_TARGET = "learn_target"
        const val KEY_PRACTICE_TARGET = "practice_target"
    }
}
