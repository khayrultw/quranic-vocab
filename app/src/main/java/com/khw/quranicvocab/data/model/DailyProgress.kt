package com.khw.quranicvocab.data.model

import androidx.room.Entity

@Entity(tableName = "daily_progress", primaryKeys = ["dateEpochDay"])
data class DailyProgress(
    val dateEpochDay: Long,
    val learnedCount: Int = 0,
    val practiceCount: Int = 0,
    val reviewCount: Int = 0
)
