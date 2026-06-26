package com.example.notesapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Notes
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Notes : Screen("notes", "Notes", Icons.AutoMirrored.Filled.Notes)
    object AddNote : Screen("add_note", "New Note", Icons.Default.Add)
    object Categories : Screen("categories", "Categories", Icons.Default.Category)

    // Detail route with argument
    object EditNote : Screen("edit_note/{noteId}", "Edit Note", Icons.AutoMirrored.Filled.Notes) {
        fun createRoute(noteId: Int) = "edit_note/$noteId"
    }
}

val bottomNavScreens = listOf(Screen.Notes, Screen.AddNote, Screen.Categories)
