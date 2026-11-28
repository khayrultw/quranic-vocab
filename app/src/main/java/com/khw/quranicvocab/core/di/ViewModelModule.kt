package com.khw.quranicvocab.core.di

import com.khw.quranicvocab.ui.screens.home.viewModel.HomeViewModel
import com.khw.quranicvocab.ui.screens.practice.viewModel.PracticeViewModel
import com.khw.quranicvocab.ui.screens.profile.viewModel.ProfileViewModel
import com.khw.quranicvocab.ui.screens.vocabs.viewModel.VocabsViewModel
import com.khw.quranicvocab.ui.screens.learn.viewModel.LearnViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { HomeViewModel(get(), get()) }
    viewModel { VocabsViewModel(get()) }
    viewModel { PracticeViewModel(get()) }
    viewModel { ProfileViewModel(get()) }
    viewModel { LearnViewModel(get(), get()) }
}
