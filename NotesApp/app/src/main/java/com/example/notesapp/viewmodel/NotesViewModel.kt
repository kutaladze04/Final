package com.example.notesapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.local.entity.Note
import com.example.notesapp.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class NoteFormState(
    val id: Int = 0,
    val title: String = "",
    val content: String = "",
    val category: String = "General",
    val colorHex: String = "#FFFFFF",
    val isPinned: Boolean = false,
    val titleError: String? = null,
    val contentError: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repository: NoteRepository
) : ViewModel() {

    // --- Search & Filter State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    // --- Notes List (reactive to search and category filter) ---
    val notes: StateFlow<List<Note>> = combine(_searchQuery, _selectedCategory) { query, category ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        when {
            query.isNotBlank() -> repository.searchNotes(query)
            category != null -> repository.getNotesByCategory(category)
            else -> repository.getAllNotes()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Categories ---
    val categories: StateFlow<List<String>> = repository
        .getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Form State (Add / Edit) ---
    private val _formState = MutableStateFlow(NoteFormState())
    val formState: StateFlow<NoteFormState> = _formState.asStateFlow()

    private val _saveSuccess = MutableSharedFlow<Boolean>()
    val saveSuccess = _saveSuccess.asSharedFlow()

    // --- Search ---
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    // --- Category Filter ---
    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    // --- Form Field Updates ---
    fun onTitleChange(value: String) {
        _formState.update { it.copy(title = value, titleError = null) }
    }

    fun onContentChange(value: String) {
        _formState.update { it.copy(content = value, contentError = null) }
    }

    fun onCategoryChange(value: String) {
        _formState.update { it.copy(category = value) }
    }

    fun onColorChange(value: String) {
        _formState.update { it.copy(colorHex = value) }
    }

    fun onPinnedChange(value: Boolean) {
        _formState.update { it.copy(isPinned = value) }
    }

    // --- Load note into form for editing ---
    fun loadNoteForEdit(id: Int) {
        viewModelScope.launch {
            val note = repository.getNoteById(id) ?: return@launch
            _formState.value = NoteFormState(
                id = note.id,
                title = note.title,
                content = note.content,
                category = note.category,
                colorHex = note.colorHex,
                isPinned = note.isPinned
            )
        }
    }

    fun resetForm() {
        _formState.value = NoteFormState()
    }

    // --- Save (Insert or Update) ---
    fun saveNote() {
        val state = _formState.value
        var hasError = false

        if (state.title.isBlank()) {
            _formState.update { it.copy(titleError = "Title is required") }
            hasError = true
        }
        if (state.content.isBlank()) {
            _formState.update { it.copy(contentError = "Content cannot be empty") }
            hasError = true
        }
        if (hasError) return

        viewModelScope.launch {
            val now = LocalDateTime.now().toString()
            repository.saveNote(
                Note(
                    id = state.id,
                    title = state.title.trim(),
                    content = state.content.trim(),
                    category = state.category.trim().ifBlank { "General" },
                    colorHex = state.colorHex,
                    isPinned = state.isPinned,
                    updatedAt = now,
                    createdAt = if (state.id == 0) now else "" // repo handles existing createdAt
                )
            )
            _formState.value = NoteFormState()
            _saveSuccess.emit(true)
        }
    }

    // --- Delete ---
    fun deleteNote(id: Int) {
        viewModelScope.launch {
            repository.deleteNoteById(id)
        }
    }

    // --- Pin toggle ---
    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.saveNote(note.copy(isPinned = !note.isPinned))
        }
    }
}
