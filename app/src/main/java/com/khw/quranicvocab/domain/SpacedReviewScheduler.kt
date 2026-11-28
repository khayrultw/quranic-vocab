package com.khw.quranicvocab.domain

object SpacedReviewScheduler {
    private val successfulIntervalsDays = listOf(1, 3, 7, 14, 30)

    fun successful(
        previousRepetitions: Int,
        nowEpochMillis: Long
    ): ReviewSchedule {
        val repetition = (previousRepetitions + 1).coerceAtLeast(1)
        val intervalIndex = (repetition - 1).coerceIn(0, successfulIntervalsDays.lastIndex)
        val dueAt = nowEpochMillis + successfulIntervalsDays[intervalIndex] * MILLIS_PER_DAY
        return ReviewSchedule(repetition, dueAt)
    }

    fun failed(nowEpochMillis: Long): ReviewSchedule =
        ReviewSchedule(repetitions = 0, dueAtEpochMillis = null)

    data class ReviewSchedule(
        val repetitions: Int,
        val dueAtEpochMillis: Long?
    )

    private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
}
