package com.example.kotoba.domain.repository

import com.example.kotoba.domain.model.Word
import kotlinx.coroutines.flow.Flow

/**
 * Domain Repository interface defining business data operations.
 * Free of Retrofit and Android framework references.
 */
interface WordRepository {
    suspend fun getItems(): List<Word>
    fun observeItems(): Flow<List<Word>>
    suspend fun toggleLearned(wordId: String, isLearned: Boolean)
}
