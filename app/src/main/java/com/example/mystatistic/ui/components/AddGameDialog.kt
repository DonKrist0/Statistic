package com.example.mystatistic.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.mystatistic.data.model.GameEntry
import java.time.LocalDate

@Composable
fun AddGameDialog(onDismiss: () -> Unit, onSave: (GameEntry) -> Unit) {
    var platform by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var createDate by remember { mutableStateOf<LocalDate?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(enabled = title.isNotBlank(), onClick = {
                onSave(GameEntry(
                    title = title.trim(),
                    platform = platform.ifBlank { null },
                    notes = notes.ifBlank { null },
                    genre = genre.ifBlank { null },
                    startDate = createDate,
                    endDate = endDate,
                    status = GameEntry.Status.DONE,
                    rating = rating)
                )
                onDismiss()
            }) { Text(text = "Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
        title = { Text("Добавить игру") },
        text = {
            Column {
                OutlinedTextField(value = platform, onValueChange = { platform = it }, label = { Text("Платформа") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Жанр") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = rating, onValueChange = { rating = it }, label = { Text("Оценка") }, modifier = Modifier.fillMaxWidth())
                DateField(label = "Дата создания", value = createDate, onChange = { createDate = it })
                DateField(label = "Дата прохождения", value = endDate, onChange = { endDate = it })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Заметки") }, modifier = Modifier.fillMaxWidth())
            }
        }
    )
}