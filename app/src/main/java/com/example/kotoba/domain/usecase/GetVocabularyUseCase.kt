package com.example.kotoba.domain.usecase

import com.example.kotoba.domain.model.Word
import com.example.kotoba.domain.repository.WordRepository

/**
 * Use case to retrieve vocabulary items (AR-4).
 */
class GetVocabularyUseCase(
    private val wordRepository: WordRepository,
) {
    suspend operator fun invoke(): List<Word> {
        return wordRepository.getItems()
    }
}
