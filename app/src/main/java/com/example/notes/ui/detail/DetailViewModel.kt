package com.example.notes.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notes.data.Note
import com.example.notes.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
        private val repository: NoteRepository,
        savedStateHandle: SavedStateHandle
) : ViewModel() {

private val noteId: Int? = savedStateHandle.get<String>("noteId")?.toIntOrNull()

private val _uiState = MutableStateFlow(DetailUiState())
        val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

private var originalNote: Note? = null

        init {
        if (noteId != null) {
        loadNote(noteId)
        }
        }

private fun loadNote(id: Int) {
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
        val note = repository.getNoteById(id)
        if (note != null) {
        originalNote = note
        _uiState.update {
        it.copy(
        title = note.title,
        body = note.body,
        isLoading = false
        )
        }
        }
        }
        }

        fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle) }
        }

        fun onBodyChange(newBody: String) {
        _uiState.update { it.copy(body = newBody) }
        }

        fun saveNote() {
        val currentTitle = _uiState.value.title.trim()
        val currentBody = _uiState.value.body.trim()

        val isEmpty = currentTitle.isEmpty() && currentBody.isEmpty()

        if (isEmpty) {
        originalNote?.let {
        viewModelScope.launch {
        repository.deleteNote(it)
        }
        }
        return
        }

        val now = System.currentTimeMillis()

        val noteToSave = originalNote?.copy(
        title = currentTitle,
        body = currentBody,
        updatedAt = now
        ) ?: Note(
        title = currentTitle,
        body = currentBody,
        updatedAt = now
        )

        val hasChanged = originalNote?.let {
        it.title != currentTitle || it.body != currentBody
        } ?: true

        if (!hasChanged) return

        viewModelScope.launch {
        if (originalNote == null) {
        val newId = repository.insertNote(noteToSave)
        originalNote = noteToSave.copy(id = newId.toInt())
        } else {
        repository.updateNote(noteToSave)
        originalNote = noteToSave
        }
        }
        }
        }

        data class DetailUiState(
        val title: String = "",
        val body: String = "",
        val isLoading: Boolean = false
)