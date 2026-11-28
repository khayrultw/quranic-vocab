package com.khw.quranicvocab.data.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.khw.quranicvocab.data.model.Vocab
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VocabDatabaseTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun seedingDoesNotReplaceExistingProgress() = runBlocking {
        val dao = database.vocabDao()
        val original = Vocab(
            id = 1,
            word = "Old",
            meanings = "Old meaning",
            status = true,
            repetitions = 4,
            dueAtEpochMillis = 1234L
        )
        dao.insertIfMissing(original)
        dao.seedAll(
            listOf(
                Vocab(
                    id = 1,
                    word = "Updated",
                    meanings = "Updated meaning"
                )
            )
        )

        val saved = dao.findById(1)
        assertEquals("Updated", saved?.word)
        assertEquals("Updated meaning", saved?.meanings)
        assertEquals(true, saved?.status)
        assertEquals(4, saved?.repetitions)
        assertEquals(1234L, saved?.dueAtEpochMillis)
    }
}
