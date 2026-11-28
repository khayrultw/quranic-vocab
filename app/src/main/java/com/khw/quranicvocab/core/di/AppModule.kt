package com.khw.quranicvocab.core.di

import androidx.room.Room
import com.khw.quranicvocab.data.database.AppDatabase
import com.khw.quranicvocab.data.database.MIGRATION_2_3
import com.khw.quranicvocab.data.repo.SettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            AppDatabase.name
        ).addMigrations(MIGRATION_2_3).build()
    }
    single { get<AppDatabase>().vocabDao() }
    single { get<AppDatabase>().dailyProgressDao() }
    single { SettingsRepository(androidContext()) }
}
