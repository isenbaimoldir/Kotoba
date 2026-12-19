package com.example.kotoba.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotoba.domain.model.Deck
import com.example.kotoba.domain.repository.DecksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import android.util.Log

sealed interface DecksUiState {
    object Loading : DecksUiState
    data class Success(val decks: List<Deck>) : DecksUiState
    data class Error(val message: String) : DecksUiState
}

class DecksViewModel(
    private val decksRepository: DecksRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DecksUiState>(DecksUiState.Loading)
    val uiState: StateFlow<DecksUiState> = _uiState.asStateFlow()

    init {
        observeDecks()
    }

    fun observeDecks() {
        viewModelScope.launch {
            _uiState.value = DecksUiState.Loading
            decksRepository.observeDecks()
                .catch { e ->
                    _uiState.value = DecksUiState.Error(e.localizedMessage ?: "Failed to load decks.")
                }
                .collect { decks ->
                    _uiState.value = DecksUiState.Success(decks)
                }
        }
    }

    fun createDeck(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        Log.d("DecksViewModel", "createDeck called with: $trimmed")
        viewModelScope.launch {
            try {
                decksRepository.createDeck(trimmed)
                Log.d("DecksViewModel", "createDeck succeeded!")
            } catch (e: Exception) {
                Log.e("DecksViewModel", "Failed to create deck", e)
            }
        }
    }

    fun deleteDeck(deckId: String) {
        viewModelScope.launch {
            try {
                decksRepository.deleteDeck(deckId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleWordInDeck(deck: Deck, wordId: String) {
        viewModelScope.launch {
            try {
                if (deck.wordIds.contains(wordId)) {
                    decksRepository.removeWordFromDeck(deck.id, wordId)
                } else {
                    decksRepository.addWordToDeck(deck.id, wordId)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}