package com.khw.quranicvocab.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.khw.quranicvocab.data.model.Vocab
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {
    @Transaction
    suspend fun seedAll(vocabs: List<Vocab>) {
        vocabs.forEach { vocab ->
            insertIfMissing(vocab)
            updateSeedContent(vocab.id, vocab.word, vocab.meanings, vocab.priority.name)
        }
    }

    @Query("SELECT * FROM Vocab")
    fun getAll(): Flow<List<Vocab>>

    @Query("SELECT * FROM Vocab WHERE status = 0 ORDER BY id ASC LIMIT :limit")
    suspend fun getNewVocabs(limit: Int): List<Vocab>

    @Query(
        "SELECT * FROM Vocab WHERE status = 1 AND (dueAtEpochMillis IS NULL OR dueAtEpochMillis <= :now) " +
            "ORDER BY dueAtEpochMillis ASC, id ASC LIMIT :limit"
    )
    suspend fun getDueVocabs(now: Long, limit: Int): List<Vocab>

    @Query("SELECT * FROM Vocab ORDER BY id ASC LIMIT :limit")
    suspend fun getPracticeVocabs(limit: Int): List<Vocab>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(vocab: Vocab)

    @Query("UPDATE Vocab SET word = :word, meanings = :meanings, priority = :priority WHERE id = :id")
    suspend fun updateSeedContent(id: Int, word: String, meanings: String, priority: String)

    @Query("SELECT * FROM Vocab WHERE id = :id")
    suspend fun findById(id: Int): Vocab?

    @Query("DELETE FROM Vocab WHERE id = :id")
    suspend fun delete(id: Int)

    @Query("UPDATE Vocab SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Int, status: Boolean)

    @Query(
        "UPDATE Vocab SET status = :status, dueAtEpochMillis = :dueAt, repetitions = :repetitions, " +
            "lastReviewedAtEpochMillis = :reviewedAt, learnedAtEpochMillis = CASE WHEN learnedAtEpochMillis IS NULL THEN :learnedAt ELSE learnedAtEpochMillis END " +
            "WHERE id = :id"
    )
    suspend fun recordReview(
        id: Int,
        status: Boolean,
        dueAt: Long?,
        repetitions: Int,
        reviewedAt: Long,
        learnedAt: Long
    )

    @Query("SELECT COUNT(id) FROM Vocab WHERE status = 1")
    suspend fun getLearnedCount(): Int

    @Query("SELECT COUNT(id) FROM Vocab WHERE status = 1")
    fun observeLearnedCount(): Flow<Int>

    @Query("SELECT COUNT(id) FROM Vocab")
    suspend fun getTotalCount(): Int

    @Query("DELETE FROM Vocab")
    suspend fun clear()
}