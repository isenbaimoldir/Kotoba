package com.example.kotoba.domain.repository

import com.example.kotoba.domain.model.Deck
import kotlinx.coroutines.flow.Flow

interface DecksRepository {
    fun observeDecks(): Flow<List<Deck>>
    suspend fun createDeck(name: String)
    suspend fun deleteDeck(deckId: String)
    suspend fun addWordToDeck(deckId: String, wordId: String)
    suspend fun removeWordFromDeck(deckId: String, wordId: String)
}