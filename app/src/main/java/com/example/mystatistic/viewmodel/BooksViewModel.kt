package com.example.mystatistic.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mystatistic.data.AppDatabase
import com.example.mystatistic.data.model.BookEntry
import com.example.mystatistic.repository.TrackerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
class BooksViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val repo = TrackerRepository(db.bookDao(), db.gameDao(), db.authorDao())

    val items = repo.booksWithAuthors.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val authors = repo.authors.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveBook(title: String, authorName: String?, notes: String?) {
        viewModelScope.launch {
            val authorId = authorName?.takeIf { it.isNotBlank() }?.let { repo.ensureAuthorId(it) }
            repo.addBook(BookEntry(title = title.trim(), authorId = authorId, notes = notes?.ifBlank { null }))
        }
    }

    fun delete(book: BookEntry) { viewModelScope.launch { repo.deleteBook(book) } }

}