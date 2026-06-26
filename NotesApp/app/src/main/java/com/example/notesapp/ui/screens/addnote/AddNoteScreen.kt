package com.example.notesapp.ui.screens.addnote

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
// import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
// import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.notesapp.ui.theme.noteColors
import com.example.notesapp.viewmodel.NotesViewModel
import kotlinx.coroutines.flow.collectLatest
import androidx.core.graphics.toColorInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNoteScreen(
    viewModel: NotesViewModel,
    noteId: Int? = null,
    onBack: () -> Unit
) {
    val form by viewModel.formState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val isEditing = noteId != null && noteId != 0

    LaunchedEffect(noteId) {
        if (isEditing) viewModel.loadNoteForEdit(noteId)
        else viewModel.resetForm()
    }

    LaunchedEffect(Unit) {
        viewModel.saveSuccess.collectLatest {
            snackbarHostState.showSnackbar(if (isEditing) "Note updated!" else "Note saved!")
            onBack()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Note" else "New Note") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.onPinnedChange(!form.isPinned) }) {
                        Icon(
                            imageVector = if (form.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin note",
                            tint = if (form.isPinned) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Title
            OutlinedTextField(
                value = form.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text("Title") },
                isError = form.titleError != null,
                supportingText = form.titleError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Content
            OutlinedTextField(
                value = form.content,
                onValueChange = viewModel::onContentChange,
                label = { Text("Note content") },
                isError = form.contentError != null,
                supportingText = form.contentError?.let { { Text(it) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                maxLines = 10
            )

            // Category
            OutlinedTextField(
                value = form.category,
                onValueChange = viewModel::onCategoryChange,
                label = { Text("Category") },
                placeholder = { Text("e.g. Work, Personal, Ideas") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Color picker
            Text(
                text = "Note color",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                noteColors.forEach { hex ->
                    val color = runCatching {
                        Color(hex.toColorInt())
                    }.getOrDefault(Color.White)
                    val isSelected = form.colorHex == hex
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else Color.Gray.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable { viewModel.onColorChange(hex) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = viewModel::saveNote,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (isEditing) "Update Note" else "Save Note",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
