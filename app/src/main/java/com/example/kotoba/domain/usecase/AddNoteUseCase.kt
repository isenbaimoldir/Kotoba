package com.example.kotoba.domain.usecase

import com.example.kotoba.domain.repository.NotesRepository

/**
 * Use case to add a new study note (AR-4).
 */
class AddNoteUseCase(
    private val notesRepository: NotesRepository,
) {
    suspend operator fun invoke(title: String) {
        notesRepository.add(title)
    }
}
