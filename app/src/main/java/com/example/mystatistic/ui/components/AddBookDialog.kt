package com.example.mystatistic.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.mystatistic.data.model.Author

@Composable
fun AddBookDialog(
    authors: List<Author>,
    onDismiss: () -> Unit,
    onSave: (title: String, authorName: String?, notes: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var authorText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    val filtered = remember(authorText, authors) {
        if (authorText.isBlank()) authors else authors.filter { it.name.contains(authorText, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(enabled = title.isNotBlank(), onClick = {
                onSave(title, authorText.ifBlank { null }, notes.ifBlank { null })
                onDismiss()
            }) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
        title = { Text("Добавить книгу") },
        text = {
            Column {
                OutlinedTextField(title, { title = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())

                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = authorText,
                        onValueChange = { authorText = it; menuExpanded = true },
                        label = { Text("Автор") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    DropdownMenu(expanded = menuExpanded && filtered.isNotEmpty(), onDismissRequest = { menuExpanded = false }) {
                        filtered.take(6).forEach { a ->
                            DropdownMenuItem(
                                text = { Text(a.name) },
                                onClick = { authorText = a.name; menuExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(notes, { notes = it }, label = { Text("Заметки") }, modifier = Modifier.fillMaxWidth())
            }
        }
    )
}
