package com.example.kotoba

import com.example.kotoba.di.appModule
import com.example.kotoba.di.networkModule
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.KoinTest
import org.koin.test.verify.verify

/**
 * Bonus (+0.25): Koin Graph Verification Test.
 * Verifies that all dependency definitions in [appModule] and [networkModule]
 * are valid and completely resolvable before running the application.
 */
class CheckModulesTest : KoinTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun checkAllKoinModules() {
        appModule.verify()
        networkModule.verify()
    }
}
