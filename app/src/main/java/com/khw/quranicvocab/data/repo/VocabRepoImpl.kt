package com.khw.quranicvocab.data.repo

import com.khw.quranicvocab.data.database.VocabDao
import com.khw.quranicvocab.data.database.DailyProgressDao
import com.khw.quranicvocab.data.model.DailyProgress
import com.khw.quranicvocab.data.model.Vocab
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow

class VocabRepoImpl(
    private val dao: VocabDao,
    private val dailyProgressDao: DailyProgressDao
): VocabRepo {
    override fun getAll(): Flow<List<Vocab>> {
        return dao.getAll()
    }

    override suspend fun seedAll(vocab: List<Vocab>) {
        dao.seedAll(vocab)
    }

    override suspend fun seed(vocab: Vocab) {
        dao.insertIfMissing(vocab)
        dao.updateSeedContent(vocab.id, vocab.word, vocab.meanings, vocab.priority.name)
    }

    override suspend fun findVocabById(id: Int): Vocab? {
        return dao.findById(id)
    }

    override suspend fun delete(id: Int) {
        dao.delete(id)
    }

    override suspend fun updateStatus(id: Int, status: Boolean) {
        dao.updateStatus(id, status)
    }

    override suspend fun getNewVocabs(limit: Int): List<Vocab> = dao.getNewVocabs(limit)

    override suspend fun getDueVocabs(now: Long, limit: Int): List<Vocab> =
        dao.getDueVocabs(now, limit)

    override suspend fun getPracticeVocabs(limit: Int): List<Vocab> =
        dao.getPracticeVocabs(limit)

    override suspend fun recordReview(
        id: Int,
        correct: Boolean,
        dueAtEpochMillis: Long?,
        repetitions: Int,
        nowEpochMillis: Long,
        wasLearned: Boolean
    ) {
        dao.recordReview(
            id = id,
            status = correct || wasLearned,
            dueAt = dueAtEpochMillis,
            repetitions = repetitions,
            reviewedAt = nowEpochMillis,
            learnedAt = nowEpochMillis
        )
    }

    override suspend fun getLearnedCount(): Int {
        return dao.getLearnedCount()
    }

    override fun observeLearnedCount(): Flow<Int> = dao.observeLearnedCount()

    override suspend fun getTotalCount(): Int = dao.getTotalCount()

    override suspend fun recordActivity(
        nowEpochMillis: Long,
        learnedDelta: Int,
        practiceDelta: Int,
        reviewDelta: Int
    ) {
        val day = epochDay(nowEpochMillis)
        dailyProgressDao.insertIfMissing(DailyProgress(dateEpochDay = day))
        dailyProgressDao.add(day, learnedDelta, practiceDelta, reviewDelta)
    }

    override fun observeDailyProgress(nowEpochMillis: Long): Flow<DailyProgress?> =
        dailyProgressDao.observe(epochDay(nowEpochMillis))

    override suspend fun recentProgress(nowEpochMillis: Long): List<DailyProgress> =
        dailyProgressDao.recent(epochDay(nowEpochMillis))

    override suspend fun clear() {
        dao.clear()
    }

    private fun epochDay(nowEpochMillis: Long): Long =
        Instant.ofEpochMilli(nowEpochMillis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
}