package com.khw.quranicvocab.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.khw.quranicvocab.data.model.DailyProgress
import com.khw.quranicvocab.data.model.Vocab

@Database(
    entities = [Vocab::class, DailyProgress::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vocabDao(): VocabDao
    abstract fun dailyProgressDao(): DailyProgressDao

    companion object {
        const val name = "Quranic_Vocab_Database"
    }
}