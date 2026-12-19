package com.example.kotoba.di

import com.example.kotoba.data.repository.AuthRepositoryImpl
import com.example.kotoba.data.repository.NotesRepositoryImpl
import com.example.kotoba.data.repository.WordRepositoryImpl
import com.example.kotoba.domain.repository.AuthRepository
import com.example.kotoba.domain.repository.NotesRepository
import com.example.kotoba.domain.repository.WordRepository
import com.example.kotoba.domain.usecase.AddNoteUseCase
import com.example.kotoba.domain.usecase.GetVocabularyUseCase
import com.example.kotoba.ui.viewmodel.AuthViewModel
import com.example.kotoba.ui.viewmodel.NotesViewModel
import com.example.kotoba.ui.viewmodel.VocabularyViewModel
import com.example.kotoba.ui.viewmodel.WordDetailViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<WordRepository> { WordRepositoryImpl(get(), androidContext(), get(), get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<NotesRepository> { NotesRepositoryImpl(get(), get()) }

    factory { GetVocabularyUseCase(get()) }
    factory { AddNoteUseCase(get()) }

    viewModel { VocabularyViewModel(get()) }
    viewModel { AuthViewModel(get()) }
    viewModel { NotesViewModel(get(), get()) }
    viewModel { (wordId: String) -> WordDetailViewModel(wordId, get()) }
}
