package com.khw.quranicvocab.core.di

import com.khw.quranicvocab.data.repo.VocabRepo
import com.khw.quranicvocab.data.repo.VocabRepoImpl
import org.koin.dsl.module

val repositoryModule = module {
    single<VocabRepo> { VocabRepoImpl(get(), get()) }
}
