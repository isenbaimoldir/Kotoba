package com.example.kotoba.di

import com.example.kotoba.data.repository.AuthRepositoryImpl
import com.example.kotoba.data.repository.DecksRepositoryImpl
import com.example.kotoba.data.repository.WordRepositoryImpl
import com.example.kotoba.domain.repository.AuthRepository
import com.example.kotoba.domain.repository.DecksRepository
import com.example.kotoba.domain.repository.WordRepository
import com.example.kotoba.domain.usecase.GetVocabularyUseCase
import com.example.kotoba.ui.viewmodel.AuthViewModel
import com.example.kotoba.ui.viewmodel.DecksViewModel
import com.example.kotoba.ui.viewmodel.VocabularyViewModel
import com.example.kotoba.ui.viewmodel.WordDetailViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<WordRepository> { WordRepositoryImpl(get(), androidContext(), get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<DecksRepository> { DecksRepositoryImpl(get(), get()) }

    factory { GetVocabularyUseCase(get()) }

    viewModel { VocabularyViewModel(get(), get()) }
    viewModel { AuthViewModel(get()) }
    viewModel { DecksViewModel(get()) }
    viewModel { (wordId: String) -> WordDetailViewModel(wordId, get()) }
}