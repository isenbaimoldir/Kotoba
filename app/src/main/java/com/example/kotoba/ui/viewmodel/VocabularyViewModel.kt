package com.example.kotoba.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotoba.domain.model.Word
import com.example.kotoba.domain.repository.WordRepository
import com.example.kotoba.domain.usecase.GetVocabularyUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * UI State sealed interface for Presentation layer.
 */
sealed interface VocabularyUiState {
    object Loading : VocabularyUiState
    data class Success(val words: List<Word>) : VocabularyUiState
    data class Error(val message: String) : VocabularyUiState
}

class VocabularyViewModel(
    private val getVocabularyUseCase: GetVocabularyUseCase,
    private val wordRepository: WordRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<VocabularyUiState>(VocabularyUiState.Loading)
    val uiState: StateFlow<VocabularyUiState> = _uiState.asStateFlow()

    init {
        getItems()
    }

    fun getItems() {
        viewModelScope.launch {
            _uiState.value = VocabularyUiState.Loading
            try {
                val items = getVocabularyUseCase()
                _uiState.value = VocabularyUiState.Success(items)
            } catch (e: IOException) {
                _uiState.value = VocabularyUiState.Error(
                    "No internet connection. Please check your network and try again.",
                )
            } catch (e: Exception) {
                _uiState.value = VocabularyUiState.Error(
                    e.localizedMessage ?: "An unexpected error occurred.",
                )
            }
        }
    }

    fun toggleLearned(wordId: String) {
        val currentState = _uiState.value
        if (currentState is VocabularyUiState.Success) {
            var newLearnedValue = false
            val updatedWords = currentState.words.map { word ->
                if (word.id == wordId) {
                    newLearnedValue = !word.isLearned
                    word.copy(isLearned = newLearnedValue)
                } else {
                    word
                }
            }
            _uiState.value = VocabularyUiState.Success(updatedWords)

            viewModelScope.launch {
                wordRepository.toggleLearned(wordId, newLearnedValue)
            }
        }
    }

    fun setLearned(wordId: String, isLearned: Boolean) {
        val currentState = _uiState.value
        if (currentState is VocabularyUiState.Success) {
            val updatedWords = currentState.words.map { word ->
                if (word.id == wordId) word.copy(isLearned = isLearned) else word
            }
            _uiState.value = VocabularyUiState.Success(updatedWords)

            viewModelScope.launch {
                wordRepository.toggleLearned(wordId, isLearned)
            }
        }
    }
}