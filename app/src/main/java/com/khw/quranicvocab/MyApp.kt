package com.khw.quranicvocab

import android.app.Application
import com.khw.quranicvocab.core.di.appModule
import com.khw.quranicvocab.core.di.repositoryModule
import com.khw.quranicvocab.core.di.viewModelModule
import com.khw.quranicvocab.data.model.Vocab
import com.khw.quranicvocab.data.repo.VocabRepo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.component.KoinComponent
import org.koin.core.context.startKoin
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import android.util.Log

class MyApp : Application(), KoinComponent {

    private val repo: VocabRepo by inject()

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MyApp)
            modules(appModule, repositoryModule, viewModelModule)
        }

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            val seeded = mutableListOf<Vocab>()
            resources.openRawResource(R.raw.vocabs).use { input ->
                BufferedReader(InputStreamReader(input, StandardCharsets.UTF_8)).useLines { lines ->
                    lines.forEach { line ->
                        val parts = line.split("#")
                        if (parts.size == 3) {
                            val id = parts[0].toIntOrNull()
                            if (id != null && parts[1].isNotBlank() && parts[2].isNotBlank()) {
                                seeded += Vocab(id = id, word = parts[1], meanings = parts[2])
                            } else {
                                Log.w(TAG, "Skipping malformed vocabulary line")
                            }
                        }
                    }
                }
            }
            try {
                repo.seedAll(seeded)
                vocabs.clear()
                seeded.forEach { vocabs[it.word] = it.meanings }
            } catch (error: Throwable) {
                Log.e(TAG, "Could not initialize bundled vocabulary", error)
            }
        }
    }

    companion object {
        private const val TAG = "QuranicVocab"

        var vocabs = mutableMapOf<String, String>()
    }
}
