package com.example.notesapp.data.repository

import com.example.notesapp.data.local.dao.NoteDao
import com.example.notesapp.data.local.entity.Note
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepository @Inject constructor(
    private val dao: NoteDao
) {
    fun getAllNotes(): Flow<List<Note>> = dao.getAllNotes()

    fun searchNotes(query: String): Flow<List<Note>> = dao.searchNotes(query)

    fun getNotesByCategory(category: String): Flow<List<Note>> =
        dao.getNotesByCategory(category)

    fun getAllCategories(): Flow<List<String>> = dao.getAllCategories()

    suspend fun getNoteById(id: Int): Note? = dao.getNoteById(id)

    suspend fun saveNote(note: Note) {
        if (note.id == 0) dao.insertNote(note) else dao.updateNote(note)
    }

    suspend fun deleteNoteById(id: Int) = dao.deleteNoteById(id)
}
