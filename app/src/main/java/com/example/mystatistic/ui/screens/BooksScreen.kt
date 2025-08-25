package com.example.mystatistic.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mystatistic.data.model.BookEntry
import com.example.mystatistic.data.model.BookWithAuthor
import com.example.mystatistic.viewmodel.BooksViewModel

@Composable
fun BooksScreen(vm: BooksViewModel) {
    val items by vm.items.collectAsStateWithLifecycle()

    LazyColumn(Modifier.fillMaxSize()) {
        items(items, key = { it.book.id }) { item ->
            BookRow(item) { vm.delete(item.book) }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun BookRow(item: BookWithAuthor, onDelete: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth().padding(12.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(item.book.title, style = MaterialTheme.typography.titleMedium)
            item.author?.name?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            item.book.notes?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDelete) { Text("Удалить") }
            }
        }
    }
}
