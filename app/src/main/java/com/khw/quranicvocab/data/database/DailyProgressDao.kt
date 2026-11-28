package com.khw.quranicvocab.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.khw.quranicvocab.data.model.DailyProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyProgressDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(progress: DailyProgress)

    @Query(
        "UPDATE daily_progress SET learnedCount = learnedCount + :learnedDelta, " +
            "practiceCount = practiceCount + :practiceDelta, reviewCount = reviewCount + :reviewDelta " +
            "WHERE dateEpochDay = :dateEpochDay"
    )
    suspend fun add(
        dateEpochDay: Long,
        learnedDelta: Int,
        practiceDelta: Int,
        reviewDelta: Int
    )

    @Query("SELECT * FROM daily_progress WHERE dateEpochDay = :dateEpochDay")
    fun observe(dateEpochDay: Long): Flow<DailyProgress?>

    @Query("SELECT * FROM daily_progress WHERE dateEpochDay <= :through ORDER BY dateEpochDay DESC")
    suspend fun recent(through: Long): List<DailyProgress>
}
