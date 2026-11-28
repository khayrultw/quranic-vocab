package com.khw.quranicvocab.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE Vocab ADD COLUMN dueAtEpochMillis INTEGER")
        db.execSQL("ALTER TABLE Vocab ADD COLUMN repetitions INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE Vocab ADD COLUMN lastReviewedAtEpochMillis INTEGER")
        db.execSQL("ALTER TABLE Vocab ADD COLUMN learnedAtEpochMillis INTEGER")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS daily_progress (" +
                "dateEpochDay INTEGER NOT NULL PRIMARY KEY, " +
                "learnedCount INTEGER NOT NULL DEFAULT 0, " +
                "practiceCount INTEGER NOT NULL DEFAULT 0, " +
                "reviewCount INTEGER NOT NULL DEFAULT 0)"
        )
    }
}
