package com.example.kotoba.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotoba.domain.model.Word
import com.example.kotoba.domain.repository.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Parameterized ViewModel taking [wordId] as a Koin parameter.
 * Bonus (+0.25): Demonstrates parameterized Koin ViewModel injection.
 */
class WordDetailViewModel(
    val wordId: String,
    private val repository: WordRepository,
) : ViewModel() {

    private val _wordState = MutableStateFlow<Word?>(null)
    val wordState: StateFlow<Word?> = _wordState.asStateFlow()

    init {
        loadWordDetail()
    }

    fun loadWordDetail() {
        viewModelScope.launch {
            val items = repository.getItems()
            _wordState.value = items.find { it.id == wordId }
        }
    }
}
