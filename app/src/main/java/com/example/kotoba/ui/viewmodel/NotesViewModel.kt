package com.example.kotoba.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotoba.domain.model.Note
import com.example.kotoba.domain.repository.NotesRepository
import com.example.kotoba.domain.usecase.AddNoteUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface NotesUiState {
    object Loading : NotesUiState
    data class Success(val notes: List<Note>) : NotesUiState
    data class Error(val message: String) : NotesUiState
}

class NotesViewModel(
    private val notesRepository: NotesRepository,
    private val addNoteUseCase: AddNoteUseCase,
) : ViewModel() {

    val uiState: StateFlow<NotesUiState> = notesRepository.observe()
        .map<List<Note>, NotesUiState> { NotesUiState.Success(it) }
        .catch { emit(NotesUiState.Error(it.localizedMessage ?: "Failed to load notes")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NotesUiState.Loading,
        )

    fun addNote(title: String) {
        viewModelScope.launch {
            try {
                addNoteUseCase(title)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setDone(id: String, done: Boolean) {
        viewModelScope.launch {
            try {
                notesRepository.setDone(id, done)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            try {
                notesRepository.delete(id)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
