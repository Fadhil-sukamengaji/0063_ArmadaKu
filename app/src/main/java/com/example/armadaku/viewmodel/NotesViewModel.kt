package com.example.armadaku.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.armadaku.util.LocalNote
import com.example.armadaku.util.LocalNotesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class NotesUiState(
    val notes: List<LocalNote> = emptyList(),
    val searchQuery: String = "",
    val actionMessage: String? = null
)

class NotesViewModel(application: Application) : AndroidViewModel(application) {
    private val notesManager = LocalNotesManager(application)

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    init {
        loadNotes()
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun loadNotes() {
        _uiState.update { it.copy(notes = notesManager.getAllNotes()) }
    }

    fun saveNote(title: String, content: String, existingFileName: String? = null, onSuccess: () -> Unit) {
        if (title.isBlank() || content.isBlank()) {
            _uiState.update { it.copy(actionMessage = "Judul dan isi catatan wajib diisi") }
            return
        }
        notesManager.saveNote(title, content, existingFileName)
        loadNotes()
        _uiState.update {
            it.copy(
                actionMessage = if (existingFileName == null) "Catatan lokal (.txt) berhasil disimpan"
                else "Catatan lokal diperbarui"
            )
        }
        onSuccess()
    }

    fun deleteNote(fileName: String) {
        val deleted = notesManager.deleteNote(fileName)
        loadNotes()
        _uiState.update {
            it.copy(actionMessage = if (deleted) "Catatan berhasil dihapus" else "Gagal menghapus catatan")
        }
    }
}