package com.example.kotoba.domain.repository

import com.example.kotoba.domain.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * Domain repository interface for Firestore Notes.
 */
interface NotesRepository {
    fun observe(): Flow<List<Note>>
    suspend fun add(title: String)
    suspend fun setDone(id: String, done: Boolean)
    suspend fun delete(id: String)
}
