package com.example.kotoba.di

import com.example.kotoba.data.local.KotobaDatabase
import com.example.kotoba.data.local.SettingsDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single { KotobaDatabase.getInstance(androidContext()) }
    single { get<KotobaDatabase>().wordDao() }
    single { SettingsDataStore(androidContext()) }
}
