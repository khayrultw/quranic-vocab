package com.khw.quranicvocab.data.repo

import com.khw.quranicvocab.data.model.Vocab
import com.khw.quranicvocab.data.model.DailyProgress
import kotlinx.coroutines.flow.Flow

interface VocabRepo {
    fun getAll(): Flow<List<Vocab>>
    suspend fun seedAll(vocab: List<Vocab>)
    suspend fun seed(vocab: Vocab)
    suspend fun findVocabById(id: Int): Vocab?
    suspend fun delete(id: Int)
    suspend fun updateStatus(id: Int, status: Boolean)
    suspend fun getNewVocabs(limit: Int): List<Vocab>
    suspend fun getDueVocabs(now: Long, limit: Int): List<Vocab>
    suspend fun getPracticeVocabs(limit: Int): List<Vocab>
    suspend fun recordReview(
        id: Int,
        correct: Boolean,
        dueAtEpochMillis: Long?,
        repetitions: Int,
        nowEpochMillis: Long,
        wasLearned: Boolean
    )
    suspend fun getLearnedCount(): Int
    fun observeLearnedCount(): Flow<Int>
    suspend fun getTotalCount(): Int
    suspend fun recordActivity(
        nowEpochMillis: Long,
        learnedDelta: Int = 0,
        practiceDelta: Int = 0,
        reviewDelta: Int = 0
    )
    fun observeDailyProgress(nowEpochMillis: Long): Flow<DailyProgress?>
    suspend fun recentProgress(nowEpochMillis: Long): List<DailyProgress>
    suspend fun clear()
}